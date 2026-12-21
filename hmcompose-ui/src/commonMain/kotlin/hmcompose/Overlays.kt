package hmcompose

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalContext
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.currentCompositionLocalContext
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.LastBaseline
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.dialog
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.constrain
import androidx.compose.ui.unit.sp
import kotlin.math.sqrt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ---------------------------------------------------------------------------------------------
// Overlay host
// ---------------------------------------------------------------------------------------------

/**
 * Root layer for dialogs, sheets and toasts. [HmTheme] installs one around its content, so overlays
 * cover the whole window (status bar included, as on HarmonyOS) without a separate platform window.
 */
@Stable
class HmOverlayHost internal constructor() {
    internal val layers = mutableStateListOf<HmOverlayLayer>()
}

internal class HmOverlayLayer {
    var content: @Composable () -> Unit by mutableStateOf({})
    var locals: CompositionLocalContext? by mutableStateOf(null)
}

internal val LocalHmOverlayHost = staticCompositionLocalOf<HmOverlayHost?> { null }

/** The recorded app content below every overlay, for overlay materials that blur it. */
internal val LocalHmRootBackdrop = staticCompositionLocalOf<HmBackdropState?> { null }

@Composable
internal fun HmOverlayRoot(content: @Composable () -> Unit) {
    if (LocalHmOverlayHost.current != null) {
        content()
        return
    }
    val host = remember { HmOverlayHost() }
    // The app's content is recorded once so overlays (menus) can blur what lies beneath them.
    val backdrop = rememberHmBackdrop()
    CompositionLocalProvider(LocalHmOverlayHost provides host, LocalHmRootBackdrop provides backdrop) {
        Box(propagateMinConstraints = true) {
            Box(Modifier.hmBackdrop(backdrop), propagateMinConstraints = true) { content() }
            host.layers.forEach { layer ->
                val locals = layer.locals
                Box(Modifier.matchParentSize()) {
                    if (locals != null) CompositionLocalProvider(locals) { layer.content() } else layer.content()
                }
            }
        }
    }
}

/** Shows [content] above everything in the nearest [HmTheme] for as long as this is composed. */
@Composable
fun HmOverlay(content: @Composable () -> Unit) {
    val host = LocalHmOverlayHost.current ?: error("HmOverlay requires an enclosing HmTheme")
    val layer = remember { HmOverlayLayer() }
    layer.content = content
    layer.locals = currentCompositionLocalContext
    DisposableEffect(host) {
        host.layers += layer
        onDispose { host.layers -= layer }
    }
}

/** Keeps an overlay composed while its exit animation runs. */
@Composable
private fun AnimatedOverlay(visible: Boolean, content: @Composable (MutableTransitionState<Boolean>) -> Unit) {
    val state = remember { MutableTransitionState(false) }
    state.targetState = visible
    if (state.currentState || state.targetState || !state.isIdle) {
        HmOverlay { content(state) }
    }
}

/** ArkUI `Curves.FRICTION`, the default curve of dialog and toast transitions. */
private val Friction = CubicBezierEasing(0.2f, 0f, 0.2f, 1f)

/** ArkUI `Curves.SHARP`. */
private val Sharp = CubicBezierEasing(0.33f, 0f, 0.67f, 1f)

@Composable
private fun Scrim(alpha: Float, onClick: (() -> Unit)?) {
    val dark = HmTheme.dark
    Box(
        Modifier.fillMaxSize().graphicsLayer { this.alpha = alpha }
            .background(if (dark) Color(0x66000000) else Color(0x33000000))
            .then(
                if (onClick != null) {
                    Modifier.clickable(remember { MutableInteractionSource() }, indication = null, onClick = onClick)
                } else Modifier,
            ),
    )
}

// ---------------------------------------------------------------------------------------------
// Alert dialog
// ---------------------------------------------------------------------------------------------

data class HmDialogButton(val text: String, val onClick: () -> Unit, val destructive: Boolean = false)

