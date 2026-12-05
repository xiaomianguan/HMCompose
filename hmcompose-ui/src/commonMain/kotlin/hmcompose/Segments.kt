package hmcompose

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.paddingFromBaseline
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp

/**
 * ArkUI advanced `SubHeader` (single line): a 56vp section header with an 18fp bold title and an
 * optional text-arrow operation. Tokens from `libsubheader` on HarmonyOS 7
 * (`subheader_single_title_height` 56vp, `subheader_title_font_size` 18fp / weight 700,
 * `subheader_content_margin_*` 16vp, right text 14fp `font_secondary`, arrow 12×24vp `icon_tertiary`).
 * Title and action share a baseline 44vp below the top, as measured on the emulator.
 */
@Composable
fun HmSubHeader(
    title: String,
    modifier: Modifier = Modifier,
    action: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val colors = HmTheme.colors
    val density = LocalDensity.current
    Row(modifier.fillMaxWidth().height(56.dp).padding(horizontal = 16.dp)) {
        HmText(
            title,
            Modifier.weight(1f).paddingFromBaseline(top = 44.dp),
            style = HmTheme.typography.body.copy(fontSize = with(density) { 18.dp.toSp() }, fontWeight = FontWeight.Bold),
            color = colors.text,
            maxLines = 1,
        )
        if (action != null) {
            val click = if (onAction != null) Modifier.clickable(role = Role.Button, onClick = onAction) else Modifier
            Row(Modifier.padding(start = 8.dp).clip(RoundedCornerShape(8.dp)).then(click)) {
                HmText(
                    action,
                    Modifier.paddingFromBaseline(top = 44.dp),
                    style = HmTheme.typography.bodyM,
                    color = colors.secondaryText,
                    maxLines = 1,
                )
                Spacer(Modifier.width(4.dp))
                Box(Modifier.padding(top = 29.dp).size(12.dp, 24.dp).wrapContentSize(unbounded = true)) {
                    HmIcon(HmIcon.Chevron, null, tint = colors.text.copy(alpha = 0.4f), size = 24.dp)
                }
            }
        }
    }
}

enum class HmSegmentStyle { Tab, Capsule }

/**
 * ArkUI advanced `SegmentButton` (single selection). Tokens from `libsegmentbutton` on HarmonyOS 7:
 * backboard #19000000 (measured), 2vp inner padding (`padding_level1`), 28vp minimum
 * item height, container radius 20vp / selected radius 18vp, 14fp text (`font_secondary`, regular)
 * turning `font_primary` medium on the white pill (tab) or white on the brand pill (capsule).
 * The selected pill slides with ArkUI `springMotion(0.347, 0.99)` (stiffness ≈328, ζ 0.99), which
 * matches the slide recorded on the emulator (≈0.45 of the distance after 84ms, settled by ≈400ms).
 */
@Composable
fun HmSegmentButton(
    items: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    style: HmSegmentStyle = HmSegmentStyle.Tab,
) {
    if (items.isEmpty()) return
    val colors = HmTheme.colors
    val dark = HmTheme.dark
    // Measured #19000000 on HarmonyOS 7 (`comp_background_secondary`); the token table resolves
    // `segment_button_backboard_color` to #0C000000, which renders visibly lighter.
    val backboard = if (dark) Color(0x30FFFFFF) else Color(0x19000000) // both measured
    val pill = when (style) {
        HmSegmentStyle.Tab -> if (dark) Color(0xFFE5E5E5) else Color.White
        HmSegmentStyle.Capsule -> colors.brand
    }
    BoxWithConstraints(
        modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(backboard).padding(2.dp),
    ) {
        val itemWidth = maxWidth / items.size
        val offset by animateDpAsState(itemWidth * selectedIndex.coerceIn(items.indices), spring(dampingRatio = 0.99f, stiffness = 327.9f))
        Box(
            Modifier.matchParentSize().wrapContentSize(Alignment.CenterStart).offset(x = offset)
                .width(itemWidth).fillMaxHeight()
                .dropShadow(RoundedCornerShape(18.dp), Shadow(4.dp, Color(if (style == HmSegmentStyle.Tab) 0x14000000 else 0x00000000), offset = DpOffset(0.dp, 1.dp)))
                .clip(RoundedCornerShape(18.dp)).background(pill),
        )
        Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.Center) {
            items.forEachIndexed { index, label ->
                val selected = index == selectedIndex
                val ink = when {
                    !selected -> colors.secondaryText
                    style == HmSegmentStyle.Capsule -> if (dark) Color(0xFFE5E5E5) else Color.White
                    // HarmonyOS 7 keeps `segment_button_checked_text_color` (#DBFFFFFF) on the light
                    // dark-mode pill, so the selected label is barely visible; reproduced as rendered.
                    else -> colors.text
                }
                Box(
                    Modifier.weight(1f).heightIn(min = 28.dp).clip(RoundedCornerShape(18.dp))
                        .selectable(selected, role = Role.Tab, onClick = { onSelect(index) })
                        .padding(horizontal = 8.dp, vertical = if (style == HmSegmentStyle.Capsule) 6.dp else 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    HmText(
                        label,
                        style = HmTheme.typography.bodyM.copy(fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal),
                        color = ink,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
