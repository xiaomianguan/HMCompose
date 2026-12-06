package hmcompose

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.min
import kotlin.math.sqrt
import kotlin.math.tan

/** The default single-segment gradient of ArkUI `Gauge` (`GAUGE_DEFAULT_COLOR`). */
private val GaugeDefaultColors = listOf(Color(0xFF64BB5C), Color(0xFFF7CE00), Color(0xFFE84026))

/**
 * ArkUI `Gauge`, ported from the engine's `GaugeModifier`.
 *
 * With [colors] `null` the whole track carries the default green → yellow → red gradient and only the
 * indicator moves; a single color gives the monochrome gauge (the track in that color at 20% with the
 * value arc on top); several colors give a gradient track. The 4vp track ([strokeWidth]) has round
 * caps, a blurred shadow (radius 20px, offset 5px, 40%), and a rounded triangle indicator 8vp inside the
 * track. Value changes animate with a responsive spring (response 0.416, damping 0.99).
 */
@Composable
fun HmGauge(
    value: Float,
    modifier: Modifier = Modifier,
    min: Float = 0f,
    max: Float = 100f,
    startAngle: Float = 0f,
    endAngle: Float = 360f,
    colors: List<Color>? = null,
    strokeWidth: Dp = 4.dp,
    showIndicator: Boolean = true,
    shadow: Boolean = true,
) {
    val target = if (max > min) ((value.coerceIn(min, max) - min) / (max - min)) else 0f
    val ratio = remember { Animatable(target) }
    LaunchedEffect(target) { ratio.animateTo(target, ResponsiveSpring) }
    val dark = HmTheme.dark
    val indicatorColor = if (dark) Color(0xDBFFFFFF) else Color(0xE5000000)
    val indicatorBorder = if (dark) Color(0xFFE5E5E5) else Color.White
    val monochrome = colors?.size == 1
    val gradient = colors ?: GaugeDefaultColors
    Box(modifier.size(140.dp).semantics { progressBarRangeInfo = ProgressBarRangeInfo(target, 0f..1f) }) {
        val geometry: DrawScope.() -> GaugeGeometry = {
            val radius = size.minDimension / 2
            val thickness = min(strokeWidth.toPx(), size.width / 2)
            var sweep = endAngle - startAngle
            if (sweep > 360f || sweep < 0f) sweep -= kotlin.math.floor(sweep / 360f) * 360f
            if (sweep == 0f) sweep = 360f
            val offset = if (radius == thickness / 2) 0f
            else (tan(thickness / 2 / (radius - thickness / 2)) * 180f / PI).toFloat()
            GaugeGeometry(Offset(radius, radius), radius, thickness, sweep, offset)
        }
        if (shadow) {
            // Shadow pass: SHADOW_ALPHA 0.4, blur sigma 20px, offset (5px, 5px).
            Canvas(Modifier.matchParentSize().blur(sigmaPxToDp(20f), BlurredEdgeTreatment.Unbounded)) {
                val g = geometry()
                translate(5f, 5f) {
                    if (monochrome) {
                        val sweepValue = (g.sweep * ratio.value - 2 * g.offset).coerceAtLeast(0f)
                        if (sweepValue > 0f) gaugeArc(g, startAngle - 90f + g.offset, sweepValue, Brush.linearGradient(listOf(gradient[0], gradient[0])), 0.4f)
                    } else {
                        rotate(startAngle - 90f, g.center) {
                            gaugeArc(g, g.offset, g.sweep - 2 * g.offset, gaugeSweep(g, gradient), 0.4f)
                        }
                    }
                }
            }
        }
        Canvas(Modifier.matchParentSize()) {
            val g = geometry()
            if (monochrome) {
                val color = gradient[0]
                val start = startAngle - 90f + g.offset
                if (g.sweep > 2 * g.offset) gaugeArc(g, start, g.sweep - 2 * g.offset, Brush.linearGradient(listOf(color.copy(alpha = color.alpha * 0.2f), color.copy(alpha = color.alpha * 0.2f))), 1f)
                val sweepValue = (g.sweep * ratio.value - 2 * g.offset).coerceAtLeast(0f)
                if (sweepValue > 0f) gaugeArc(g, start, sweepValue, Brush.linearGradient(listOf(color, color)), 1f)
            } else {
                rotate(startAngle - 90f, g.center) {
                    gaugeArc(g, g.offset, g.sweep - 2 * g.offset, gaugeSweep(g, gradient), 1f)
                }
            }
            if (showIndicator) {
                rotate(startAngle + g.sweep * ratio.value, g.center) {
                    val apexY = g.center.y - g.radius + 8.dp.toPx() - 0.03f * g.radius * 0.5f
                    val path = gaugeTriangle(g.center.x, apexY, g.radius)
                    drawPath(path, indicatorBorder, style = Stroke(0.06f * g.radius, join = StrokeJoin.Round))
                    drawPath(path, indicatorColor)
                }
            }
        }
    }
}

