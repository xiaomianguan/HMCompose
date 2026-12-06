package hmcompose

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.ScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private val Sharp = CubicBezierEasing(0.33f, 0f, 0.67f, 1f)

// ---------------------------------------------------------------------------------------------
// Scroll bar (ArkUI `scrollBar(BarState.Auto)`, the default for List and Scroll)
// ---------------------------------------------------------------------------------------------

/**
 * ArkUI's auto scroll bar: a 4vp thumb (`scroll_bar_normal_width`) 4vp from the end edge, in
 * `scrollbar_color_foreground` at 40%, at least 48vp long. Measured on HarmonyOS 7: it fades in over
 * ≈100ms when scrolling starts, stays 2s after scrolling stops, then fades out over ≈250ms.
 */
fun Modifier.hmScrollbar(state: LazyListState): Modifier = hmScrollbarImpl({ state.isScrollInProgress }, { state.canScrollForward || state.canScrollBackward }) { viewport ->
    val info = state.layoutInfo
    val visible = info.visibleItemsInfo
    if (visible.isEmpty() || info.totalItemsCount == 0) return@hmScrollbarImpl null
    val average = visible.sumOf { it.size }.toFloat() / visible.size + info.mainAxisItemSpacing
    val total = average * info.totalItemsCount + info.beforeContentPadding + info.afterContentPadding
    val offset = state.firstVisibleItemIndex * average - visible.first().offset.coerceAtMost(0).toFloat() +
        (if (visible.first().index == state.firstVisibleItemIndex) state.firstVisibleItemScrollOffset.toFloat() else 0f)
    if (total <= viewport) null else (offset / (total - viewport)).coerceIn(0f, 1f) to (viewport / total)
}

/** [hmScrollbar] for a `verticalScroll` [ScrollState]. */
fun Modifier.hmScrollbar(state: ScrollState): Modifier = hmScrollbarImpl({ state.isScrollInProgress }, { state.maxValue in 1 until Int.MAX_VALUE }) { viewport ->
    if (state.maxValue <= 0 || state.maxValue == Int.MAX_VALUE) null
    else (state.value.toFloat() / state.maxValue) to (viewport / (viewport + state.maxValue))
}

private fun Modifier.hmScrollbarImpl(
    scrolling: () -> Boolean,
    scrollable: () -> Boolean,
    position: (viewport: Float) -> Pair<Float, Float>?,
): Modifier = composed {
    val alpha = remember { Animatable(0f) }
    val dark = HmTheme.dark
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    LaunchedEffect(Unit) {
        var shown = false
        // collectLatest: scrolling again cancels a pending hold/fade-out.
        snapshotFlow { scrolling() }.collectLatest { active ->
            if (active) {
                shown = true
                alpha.animateTo(1f, tween(100, easing = Sharp))
            } else {
                // Measured: like ArkUI, a scrollable list flashes its bar (200ms fade-in) when it first appears.
                if (!shown) {
                    snapshotFlow { scrollable() }.first { it }
                    shown = true
                    // Natively the flash comes ≈600ms after the page appears, once its transition is
                    // over (which also keeps it from re-rendering a page mid-transition).
                    val start = withFrameMillis { it }
                    while (withFrameMillis { it } - start < 600) Unit
                    alpha.animateTo(1f, tween(200, easing = Sharp))
                }
                if (alpha.value > 0f) {
                    val start = withFrameMillis { it }
                    while (withFrameMillis { it } - start < 2000) Unit
                    alpha.animateTo(0f, tween(250, easing = Sharp))
                }
            }
        }
    }
    drawWithContent {
        drawContent()
        if (alpha.value <= 0f) return@drawWithContent
        val inset = 8.dp.toPx()
        val track = size.height - 2 * inset
        val (fraction, ratio) = position(size.height) ?: return@drawWithContent
        val thumb = (track * ratio).coerceAtLeast(48.dp.toPx()).coerceAtMost(track)
        val y = inset + (track - thumb) * fraction
        val width = 4.dp.toPx()
        val x = if (rtl) 4.dp.toPx() else size.width - 4.dp.toPx() - width
        val color = if (dark) Color.White else Color.Black
        drawRoundRect(color.copy(alpha = 0.4f * alpha.value), Offset(x, y), Size(width, thumb), CornerRadius(width / 2))
    }
}

// ---------------------------------------------------------------------------------------------
// Bottom toolbar (ArkUI advanced `ToolBar`)
// ---------------------------------------------------------------------------------------------

