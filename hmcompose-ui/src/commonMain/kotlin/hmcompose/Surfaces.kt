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

@Composable
fun HmBadge(text: String?, modifier: Modifier = Modifier) {
    val badge = modifier.clip(CircleShape).background(HmTheme.colors.danger)
    if (text.isNullOrEmpty()) {
        Box(badge.size(6.dp))
    } else {
        Box(badge.defaultMinSize(minWidth = 16.dp, minHeight = 16.dp).padding(horizontal = 6.dp),
            contentAlignment = Alignment.Center,
        ) {
            HmText(
                text,
                color = HmTheme.colors.thumb,
                style = HmTheme.typography.caption.copy(fontSize = 10.sp, lineHeight = 14.sp),
                maxLines = 1,
            )
        }
    }
}