/**
 * ArkUI `AlertDialog` (`showAlertDialog`). Measured on HarmonyOS 7: 16vp side margins (328vp on a
 * 360vp screen, max 400vp), placed by [LocalHmDialogAlignment] (bottom on phones), 32vp radius, translucent light material (#F3F5F4)
 * with a 1vp light rim and soft shadow over a #33000000 mask. Baselines sit 35.3vp (20fp bold title),
 * 71.3vp (16fp message) and 108.7vp (16fp medium text buttons) from the top, with 30vp below the
 * buttons; two buttons are split by a 1×24vp divider. A single-line message is centered, longer
 * ones start-aligned. Motion is described below the function.
 *
 * [content] (a custom body: a text field, a grid) goes under the title and message as `SelectDialog`
 * lays out its rows: starting 21.67vp below the last baseline above it (24vp from the top without
 * one), with the buttons' baseline 33vp below it.
 */
@Composable
fun HmAlertDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    title: String? = null,
    message: String? = null,
    buttons: List<HmDialogButton> = emptyList(),
    content: (@Composable ColumnScope.() -> Unit)? = null,
) {
    DialogHost(visible, onDismissRequest) { modifier ->
        DialogCard(
            modifier, title, message, buttons, onDismissRequest,
            content = content?.let { body ->
                {
                    Column(Modifier.fillMaxWidth().padding(top = if (title != null || message != null) 21.67.dp else 24.dp)) { body() }
                }
            },
            buttonsBelowContent = if (content != null) 33.dp else null,
        )
    }
}

/**
 * Where dialogs sit, as ArkUI's `DialogAlignment`. [Default] is ArkUI's default: at the bottom on a phone
 * (a window under 600vp wide), floating 16vp above the navigation bar or the keyboard, and centered on
 * wider windows.
 */
enum class HmDialogAlignment { Default, Center, Bottom }

/** The alignment of every dialog below; see [HmDialogAlignment]. */
val LocalHmDialogAlignment = staticCompositionLocalOf { HmDialogAlignment.Default }

/**
 * Wraps each dialog's layer (mask and card, the whole window) when set: an app's own keyboard
 * focus, Escape or accessibility handling for dialogs drawn in its window. The dialog's back
 * handler is registered inside it. Null (the default) changes nothing.
 */
val LocalHmDialogLayer = staticCompositionLocalOf<(@Composable (content: @Composable () -> Unit) -> Unit)?> { null }

/** Whether the card has little room (inside the insets and margins): its title then scrolls too. */
internal val LocalDialogTight = compositionLocalOf { false }

/** Below this room the title scrolls with the content, so a text field keeps some space (landscape, keyboard up). */
private val TightDialogRoom = 280.dp

/** Mask, motion, and back handling shared by every dialog. */
@Composable
internal fun DialogHost(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    dismissOnMask: Boolean = true,
    card: @Composable (Modifier) -> Unit,
) {
    // The system back gesture dismisses the dialog, as with ArkUI's dialogs. Under a layer
    // wrapper the handler goes inside it (an app may turn the page's own off while it shows).
    val layer = LocalHmDialogLayer.current
    HmBackHandler(enabled = visible && layer == null, onBack = onDismissRequest)
    // Like ArkUI, a dialog takes focus: the text field below loses it and the keyboard closes.
    val focus = androidx.compose.ui.platform.LocalFocusManager.current
    LaunchedEffect(visible) { if (visible) focus.clearFocus() }
    OverlayLifetime(visible) { shown, onExited ->
        val scale = remember { Animatable(DialogEnterScale) }
        val alpha = remember { Animatable(0f) }
        val mask = remember { Animatable(0f) }
        var exiting by remember { mutableStateOf(false) }
        LaunchedEffect(shown) {
            if (shown) {
                exiting = false
                launch { mask.animateTo(1f, tween(90, easing = LinearEasing)) }
                launch { alpha.animateTo(1f, tween(50, easing = LinearEasing)) }
                scale.animateTo(1f, spring(DialogSpringDampingRatio, DialogSpringStiffness))
            } else {
                exiting = true
                // Re-measured with stall-free frames: 200ms for everything; the card shrinks linearly toward
                // 0.77× (200ms) and fades linearly over 240ms; the mask clears on Curves.SHARP (200ms).
                val maskOut = launch { mask.animateTo(0f, tween(130, easing = Sharp)) }
                launch { scale.animateTo(0.85f, tween(120, easing = LinearEasing)) }
                alpha.animateTo(0f, tween(120, easing = LinearEasing))
                maskOut.join()
                onExited()
            }
        }
        // Glass inside the card samples from its untransformed position (see hmGlassTransform).
        val glassRoot = remember { HmGlassRoot() }
        val alignment = LocalHmDialogAlignment.current
        if (layer != null) layer {
            HmBackHandler(enabled = shown, onBack = onDismissRequest)
            DialogLayer(alignment, mask, scale, alpha, exiting, glassRoot, dismissOnMask, onDismissRequest, card)
        } else DialogLayer(alignment, mask, scale, alpha, exiting, glassRoot, dismissOnMask, onDismissRequest, card)
    }
}

