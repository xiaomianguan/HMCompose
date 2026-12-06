package hmcompose

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.runtime.withFrameMillis
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import kotlin.math.roundToInt

enum class HmPopupPlacement { Bottom, Top }

private val BubbleShadowRadius = 32.dp
private const val BubbleShadowColor = 0x1A000000L
private val BubbleShadowY = 8.dp

private val SharpEasing = CubicBezierEasing(0.33f, 0f, 0.67f, 1f)
private val FrictionEasing = CubicBezierEasing(0.2f, 0f, 0.2f, 1f)

/**
 * ArkUI `bindPopup` tip bubble. Measured on HarmonyOS 7: a light material bubble (#FAFAFA on a
 * light page) with a soft shadow, 20vp corner radius, ≈10.5vp visible side padding and 40vp tall as in
 * first-party apps (Contacts), 14fp `font_primary` text, and a 16×8vp arrow with a rounded tip whose
 * apex sits 8vp (`popup_target_space`) from the target. The bubble is centered on the target but kept
 * 9.33vp from the window edges, its arrow still pointing at the target.
 * Place it in a `Box` together with its anchor.
 */
@Composable
fun BoxScope.HmPopupTip(
    visible: Boolean,
    message: String,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    placement: HmPopupPlacement = HmPopupPlacement.Bottom,
) {
    // BubblePattern: entering fades in over 250ms on Curves.SHARP while sliding 8px toward the target on
    // Curves.FRICTION; exiting reverses both in 100ms. Verified on HarmonyOS 7.
    val progress = remember { Animatable(0f) }
    var composed by remember { mutableStateOf(visible) }
    LaunchedEffect(visible) {
        if (visible) {
            composed = true
            progress.animateTo(1f, tween(250, easing = LinearEasing))
        } else if (composed) {
            progress.animateTo(0f, tween(100, easing = LinearEasing))
            composed = false
        }
    }
    if (!composed) return
    val t = progress.value
    val alpha = SharpEasing.transform(t)
    val slide = (1f - FrictionEasing.transform(t)) * 8f * if (placement == HmPopupPlacement.Bottom) -1f else 1f
    val density = LocalDensity.current
    val gap = with(density) { 8.dp.roundToPx() }
    val margin = with(density) { 9.33.dp.roundToPx() }
    var arrowShift by remember { mutableStateOf(0) }
    val dark = HmTheme.dark
    val shape = remember(placement, arrowShift) { TipShape(placement, arrowShift.toFloat()) }
    var anchor by remember { mutableStateOf(Rect.Zero) }
    Box(Modifier.matchParentSize().onGloballyPositioned { anchor = it.boundsInRoot() })
    // Drawn in the theme's overlay layer, so it can reach the window edges (and keep its shadow) without a
    // separate popup window. It doesn't block touches: a touch outside the bubble dismisses it and still
    // reaches what lies beneath.
    HmOverlay {
        var origin by remember { mutableStateOf(Offset.Zero) }
        var bubbleBounds by remember { mutableStateOf(Rect.Zero) }
        Box(
            Modifier.fillMaxSize()
                .onGloballyPositioned { origin = it.positionInRoot() }
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            val down = event.changes.firstOrNull { it.pressed && !it.previousPressed } ?: continue
                            if (!bubbleBounds.contains(down.position + origin)) onDismissRequest()
                        }
                    }
                },
        ) {
            Layout(
                content = {
                    Box(
                        modifier
                            .graphicsLayer { this.alpha = alpha; translationY = slide }
                            .onGloballyPositioned { bubbleBounds = it.boundsInRoot() }
                            .hmShadowLayer(24.dp, shape, Shadow(16.dp, Color(if (dark) 0x40000000 else 0x1F000000), offset = DpOffset(0.dp, 4.dp)))
                            .clip(shape)
                            .background(if (dark) Color(0xFF3A3B3C) else Color(0xFFFAFAFA))
                            .padding(top = if (placement == HmPopupPlacement.Bottom) 8.dp else 0.dp, bottom = if (placement == HmPopupPlacement.Top) 8.dp else 0.dp)
                            // First-party tips (Contacts) are 40vp tall with ≈10.5vp of visible side padding.
                            .defaultMinSize(minHeight = 40.dp)
                            .widthIn(max = 328.dp)
                            .padding(horizontal = 10.5.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        HmText(message, style = HmTheme.typography.bodyM, color = HmTheme.colors.text)
                    }
                },
            ) { measurables, constraints ->
                val p = measurables.first().measure(constraints.copy(minWidth = 0, minHeight = 0))
                val a = anchor.translate(-origin)
                // Centered on the anchor, kept `margin` (9.33vp, measured in Contacts) from the edges; the arrow
                // moves off-center by however far the bubble had to shift.
                val centered = a.center.x.toInt() - p.width / 2
                val left = centered.coerceIn(margin, (constraints.maxWidth - margin - p.width).coerceAtLeast(margin))
                arrowShift = centered - left
                val y = if (placement == HmPopupPlacement.Bottom) a.bottom.toInt() + gap else a.top.toInt() - gap - p.height
                layout(constraints.maxWidth, constraints.maxHeight) { p.place(left, y) }
            }
        }
    }
}