private class GaugeGeometry(val center: Offset, val radius: Float, val thickness: Float, val sweep: Float, val offset: Float)

private fun DrawScope.gaugeArc(g: GaugeGeometry, start: Float, sweep: Float, brush: Brush, alpha: Float) {
    val inset = g.thickness / 2
    drawArc(
        brush, start, sweep, useCenter = false,
        topLeft = Offset(g.center.x - g.radius + inset, g.center.y - g.radius + inset),
        size = Size(2 * (g.radius - inset), 2 * (g.radius - inset)),
        alpha = alpha,
        style = Stroke(g.thickness, cap = StrokeCap.Round),
    )
}

/** Skia sweep gradient spanning [offset, sweep - offset] (clamped), in a frame already rotated so 0° is the start. */
private fun gaugeSweep(g: GaugeGeometry, colors: List<Color>): Brush {
    val from = g.offset
    val to = g.sweep - g.offset
    val stops = colors.mapIndexed { i, c ->
        val p = if (colors.size == 1) 0f else i / (colors.size - 1f)
        ((from + p * (to - from)) / 360f).coerceIn(0f, 1f) to c
    }
    return Brush.sweepGradient(*stops.toTypedArray(), center = g.center)
}

/** `CreateDefaultTrianglePath`: a rounded isosceles triangle, apex up, sized from the gauge radius. */
private fun gaugeTriangle(x: Float, y: Float, radius: Float): Path {
    val width = radius * 2 * 0.135f
    val height = radius * 2 * 0.087f
    val corner = radius * 2 * 0.01f
    val half = width / 2
    val hyp = sqrt(half * half + height * height)
    val bottomAngle = atan(height / half)
    val topHyp = corner / half * height
    val topW = topHyp / hyp * half
    val topH = topHyp / hyp * height
    val bottomHyp = corner / tan(bottomAngle / 2)
    val bottomW = bottomHyp / hyp * half
    val bottomH = bottomHyp / hyp * height
    val top = Offset(x, y)
    val left = Offset(x - half, y + height)
    val right = Offset(x + half, y + height)
    return Path().apply {
        val p1 = top + Offset(-topW, topH)
        moveTo(p1.x, p1.y)
        lineTo(left.x + bottomW, left.y - bottomH)
        quadraticTo(left.x, left.y, left.x + bottomHyp, left.y)
        lineTo(right.x - bottomHyp, right.y)
        quadraticTo(right.x, right.y, right.x - bottomW, right.y - bottomH)
        lineTo(top.x + topW, top.y + topH)
        quadraticTo(top.x, top.y, p1.x, p1.y)
        close()
    }
}

/** ArkUI `DataPanelType`. */
enum class HmDataPanelType { Circle, Line }

/** The nine default DataPanel gradients (`ohos_id_color_datapanel_color1…9` start → end), light and dark. */
private val DataPanelLight = listOf(
    0xFFF7CE00 to 0xFFF99B11, 0xFFF76223 to 0xFFF2400A, 0xFFF772AC to 0xFFE65392,
    0xFFA575EB to 0xFFA12DF7, 0xFF7B79F7 to 0xFF4B48F7, 0xFF4B8AF3 to 0xFF007DFF,
    0xFF73C1E6 to 0xFF4FB4E3, 0xFFA5D61D to 0xFF69D14F, 0xFFA2A2B0 to 0xFF8E8E93,
)
private val DataPanelDark = listOf(
    0xFFEB933D to 0xFFD1A738, 0xFFD9542B to 0xFFE67E50, 0xFFD6568D to 0xFFD5749E,
    0xFF8639BF to 0xFF9973D1, 0xFF5552D9 to 0xFF7977D9, 0xFF217BD9 to 0xFF4C81D9,
    0xFF4895C2 to 0xFF5EA6D1, 0xFF70BA5D to 0xFF91C23A, 0xFF6B6B76 to 0xFF8C8C99,
)

