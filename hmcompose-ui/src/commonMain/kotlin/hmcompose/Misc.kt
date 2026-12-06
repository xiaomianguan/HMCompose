package hmcompose

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector2D
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.TwoWayConverter
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt

/**
 * ArkUI `Hyperlink`: 16fp text in `ohos_id_color_text_primary_activated` (#0A59F7, dark #5291FF). While
 * pressed it shows `text_touched_color` (#19000000) behind the text.
 */
@Composable
fun HmHyperlink(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val dark = HmTheme.dark
    HmText(
        text,
        modifier
            .background(if (pressed) (if (dark) Color(0x26FFFFFF) else Color(0x19000000)) else Color.Transparent, RoundedCornerShape(4.dp))
            .clickable(interaction, indication = null, enabled = enabled, role = Role.Button, onClick = onClick),
        color = (if (dark) Color(0xFF5291FF) else Color(0xFF0A59F7)).let { if (enabled) it else it.copy(alpha = 0.4f) },
    )
}

/**
 * ArkUI `Marquee`: the text scrolls linearly by [step] every 85ms (`DEFAULT_MARQUEE_SCROLL_DELAY`).
 * With [fromStart] the first pass starts at the start edge; later passes enter from the end edge, until
 * the text has fully left. [loop] < 0 repeats forever. Text that fits is not scrolled.
 */
@Composable
fun HmMarquee(
    text: String,
    modifier: Modifier = Modifier,
    start: Boolean = true,
    step: Dp = 6.dp,
    loop: Int = -1,
    fromStart: Boolean = true,
) {
    var offset by remember { mutableStateOf(0f) }
    var textWidth by remember { mutableIntStateOf(0) }
    var boxWidth by remember { mutableIntStateOf(0) }
    val stepPx = with(LocalDensity.current) { step.toPx() }
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    LaunchedEffect(start, text, textWidth, boxWidth, stepPx, loop, fromStart) {
        offset = 0f
        if (!start || textWidth <= boxWidth || textWidth == 0) return@LaunchedEffect
        val speed = stepPx / 85f // px per ms
        var pass = 0
        while (loop < 0 || pass < loop) {
            val from = if (pass == 0 && fromStart) 0f else boxWidth.toFloat()
            val to = -textWidth.toFloat()
            val t0 = withFrameMillis { it }
            while (true) {
                val x = from - (withFrameMillis { it } - t0) * speed
                offset = maxOf(x, to)
                if (x <= to) break
            }
            pass++
        }
    }
    Layout(
        content = { HmText(text, maxLines = 1) },
        modifier = modifier.clipToBounds(),
    ) { measurables, constraints ->
        val p = measurables[0].measure(Constraints())
        textWidth = p.width
        val w = constraints.constrainWidth(p.width)
        boxWidth = w
        layout(w, p.height) {
            val x = offset.roundToInt()
            p.place(if (rtl) w - p.width - x else x, 0)
        }
    }
}

/**
 * ArkUI `PatternLock`, ported from the engine's `PatternLockModifier`: a 3×3 grid of 6vp dots in a
 * [sideLength] square. A chosen dot grows to 7vp over 200ms (Friction), gets an 11vp background circle on a
 * responsive spring (0.347, 0.55) and a light ring that expands from 6 to 37.5vp over 500ms while fading in
 * and out (0.5 peak). Chosen dots are joined by a 12vp round-capped path in `path_color` (#33000000) that is
 * cut out under the dots and follows the finger. Points jumped over are added. When released,
 * [onPatternComplete] receives the indices (0–8, row-major); the next touch clears the pattern.
 */
