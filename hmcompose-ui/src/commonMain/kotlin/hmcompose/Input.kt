package hmcompose

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HmTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    enabled: Boolean = true,
    singleLine: Boolean = true,
    search: Boolean = false,
) {
    val colors = HmTheme.colors
    val typography = HmTheme.typography
    val style = typography.body
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        // ArkUI Search occupies 56vp (`search_height`) with its 40vp field centered.
        modifier = modifier.then(if (search) Modifier.padding(vertical = 8.dp) else Modifier).alpha(if (enabled) 1f else 0.4f),
        enabled = enabled,
        singleLine = singleLine,
        textStyle = style.copy(color = colors.text, fontFamily = style.fontFamily ?: typography.fontFamily),
        cursorBrush = SolidColor(colors.link),
        decorationBox = { input ->
            Row(
                // textfield_height 40vp: 24vp content + 8vp vertical padding; search icon 12vp from the start.
                Modifier.background(colors.subtle, RoundedCornerShape(20.dp))
                    .defaultMinSize(minHeight = 40.dp)
                    .padding(horizontal = if (search) 12.dp else 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top,
            ) {
                if (search) HmIcon(HmIcon.Search, null, size = 16.dp)
                Box(Modifier.weight(1f)) {
                    if (value.isEmpty()) HmText(placeholder, style = style, color = colors.secondaryText, maxLines = 1)
                    input()
                }
            }
        },
    )
}

private val UnitRange = 0f..1f
private fun Float.fraction() = if (isNaN()) 0f else coerceIn(UnitRange)

@Composable
fun HmSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    steps: Int = 0,
    showSteps: Boolean = false,
    style: HmSliderStyle = HmSliderStyle.OutSet,
) {
    val fraction = value.fraction()
    val snap: (Float) -> Float = { v -> if (steps > 0) (kotlin.math.round(v * steps) / steps) else v }
    val insetStyle = style == HmSliderStyle.InSet
    val onChange by rememberUpdatedState(onValueChange)
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val colors = HmTheme.colors
    val gestures = if (!enabled) Modifier else Modifier.pointerInput(rtl, insetStyle, steps) {
        awaitEachGesture {
            val down = awaitFirstDown()
            val inset = (if (insetStyle) 16.dp else 12.dp).toPx().coerceAtMost(size.width / 2f)
            val travel = (size.width - 2 * inset).coerceAtLeast(1f)
            fun update(x: Float) {
                val position = ((x - inset) / travel).fraction()
                onChange(snap(if (rtl) 1 - position else position))
            }
            update(down.position.x)
            down.consume()
            do {
                val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                if (change.isConsumed) break
                update(change.position.x)
                change.consume()
            } while (change.pressed)
        }
    }
    Canvas(
        modifier.fillMaxWidth().height(40.dp)
            .alpha(if (enabled) 1f else 0.4f)
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(fraction, UnitRange)
                if (enabled) {
                    setProgress { requested ->
                        val target = requested.fraction()
                        if (target == fraction) false else {
                            onValueChange(target)
                            true
                        }
                    }
                } else disabled()
            }
            .onKeyEvent { event ->
                if (!enabled || event.type != KeyEventType.KeyDown) return@onKeyEvent false
                val delta = when (event.key) {
                    Key.DirectionRight -> if (rtl) -0.05f else 0.05f
                    Key.DirectionLeft -> if (rtl) 0.05f else -0.05f
                    Key.DirectionUp -> 0.05f
                    Key.DirectionDown -> -0.05f
                    else -> return@onKeyEvent false
                }
                onValueChange((fraction + delta).fraction())
                true
            }
            .focusable(enabled)
            .then(gestures),
    ) {
        if (insetStyle) {
            // InSet: a 20vp track (`slider_inset_track_thickness`) with the 12vp block inside the fill's end.
            // Measured: the track is inset 6vp and the block travels 10vp inside its ends; the fill runs to
            // the block plus 10vp.
            val thickness = 20.dp.toPx()
            val r = thickness / 2
            val edge = 6.dp.toPx()
            val start = if (rtl) size.width - edge - r else edge + r
            val end = size.width - start
            val thumb = Offset(start + (end - start) * fraction, center.y)
            drawRoundRect(colors.track, Offset(edge, center.y - r), Size(size.width - 2 * edge, thickness), CornerRadius(r))
            if (showSteps && steps > 0) drawSteps(steps, start, end, thumb.x, r * 0.2f, colors.track, rtl)
            val fillEnd = thumb.x + if (rtl) -r else r
            val left = if (rtl) fillEnd else edge
            val right = if (rtl) size.width - edge else fillEnd
            drawRoundRect(colors.brand, Offset(left, center.y - r), Size(right - left, thickness), CornerRadius(r))
            drawCircle(colors.thumb, 6.dp.toPx(), thumb)
            return@Canvas
        }
        // Measured on HarmonyOS 7: the 16vp block travels 12vp inside the slider's edges and the 4vp track's
        // round caps reach 2vp beyond that travel.
        val radius = 8.dp.toPx().coerceAtMost(center.x)
        val travelInset = 12.dp.toPx().coerceAtMost(center.x)
        val start = if (rtl) size.width - travelInset else travelInset
        val end = size.width - start
        val thumb = Offset(start + (end - start) * fraction, center.y)
        drawLine(colors.track, Offset(start, center.y), Offset(end, center.y), 4.dp.toPx(), StrokeCap.Round)
        // showSteps: track-colored 4vp dots at each step over the empty part of the track.
        if (showSteps && steps > 0) drawSteps(steps, start, end, thumb.x, 2.dp.toPx(), colors.track, rtl)
        if (fraction > 0) drawLine(colors.brand, Offset(start, center.y), thumb, 4.dp.toPx(), StrokeCap.Round)
        drawCircle(colors.outline.copy(alpha = 0.15f), radius, thumb + Offset(0f, 1.dp.toPx()))
        drawCircle(colors.thumb, radius, thumb)
    }
}

