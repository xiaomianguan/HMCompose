package hmcompose

import androidx.compose.animation.core.animate
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Job
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sign
import kotlinx.coroutines.launch

/*
 * ArkUI picker column, measured on HarmonyOS 7 (TextPicker/TimePicker/DatePicker): 200vp tall
 * showing five options; the selection band is 56vp (`picker_select_option_height`) between two 2px
 * `picker_select_divider_color` lines. Option text centers sit 54.67vp and 91.33vp from the selection
 * center; the selected option is 20fp brand (`selected_text_*`), its neighbors 16fp `font_primary`,
 * the outer ones 14fp; content fades out over ≈28vp at the top and bottom edges. Positions, sizes and colors interpolate with the fractional
 * distance from the selection while scrolling.
 */
private val PickerHeight = 200.dp
private val BandHeight = 56.dp
private const val SnapStiffness = 180f

/**
 * Remaining fraction (1 → 0) of the engine's toss curve, `InterpolatingSpring(speed, mass 1, stiffness 20,
 * damping 10)`, whose initial velocity is normalized to the distance.
 */
private fun tossRemaining(t: Float, speed: Float): Float {
    val w = kotlin.math.sqrt(20f)
    val z = 10f / (2f * w)
    val root = w * kotlin.math.sqrt(z * z - 1f)
    val r1 = -z * w + root
    val r2 = -z * w - root
    // u = f - 1 with u(0) = -1, u'(0) = speed.
    val a = (speed + r2) / (r1 - r2)
    val b = -1f - a
    return -(a * kotlin.math.exp(r1 * t) + b * kotlin.math.exp(r2 * t))
}
private val Offsets = floatArrayOf(0f, 54.67f, 91.33f, 128f)

private fun slotOffset(distance: Float): Float {
    val d = abs(distance).coerceAtMost(3f)
    val i = floor(d).toInt().coerceAtMost(2)
    val f = d - i
    return sign(distance) * lerp(Offsets[i], Offsets[i + 1], f)
}