@Immutable
data class HmToolBarItem(val icon: HmIcon, val label: String, val onClick: () -> Unit, val enabled: Boolean = true)

/**
 * ArkUI advanced `ToolBar`, the bottom bar of editing screens: a 56vp bar under a 1px `comp_divider`,
 * up to five equal items with a 24vp icon over a 10fp label (`ohos_id_toolbar_*`), 24vp side padding;
 * disabled items at 40%. With more than five items the fifth becomes "More" and opens the rest in a menu.
 */
@Composable
fun HmToolBar(items: List<HmToolBarItem>, modifier: Modifier = Modifier) {
    val colors = HmTheme.colors
    val density = LocalDensity.current
    val shown = if (items.size > 5) items.take(4) else items
    val overflow = if (items.size > 5) items.drop(4) else emptyList()
    // Measured: the 1px divider overlays the top of the 56vp bar; icons start 10vp below it.
    Box(modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 24.dp)) {
            val cell: @Composable (HmToolBarItem) -> Unit = { item ->
                Column(
                    Modifier.weight(1f).fillMaxHeight()
                        .clickable(enabled = item.enabled, role = Role.Button, onClick = item.onClick)
                        .padding(top = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    val tint = colors.text.copy(alpha = colors.text.alpha * if (item.enabled) 1f else 0.4f)
                    HmIcon(item.icon, null, tint = tint)
                    HmText(
                        item.label,
                        Modifier.padding(top = 2.dp),
                        style = HmTheme.typography.caption.copy(fontSize = with(density) { 10.dp.toSp() }, fontWeight = FontWeight.Medium),
                        color = tint,
                        maxLines = 1,
                    )
                }
            }
            shown.forEach { cell(it) }
            if (overflow.isNotEmpty()) {
                Box(Modifier.weight(1f).fillMaxHeight()) {
                    var open by remember { mutableStateOf(false) }
                    Row(Modifier.fillMaxWidth()) { cell(HmToolBarItem(HmIcon.More, "More", { open = true })) }
                    HmDropdownMenu(open, { open = false }, overflow.map { HmMenuItem(it.label, it.onClick, it.enabled, it.icon) })
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(with(density) { 1f.toDp() }).background(colors.divider))
    }
}

// ---------------------------------------------------------------------------------------------
// Swipe actions (ArkUI `ListItem.swipeAction`)
// ---------------------------------------------------------------------------------------------

@Immutable
data class HmSwipeAction(val label: String, val onClick: () -> Unit, val color: Color? = null)

/**
 * ArkUI `ListItem.swipeAction({ end })`: swiping the item toward the start reveals 80vp action cells
 * attached to its end. Measured on HarmonyOS 7: the item follows the finger 1:1; on release it springs open
 * (to the actions' width) or closed, whichever is nearer, settling in ≈380ms. Actions default to the
 * `warning` color with white 16fp labels; tapping one closes the item.
 */
@Composable
fun HmSwipeActionItem(
    actions: List<HmSwipeAction>,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val cell = with(density) { 80.dp.toPx() }
    val open = cell * actions.size
    val offset = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val sign = if (rtl) -1f else 1f
    val dark = HmTheme.dark
    val settle = spring<Float>(dampingRatio = 1f, stiffness = 320f)
    val drag = rememberDraggableState { delta -> scope.launch { offset.snapTo((offset.value - delta * sign).coerceAtLeast(0f)) } }
    Layout(
        content = {
            Box { content() }
            Row {
                actions.forEach { action ->
                    Box(
                        Modifier.width(80.dp).fillMaxHeight()
                            .background(action.color ?: if (dark) Color(0xFFD94838) else Color(0xFFE84026))
                            .clickable(role = Role.Button) {
                                action.onClick()
                                scope.launch { offset.animateTo(0f, settle) }
                            },
                        contentAlignment = Alignment.Center,
                    ) { HmText(action.label, color = Color.White) }
                }
            }
        },
        modifier = modifier.clipToBounds().draggable(
            drag, Orientation.Horizontal,
            onDragStopped = { offset.animateTo(if (offset.value > open / 2) open else 0f, settle) },
        ),
    ) { measurables, constraints ->
        val item = measurables[0].measure(constraints)
        val row = measurables[1].measure(Constraints.fixed(open.roundToInt(), item.height))
        layout(item.width, item.height) {
            val shift = offset.value.roundToInt()
            item.placeRelative(-shift, 0)
            row.placeRelative(item.width - shift, 0)
        }
    }
}
