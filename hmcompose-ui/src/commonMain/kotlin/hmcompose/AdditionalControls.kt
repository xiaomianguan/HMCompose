package hmcompose

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties

@Composable
fun HmToggleButton(
    text: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = HmTheme.colors
    val selectedAlpha = if (HmTheme.dark) 0.4f else 0.2f
    val fill by animateColorAsState(
        if (checked) colors.brand.copy(alpha = selectedAlpha) else colors.subtle,
        tween(150),
    )
    Box(
        // `toggle_height` 28vp; like ArkUI the layout box is the visible pill.
        modifier.clip(CircleShape)
            .alpha(if (enabled) 1f else 0.4f)
            .toggleable(checked, enabled = enabled, role = Role.Checkbox, onValueChange = onCheckedChange),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.defaultMinSize(minHeight = 28.dp).background(fill, CircleShape).padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            HmText(text)
        }
    }
}

/**
 * ArkUI `Counter`: 100×32vp with a 1vp border and 4vp radius, two 32vp buttons ("-" / "+") around a
 * 36vp content cell separated by hairlines. Disabled buttons fade to 40%.
 */
@Composable
fun HmCounter(
    value: Int,
    onValueChange: (Int) -> Unit,
    decreaseDescription: String,
    increaseDescription: String,
    modifier: Modifier = Modifier,
    range: IntRange = 0..99,
) {
    val dark = HmTheme.dark
    // Measured on HarmonyOS 7: the border reads as #33000000 on light and #C4FFFFFF on dark backgrounds.
    val border = if (dark) Color(0xC4FFFFFF) else Color(0x33000000)
    val divider = if (dark) Color(0xBEFFFFFF) else Color(0x38000000)
    val shape = RoundedCornerShape(4.dp)
    Row(
        modifier.size(100.dp, 32.dp).clip(shape).border(1.dp, border, shape)
            .drawBehind {
                val w = 2f.coerceAtMost(size.width)
                drawRect(divider, Offset(32.dp.toPx() - w, 0f), Size(w, size.height))
                drawRect(divider, Offset(68.dp.toPx(), 0f), Size(w, size.height))
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CounterButton("-", decreaseDescription, value > range.first) { onValueChange(value - 1) }
        Box(Modifier.weight(1f).height(32.dp), contentAlignment = Alignment.Center) {
            HmText(value.toString())
        }
        CounterButton("+", increaseDescription, value < range.last) { onValueChange(value + 1) }
    }
}

@Composable
private fun CounterButton(text: String, description: String, enabled: Boolean, action: () -> Unit) {
    // Measured on HarmonyOS 7: pressing darkens the button by ≈8% within ≈50ms; it fades out over ≈70ms.
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val overlay by animateColorAsState(
        when {
            !pressed -> Color.Transparent
            HmTheme.dark -> Color(0x1AFFFFFF)
            else -> Color(0x14000000)
        },
        tween(if (pressed) 50 else 70),
    )
    Box(
        Modifier.size(32.dp, 32.dp)
            .drawBehind { drawRect(overlay) }
            .clickable(interaction, indication = null, enabled = enabled, role = Role.Button, onClick = action)
            .semantics { contentDescription = description }
            .alpha(if (enabled) 1f else 0.4f),
        contentAlignment = Alignment.Center,
    ) {
        // The engine lays out a 32vp text node inside the button's 1vp border, so the glyph sits 1vp
        // right of and below the button's center.
        HmText(text, Modifier.offset(1.dp, 1.dp))
    }
}
