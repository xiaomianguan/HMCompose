package hmcompose

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.unit.IntOffset
import kotlinx.coroutines.launch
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

/**
 * ArkUI `Tabs` with `SubTabBarStyle` tabs: equal-width text tabs with a sliding underline. Measured
 * on HarmonyOS 7, switching tabs moves the underline (and the content, see the pager overload) over ArkUI's
 * default 300ms `animationDuration` on a friction-like curve.
 */
@Composable
fun HmTabBar(
    labels: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = HmTheme.colors.surface,
) {
    val position = remember { Animatable(selectedIndex.toFloat()) }
    LaunchedEffect(selectedIndex) { position.animateTo(selectedIndex.toFloat(), TabSwitchSpec) }
    TabBarLayout(labels, { position.value }, selectedIndex, onSelect, modifier, containerColor)
}

/**
 * [HmTabBar] driven by a pager, as ArkUI `Tabs` is: the underline follows the content while it is
 * swiped, and tapping a tab scrolls the content there with the same 300ms curve. Show the pages
 * with [HmTabContent].
 */
@Composable
fun HmTabBar(
    labels: List<String>,
    pagerState: PagerState,
    modifier: Modifier = Modifier,
    containerColor: Color = HmTheme.colors.surface,
) {
    val scope = rememberCoroutineScope()
    TabBarLayout(
        labels,
        { pagerState.currentPage + pagerState.currentPageOffsetFraction },
        // The label switches color at the halfway point, like the selected tab.
        pagerState.currentPage,
        { index -> scope.launch { pagerState.animateScrollToPage(index, animationSpec = TabSwitchSpec) } },
        modifier,
        containerColor,
    )
}

/** The swipeable content of ArkUI `Tabs`, paired with the pager overload of [HmTabBar]. */
@Composable
fun HmTabContent(
    pagerState: PagerState,
    modifier: Modifier = Modifier,
    content: @Composable (page: Int) -> Unit,
) {
    HorizontalPager(pagerState, modifier, flingBehavior = swiperFlingBehavior(pagerState)) { page -> content(page) }
}

/**
 * Tabs' default 300ms `animationDuration`. The measured curve (HarmonyOS 7, adjacent and two-tab
 * switches) fits cubic-bezier(0.15, 0, 0.1, 1) to rms 0.004, a little quicker off the mark than
 * `Curves.FRICTION`.
 */
private val TabSwitchSpec = tween<Float>(300, easing = CubicBezierEasing(0.15f, 0f, 0.1f, 1f))

@Composable
private fun TabBarLayout(
    labels: List<String>,
    position: () -> Float,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier,
    containerColor: Color,
) {
    if (labels.isEmpty()) return
    val colors = HmTheme.colors
    BoxWithConstraints(modifier.fillMaxWidth().background(containerColor)) {
        val tabWidth = maxWidth / labels.size
        Row(Modifier.fillMaxWidth().selectableGroup()) {
            labels.forEachIndexed { index, label ->
                val selected = index == selectedIndex
                val ink by animateColorAsState(if (selected) colors.link else colors.secondaryText, tween(150))
                // ArkUI SubTabBarStyle: 56vp tall, 17vp above the 16fp label (`subtab_top_padding`),
                // 8vp horizontal padding.
                Box(
                    Modifier.weight(1f).height(56.dp)
                        .selectable(selected, role = Role.Tab, onClick = { onSelect(index) })
                        // 17vp padding plus ArkUI's taller text line box: the label's cap top lands 22.3vp down.
                        .padding(start = 8.dp, end = 8.dp, top = 19.33.dp),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    HmText(label, color = ink, maxLines = 1)
                }
            }
        }
        if (selectedIndex in labels.indices) {
            val underline = minOf(tabWidth, 52.dp)
            Box(
                // `subtab_indicator_gap` 8vp below the label: measured 45.67vp from the top on HarmonyOS 7.
                Modifier.align(Alignment.TopStart)
                    .offset { IntOffset(((tabWidth * position().coerceIn(0f, labels.lastIndex.toFloat())) + (tabWidth - underline) / 2).roundToPx(), 45.67.dp.roundToPx()) }
                    .width(underline).height(2.dp).background(colors.brand, CircleShape),
            )
        }
    }
}

data class HmNavigationItem(val label: String, val icon: HmIcon)
