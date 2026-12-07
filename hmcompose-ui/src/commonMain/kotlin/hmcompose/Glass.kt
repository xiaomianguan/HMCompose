package hmcompose

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.ceil

/**
 * Appearance of a HarmonyOS immersive-material surface.
 *
 * Values come from the HarmonyOS 7 HDS tab pattern (`lgb_blur_radius_default` 40vp,
 * `point_light_color`, `background_color_floating_smooth`) and from measurements of the
 * `ImmersiveMaterial(REGULAR)` floating tab bar rendered by the HarmonyOS 7 emulator: over a
 * colorful backdrop the bar resolves to the blurred content mixed with ~65% white and a ~1.25×
 * saturation boost, edged with a bright 1px rim and a wide, faint drop shadow.
 */
@Immutable
data class HmGlassMaterial(
    val blurRadius: Dp,
    val saturation: Float,
    /** Color laid over the blurred backdrop. */
    val overlay: Color,
    /** Fill used when no backdrop is available (or blur is unsupported). */
    val fallback: Color,
    val rim: Brush,
    val rimWidth: Dp,
    val shadowColor: Color,
    val shadowRadius: Dp,
    val shadowOffset: Dp,
)

object HmGlassDefaults {
    /** `uiMaterial.ImmersiveStyle.REGULAR`, used by floating tab bars and title-bar buttons. */
    @Composable
    fun regular(dark: Boolean = HmTheme.dark) = if (dark) {
        HmGlassMaterial(
            blurRadius = 40.dp,
            saturation = 1.25f,
            overlay = Color(0xA6303131),
            fallback = Color(0xF2303131),
            rim = Brush.verticalGradient(listOf(Color(0x4DFFFFFF), Color(0x14FFFFFF), Color(0x29FFFFFF))),
            rimWidth = 0.7.dp,
            shadowColor = Color(0x33000000),
            shadowRadius = 24.dp,
            shadowOffset = 4.dp,
        )
    } else {
        HmGlassMaterial(
            blurRadius = 40.dp,
            saturation = 1.25f,
            overlay = Color(0xA6FFFFFF),
            fallback = Color(0xF2F1F3F5),
            rim = Brush.verticalGradient(listOf(Color.White, Color(0xB3FFFFFF), Color.White)),
            rimWidth = 0.7.dp,
            shadowColor = Color(0x1F000000),
            shadowRadius = 24.dp,
            shadowOffset = 4.dp,
        )
    }

    /**
     * The HDS floating tab bar material first-party apps use (HdsTabs `barFloatingStyle` with the adaptive
     * system material, as in Gallery). Measured over test stripes on HarmonyOS 7: the content beneath is
     * blurred at σ ≈ 11vp under ≈35% white; in dark mode it is clear blurred glass.
     */
    @Composable
    fun hdsTabBar(dark: Boolean = HmTheme.dark) = regular(dark).copy(
        blurRadius = 19.dp,
        saturation = 1f,
        overlay = if (dark) Color(0x0A000000) else Color(0x59FFFFFF),
    )

    /** Lighter variant for small controls (switch tracks, chips) placed on imagery. */
    @Composable
    fun thin(dark: Boolean = HmTheme.dark) = regular(dark).copy(
        blurRadius = 20.dp,
        overlay = if (dark) Color(0x4D303131) else Color(0x40FFFFFF),
        shadowColor = Color.Transparent,
    )
}

/**
 * Fills the area behind this node with [material] sampled from [backdrop]: the content beneath,
 * blurred and saturated, under [HmGlassMaterial.overlay] (or the fallback color without a backdrop).
 */