@Composable
fun HmPatternLock(
    modifier: Modifier = Modifier,
    sideLength: Dp = 288.dp,
    onPatternComplete: (List<Int>) -> Unit = {},
) {
    val dark = HmTheme.dark
    val regular = if (dark) Color.White else Color.Black
    val pathColor = if (dark) Color(0x33FFFFFF) else Color(0x33000000)
    val chosen = remember { mutableStateListOf<Int>() }
    var finger by remember { mutableStateOf<Offset?>(null) }
    val active = remember { List(9) { Animatable(0f) } }
    val background = remember { List(9) { Animatable(0f) } }
    val ring = remember { List(9) { Animatable(0f) } }
    val ringAlpha = remember { List(9) { Animatable(0f) } }
    val tail = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    val scope = rememberCoroutineScope()
    val complete by rememberUpdatedState(onPatternComplete)
    val sharp = CubicBezierEasing(0.33f, 0f, 0.67f, 1f)
    val friction = CubicBezierEasing(0.2f, 0f, 0.2f, 1f)
    val density = LocalDensity.current
    val cell = with(density) { sideLength.toPx() } / 3f
    fun center(i: Int) = Offset(cell * (i % 3 + 0.5f), cell * (i / 3 + 0.5f))
    fun choose(i: Int) {
        if (i in chosen) return
        val last = chosen.lastOrNull()
        chosen.add(i)
        scope.launch {
            active[i].snapTo(0f); active[i].animateTo(1f, tween(200, easing = friction))
        }
        scope.launch {
            background[i].snapTo(0f)
            background[i].animateTo(1f, spring(dampingRatio = 0.55f, stiffness = (2 * PI / 0.347).let { (it * it).toFloat() }))
        }
        scope.launch { ring[i].snapTo(0f); ring[i].animateTo(1f, tween(500, easing = LinearEasing)) }
        scope.launch {
            ringAlpha[i].snapTo(0f)
            ringAlpha[i].animateTo(0.5f, tween(200, easing = sharp))
            ringAlpha[i].animateTo(0f, tween(300, easing = sharp))
        }
        if (last != null) scope.launch {
            // The segment to the new dot springs from the finger to the dot (response 0.22, damping 0.88).
            tail.snapTo(finger ?: center(last))
            tail.animateTo(center(i), spring(dampingRatio = 0.88f, stiffness = (2 * PI / 0.22).let { (it * it).toFloat() }))
        }
    }
    fun hit(p: Offset): Int? {
        val i = (p.y / cell).toInt().coerceIn(0, 2) * 3 + (p.x / cell).toInt().coerceIn(0, 2)
        // Touch within the 48vp hotspot (`HOTSPOT_CIRCLE_RADIUS` as a diameter) of a dot.
        return if ((p - center(i)).getDistance() <= with(density) { 24.dp.toPx() }) i else null
    }
    fun add(i: Int) {
        val last = chosen.lastOrNull()
        if (last != null && i !in chosen) {
            val (r1, c1) = last / 3 to last % 3
            val (r2, c2) = i / 3 to i % 3
            if ((r1 + r2) % 2 == 0 && (c1 + c2) % 2 == 0) {
                val mid = (r1 + r2) / 2 * 3 + (c1 + c2) / 2
                if (mid !in chosen) choose(mid)
            }
        }
        choose(i)
    }
    Box(modifier.size(sideLength)) {
    // Light rings: 2.5vp strokes blurred with sigma ≈ ConvertRadiusToSigma(10vp), drawn under the dots.
    Canvas(Modifier.size(sideLength).blur(10.dp, BlurredEdgeTreatment.Unbounded)) {
        for (i in 0 until 9) {
            if (i in chosen && ringAlpha[i].value > 0f) {
                drawCircle(regular.copy(alpha = ringAlpha[i].value), (6f + 31.5f * ring[i].value).dp.toPx(), center(i), style = Stroke(2.5.dp.toPx()))
            }
        }
    }
    Canvas(
        Modifier.size(sideLength).pointerInput(Unit) {
            awaitEachGesture {
                val down = awaitFirstDown()
                chosen.clear()
                finger = down.position
                hit(down.position)?.let { add(it) }
                do {
                    val event = awaitPointerEvent()
                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                    if (change.pressed) {
                        finger = change.position
                        hit(change.position)?.let { add(it) }
                        change.consume()
                    }
                } while (change.pressed)
                finger = null
                if (chosen.isNotEmpty()) complete(chosen.toList())
            }
        },
    ) {
        val stroke = 12.dp.toPx().coerceAtMost(size.width / 3f)
        val r = 6.dp.toPx()
        // Path, cut out under the chosen dots.
        if (chosen.isNotEmpty()) {
            val cut = Path().apply {
                chosen.forEach { i ->
                    val rr = maxOf(background[i].value * 11.dp.toPx(), r + active[i].value * 1.dp.toPx())
                    addOval(androidx.compose.ui.geometry.Rect(center(i), rr))
                }
            }
            clipPath(cut, ClipOp.Difference) {
                for (k in 0 until chosen.size - 1) {
                    val a = center(chosen[k])
                    val b = if (k == chosen.size - 2 && tail.isRunning) tail.value else center(chosen[k + 1])
                    drawLine(pathColor, a, b, stroke, StrokeCap.Round)
                }
                finger?.let { f ->
                    val clamped = Offset(f.x.coerceIn(0f, size.width), f.y.coerceIn(0f, size.height))
                    drawLine(pathColor, center(chosen.last()), clamped, stroke, StrokeCap.Round)
                }
            }
            chosen.forEach { i -> drawCircle(pathColor, background[i].value * 11.dp.toPx(), center(i)) }
        }
        for (i in 0 until 9) {
            val c = center(i)
            if (i in chosen) {
                drawCircle(regular, r + active[i].value * 1.dp.toPx(), c)
            } else {
                drawCircle(regular, r, c)
            }
        }
    }
}
}