/** Rounded bubble plus a 16×8vp arrow (rounded tip) on the side facing the target. */
private class TipShape(private val placement: HmPopupPlacement, private val arrowShift: Float = 0f) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val arrowH = with(density) { 8.dp.toPx() }
        val arrowW = with(density) { 16.dp.toPx() }
        val radius = with(density) { 20.dp.toPx() }
        val tip = with(density) { 1.dp.toPx() }
        val top = if (placement == HmPopupPlacement.Bottom) arrowH else 0f
        val bottom = if (placement == HmPopupPlacement.Top) size.height - arrowH else size.height
        val path = Path().apply {
            addRoundRect(RoundRect(0f, top, size.width, bottom, CornerRadius(radius.coerceAtMost((bottom - top) / 2))))
            val cx = (size.width / 2 + arrowShift).coerceIn(radius + arrowW / 2, size.width - radius - arrowW / 2)
            if (placement == HmPopupPlacement.Bottom) {
                moveTo(cx - arrowW / 2, top + 0.5f)
                lineTo(cx - tip, tip)
                quadraticTo(cx, 0f, cx + tip, tip)
                lineTo(cx + arrowW / 2, top + 0.5f)
            } else {
                moveTo(cx - arrowW / 2, bottom - 0.5f)
                lineTo(cx - tip, size.height - tip)
                quadraticTo(cx, size.height, cx + tip, size.height - tip)
                lineTo(cx + arrowW / 2, bottom - 0.5f)
            }
            close()
        }
        return Outline.Generic(path)
    }
}

/**
 * ArkUI `AlphabetIndexer`. Measured on HarmonyOS 7: 24vp-wide items on a 16vp pitch, centered in the
 * available height; 10vp letters in `font_secondary`; the selected letter in the brand color on a brand circle
 * at 10% opacity. Touching selects the item under the finger and shows it pressed (a 16vp
 * `pressed_bg_area_color` circle, letter unchanged) until release, when it turns brand.
 *
 * With [usingPopup] (off by default, as in ArkUI) a 56vp bubble shows the letter (24vp, brand) while touching:
 * its top is 48vp below the indexer's top and its end edge 60vp before the indexer's center
 * (`BUBBLE_POSITION_X/Y`). It fades in over 200ms, stays 2s after release, then fades out over 400ms (Sharp).
 */
@Composable
fun HmAlphabetIndexer(
    letters: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    usingPopup: Boolean = false,
) {
    val colors = HmTheme.colors
    val dark = HmTheme.dark
    val density = LocalDensity.current
    val itemPx = with(density) { 16.dp.toPx() }
    var pressed by remember { mutableStateOf(false) }
    var touches by remember { mutableStateOf(0) }
    val bubble = remember { Animatable(0f) }
    val select by rememberUpdatedState(onSelect)
    LaunchedEffect(pressed, touches) {
        if (pressed) bubble.animateTo(1f, tween(200, easing = SharpEasing))
        else if (bubble.value > 0f) {
            // Wait on the frame clock (not `delay`) so recordings and tests see the same timing.
            val start = withFrameMillis { it }
            while (withFrameMillis { it } - start < 2000) Unit
            bubble.animateTo(0f, tween(400, easing = SharpEasing))
        }
    }
    fun indexAt(y: Float) = (y / itemPx).toInt().coerceIn(letters.indices)
    Box(modifier, contentAlignment = Alignment.Center) {
        Column(
            Modifier.pointerInput(letters) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    pressed = true
                    touches++
                    select(indexAt(down.position.y))
                    do {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (change.pressed) {
                            select(indexAt(change.position.y))
                            change.consume()
                        }
                    } while (change.pressed)
                    pressed = false
                }
            },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            letters.forEachIndexed { index, letter ->
                val selected = index == selectedIndex
                val held = selected && pressed
                Box(Modifier.size(24.dp, 16.dp), contentAlignment = Alignment.Center) {
                    if (selected) {
                        val circle = when {
                            !held -> colors.brand.copy(alpha = 0.1f)
                            dark -> Color(0x26FFFFFF)
                            else -> Color(0x19000000)
                        }
                        Box(Modifier.size(16.dp).background(circle, CircleShape))
                    }
                    HmText(
                        letter,
                        style = HmTheme.typography.caption.copy(
                            fontSize = with(density) { 10.dp.toSp() },
                            fontWeight = if (selected && !held) FontWeight.Medium else FontWeight.Normal,
                        ),
                        color = if (selected && !held) colors.brand else colors.secondaryText,
                    )
                }
            }
        }
        if (usingPopup && bubble.value > 0f && selectedIndex in letters.indices) {
            // The faded layer includes 48vp of room so the shadow is not clipped.
            Box(
                Modifier.align(Alignment.TopCenter)
                    // Zero-size in layout so the bubble never widens the indexer; drawn 88vp left of center.
                    .layout { measurable, _ ->
                        val placeable = measurable.measure(Constraints())
                        layout(0, 0) { placeable.place(-placeable.width / 2 - 88.dp.roundToPx(), 0) }
                    }
                    .size(152.dp)
                    .graphicsLayer { alpha = bubble.value }.padding(48.dp)
                    .dropShadow(CircleShape, Shadow(BubbleShadowRadius, Color(if (dark) 0x40000000 else BubbleShadowColor), offset = DpOffset(0.dp, BubbleShadowY)))
                    .background(if (dark) Color(0xFF2E3033) else Color.White, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                HmText(
                    letters[selectedIndex],
                    style = HmTheme.typography.body.copy(fontSize = with(density) { 24.dp.toSp() }, fontWeight = FontWeight.Medium),
                    color = colors.brand,
                )
            }
        }
    }
}
