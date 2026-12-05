package hmcompose

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/**
 * A rounded group of list rows, like an ArkUI `ListItemGroup` styled as a card
 * (radius 20vp, 4vp inner padding) with `divider({ strokeWidth: 0.5, startMargin: 12, endMargin: 12 })`.
 * Dividers are drawn between consecutive children.
 */
@Composable
fun HmListGroup(
    modifier: Modifier = Modifier,
    dividerInset: Dp = 12.dp,
    dividerColor: Color = HmTheme.colors.divider,
    content: @Composable () -> Unit,
) {
    val thickness = 0.5.dp
    val dividers = remember { ArrayList<Float>() }
    Layout(
        content = content,
        modifier = modifier.fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(HmTheme.colors.listCard)
            .padding(4.dp)
            .drawWithContent {
                drawContent()
                val inset = dividerInset.toPx()
                val stroke = thickness.toPx()
                dividers.forEach { y ->
                    drawLine(dividerColor, Offset(inset, y + stroke / 2), Offset(size.width - inset, y + stroke / 2), stroke)
                }
            },
    ) { measurables, constraints ->
        // ArkUI lays dividers out at fractional pixels (0.5vp = 1.5px at 3x); accumulate in floats
        // and round each placement so row pitch matches (e.g. 145.5px for 48vp rows).
        val gap = thickness.toPx()
        val placeables = measurables.map { it.measure(constraints.copy(minHeight = 0)) }
        val total = placeables.sumOf { it.height } + gap * (placeables.size - 1).coerceAtLeast(0)
        layout(constraints.maxWidth, total.roundToInt()) {
            dividers.clear()
            var y = 0f
            placeables.forEachIndexed { index, placeable ->
                if (index > 0) {
                    dividers += y
                    y += gap
                }
                placeable.place(0, y.roundToInt())
                y += placeable.height
            }
        }
    }
}

/**
 * HDS list item (`ComposeListItem`): 48vp minimum height (64vp with a subtitle), 12vp horizontal
 * padding, a 16fp medium title, 14fp secondary subtitle/value and a 12×24vp arrow in
 * `right_arrow_color`. Supply [trailing] for operate items such as switches.
 */
@Composable
fun HmListItem(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    value: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    /** Show the navigation arrow; defaults to clickable rows without a [trailing] control. */
    arrow: Boolean? = null,
    onClick: (() -> Unit)? = null,
) {
    val colors = HmTheme.colors
    val action = if (onClick == null) Modifier else Modifier.clickable(role = Role.Button, onClick = onClick)
    Row(
        modifier.fillMaxWidth().defaultMinSize(minHeight = if (subtitle == null) 48.dp else 64.dp)
            .clip(RoundedCornerShape(16.dp)).then(action)
            // The switch's layout box extends 2.33vp past its track; 11.67vp here leaves the 36vp
            // track 14vp from the edge (12vp row padding + `right_switch_padding_right` 2vp).
            .padding(start = 12.dp, end = if (trailing != null) 11.67.dp else 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) {
            leading()
            Spacer(Modifier.width(16.dp))
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
            HmText(
                title,
                style = HmTheme.typography.body.copy(fontWeight = FontWeight.Medium),
                color = colors.text,
            )
            if (subtitle != null) {
                HmText(
                    subtitle,
                    Modifier.padding(top = 2.dp),
                    style = HmTheme.typography.bodyM,
                    color = colors.secondaryText,
                )
            }
        }
        if (value != null) {
            HmText(value, Modifier.padding(start = 8.dp), style = HmTheme.typography.bodyM, color = colors.secondaryText, maxLines = 1)
        }
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        }
        if (arrow ?: (trailing == null && onClick != null)) {
            Box(Modifier.padding(start = 4.dp).size(12.dp, 24.dp).wrapContentSize(unbounded = true)) {
                HmIcon(HmIcon.Chevron, null, tint = colors.arrow, size = 24.dp)
            }
        }
    }
}
