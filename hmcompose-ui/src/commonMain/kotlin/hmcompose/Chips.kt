package hmcompose

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class HmChipSize(internal val height: Dp, internal val padding: Dp) { Normal(36.dp, 16.dp), Small(28.dp, 12.dp) }

/**
 * ArkUI advanced `Chip`. Tokens from `libchip` on HarmonyOS 7: 36vp (normal) / 28vp (small)
 * capsules, `chip_background_color` #0C000000, brand fill when activated, 14fp label (`font_primary`,
 * regular; white medium when activated), 16vp icons in `chip_usually_icon_color`. Measured: 16vp
 * (normal) / 12vp (small) side padding with the close icon directly after the label. Like ArkUI, which
 * shows the delete icon by default, the close icon appears when [onClose] is set.
 */
@Composable
fun HmChip(
    text: String,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    size: HmChipSize = HmChipSize.Normal,
    enabled: Boolean = true,
    onClose: (() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    val colors = HmTheme.colors
    val dark = HmTheme.dark
    val container = if (selected) colors.brand else if (dark) Color(0x19FFFFFF) else Color(0x0C000000)
    val ink = if (selected) (if (dark) Color(0xFFE5E5E5) else Color.White) else colors.text
    val iconInk = if (selected) ink else colors.secondaryText
    val shape = RoundedCornerShape(size.height / 2)
    Row(
        modifier.height(size.height).alpha(if (enabled) 1f else 0.4f).clip(shape).background(container)
            .then(if (onClick != null) Modifier.clickable(enabled = enabled, role = Role.Button, onClick = onClick) else Modifier)
            // Measured: the close glyph follows the label directly and ends ≈19.3vp (16.67vp of padding
            // past its 16vp icon box) from the chip's end.
            .padding(start = size.padding, end = if (onClose != null) size.padding + 0.67.dp else size.padding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HmText(
            text,
            style = HmTheme.typography.bodyM.copy(fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal),
            color = ink,
            maxLines = 1,
        )
        if (onClose != null) {
            Box(
                Modifier.clickable(enabled = enabled, role = Role.Button, onClick = onClose),
                contentAlignment = Alignment.Center,
            ) {
                HmIcon(HmIcon.Close, "Remove", tint = iconInk, size = 16.dp)
            }
        }
    }
}

/**
 * ArkUI advanced `ProgressButton` (capsule download button). Measured on HarmonyOS 7: a 28vp
 * capsule (#F6F7F9) with a 1vp brand border at ≈35%, progress filling from the start in brand at
 * 20% over the container, and a centered 12fp `font_primary` label (`ohos_id_text_size_button3`).
 * Progress animates over 300ms.
 */
@Composable
fun HmProgressButton(
    progress: Float,
    text: String,
    modifier: Modifier = Modifier,
    width: Dp = 160.dp,
    enabled: Boolean = true,
    onClick: () -> Unit = {},
) {
    val colors = HmTheme.colors
    val dark = HmTheme.dark
    val fraction by animateFloatAsState((progress / 100f).coerceIn(0f, 1f), tween(300))
    val containerColor = if (dark) Color(0xFF292929) else Color(0xFFF6F7F9) // both measured
    val fill = colors.brand.copy(alpha = 0.2f).compositeOver(containerColor)
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier.width(width).height(28.dp).alpha(if (enabled) 1f else 0.4f).clip(shape)
            .background(containerColor)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.align(Alignment.CenterStart).fillMaxHeight().width(width * fraction).background(fill))
        Box(Modifier.matchParentSize().border(1.dp, colors.brand.copy(alpha = 0.35f), shape))
        HmText(
            text,
            style = HmTheme.typography.caption,
            color = colors.text,
            maxLines = 1,
        )
    }
}
