package hmcompose

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HmIconButton(
    icon: HmIcon,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Box(
        modifier.size(48.dp).clip(CircleShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        HmIcon(icon, description, tint = HmTheme.colors.text)
    }
}

/** Equal-width text tabs with a sliding underline, independent of pager state. */
@Composable
fun HmTabBar(
    labels: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = HmTheme.colors.surface,
) {
    if (labels.isEmpty()) return
    val colors = HmTheme.colors
    BoxWithConstraints(modifier.fillMaxWidth().background(containerColor)) {
        val tabWidth = maxWidth / labels.size
        val offset by animateDpAsState(tabWidth * selectedIndex.coerceIn(labels.indices), tween(200))
        Row(Modifier.fillMaxWidth().selectableGroup()) {
            labels.forEachIndexed { index, label ->
                val selected = index == selectedIndex
                val ink by animateColorAsState(if (selected) colors.link else colors.secondaryText, tween(150))
                Box(
                    Modifier.weight(1f).heightIn(min = 48.dp)
                        .selectable(selected, role = Role.Tab, onClick = { onSelect(index) })
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    HmText(label, color = ink, maxLines = 1)
                }
            }
        }
        if (selectedIndex in labels.indices) {
            val underline = minOf(tabWidth, 52.dp)
            Box(
                Modifier.align(Alignment.BottomStart).offset(x = offset + (tabWidth - underline) / 2)
                    .width(underline).height(2.dp).background(colors.brand, CircleShape),
            )
        }
    }
}

data class HmNavigationItem(val label: String, val icon: HmIcon)
