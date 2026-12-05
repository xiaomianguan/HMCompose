package hmcompose

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.heightIn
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

@Composable
fun HmCounter(
    value: Int,
    onValueChange: (Int) -> Unit,
    decreaseDescription: String,
    increaseDescription: String,
    modifier: Modifier = Modifier,
    range: IntRange = 0..99,
) {
    val outline = HmTheme.colors.outline.copy(alpha = 0.24f)
    val shape = RoundedCornerShape(4.dp)
    Row(
        modifier.clip(shape).border(1.dp, outline, shape),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CounterButton("−", decreaseDescription, value > range.first) { onValueChange(value - 1) }
        Box(Modifier.width(1.dp).height(32.dp).background(outline))
        Box(Modifier.widthIn(min = 34.dp).padding(horizontal = 4.dp), contentAlignment = Alignment.Center) {
            HmText(value.toString())
        }
        Box(Modifier.width(1.dp).height(32.dp).background(outline))
        CounterButton("+", increaseDescription, value < range.last) { onValueChange(value + 1) }
    }
}

@Composable
private fun CounterButton(text: String, description: String, enabled: Boolean, action: () -> Unit) {
    Box(
        Modifier.size(31.dp, 32.dp)
            .clickable(enabled = enabled, role = Role.Button, onClick = action)
            .semantics { contentDescription = description }
            .alpha(if (enabled) 1f else 0.4f),
        contentAlignment = Alignment.Center,
    ) {
        HmText(text)
    }
}