/**
 * ArkUI `DataPanel`, ported from the engine's `DataPanelModifier`.
 *
 * [Circle][HmDataPanelType.Circle]: a 24vp ring (radius = half the size minus the thickness) on a faint
 * track; each value is a round-capped segment whose end cap overlaps the next segment, filled with its
 * gradient and lit by a blurred shadow (sigma 20vp, offset 5vp, 40%). [Line][HmDataPanelType.Line]: a bar
 * clipped to a 4vp radius with 1vp white gaps between segments. Values sweep in on appearance and on change
 * over 1200ms on the engine's `SpringCurve(0, 1, 110, 17)`, a time-scaled spring; see [DataPanelEasing].
 */
@Composable
fun HmDataPanel(
    values: List<Float>,
    modifier: Modifier = Modifier,
    max: Float = 100f,
    type: HmDataPanelType = HmDataPanelType.Circle,
    colors: List<Pair<Color, Color>>? = null,
    shadow: Boolean = true,
) {
    val dark = HmTheme.dark
    val palette = colors ?: (if (dark) DataPanelDark else DataPanelLight).map { Color(it.first) to Color(it.second) }
    val track = if (dark) Color(0x19FFFFFF) else Color(0x08000000)
    val progress = remember { Animatable(0f) }
    LaunchedEffect(values, max) {
        // The engine resets and starts the curve in the same frame; Compose's first frame after the reset only
        // reads the clock, so count that frame as already played.
        progress.snapTo(0f)
        val start = withFrameMillis { it } - 16L
        while (true) {
            val fraction = ((withFrameMillis { it } - start) / 1200f).coerceAtMost(1f)
            progress.snapTo(DataPanelEasing.transform(fraction))
            if (fraction >= 1f) break
        }
    }
    val values = values.take(9)
    if (type == HmDataPanelType.Line) {
        val radius = 4.dp
        Box(modifier.fillMaxWidth().height(24.dp).clip(RoundedCornerShape(radius))) {
            if (shadow) {
                Canvas(Modifier.matchParentSize().blur(sigmaPxToDp(DataPanelShadowSigma), BlurredEdgeTreatment.Rectangle)) {
                    val offset = DataPanelShadowOffset
                    lineSegments(values, max, 1f).forEach { s ->
                        drawRect(Brush.linearGradient(listOf(palette[s.index].first, palette[s.index].second), Offset(s.x + offset, offset), Offset(s.x + s.width + offset, size.height + offset)),
                            Offset(s.x + offset, offset), Size(s.width, size.height), alpha = 0.4f)
                    }
                }
            }
            Canvas(Modifier.matchParentSize()) {
                drawRect(track)
                val gap = 1.dp.toPx()
                lineSegments(values, max, 1f).forEach { s ->
                    drawRect(Brush.linearGradient(listOf(palette[s.index].first, palette[s.index].second), Offset(s.x, 0f), Offset(s.x + s.width, size.height)),
                        Offset(s.x, 0f), Size(s.width, size.height))
                    if (!s.last) drawRect(Color.White, Offset(s.x + s.width, 0f), Size(gap, size.height))
                }
            }
        }
        return
    }
    Box(modifier.size(252.dp)) {
        if (shadow) {
            Canvas(Modifier.matchParentSize().blur(sigmaPxToDp(DataPanelShadowSigma), BlurredEdgeTreatment.Unbounded)) {
                val shift = DataPanelShadowOffset
                translate(shift, shift) { circleSegments(values, max, progress.value, palette, 0.4f) }
            }
        }
        Canvas(Modifier.matchParentSize()) {
            val ring = ringGeometry()
            drawCircle(track, ring.radius - ring.thickness / 2, center, style = Stroke(ring.thickness))
        }
        Canvas(Modifier.matchParentSize()) { circleSegments(values, max, progress.value, palette, 1f) }
    }
}

private class RingGeometry(val radius: Float, val thickness: Float, val circleAngle: Float)

private fun DrawScope.ringGeometry(): RingGeometry {
    val defaultThickness = 24.dp.toPx()
    val radius = size.minDimension / 2 - defaultThickness
    val thickness = if (defaultThickness >= radius) radius * 0.12f else defaultThickness
    val half = thickness / 2
    val circleAngle = if (radius <= 0f || radius - half <= 0f) 0f
    else (asin((half / (radius - half)).coerceIn(-1f, 1f)) * 180f / PI).toFloat()
    return RingGeometry(radius, thickness, circleAngle)
}

