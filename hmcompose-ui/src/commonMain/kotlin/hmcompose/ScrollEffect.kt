package hmcompose

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.layer.CompositingStrategy
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.ceil
import kotlin.math.max

/** How content scrolled under an [HmPageScaffold] title bar is treated (HDS `ScrollEffectType`). */
enum class HmScrollEffect {
    /** Content passes under the bar untouched. */
    None,

    /**
     * HDS `GRADIENT_BLUR` with the adaptive system material, as the Settings and Gallery apps use.
     * Measured on HarmonyOS 7 (`HdsNav.ets`, variant `settings`): the status bar strip turns opaque page
     * color; below it a progressive blur (σ ≈ 2.2vp, easing to 0 about 82vp further down, 32vp past a
     * 56vp title row) runs under a page-colored wash (≈86% → a ≈75% plateau → 0; dark: black, ≈57% →
     * 38% → 0). It fades in over the first 8vp of scrolling (`blurEffectiveEndOffset`).
     */
    GradientBlur,
}

/**
 * A page with a title bar layered over its content, as in first-party HarmonyOS apps: the content
 * scrolls under the status bar and title bar, which blur and wash it with [scrollEffect].
 *
 * [content] receives padding that places its first item below the title bar; give it to the
 * scrolling container as content padding (not as a modifier) so items can scroll underneath.
 */
@Composable
fun HmPageScaffold(
    titleBar: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    scrollEffect: HmScrollEffect = HmScrollEffect.GradientBlur,
    background: Color = HmTheme.colors.background,
    content: @Composable (PaddingValues) -> Unit,
) {
    val density = LocalDensity.current
    val state = remember { ScrollEffectState() }
    val statusBar = WindowInsets.safeDrawing.only(WindowInsetsSides.Top).getTop(density)
    val dark = HmTheme.dark
    // HDS fades the effect in over the first 8vp of scroll.
    val strength by animateFloatAsState(
        if (scrollEffect == HmScrollEffect.None) 0f
        else (state.offset / with(density) { 8.dp.toPx() }).coerceIn(0f, 1f),
        tween(0),
    )
    Box(modifier.fillMaxSize().background(background)) {
        Box(
            Modifier.fillMaxSize()
                .nestedScroll(state.connection)
                .hmGradientBlur(
                    strength = { strength },
                    statusBar = statusBar.toFloat(),
                    barBottom = { statusBar + state.barHeight.toFloat() },
                    wash = if (dark) Color.Black else background,
                    dark = dark,
                ),
        ) {
            val top = with(density) { (statusBar + state.barHeight).toDp() }
            content(PaddingValues(top = top))
        }
        Box(
            Modifier.fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                .onSizeChanged { state.barHeight = it.height },
        ) { titleBar() }
    }
}

@Stable
private class ScrollEffectState {
    var offset by mutableFloatStateOf(0f)
    var barHeight by mutableIntStateOf(0)

    /** Tracks how far the content has scrolled from its top (consumed scroll only). */
    val connection = object : NestedScrollConnection {
        override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
            offset = max(0f, offset - consumed.y)
            return Offset.Zero
        }
    }
}

/*
 * Measured light-mode wash alpha (page color) by distance below the status bar, in vp, and the
 * dark-mode one (black). The blur sigma follows its own measured ramp.
 */
private val WashStopsVp = floatArrayOf(0f, 5f, 17f, 25f, 33f, 41f, 49f, 57f, 65f, 73f, 82f)
private val WashLight = floatArrayOf(0.86f, 0.79f, 0.75f, 0.71f, 0.63f, 0.53f, 0.40f, 0.25f, 0.13f, 0.05f, 0f)
private val WashDark = floatArrayOf(0.57f, 0.41f, 0.38f, 0.35f, 0.32f, 0.27f, 0.20f, 0.13f, 0.06f, 0.02f, 0f)
private val SigmaStopsVp = floatArrayOf(0f, 30f, 46f, 54f, 62f, 68f, 72f, 75f)
private val SigmaVp = floatArrayOf(2.2f, 1.9f, 1.45f, 1.1f, 0.75f, 0.4f, 0.15f, 0f)

/** The blurred stack is blended over the sharp content at this opacity (measured residual detail ≈15%). */
private const val DetailBlend = 0.85f

