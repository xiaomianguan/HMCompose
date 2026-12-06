package hmcompose

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

enum class HmButtonStyle { Filled, Tonal, Text }

@Composable
fun HmButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    style: HmButtonStyle = HmButtonStyle.Filled,
    small: Boolean = false,
    destructive: Boolean = false,
) {
    val colors = HmTheme.colors
    val accent = if (destructive) colors.danger else colors.brand
    val content = when {
        style == HmButtonStyle.Filled -> colors.onBrand
        destructive -> colors.danger
        else -> colors.link
    }
    val container = when (style) {
        HmButtonStyle.Filled -> accent
        HmButtonStyle.Tonal -> colors.subtle
        HmButtonStyle.Text -> Color.Transparent
    }
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val focused by interaction.collectIsFocusedAsState()
    val pressedColor = if (HmTheme.dark) Color(0x26FFFFFF) else Color(0x19000000)
    val overlay by animateColorAsState(if (pressed) pressedColor else Color.Transparent, tween(100))
    // ArkUI buttons lay out at their visible size (40vp, or 28vp small) with no larger touch box.
    Box(
        modifier
            .alpha(if (enabled) 1f else 0.4f)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.defaultMinSize(minHeight = if (small) 28.dp else 40.dp)
                .clip(CircleShape)
                .background(container)
                .then(if (focused) Modifier.border(1.dp, colors.link, CircleShape) else Modifier)
                .drawWithContent {
                    drawRect(overlay)
                    drawContent()
                }
                .padding(PaddingValues(horizontal = if (small) 8.dp else 16.dp, vertical = 4.dp)),
            contentAlignment = Alignment.Center,
        ) {
            HmText(
                text,
                // `button_font_weight` 4 (medium).
                style = (if (small) HmTheme.typography.caption else HmTheme.typography.body).copy(fontWeight = FontWeight.Medium),
                color = content,
                maxLines = 2,
            )
        }
    }
}

/*
 * Layout boxes measured on HarmonyOS 7 (Checkbox/Radio/Toggle at the end of a 100%-wide Row): the
 * 20vp selection circle ends 4.67vp from the row end and the 36vp switch track 2.33vp from it, so
 * the controls occupy 29.33vp and 40.67vp horizontally (48vp tall) rather than a 48vp square.
 */
private fun Modifier.selectionBox() = width(29.33.dp).defaultMinSize(minHeight = 48.dp)
private fun Modifier.switchBox() = width(40.67.dp).defaultMinSize(minHeight = 48.dp)

@Composable
fun HmCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = HmTheme.colors
    val fill by animateColorAsState(
        if (checked) colors.checkbox else Color.Transparent,
        tween(100),
    )
    val mark by animateFloatAsState(if (checked) 1f else 0f, tween(100))
    Box(
        modifier.selectionBox()
            .alpha(if (enabled) 1f else 0.4f)
            .toggleable(checked, enabled = enabled, role = Role.Checkbox, onValueChange = onCheckedChange),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(24.dp)) {
            val radius = 10.dp.toPx()
            drawCircle(fill, radius)
            drawCircle(colors.outline.copy(alpha = colors.outline.alpha * (1f - mark)), radius,
                style = Stroke(1.dp.toPx()),
            )
            drawCheckmark(colors.thumb.copy(alpha = mark))
        }
    }
}

@Composable
fun HmRadioButton(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = HmTheme.colors
    val amount by animateFloatAsState(if (selected) 1f else 0f, tween(100))
    Box(
        modifier.selectionBox()
            .alpha(if (enabled) 1f else 0.4f)
            .selectable(selected, enabled = enabled, role = Role.RadioButton, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(24.dp)) {
            val radius = 10.dp.toPx()
            drawCircle(colors.outline.copy(alpha = colors.outline.alpha * (1f - amount)), radius,
                style = Stroke(1.dp.toPx()),
            )
            drawCircle(colors.brand.copy(alpha = amount), radius)
            drawCheckmark(colors.thumb.copy(alpha = amount))
        }
    }
}

@Composable
fun HmSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    /** Content to sample when the switch sits on imagery, rendering its track as thin glass. */
    glassBackdrop: HmBackdropState? = null,
) {
    val colors = HmTheme.colors
    val color by animateColorAsState(if (checked) colors.brand else colors.track, tween(150))
    val position by animateFloatAsState(if (checked) 1f else 0f, tween(200))
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Box(
        modifier.switchBox()
            .alpha(if (enabled) 1f else 0.4f)
            .toggleable(checked, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange),
        contentAlignment = Alignment.Center,
    ) {
        if (glassBackdrop != null) {
            HmGlass(glassBackdrop, Modifier.size(36.dp, 20.dp), CircleShape, HmGlassDefaults.thin()) {}
        }
        Canvas(Modifier.size(36.dp, 20.dp)) {
            val track = if (glassBackdrop != null && !checked) color.copy(alpha = color.alpha * 0.75f) else color
            drawRoundRect(track, cornerRadius = CornerRadius(size.height / 2))
            val fraction = if (rtl) 1f - position else position
            val x = size.height / 2 + (size.width - size.height) * fraction
            drawCircle(Color(0x0C000000), 8.5.dp.toPx(), Offset(x, center.y + 1.dp.toPx()))
            drawCircle(colors.thumb, 8.dp.toPx(), Offset(x, center.y))
        }
    }
}


internal fun DrawScope.drawCheckmark(ink: Color) {
    val start = Offset(size.width * 0.28f, size.height * 0.51f)
    val joint = Offset(size.width * 0.44f, size.height * 0.67f)
    val end = Offset(size.width * 0.73f, size.height * 0.35f)
    drawLine(ink, start, joint, 1.8.dp.toPx(), StrokeCap.Round)
    drawLine(ink, joint, end, 1.8.dp.toPx(), StrokeCap.Round)
}
