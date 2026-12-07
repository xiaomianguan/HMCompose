package hmcompose

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.sqrt

/**
 * A page stack with ArkUI `Navigation`'s page transition, measured on HarmonyOS 7 (`NavPush.ets`):
 *
 * - Push: the new page's edge sweeps in from the end while its content moves only half as far
 *   (a clipped parallax reveal); the page below slides 20% of the width toward the start and dims
 *   under a 10% black mask. Pop is the exact reverse.
 * - Both follow one critically damped spring (stiffness ≈325, damping ≈36.5): fast from the start
 *   with a long, soft tail, ≈99% at 350ms. Fits of push and pop agree to rms 0.0014.
 *
 * [backStack] holds the entries from the root (index 0) to the visible page. Each entry is also
 * the key of its saved state, so use stable, saveable values (strings, enums, numbers). The system
 * back gesture calls [onBack] while there is a page to pop.
 */
@Composable
fun <T : Any> HmNavHost(
    backStack: List<T>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (T) -> Unit,
) {
    require(backStack.isNotEmpty()) { "The back stack needs a root entry" }
    HmBackHandler(enabled = backStack.size > 1, onBack = onBack)
    val holder = rememberSaveableStateHolder()
    val top = backStack.last()
    // The transition in progress: `under` stays visible below `over` until it settles.
    var transition by remember { mutableStateOf<NavTransition<T>?>(null) }
    var shown by remember { mutableStateOf(top) }
    var previousStack by remember { mutableStateOf(backStack) }
    val progress = remember { Animatable(1f) }
    if (top != shown) {
        val wasInStack = top in previousStack
        val pop = wasInStack && shown !in backStack
        transition = if (pop) NavTransition(under = top, over = shown, pop = true)
        else NavTransition(under = shown, over = top, pop = false)
        shown = top
        previousStack = backStack
    } else if (previousStack != backStack) {
        previousStack = backStack
    }
    val current = transition
    LaunchedEffect(current) {
        if (current == null) return@LaunchedEffect
        progress.snapTo(0f)
        // A 0.0005 threshold (≈0.5px): the default 0.01 ended the tail with a visible ≈13px jump.
        progress.animateTo(1f, spring(NavDampingRatio, NavStiffness, visibilityThreshold = 0.0005f))
        // A popped page's saved state goes with it.
        if (current.pop) holder.removeState(current.over)
        transition = null
    }
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val transitioning = remember { mutableStateOf(false) }
    transitioning.value = current != null
    BoxWithConstraints(modifier.fillMaxSize()) {
        val width = constraints.maxWidth.toFloat()
        val direction = if (rtl) -1f else 1f
        // How far the upper page is in: 0 = off screen at the end, 1 = fully shown.
        val reveal: () -> Float = {
            val p = progress.value
            if (current == null) 1f else if (current.pop) 1f - p else p
        }
        val pages = if (current == null) listOf(top) else listOf(current.under, current.over)
        pages.forEach { entry ->
            val isOver = current != null && entry == current.over
            val isUnder = current != null && entry == current.under
            key(entry) {
                Box(
                    Modifier.fillMaxSize()
                        .graphicsLayer {
                            val r = reveal()
                            translationX = when {
                                isOver -> direction * width * (1f - r) / 2f
                                isUnder -> -direction * width * 0.2f * r
                                else -> 0f
                            }
                        }
                        .drawWithContent {
                            if (isOver) {
                                // The visible edge moves twice as far as the content.
                                val hidden = width * (1f - reveal()) / 2f
                                if (rtl) clipRect(right = size.width - hidden) { this@drawWithContent.drawContent() }
                                else clipRect(left = hidden) { this@drawWithContent.drawContent() }
                            } else if (isUnder) {
                                // Only the strip the upper page doesn't cover is drawn. Overdrawing both full pages
                                // left a Moto G54 at 120Hz with 20–34% janky frames; clipped, 5–18%. The upper
                                // page's edge is at width·(1−r) on screen; this page is shifted by −0.2·width·r.
                                val r = reveal()
                                val edge = width * (1f - 0.8f * r) + 1f
                                val clipped: androidx.compose.ui.graphics.drawscope.DrawScope.() -> Unit = {
                                    this@drawWithContent.drawContent()
                                    drawRect(Color.Black.copy(alpha = 0.1f * r))
                                }
                                if (rtl) clipRect(left = size.width - edge, block = clipped) else clipRect(right = edge, block = clipped)
                            } else {
                                drawContent()
                            }
                        }
                        // Touches wait while the pages are visibly moving. The spring's invisible tail (98–100%)
                        // doesn't block them, so a quick tap on the new page isn't lost.
                        .then(
                            if (current != null) Modifier.pointerInput(Unit) {
                                awaitPointerEventScope {
                                    while (true) {
                                        val event = awaitPointerEvent(PointerEventPass.Initial)
                                        if (progress.value < 0.98f) event.changes.forEach { it.consume() }
                                    }
                                }
                            } else Modifier,
                        ),
                ) {
                    // During a transition each page renders into a cached offscreen layer: the clip, dim and
                    // translation above then only move a texture (re-rendering both pages every frame cost
                    // 8–11ms of GPU time per frame on a Moto G54). At rest pages render directly.
                    Box(
                        Modifier.fillMaxSize().graphicsLayer {
                            compositingStrategy = if (current != null && CachesOffscreenLayers) CompositingStrategy.Offscreen else CompositingStrategy.Auto
                        },
                    ) {
                        CompositionLocalProvider(LocalHmNavTransitioning provides transitioning) {
                            holder.SaveableStateProvider(entry) { content(entry) }
                        }
                    }
                }
            }
        }
    }
}

/** Whether the enclosing [HmNavHost] is mid-transition (pages appearing wait for it, e.g. scroll bars). */
internal val LocalHmNavTransitioning = androidx.compose.runtime.staticCompositionLocalOf<androidx.compose.runtime.State<Boolean>?> { null }

private class NavTransition<T>(val under: T, val over: T, val pop: Boolean)

private const val NavStiffness = 325f
private val NavDampingRatio = 36.5f / (2f * sqrt(NavStiffness))