@Composable
internal fun Modifier.hmGlassFill(backdrop: HmBackdropState?, shape: Shape, material: HmGlassMaterial): Modifier {
    // Without layer blur (Android 11 and older) the sample would be the content beneath, sharp.
    if (backdrop == null || (!layerBlurAvailable && material.blurRadius > 0.dp)) return this.background(material.fallback, shape)
    val sample = rememberGraphicsLayer()
    val cache = remember { SampleCache() }
    var measured by remember { mutableStateOf(Offset.Zero) }
    var coords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    // Inside an animated surface (a dialog or menu that scales while opening), the fill works from the
    // surface's untransformed position plus its own offset within it: the transformed position changes
    // every frame and would re-blur the sample (and re-render the cached shadow layer) every frame.
    val root = LocalHmGlassRoot.current
    return this
        .onGloballyPositioned { measured = it.positionInRoot(); coords = it }
        .drawBehind {
            val inner = root?.inner
            val own = coords
            val origin = if (root != null && inner != null && own != null && inner.isAttached && own.isAttached) {
                root.outer + inner.localPositionOf(own, Offset.Zero)
            } else {
                measured
            }
            // A translation-only motion (the menu's drift) just shifts the cached sample.
            val shift = root?.translation?.invoke() ?: Offset.Zero
            val version = backdrop.version // redraw whenever the backdrop is re-recorded
            val radius = material.blurRadius.toPx()
            val pad = ceil(radius * 2).toInt()
            val dx = backdrop.origin.x - origin.x
            val dy = backdrop.origin.y - origin.y
            // Re-record (and so re-blur) only when what lies beneath actually changed. While a
            // glass surface scrolls together with its backdrop the cached sample is reused, which
            // keeps the blur off the render thread's per-frame work.
            val key = SampleKey(version, dx, dy, size.width, size.height, radius, material.saturation)
            if (key != cache.key) {
                cache.key = key
                // The blur runs at 1/4 resolution and is scaled back up: identical for blurs this soft, and
                // ~16× less GPU work (full-resolution blurs made scrolling janky on mid-range phones).
                val down = if (radius >= 8f) GlassDownsample else 1f
                sample.renderEffect = if (radius > 0f) BlurEffect(radius / down, radius / down, TileMode.Clamp) else null
                sample.colorFilter = ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(material.saturation) })
                sample.topLeft = IntOffset(-pad, -pad)
                sample.pivotOffset = Offset.Zero
                sample.scaleX = down
                sample.scaleY = down
                val area = IntSize(
                    ceil((ceil(size.width) + pad * 2) / down).toInt(),
                    ceil((ceil(size.height) + pad * 2) / down).toInt(),
                )
                sample.record(area) {
                    scale(1f / down, 1f / down, pivot = Offset.Zero) {
                        translate(dx + pad, dy + pad) {
                            drawLayer(backdrop.layer)
                        }
                    }
                }
            }
            val clip = Path().apply { addOutline(shape.createOutline(size, layoutDirection, this@drawBehind)) }
            clipPath(clip) {
                translate(-shift.x, -shift.y) { drawLayer(sample) }
                drawRect(material.overlay)
            }
        }
}

/**
 * A glass surface. With a [backdrop] it samples and blurs the content recorded by
 * [hmBackdrop]; without one it falls back to the opaque floating color.
 */
@Composable
fun HmGlass(
    backdrop: HmBackdropState?,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    material: HmGlassMaterial = HmGlassDefaults.regular(),
    content: @Composable BoxScope.() -> Unit,
) = GlassSurface(backdrop, modifier, shape, material, cacheShadow = false, content)

/**
 * [HmGlass] body. With [cacheShadow] the surface and its shadow render into one cached offscreen
 * layer, which suits surfaces that scale or fade (menus); static surfaces (the tab bar) keep a plain
 * shadow, since the cached layer would re-render whenever the content beneath changes.
 */
@Composable
internal fun GlassSurface(
    backdrop: HmBackdropState?,
    modifier: Modifier,
    shape: Shape,
    material: HmGlassMaterial,
    cacheShadow: Boolean,
    content: @Composable BoxScope.() -> Unit,
) {
    val shadow = if (material.shadowColor.alpha > 0f) {
        val shadow = Shadow(material.shadowRadius, material.shadowColor, offset = DpOffset(0.dp, material.shadowOffset))
        if (cacheShadow) Modifier.hmShadowLayer(material.shadowRadius * 2 + material.shadowOffset, shape, shadow)
        else Modifier.dropShadow(shape, shadow)
    } else {
        Modifier
    }
    val surface = Modifier.hmGlassFill(backdrop, shape, material)
    Box(
        modifier.then(shadow).then(surface).clip(shape).border(material.rimWidth, material.rim, shape),
        content = content,
    )
}

/**
 * A surface under an animated transform (see [hmGlassTransform]): its untransformed root position,
 * the coordinates inside the transform, and the transform's current translation.
 */
@androidx.compose.runtime.Stable
internal class HmGlassRoot {
    var outer by mutableStateOf(Offset.Zero)
    var inner: LayoutCoordinates? = null
    var translation: (() -> Offset)? = null
}

internal val LocalHmGlassRoot = androidx.compose.runtime.staticCompositionLocalOf<HmGlassRoot?> { null }

/**
 * Wraps [layer] (an animated graphicsLayer) so glass fills inside sample the backdrop from their
 * untransformed position. Provide [root] with [LocalHmGlassRoot] around the content.
 */
internal fun Modifier.hmGlassTransform(root: HmGlassRoot, layer: androidx.compose.ui.graphics.GraphicsLayerScope.() -> Unit): Modifier = this
    .onGloballyPositioned { root.outer = it.positionInRoot() }
    .graphicsLayer(layer)
    .onGloballyPositioned { root.inner = it }

/** Resolution divisor for glass blurs (see [hmGlassFill]). */
private const val GlassDownsample = 4f

private data class SampleKey(
    val version: Int,
    val dx: Float,
    val dy: Float,
    val width: Float,
    val height: Float,
    val radius: Float,
    val saturation: Float,
)

private class SampleCache {
    var key: SampleKey? = null
}
