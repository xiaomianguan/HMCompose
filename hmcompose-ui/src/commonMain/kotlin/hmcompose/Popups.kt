package hmcompose

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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

/**
 * ArkUI `bindPopup` tip bubble. Measured on HarmonyOS 7: a light material bubble (#FAFAFA on a
 * light page) with a soft shadow, 20vp corner radius, 16vp horizontal padding, at least 48vp tall
 * (`bubble_min_mum_height`), 14fp `font_primary` text, and a 16×8vp arrow with a rounded tip whose
 * apex sits 8vp (`popup_target_space`) from the target. The bubble is centered on the target.
 * Place it in a `Box` together with its anchor.
 */
@Composable
fun HmPopupTip(
    visible: Boolean,
    message: String,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    placement: HmPopupPlacement = HmPopupPlacement.Bottom,
) {
    if (!visible) return
    val density = LocalDensity.current
    val gap = with(density) { 8.dp.roundToPx() }
    val padY = with(density) { 16.dp.roundToPx() }
    val provider = remember(gap, padY, placement) { TipPosition(gap, padY, placement) }
    val dark = HmTheme.dark
    val shape = remember(placement) { TipShape(placement) }
    Popup(popupPositionProvider = provider, onDismissRequest = onDismissRequest, properties = PopupProperties(focusable = false)) {
        Box(Modifier.padding(horizontal = 24.dp, vertical = 16.dp)) {
            Box(
                modifier
                    .dropShadow(shape, Shadow(16.dp, Color(if (dark) 0x40000000 else 0x1F000000), offset = DpOffset(0.dp, 4.dp)))
                    .clip(shape)
                    .background(if (dark) Color(0xFF3A3B3C) else Color(0xFFFAFAFA))
                    .padding(top = if (placement == HmPopupPlacement.Bottom) 8.dp else 0.dp, bottom = if (placement == HmPopupPlacement.Top) 8.dp else 0.dp)
                    .defaultMinSize(minHeight = 48.dp)
                    .widthIn(max = 328.dp)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                HmText(message, style = HmTheme.typography.bodyM, color = HmTheme.colors.text)
            }
        }
    }
}

/** Rounded bubble plus a 16×8vp arrow (rounded tip) on the side facing the target. */
private class TipShape(private val placement: HmPopupPlacement) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val arrowH = with(density) { 8.dp.toPx() }
        val arrowW = with(density) { 16.dp.toPx() }
        val radius = with(density) { 20.dp.toPx() }
        val tip = with(density) { 1.dp.toPx() }
        val top = if (placement == HmPopupPlacement.Bottom) arrowH else 0f
        val bottom = if (placement == HmPopupPlacement.Top) size.height - arrowH else size.height
        val path = Path().apply {
            addRoundRect(RoundRect(0f, top, size.width, bottom, CornerRadius(radius.coerceAtMost((bottom - top) / 2))))
            val cx = size.width / 2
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

/** Centers the bubble on the anchor with the arrow apex `gap` from it; `padY` is the shadow room above/below. */
private class TipPosition(private val gap: Int, private val padY: Int, private val placement: HmPopupPlacement) : PopupPositionProvider {
    override fun calculatePosition(anchorBounds: IntRect, windowSize: IntSize, layoutDirection: LayoutDirection, popupContentSize: IntSize): IntOffset {
        val x = anchorBounds.center.x - popupContentSize.width / 2
        val y = if (placement == HmPopupPlacement.Bottom) anchorBounds.bottom + gap - padY
        else anchorBounds.top - gap - popupContentSize.height + padY
        return IntOffset(x.coerceIn(0, (windowSize.width - popupContentSize.width).coerceAtLeast(0)), y)
    }
}

/**
 * ArkUI `AlphabetIndexer`. Measured on HarmonyOS 7: 24vp-wide items on a 16vp pitch, centered in
 * the available height; 10vp letters in `font_secondary`; the selected letter in the brand color on a
 * brand circle at 10% opacity. Tapping or dragging selects; while dragging, a 56vp bubble with the
 * letter (24vp, brand) appears beside the bar.
 */
@Composable
fun HmAlphabetIndexer(
    letters: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = HmTheme.colors
    val density = LocalDensity.current
    val itemPx = with(density) { 16.dp.toPx() }
    var dragging by remember { mutableStateOf(false) }
    fun indexAt(y: Float) = (y / itemPx).toInt().coerceIn(letters.indices)
    Box(modifier, contentAlignment = Alignment.Center) {
        Column(
            Modifier.pointerInput(letters) {
                detectTapGestures { onSelect(indexAt(it.y)) }
            }.pointerInput(letters) {
                detectVerticalDragGestures(
                    onDragStart = { dragging = true; onSelect(indexAt(it.y)) },
                    onDragEnd = { dragging = false },
                    onDragCancel = { dragging = false },
                ) { change, _ -> onSelect(indexAt(change.position.y)) }
            },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            letters.forEachIndexed { index, letter ->
                val selected = index == selectedIndex
                Box(Modifier.size(24.dp, 16.dp), contentAlignment = Alignment.Center) {
                    if (selected) {
                        Box(Modifier.size(16.dp).background(colors.brand.copy(alpha = 0.1f), CircleShape))
                    }
                    HmText(
                        letter,
                        style = HmTheme.typography.caption.copy(
                            fontSize = with(density) { 10.dp.toSp() },
                            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                        ),
                        color = if (selected) colors.brand else colors.secondaryText,
                    )
                }
            }
        }
        if (dragging && selectedIndex in letters.indices) {
            val y = (selectedIndex + 0.5f) * 16f - letters.size * 8f
            Box(
                Modifier.align(Alignment.Center).offset(x = (-56).dp, y = y.dp)
                    .size(56.dp).clip(CircleShape).background(if (HmTheme.dark) Color(0xFF2E3033) else Color.White),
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