/**
 * Segments are drawn last to first so each end cap lies over the start of the next segment, which is how
 * the engine's inward start caps look. Gradients follow `PaintProgress`: the first segment's gradient spans
 * cap to cap; later ones map their stops onto [previous total / total, 1] of the sweep from 12 o'clock.
 */
private fun DrawScope.circleSegments(values: List<Float>, max: Float, date: Float, palette: List<Pair<Color, Color>>, alpha: Float) {
    val ring = ringGeometry()
    if (ring.radius <= 0f || values.sumOf { it.toDouble() } <= 0.0) return
    class Seg(val index: Int, val last: Float, val draw: Float, val base: Float)
    val segs = mutableListOf<Seg>()
    var total = 0f
    var lastAngle = 0f
    values.forEachIndexed { i, v ->
        if (v == 0f) return@forEachIndexed
        val pre = total
        total += v
        if (total > max) return@forEachIndexed
        var draw = total * date / max * 360f
        draw = lastAngle + maxOf(draw - lastAngle, 0.03f)
        draw = min(draw, 360f)
        segs += Seg(i, lastAngle, draw, pre / total)
        lastAngle = draw
    }
    val r = ring.radius - ring.thickness / 2
    val topLeft = Offset(center.x - r, center.y - r)
    val arcSize = Size(2 * r, 2 * r)
    val stroke = Stroke(ring.thickness, cap = StrokeCap.Round)
    val ca = ring.circleAngle
    for (s in segs.asReversed()) {
        val (start, end) = palette[s.index % palette.size]
        if (s.last == 0f) {
            rotate(-90f - ca, center) {
                val span = s.draw + 2 * ca
                val brush = Brush.sweepGradient(0f to start, (span / 360f).coerceAtMost(1f) to end, center = center)
                drawArc(brush, ca, maxOf(s.draw, 0.01f), false, topLeft, arcSize, alpha = alpha, style = stroke)
            }
        } else {
            rotate(-90f, center) {
                val brush = Brush.sweepGradient(
                    (s.base * s.draw / 360f) to start, (s.draw / 360f).coerceAtMost(1f) to end, center = center,
                )
                drawArc(brush, s.last, s.draw - s.last, false, topLeft, arcSize, alpha = alpha, style = stroke)
            }
        }
    }
}

private class LineSegment(val index: Int, val x: Float, val width: Float, val last: Boolean)

private fun DrawScope.lineSegments(values: List<Float>, max: Float, date: Float): List<LineSegment> {
    val gap = 1.dp.toPx()
    var sum = 0f
    var gaps = 0
    for (v in values) {
        if (v == 0f) continue
        sum += v
        if (sum >= max) break
        gaps++
    }
    val scale = (size.width - gaps * gap) / max
    val out = mutableListOf<LineSegment>()
    var x = 0f
    var painted = 0f
    values.forEachIndexed { i, v ->
        if (v <= 0f) return@forEachIndexed
        var w = v * scale * date
        if (w + x >= size.width) w = size.width - x
        val start = x
        x += v * scale * date
        painted += v
        val end = painted >= max
        if (!end) x += gap
        out += LineSegment(i, start, w, end)
    }
    return out
}

/**
 * `SpringCurve(velocity 0, mass 1, stiffness 110, damping 17)` played over 1200ms: the spring is sampled at
 * `fraction × estimate`. Fitted on HarmonyOS 7, the estimate is 0.96s (ζ 0.81, first reaching the end at
 * ≈510ms), and the value holds at the end instead of overshooting.
 */
private val DataPanelEasing = Easing { fraction ->
    val t = fraction * 0.96f
    val w = sqrt(110f)
    val z = 17f / (2f * w)
    val wd = w * sqrt(1f - z * z)
    val x = 1f - exp(-z * w * t) * (cos(wd * t) + z * w / wd * sin(wd * t))
    if (fraction >= 1f) 1f else x.coerceAtMost(1f)
}

/** Measured on HarmonyOS 7 (see [HmDataPanel]). */
private const val DataPanelShadowSigma = 5f
private const val DataPanelShadowOffset = 5f

/** Compose blur radii are converted to a Gaussian sigma as `0.57735 × radius + 0.5`. */
@Composable
private fun sigmaPxToDp(sigmaPx: Float): Dp = with(LocalDensity.current) { ((sigmaPx - 0.5f) / 0.57735f).coerceAtLeast(0.1f).toDp() }

private val ResponsiveSpring = spring<Float>(dampingRatio = 0.99f, stiffness = (2 * PI / 0.416).let { (it * it).toFloat() })