@Composable
private fun DialogLayer(
    alignment: HmDialogAlignment,
    mask: Animatable<Float, *>,
    scale: Animatable<Float, *>,
    alpha: Animatable<Float, *>,
    exiting: Boolean,
    glassRoot: HmGlassRoot,
    dismissOnMask: Boolean,
    onDismissRequest: () -> Unit,
    card: @Composable (Modifier) -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val bottom = when (alignment) {
            HmDialogAlignment.Bottom -> true
            HmDialogAlignment.Center -> false
            HmDialogAlignment.Default -> maxWidth < 600.dp
        }
        val insets = WindowInsets.safeDrawing
        val density = LocalDensity.current
        // Derived, so an inset animation (the keyboard) recomposes the dialog only when this flips.
        val tight by remember(maxHeight, density) {
            derivedStateOf {
                maxHeight - with(density) { (insets.getTop(density) + insets.getBottom(density)).toDp() } - 32.dp < TightDialogRoom
            }
        }
        Scrim(mask.value, if (dismissOnMask) onDismissRequest else null)
        CompositionLocalProvider(LocalHmGlassRoot provides glassRoot, LocalDialogTight provides tight) { card(
            // The card keeps 16vp clear of the status bar and of the navigation bar or keyboard;
            // taller content scrolls inside it (see DialogCard).
            Modifier.align(if (bottom) Alignment.BottomCenter else Alignment.Center)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical))
                .padding(vertical = 16.dp)
                .hmGlassTransform(glassRoot) {
                this.alpha = alpha.value
                scaleX = scale.value
                scaleY = scale.value
                // Opening grows from just below the dialog (pivot ≈1.1× its height from the top);
                // closing shrinks about the center.
                transformOrigin = if (exiting) TransformOrigin.Center else TransformOrigin(0.5f, 1.1f)
            },
        ) }
    }
}

/*
 * Dialog motion, measured on the Settings app's confirmation dialog (HarmonyOS 7, 60fps): it opens
 * from 0.5× on an underdamped spring (stiffness 460, damping 27; overshoot ≈3.5% near 200ms, rms 1.5%)
 * about a pivot near its bottom edge (the bottom barely moves while the top sweeps up), while the mask
 * fades in over ≈90ms. It closes in ≈120ms, shrinking toward 0.85× about its center while fading, and
 * the mask clears over ≈130ms on Curves.SHARP. (An earlier fit to a bare ArkUI `showAlertDialog`
 * recording, slowed by emulator stalls, was much slower.)
 */
private const val DialogEnterScale = 0.5f
private const val DialogSpringStiffness = 460f
private val DialogSpringDampingRatio = 27f / (2f * sqrt(460f))
private val EaseIn = CubicBezierEasing(0.4f, 0f, 1f, 1f)

/** Keeps an overlay composed after [visible] turns false until its content calls `onExited`. */
@Composable
private fun OverlayLifetime(visible: Boolean, content: @Composable (shown: Boolean, onExited: () -> Unit) -> Unit) {
    var present by remember { mutableStateOf(visible) }
    LaunchedEffect(visible) { if (visible) present = true }
    if (visible || present) HmOverlay { content(visible) { present = false } }
}