/** Blur levels (σ in vp) stacked to approximate the continuous ramp. */
private val Levels = floatArrayOf(0.55f, 1.1f, 1.65f, 2.2f)

/** The extent of the effect below the status bar: a 56vp row plus HDS's 32vp mask extension, as measured. */
private val EffectReachVp = 82f

/**
 * Draws HDS's gradient-blur scroll effect over the top of this content: an opaque status-bar strip,
 * then a progressive blur and wash that end [EffectReachVp] below the status bar (shifted by however
 * much the title bar is taller than a single 56vp row).
 */
@Composable
internal fun Modifier.hmGradientBlur(
    strength: () -> Float,
    statusBar: Float,
    barBottom: () -> Float,
    wash: Color,
    dark: Boolean,
): Modifier {
    val content = rememberGraphicsLayer()
    val blurred = Array(Levels.size) { rememberGraphicsLayer() }
    val masked = Array(Levels.size) { rememberGraphicsLayer() }
    val stack = rememberGraphicsLayer()
    return this.drawWithContent {
        val k = strength()
        if (k <= 0f) {
            drawContent()
            return@drawWithContent
        }
        val vp = density
        // The measured profile is for a 56vp row; a taller (expanded) bar moves the effect down.
        val shift = max(0f, barBottom() - statusBar - 56f * vp)
        val start = statusBar + shift
        val end = start + EffectReachVp * vp
        content.record { this@drawWithContent.drawContent() }
        drawLayer(content)
        val band = IntSize(ceil(size.width).toInt(), ceil(end).toInt())
        // Stack blurred copies; each fades in where the target sigma passes the previous level.
        val layers = ArrayList<androidx.compose.ui.graphics.layer.GraphicsLayer>()
        for (i in Levels.indices) {
            val sigma = Levels[i] * vp
            val radius = max(0f, (sigma - 0.5f) / 0.57735f)
            val lower = if (i == 0) 0f else Levels[i - 1]
            val stops = mutableListOf<Pair<Float, Color>>()
            val steps = 24
            for (s in 0..steps) {
                val f = s / steps.toFloat()
                val y = f * end
                val d = (y - start) / vp
                val target = if (y < start) Levels.last() else interpolate(SigmaStopsVp, SigmaVp, d)
                val a = ((target - lower) / (Levels[i] - lower)).coerceIn(0f, 1f) * k
                stops += f to Color.Black.copy(alpha = a)
            }
            blurred[i].renderEffect = BlurEffect(radius, radius, TileMode.Clamp)
            blurred[i].record(band) { drawLayer(content) }
            masked[i].compositingStrategy = CompositingStrategy.Offscreen
            masked[i].record(band) {
                drawLayer(blurred[i])
                drawRect(Brush.verticalGradient(*stops.toTypedArray(), startY = 0f, endY = end), blendMode = BlendMode.DstIn)
            }
            layers += masked[i]
        }
        // Measured: even where the blur is strongest, ≈15% of the sharp detail shows through.
        stack.alpha = DetailBlend
        stack.record(band) { layers.forEach { drawLayer(it) } }
        drawLayer(stack)
        // Wash: opaque over the status bar, then the measured profile.
        val profile = if (dark) WashDark else WashLight
        val washStops = mutableListOf<Pair<Float, Color>>()
        washStops += 0f to wash.copy(alpha = k)
        washStops += (start / end) to wash.copy(alpha = k)
        for (j in WashStopsVp.indices) {
            val y = start + WashStopsVp[j] * vp
            washStops += (y / end).coerceIn(0f, 1f) to wash.copy(alpha = profile[j] * k)
        }
        clipRect(bottom = end) {
            drawRect(Brush.verticalGradient(*washStops.toTypedArray(), startY = 0f, endY = end), size = Size(size.width, end))
        }
    }
}

private fun interpolate(xs: FloatArray, ys: FloatArray, x: Float): Float {
    if (x <= xs.first()) return ys.first()
    if (x >= xs.last()) return ys.last()
    for (i in 1 until xs.size) {
        if (x <= xs[i]) {
            val t = (x - xs[i - 1]) / (xs[i] - xs[i - 1])
            return ys[i - 1] + (ys[i] - ys[i - 1]) * t
        }
    }
    return ys.last()
}