/** ArkUI `SliderStyle`: OutSet (block outside a 4vp track) or InSet (block inside a 20vp track). */
enum class HmSliderStyle { OutSet, InSet }

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSteps(
    steps: Int, start: Float, end: Float, thumbX: Float, radius: Float, color: Color, rtl: Boolean,
) {
    for (i in 0..steps) {
        val x = start + (end - start) * i / steps
        val beyond = if (rtl) x < thumbX else x > thumbX
        if (beyond) drawCircle(color, radius, Offset(x, center.y))
    }
}

/** ArkUI `ProgressType` styles supported by [HmProgress]. */
enum class HmProgressType { Linear, Ring, Eclipse, Capsule }

@Composable
fun HmProgress(
    value: Float,
    modifier: Modifier = Modifier,
    type: HmProgressType = HmProgressType.Linear,
) {
    val circular = type == HmProgressType.Ring
    val target = value.fraction()
    val fraction by animateFloatAsState(
        target,
        tween(300, easing = CubicBezierEasing(0.2f, 0f, 0.2f, 1f)),
        label = "Progress",
    )
    val colors = HmTheme.colors
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val dark = HmTheme.dark
    val progressColor = if (dark) Color(0xFF317AF7) else Color(0xFF007DFF)
    val ringTrack = if (dark) Color(0x19FFFFFF) else Color(0x0C000000)
    val ringGradient = if (dark) listOf(Color(0xFF6591BF), Color(0xFF3B61F7))
    else listOf(Color(0xFF86C1FF), Color(0xFF254FF7))
    val measure = when (type) {
        HmProgressType.Linear -> Modifier.fillMaxWidth().height(4.dp)
        HmProgressType.Ring -> Modifier.size(72.dp)
        HmProgressType.Eclipse -> Modifier.size(48.dp)
        HmProgressType.Capsule -> Modifier.fillMaxWidth().height(28.dp)
    }
    val emphasize = if (dark) Color(0xFF317AF7) else Color(0xFF0A59F7)
    val highlight = if (dark) 0.4f else 0.2f
    Canvas(modifier.then(measure).semantics {
        progressBarRangeInfo = ProgressBarRangeInfo(target, UnitRange)
    }) {
        if (type == HmProgressType.Eclipse) {
            // PaintMoon: a disc in the track color; the value fills a crescent (< 50%) or a half disc plus a
            // half ellipse (≥ 50%) growing from the start side.
            val radius = size.minDimension / 2
            drawCircle(colors.track, radius, center)
            val ratio = fraction.coerceIn(0f, 1f)
            val dir = if (rtl) -1f else 1f
            val path = Path().apply {
                arcTo(Rect(center, radius), 90f, 180f * dir, true)
                val offset = if (ratio <= 0.5f) radius - radius * ratio / 0.5f else radius * (ratio - 0.5f) / 0.5f
                moveTo(center.x, center.y - radius)
                arcTo(Rect(center.x - offset, center.y - radius, center.x + offset, center.y + radius), 270f,
                    (if (ratio <= 0.5f) -180f else 180f) * dir, false)
            }
            if (fraction > 0f) drawPath(path, progressColor)
        } else if (type == HmProgressType.Capsule) {
            // PaintCapsule: white (dark: black) at 20%, a 1vp emphasize border at the highlight alpha, and the
            // value filled from the start edge in the same color, clipped to the capsule.
            val radius = size.height / 2
            val corner = CornerRadius(radius)
            drawRoundRect(if (dark) Color.Black.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.2f), cornerRadius = corner)
            val border = 1.dp.toPx().coerceAtMost(size.height / 2)
            val clip = Path().apply { addRoundRect(RoundRect(0f, 0f, size.width, size.height, corner)) }
            clipPath(clip) {
                val w = size.width * fraction
                drawRect(emphasize.copy(alpha = highlight), Offset(if (rtl) size.width - w else 0f, 0f), Size(w, size.height))
            }
            drawRoundRect(emphasize.copy(alpha = highlight), Offset(border / 2, border / 2), Size(size.width - border, size.height - border),
                CornerRadius(radius - border / 2), style = Stroke(border))
        } else if (circular) {
            val width = 4.dp.toPx().coerceAtMost(size.minDimension)
            val diameter = size.minDimension - width
            val topLeft = center - Offset(diameter / 2, diameter / 2)
            drawCircle(ringTrack, diameter / 2, style = Stroke(width))
            if (fraction > 0f && diameter > 0f) {
                rotate(-90f) {
                    drawArc(
                        // Return to the start color before wrapping so the round start cap (drawn just
                        // before 0°) stays light, as on HarmonyOS; the end cap keeps the end color.
                        brush = fraction.coerceIn(0.001f, 0.998f).let { end ->
                            Brush.sweepGradient(
                                0f to ringGradient.first(),
                                end to ringGradient.last(),
                                (end + (1f - end) / 2f) to ringGradient.last(),
                                1f to ringGradient.first(),
                                center = center,
                            )
                        },
                        startAngle = 0f,
                        sweepAngle = fraction * 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = Size(diameter, diameter),
                        style = Stroke(width, cap = StrokeCap.Round),
                    )
                }
            }
        } else {
            val cap = size.height / 2
            val start = if (rtl) size.width - cap else cap
            val end = size.width - start
            drawLine(colors.track, Offset(start, center.y), Offset(end, center.y), size.height, StrokeCap.Round)
            if (fraction > 0f) {
                drawLine(progressColor, Offset(start, center.y), Offset(start + (end - start) * fraction, center.y),
                    size.height, StrokeCap.Round,
                )
            }
        }
    }
}