@Composable
internal fun DialogCard(
    modifier: Modifier,
    title: String?,
    message: String?,
    buttons: List<HmDialogButton>,
    onDismissRequest: () -> Unit,
    content: (@Composable ColumnScope.() -> Unit)?,
    titleBaseline: Dp = 35.3.dp,
    messageBaseline: Dp = 71.3.dp,
    /** With [content], the button baseline sits this far below the content instead. */
    buttonsBelowContent: Dp? = null,
    trailing: Dp = 30.dp,
    messageWeight: FontWeight? = null,
) {
    val colors = HmTheme.colors
    val dark = HmTheme.dark
    val density = LocalDensity.current
    val shape = RoundedCornerShape(32.dp)
    Column(
        modifier.padding(horizontal = 16.dp).widthIn(max = 400.dp).fillMaxWidth()
            .semantics { dialog() }
            .hmShadowLayer(72.dp, shape, Shadow(32.dp, Color(if (dark) 0x40000000 else 0x1A000000), offset = DpOffset(0.dp, 8.dp)))
            // Measured against Gallery's dialogs: the card color at ≈91.5% over the content beneath,
            // blurred at σ ≈ 10vp (fit rms ≈1 level).
            .hmGlassFill(LocalHmRootBackdrop.current, shape, dialogMaterial(dark))
            .clip(shape)
            .border(1.dp, Color.White.copy(alpha = if (dark) 0.36f else 0.7f), shape)
            .clickable(remember { MutableInteractionSource() }, indication = null) {}
            .padding(horizontal = 24.dp),
    ) {
        // Each text sits at a fixed baseline from the card's top; every slot is placed by its distance
        // from the baseline above it (layouts here end at their last baseline).
        val messageAt = if (title != null) messageBaseline else 38.67.dp
        val lastAt = when {
            message != null -> messageAt
            title != null -> titleBaseline
            else -> 0.dp
        }
        val tight = LocalDialogTight.current
        @Composable
        fun Title() {
            if (title != null) {
                HmText(
                    title,
                    Modifier.fillMaxWidth().baselineSlot(titleBaseline),
                    style = HmTheme.typography.body.copy(
                        fontSize = with(density) { 20.dp.toSp() },
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    ),
                    color = colors.text,
                    maxLines = 2,
                )
            }
        }
        if (!tight) Title()
        // The title and buttons stay put; the message and content scroll when the card reaches its
        // maximum height (small screens, landscape, the keyboard up), as in ArkUI's dialogs. With very
        // little room the title scrolls too.
        if (message != null || content != null || tight) {
            // Text here ends its layout at the last baseline (baselineSlot), so descenders draw below it:
            // the scroller, which clips, gets that much more room, and hands it back to the buttons.
            val descent = 8.dp
            Column(
                Modifier.weight(1f, fill = false)
                    .layout { m, c ->
                        val d = descent.roundToPx()
                        val p = m.measure(c.copy(maxHeight = if (c.hasBoundedHeight) c.maxHeight + d else c.maxHeight))
                        layout(p.width, (p.height - d).coerceAtLeast(0)) { p.place(0, 0) }
                    }
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = descent),
            ) {
                if (tight) Title()
                if (message != null) {
                    var singleLine by remember(message) { mutableStateOf(true) }
                    androidx.compose.foundation.text.BasicText(
                        message,
                        // Measured: without a title the message baseline sits 38.67vp down, the buttons' 76vp, with 30.67vp below.
                        Modifier.fillMaxWidth().baselineSlot(messageAt - if (title != null) titleBaseline else 0.dp),
                        style = HmTheme.typography.body.copy(
                            color = colors.text,
                            fontWeight = messageWeight,
                            fontFamily = HmTheme.typography.fontFamily,
                            localeList = HmTheme.typography.localeList,
                            textAlign = if (singleLine) TextAlign.Center else TextAlign.Start,
                        ),
                        onTextLayout = { singleLine = it.lineCount <= 1 },
                    )
                }
                content?.invoke(this)
            }
        }
        if (buttons.isNotEmpty()) {
            Row(
                Modifier.fillMaxWidth().layout { m, c ->
                    // Buttons span the card minus 8vp each side (content padding is 24vp): widen by 16vp per side.
                    val extra = 32.dp.roundToPx()
                    val p = m.measure(c.copy(maxWidth = c.maxWidth + extra, minWidth = c.minWidth + extra))
                    layout(c.maxWidth, p.height) { p.place(-extra / 2, 0) }
                },
                verticalAlignment = Alignment.Bottom,
            ) {
                buttons.forEachIndexed { index, button ->
                    if (index > 0) {
                        Box(Modifier.padding(bottom = 24.dp).width(1.dp).height(24.dp).background(colors.divider))
                    }
                    Box(
                        Modifier.weight(1f).clip(RoundedCornerShape(20.dp))
                            .clickable(role = Role.Button) {
                                button.onClick()
                                onDismissRequest()
                            },
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        val style = HmTheme.typography.applyTo(
                            HmTheme.typography.body.copy(
                                fontWeight = FontWeight.Medium,
                                color = if (button.destructive) colors.danger else colors.brand,
                            ),
                        )
                        val measurer = androidx.compose.ui.text.rememberTextMeasurer()
                        // A label too long for its share (three or four buttons, long words) is set smaller,
                        // as ArkUI's adaptive button text, before it is cut short; labels that fit are unchanged.
                        androidx.compose.foundation.text.BasicText(
                            button.text,
                            Modifier.insetWhenTooLong(6.dp) { measurer.measure(button.text, style, maxLines = 1).size.width }.baselineSlot(
                                buttonsBelowContent ?: ((if (title == null && message != null) 76.dp else 108.7.dp) - lastAt),
                                trailing = if (title == null && message != null) 30.67.dp else trailing,
                            ),
                            style = style,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                            autoSize = androidx.compose.foundation.text.TextAutoSize.StepBased(
                                minFontSize = 9.sp, maxFontSize = style.fontSize, stepSize = 0.5.sp,
                            ),
                        )
                    }
                }
            }
        } else {
            Box(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun dialogMaterial(dark: Boolean): HmGlassMaterial = HmGlassDefaults.regular(dark).copy(
    blurRadius = 17.dp,
    saturation = 1f,
    overlay = if (dark) Color(0xE9222222) else Color(0xE9F3F5F4),
    fallback = if (dark) Color(0xFF1F1F1F) else Color(0xFFF3F5F4),
)

/**
 * Places the first baseline [distance] below the top and ends the layout [trailing] below the last
 * baseline, ignoring the font's ascent/descent (ArkUI dialog content is laid out on fixed baselines).
 */
/**
 * A label that doesn't fit its width at full size gets [inset] each side (clear of the dividers) to
 * shrink into (autoSize, floor 9fp; below that an ellipsis); one that fits is measured with the
 * same constraints as without this modifier, so its size and place don't change.
 */
private fun Modifier.insetWhenTooLong(inset: Dp, fullWidth: () -> Int): Modifier = layout { measurable, constraints ->
    if (!constraints.hasBoundedWidth || fullWidth() <= constraints.maxWidth) {
        // Fits: exactly as without this modifier.
        val placeable = measurable.measure(constraints)
        return@layout layout(placeable.width, placeable.height) { placeable.place(0, 0) }
    }
    val px = inset.roundToPx()
    val inner = (constraints.maxWidth - 2 * px).coerceAtLeast(0)
    val placeable = measurable.measure(constraints.copy(minWidth = minOf(constraints.minWidth, inner), maxWidth = inner))
    // The same slot as without the inset: the parent's min/max width still hold.
    val size = constraints.constrain(androidx.compose.ui.unit.IntSize(placeable.width + 2 * px, placeable.height))
    layout(size.width, size.height) { placeable.place(px, 0) }
}

internal fun Modifier.baselineSlot(distance: Dp, trailing: Dp = 0.dp): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints.copy(minHeight = 0))
    val first = placeable[FirstBaseline].takeIf { it != AlignmentLine.Unspecified } ?: placeable.height
    val lastLine = placeable[LastBaseline].takeIf { it != AlignmentLine.Unspecified } ?: first
    val top = distance.roundToPx()
    layout(placeable.width, top + (lastLine - first) + trailing.roundToPx()) { placeable.place(0, top - first) }
}

// ---------------------------------------------------------------------------------------------
// Toast
// ---------------------------------------------------------------------------------------------

@Stable
class HmToastState internal constructor() {
    internal var message by mutableStateOf<String?>(null)
    internal var durationMillis by mutableStateOf(1500L)
    internal var serial by mutableStateOf(0)

    /** Shows [text]; ArkUI's default `showToast` duration is 1500ms. */
    fun show(text: String, durationMillis: Long = 1500) {
        message = text
        this.durationMillis = durationMillis
        serial++
    }
}

@Composable
fun rememberHmToastState(): HmToastState = remember { HmToastState() }

/**
 * ArkUI `promptAction.showToast`. Measured on HarmonyOS 7: a light material pill (36vp minimum
 * height, 18vp radius, 16×8vp padding, 14fp `font_primary` text, 260vp max width) whose bottom is
 * 80vp above the navigation area, fading in and out over the content without a mask.
 */
@Composable
fun HmToastHost(state: HmToastState) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(state.serial) {
        if (state.serial == 0) return@LaunchedEffect
        visible = true
        delay(state.durationMillis)
        visible = false
    }
    AnimatedOverlay(visible) { transitionState ->
        val transition = rememberTransition(transitionState, "Toast")
        val progress by transition.animateFloat({ tween(250, easing = Friction) }, "Progress") { if (it) 1f else 0f }
        val bottom = WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom).asPaddingValues().calculateBottomPadding()
        Box(Modifier.fillMaxSize().padding(bottom = bottom + 80.dp), contentAlignment = Alignment.BottomCenter) {
            val dark = HmTheme.dark
            Box(
                Modifier.graphicsLayer { alpha = progress }
                    .widthIn(max = 260.dp)
                    .dropShadow(RoundedCornerShape(18.dp), Shadow(8.dp, Color(0x14000000), offset = DpOffset(0.dp, 2.dp)))
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (dark) Color(0xFF3A3B3C) else Color(0xFFFEFFFF))
                    .defaultMinSize(minHeight = 36.dp)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                HmText(state.message.orEmpty(), style = HmTheme.typography.bodyM, color = HmTheme.colors.text)
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Bottom sheet
// ---------------------------------------------------------------------------------------------

/**
 * Sheet heights. `Medium` is 60% of the window; `Large` reaches 8vp below the status bar, as the Files
 * app's privacy sheet does on HarmonyOS 7 (measured).
 */
enum class HmSheetSize(internal val fraction: Float) { Medium(0.6f), Large(1f) }

/**
 * ArkUI `bindSheet`. Measured on HarmonyOS 7 (`SheetSize.MEDIUM`): the sheet takes 60% of the
 * window height, has 32vp top corners, `sheet_background_color` (#F1F3F5), an 8vp top inset and a
 * 56vp header with the 20vp bold title 16vp from the start and a 40vp #0C000000 close button 16vp
 * from the end, over a #33000000 mask. It slides up with a spring.
 */
@Composable
fun HmBottomSheet(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    title: String? = null,
    size: HmSheetSize = HmSheetSize.Medium,
    content: @Composable ColumnScope.() -> Unit,
) {
    HmBackHandler(enabled = visible, onBack = onDismissRequest)
    AnimatedOverlay(visible) { state ->
        val transition = rememberTransition(state, "Sheet")
        val progress by transition.animateFloat(
            { spring(dampingRatio = 1f, stiffness = 328f) }, "Progress",
        ) { if (it) 1f else 0f }
        val colors = HmTheme.colors
        val dark = HmTheme.dark
        val density = LocalDensity.current
        Box(Modifier.fillMaxSize()) {
            Scrim(progress.coerceIn(0f, 1f), onDismissRequest)
            Column(
                Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                    .then(
                        if (size == HmSheetSize.Large) Modifier.fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top)).padding(top = 8.dp)
                        else Modifier.fillMaxHeight(size.fraction),
                    )
                    .graphicsLayer { translationY = this.size.height * (1f - progress) }
                    .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                    .background(if (dark) Color(0xFF202224) else Color(0xFFF1F3F5))
                    .clickable(remember { MutableInteractionSource() }, indication = null) {}
                    .padding(top = 8.dp),
            ) {
                Row(
                    Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    HmText(
                        title.orEmpty(),
                        Modifier.weight(1f),
                        style = HmTheme.typography.body.copy(
                            fontSize = with(density) { 20.dp.toSp() },
                            fontWeight = FontWeight.Bold,
                        ),
                        color = colors.text,
                        maxLines = 1,
                    )
                    Box(
                        Modifier.size(40.dp).clip(CircleShape)
                            .background(if (dark) Color(0x19FFFFFF) else Color(0x0C000000))
                            .clickable(role = Role.Button, onClick = onDismissRequest),
                        contentAlignment = Alignment.Center,
                    ) {
                        HmIcon(HmIcon.Close, "Close", tint = colors.text, size = 18.dp)
                    }
                }
                content()
            }
        }
    }
}