/** One wheel column. [onSelect] fires when the wheel settles on a new index. */
@Composable
fun HmPickerColumn(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    wrap: Boolean = false,
) {
    if (options.isEmpty()) return
    val colors = HmTheme.colors
    val density = LocalDensity.current
    val unitPx = with(density) { BandHeight.toPx() }
    val n = options.size
    fun clampIndex(v: Float) = if (wrap) v else v.coerceIn(0f, (n - 1).toFloat())
    fun normalize(i: Int) = ((i % n) + n) % n
    // Wheel position in option units. Drags write it synchronously; a single settle job (glide then
    // snap) is the only animation, and any new touch cancels it — so the wheel always ends on an option.
    var position by remember { mutableFloatStateOf(selectedIndex.toFloat()) }
    val settle = remember { arrayOfNulls<Job>(1) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(selectedIndex) {
        if (settle[0]?.isActive != true && normalize(position.roundToInt()) != selectedIndex) {
            position = selectedIndex.toFloat()
        }
    }
    val drag = rememberDraggableState { delta -> position = clampIndex(position - delta / unitPx) }
    Box(
        modifier.height(PickerHeight).clipToBounds()
            // Content fades out over ≈28vp at the top and bottom edges (measured: ink alpha ≈0.11,
            // 0.20 and 0.38 at 3, 5.7 and 11vp from the edge).
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithContent {
                drawContent()
                val fade = 28.dp.toPx() / size.height
                drawRect(
                    Brush.verticalGradient(
                        0f to Color.Transparent, fade to Color.Black, 1f - fade to Color.Black, 1f to Color.Transparent,
                    ),
                    blendMode = BlendMode.DstIn,
                )
            }
            .draggable(
                drag,
                Orientation.Vertical,
                onDragStarted = { settle[0]?.cancel() },
                onDragStopped = { velocity ->
                    settle[0]?.cancel()
                    settle[0] = scope.launch {
                        // Fast releases toss like the engine's TextPickerTossAnimationController: speed =
                        // |v| / 1000 (px/ms, capped at 5), the wheel moves floor(30 × speed / 5) options
                        // (`picker_max_sliding_distance` 30) on InterpolatingSpring(speed, 1, 20, 10) —
                        // overdamped, ≈2.4s long, as recorded on HarmonyOS 7.
                        val speed = (abs(velocity) / with(density) { 1.dp.toPx() / 3f } / 1000f).coerceAtMost(5f)
                        if (speed >= 0.25f) {
                            val count = floor(30f * speed / 5f)
                            val from = position
                            val target = clampIndex(position.roundToInt() + if (velocity < 0f) count else -count)
                            val start = withFrameNanos { it }
                            while (true) {
                                val t = (withFrameNanos { it } - start) / 1e9f
                                val u = tossRemaining(t, speed)
                                position = target + (from - target) * u
                                if (abs(u) < 0.0005f) break
                            }
                            position = target
                            onSelect(normalize(target.roundToInt()))
                            return@launch
                        }
                        // Slow releases: aim at the option ArkUI's friction would carry the wheel to (v / 4.2),
                        // then move there on one critically damped spring that starts at the release velocity —
                        // matching the emulator (three options from a 180px swipe settled by ≈420ms).
                        val v = -velocity / unitPx
                        val target = clampIndex((position + v / 4.2f).roundToInt().toFloat())
                        animate(position, target, v, spring(dampingRatio = 1f, stiffness = SnapStiffness)) { value, _ ->
                            position = value
                        }
                        position = target
                        onSelect(normalize(target.roundToInt()))
                    }
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        // Selection dividers.
        val hairline = with(density) { 2f.toDp() }
        // Each line's top edge sits on the band boundary (measured).
        Box(Modifier.fillMaxWidth().height(hairline).offset(y = -BandHeight / 2 + hairline / 2).background(colors.divider))
        Box(Modifier.fillMaxWidth().height(hairline).offset(y = BandHeight / 2 + hairline / 2).background(colors.divider))
        val center = position
        val first = floor(center).toInt() - 3
        for (k in first..first + 6) {
            if (!wrap && k !in options.indices) continue
            val label = options[((k % n) + n) % n]
            val distance = k - center
            if (abs(distance) > 3f) continue
            val a = abs(distance)
            // A two-option column (AM/PM) draws its neighbor at the outer 14fp size (measured).
            val neighbor = if (options.size <= 2) 14f else 16f
            val size = if (a <= 1f) lerp(20f, neighbor, a) else lerp(neighbor, 14f, (a - 1f).coerceAtMost(1f))
            val ink = if (a <= 1f) lerp(colors.brand, colors.text, a) else colors.text
            // Rows themselves stay opaque; the edge mask below fades them (beyond two rows they vanish).
            val alpha = if (a <= 2f) 1f else lerp(1f, 0f, a - 2f)
            val y = slotOffset(distance)
            HmText(
                label,
                Modifier.layout { measurable, constraints ->
                    val p = measurable.measure(constraints.copy(minWidth = 0, minHeight = 0))
                    layout(p.width, p.height) { p.place(0, (y.dp.toPx()).roundToInt()) }
                }.graphicsLayer { this.alpha = alpha },
                style = HmTheme.typography.body.copy(
                    fontSize = with(density) { size.dp.toSp() },
                    fontWeight = if (a < 0.5f) FontWeight.Medium else FontWeight.Normal,
                ),
                color = ink,
                maxLines = 1,
            )
        }
    }
}

/** ArkUI `TextPicker`: a single [HmPickerColumn]; loops like ArkUI's default `canLoop`. */
@Composable
fun HmTextPicker(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    loop: Boolean = true,
) {
    HmPickerColumn(options, selectedIndex, onSelect, modifier.fillMaxWidth(), wrap = loop)
}

/** ArkUI `TimePicker` (12-hour): hour, minute and AM/PM columns. */
@Composable
fun HmTimePicker(hour: Int, minute: Int, onChange: (hour: Int, minute: Int) -> Unit, modifier: Modifier = Modifier) {
    val hours = remember { (1..12).map { it.toString() } }
    val minutes = remember { (0..59).map { it.toString().padStart(2, '0') } }
    val h12 = (hour + 11) % 12 // 0-based index into 1..12
    Row(modifier.fillMaxWidth()) {
        HmPickerColumn(hours, h12, { onChange((it + 1) % 12 + if (hour >= 12) 12 else 0, minute) }, Modifier.weight(1f), wrap = true)
        HmPickerColumn(minutes, minute, { onChange(hour, it) }, Modifier.weight(1f), wrap = true)
        HmPickerColumn(listOf("AM", "PM"), if (hour >= 12) 1 else 0, { onChange(hour % 12 + it * 12, minute) }, Modifier.weight(1f))
    }
}

/** ArkUI `DatePicker` (en-US order): month, day and year columns. Unlike TextPicker, the emulator shows them not looping (nothing below December). */
@Composable
fun HmDatePicker(
    year: Int,
    month: Int,
    day: Int,
    onChange: (year: Int, month: Int, day: Int) -> Unit,
    modifier: Modifier = Modifier,
    years: IntRange = 2000..2050,
) {
    val months = remember { listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec") }
    val daysInMonth = when (month) {
        2 -> if ((year % 4 == 0 && year % 100 != 0) || year % 400 == 0) 29 else 28
        4, 6, 9, 11 -> 30
        else -> 31
    }
    val days = remember(daysInMonth) { (1..daysInMonth).map { it.toString() } }
    val yearLabels = remember(years) { years.map { it.toString() } }
    Row(modifier.fillMaxWidth()) {
        HmPickerColumn(months, month - 1, { onChange(year, it + 1, day.coerceAtMost(daysInMonth)) }, Modifier.weight(1f))
        HmPickerColumn(days, (day - 1).coerceIn(days.indices), { onChange(year, month, it + 1) }, Modifier.weight(1f))
        HmPickerColumn(yearLabels, (year - years.first).coerceIn(yearLabels.indices), { onChange(years.first + it, month, day) }, Modifier.weight(1f))
    }
}
