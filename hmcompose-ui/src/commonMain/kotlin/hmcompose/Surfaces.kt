package hmcompose

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HmCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier.clip(RoundedCornerShape(20.dp)).background(HmTheme.colors.listCard),
        content = content,
    )
}

@Composable
fun HmDivider(modifier: Modifier = Modifier) {
    // ArkUI `Divider` renders as a 1px hairline in `comp_divider` (#33000000) on HarmonyOS 7.
    val hairline = with(LocalDensity.current) { 1f.toDp() }
    Box(modifier.fillMaxWidth().height(hairline).background(HmTheme.colors.divider))
}

/**
 * ArkUI `Badge` around [content] at the top end: a count badge sits 2vp past the end edge and 2vp above
 * the top (its start edge 14vp inside the end); a dot (`value` empty) sits flush in the corner. A count
 * over [maxCount] shows as "[maxCount]+"; a count of 0 hides the badge.
 */
@Composable
fun HmBadgedBox(count: Int, modifier: Modifier = Modifier, maxCount: Int = 99, content: @Composable () -> Unit) {
    HmBadgedBox(if (count <= 0) null else if (count > maxCount) "$maxCount+" else count.toString(), modifier, count > 0, content)
}

/** [HmBadgedBox] with a text [value]; an empty value draws the 6vp dot, `null` hides the badge. */
@Composable
fun HmBadgedBox(value: String?, modifier: Modifier = Modifier, visible: Boolean = value != null, content: @Composable () -> Unit) {
    Layout(
        content = {
            Box { content() }
            if (visible) HmBadge(value)
        },
        modifier = modifier,
    ) { measurables, constraints ->
        val child = measurables[0].measure(constraints)
        val badge = measurables.getOrNull(1)?.measure(Constraints())
        layout(child.width, child.height) {
            child.place(0, 0)
            if (badge != null) {
                val dot = value.isNullOrEmpty()
                val x = if (dot) child.width - badge.width else child.width - 16.dp.roundToPx() + 2.dp.roundToPx()
                val y = if (dot) 0 else -2.dp.roundToPx()
                badge.placeRelative(x, y)
            }
        }
    }
}

@Composable
fun HmBadge(text: String?, modifier: Modifier = Modifier) {
    val badge = modifier.clip(CircleShape).background(if (HmTheme.dark) Color(0xFFD94838) else Color(0xFFE84026))
    if (text.isNullOrEmpty()) {
        Box(badge.size(6.dp))
    } else {
        Box(badge.defaultMinSize(minWidth = 16.dp, minHeight = 16.dp).padding(horizontal = 6.dp),
            contentAlignment = Alignment.Center,
        ) {
            HmText(
                text,
                color = if (HmTheme.dark) Color(0xFFE5E5E5) else Color.White,
                // Counts stay "99+" in RTL layouts, as on HarmonyOS.
                style = HmTheme.typography.caption.copy(fontSize = 10.sp, lineHeight = 14.sp, textDirection = TextDirection.Ltr),
                maxLines = 1,
            )
        }
    }
}
