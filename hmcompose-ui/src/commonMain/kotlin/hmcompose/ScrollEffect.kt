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
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.graphics.drawscope.translate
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
     * 56vp title row) runs under a page-colored wash (≈86% → a ≈75% plateau → 0). In dark mode (measured in
     * the Settings app) there is no opaque strip: a black wash of ≈41% covers the status bar and eases
     * from ≈38% to 0 below it, over the same blur. It fades in over the first 8vp of scrolling (`blurEffectiveEndOffset`).
     */
    GradientBlur,
}

/**
 * A page with a title bar layered over its content, as in first-party HarmonyOS apps: the content
 * scrolls under the status bar and title bar, which blur and wash it with [scrollEffect].
 *
 * [content] receives padding that places its first item below the title bar; give it to the
 * scrolling container as content padding (not as a modifier) so items can scroll underneath.
 *
 * [scrollOffset] is how far the content has scrolled from its top, in px, when the page knows it (a
 * list that opens scrolled to a picked row moves without any nested scroll); negative: unknown, the
 * scaffold tracks the scroll its content dispatches instead.
 */
@Composable
fun HmPageScaffold(
    titleBar: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    scrollEffect: HmScrollEffect = HmScrollEffect.GradientBlur,
    background: Color = HmTheme.colors.background,
    scrollOffset: () -> Float = { -1f },
    content: @Composable (PaddingValues) -> Unit,
) {
    val density = LocalDensity.current
    val state = remember { ScrollEffectState() }
    val statusBar = WindowInsets.safeDrawing.only(WindowInsetsSides.Top).getTop(density)
    val dark = HmTheme.dark
    // HDS fades the effect in over the first 8vp of scroll. Read only while drawing, so scrolling
    // doesn't recompose the page.
    val fadePx = with(density) { 8.dp.toPx() }
    val enabled = scrollEffect != HmScrollEffect.None
    val strength = remember(state, fadePx, enabled, scrollOffset) {
        { if (enabled) (scrollOffset().takeIf { it >= 0f } ?: state.offset).div(fadePx).coerceIn(0f, 1f) else 0f }
    }
    Box(modifier.fillMaxSize().background(background)) {
        Box(
            Modifier.fillMaxSize()
                .nestedScroll(state.connection)
                .hmGradientBlur(
                    strength = strength,
                    statusBar = statusBar.toFloat(),
                    barBottom = { statusBar + state.barHeight.toFloat() },
                    wash = if (dark) Color.Black else background,
                    dark = dark,
                    page = background,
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
// Dark: the Settings app measures ≈40% black through the status bar and just below it (a #191919
// card reads 15); there is no opaque strip, so the wash and blur continue to the top of the screen.
private val WashDark = floatArrayOf(0.41f, 0.41f, 0.38f, 0.35f, 0.32f, 0.27f, 0.20f, 0.13f, 0.06f, 0.02f, 0f)
private val SigmaStopsVp = floatArrayOf(0f, 30f, 46f, 54f, 62f, 68f, 72f, 75f)
private val SigmaVp = floatArrayOf(2.2f, 1.9f, 1.45f, 1.1f, 0.75f, 0.4f, 0.15f, 0f)

/** Resolution divisor for the blur levels. */
private const val BlurDownsample = 2f

/** The blurred stack is blended over the sharp content at this opacity (measured residual detail ≈15%). */
private const val DetailBlend = 0.85f

/** Blur levels (σ in vp) interpolated to approximate the continuous ramp. */
private val Levels = floatArrayOf(0.73f, 1.47f, 2.2f)



/** The extent of the effect below the status bar: a 56vp row plus HDS's 32vp mask extension, as measured. */
private val EffectReachVp = 82f

/**
 * Draws HDS's gradient-blur scroll effect over the top of this content: an opaque status-bar strip in
 * light mode (dark mode continues the blur and wash through the status bar), then a progressive blur and wash that end [EffectReachVp] below the status bar (shifted by however
 * much the title bar is taller than a single 56vp row).
 */
@Composable
internal fun Modifier.hmGradientBlur(
    strength: () -> Float,
    statusBar: Float,
    barBottom: () -> Float,
    wash: Color,
    dark: Boolean,
    /** The page color under the content, composited into what is blurred (as on screen). */
    page: Color,
): Modifier {
    val content = rememberGraphicsLayer()
    val cache = remember { BrushCache() }
    val source = rememberGraphicsLayer()
    val masked = rememberGraphicsLayer()
    val band = rememberGraphicsLayer()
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
        // Gradients only change while the effect fades in or the bar resizes; rebuild them then.
        val key = BrushKey(start, end, k, dark, vp)
        if (cache.key != key) {
            cache.key = key
            cache.wash = washBrush(start, end, k, vp, wash, dark)
            cache.fallbackMask = fallbackMask(start, end, k, vp)
        }
        content.record { this@drawWithContent.drawContent() }
        drawLayer(content)
        val bandSize = IntSize(ceil(size.width).toInt(), ceil(end).toInt())
        // The blur: a variable-radius Gaussian shader over the band (two passes), laid over the sharp
        // content at 85% (measured: ≈15% of the sharp detail shows through even at full blur).
        // It runs at half resolution and is scaled back up: the same result for a blur this soft, for a
        // quarter of the GPU work (full resolution saturated a mid-range phone's GPU).
        // In light mode the status-bar strip is hidden under the opaque wash, so the blurred band starts
        // just above the status bar's edge (12vp of margin for the blur's reach). In dark mode the blurred
        // content shows through the status bar, so the band reaches the top.
        val cut = if (dark) 0 else max(0f, start - 12f * vp).toInt()
        val halfBand = IntSize(ceil(bandSize.width / BlurDownsample).toInt(), ceil((bandSize.height - cut) / BlurDownsample).toInt())
        val fxKey = FxKey(start - cut, vp, k, halfBand)
        if (cache.fxKey != fxKey) {
            cache.fxKey = fxKey
            cache.fx = progressiveBlurEffect(
                (start - cut) / BlurDownsample, vp / BlurDownsample, k, halfBand.width.toFloat(), halfBand.height.toFloat(),
            )
        }
        val fx = cache.fx
        if (fx != null) {
            band.renderEffect = fx
            band.alpha = DetailBlend
            band.pivotOffset = Offset.Zero
            band.scaleX = BlurDownsample
            band.scaleY = BlurDownsample
            band.topLeft = IntOffset(0, cut)
            band.record(halfBand) {
                // Blur the page as it appears: the page color under the content. Otherwise translucent
                // surfaces (dark-mode cards are white at 10%) are blurred alone and, laid over the sharp
                // ones, double up and brighten the band.
                drawRect(page)
                scale(1f / BlurDownsample, 1f / BlurDownsample, pivot = Offset.Zero) {
                    translate(0f, -cut.toFloat()) { drawLayer(content) }
                }
            }
            // Skia's runtime-shader filters paint beyond their layer (clamped edge pixels); keep the
            // effect inside its band.
            clipRect(top = cut.toFloat(), bottom = end) { drawLayer(band) }
        } else if (!layerBlurAvailable) {
            // No layer blur at all (Android 11 and older): the blurred layer would be the sharp content
            // at 85%, under the title. The page color instead, opaque through the title bar, then
            // fading out where the blur would have.
            val bar = barBottom().coerceIn(0f, end)
            val barStop = if (end > 0f) bar / end else 0f
            drawRect(
                Brush.verticalGradient(
                    0f to page.copy(alpha = k), barStop to page.copy(alpha = k), 1f to page.copy(alpha = 0f),
                    startY = 0f, endY = end,
                ),
                size = Size(size.width, end),
            )
        } else {
            // Without runtime shaders (Android 12): one blur level at half resolution, masked to the
            // measured profile.
            val half = IntSize(ceil(bandSize.width / BlurDownsample).toInt(), ceil(bandSize.height / BlurDownsample).toInt())
            val sigma = Levels[1] * vp / BlurDownsample
            val radius = max(0f, (sigma - 0.5f) / 0.57735f)
            // Android 12.0 filters a layer again only when its effect object changes, not its content
            // (12L fixed it): there a new, imperceptibly different blur each time the band is drawn, or it
            // keeps its first frame (the page color).
            val nudge = if (layerFiltersOnlyNewEffects && cache.flip.also { cache.flip = !it }) 0.001f else 0f
            source.renderEffect = BlurEffect(radius + nudge, radius + nudge, TileMode.Clamp)
            source.record(half) {
                drawRect(page)
                scale(1f / BlurDownsample, 1f / BlurDownsample, pivot = Offset.Zero) { drawLayer(content) }
            }
            masked.compositingStrategy = CompositingStrategy.Offscreen
            masked.pivotOffset = Offset.Zero
            masked.scaleX = BlurDownsample
            masked.scaleY = BlurDownsample
            masked.alpha = DetailBlend
            masked.record(half) {
                drawLayer(source)
                scale(1f / BlurDownsample, 1f / BlurDownsample, pivot = Offset.Zero) {
                    drawRect(cache.fallbackMask, size = Size(bandSize.width.toFloat(), bandSize.height.toFloat()), blendMode = BlendMode.DstIn)
                }
            }
            drawLayer(masked)
        }
        // Wash: over the status bar (opaque in light mode), then the measured profile.
        clipRect(bottom = end) { drawRect(cache.wash, size = Size(size.width, end)) }
    }
}

private data class BrushKey(val start: Float, val end: Float, val k: Float, val dark: Boolean, val density: Float)

private data class FxKey(val start: Float, val vp: Float, val k: Float, val size: IntSize)

private class BrushCache {
    var key: BrushKey? = null
    var fxKey: FxKey? = null
    var fx: androidx.compose.ui.graphics.RenderEffect? = null
    var flip = false
    var fallbackMask: Brush = Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
    var wash: Brush = Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
}

/** Fallback blur mask: opaque where the measured sigma is high, fading with it. */
private fun fallbackMask(start: Float, end: Float, k: Float, vp: Float): Brush {
    val steps = 16
    val stops = Array(steps + 1) { i ->
        val f = i / steps.toFloat()
        val y = f * end
        val target = if (y < start) SigmaVp.first() else interpolate(SigmaStopsVp, SigmaVp, (y - start) / vp)
        f to Color.Black.copy(alpha = (target / SigmaVp.first()).coerceIn(0f, 1f) * k)
    }
    return Brush.verticalGradient(*stops, startY = 0f, endY = end)
}

/** The wash: over the status bar (opaque in light mode, the profile's top value in dark), then the measured profile. */
private fun washBrush(start: Float, end: Float, k: Float, vp: Float, wash: Color, dark: Boolean): Brush {
    val profile = if (dark) WashDark else WashLight
    val stops = ArrayList<Pair<Float, Color>>()
    val top = if (dark) profile[0] else 1f
    stops += 0f to wash.copy(alpha = top * k)
    stops += (start / end) to wash.copy(alpha = top * k)
    for (j in WashStopsVp.indices) {
        val y = start + WashStopsVp[j] * vp
        stops += (y / end).coerceIn(0f, 1f) to wash.copy(alpha = profile[j] * k)
    }
    return Brush.verticalGradient(*stops.toTypedArray(), startY = 0f, endY = end)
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

