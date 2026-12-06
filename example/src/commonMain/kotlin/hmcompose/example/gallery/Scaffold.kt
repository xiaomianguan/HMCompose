package hmcompose.example.gallery

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.foundation.lazy.rememberLazyListState
import hmcompose.hmScrollbar
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import hmcompose.HmScrollDefaults
import hmcompose.HmSubHeader
import hmcompose.HmTheme
import hmcompose.HmTitleBar
import hmcompose.HmPageScaffold
import hmcompose.HmTitleBarMenu
import hmcompose.HmTitleMode
import hmcompose.rememberHmTitleBarState

/**
 * A tab page as in first-party HarmonyOS apps (Settings, Gallery): a single-row 26fp title layered over
 * the list, which scrolls underneath with HDS's progressive-blur scroll effect.
 */
@Composable
internal fun TabPage(
    title: String,
    padding: PaddingValues,
    menus: List<HmTitleBarMenu> = emptyList(),
    content: LazyListScope.() -> Unit,
) {
    HmPageScaffold(titleBar = { HmTitleBar(title, mode = HmTitleMode.Mini, menus = menus) }) { top ->
        PageList(PaddingValues(start = 16.dp, end = 16.dp, top = top.calculateTopPadding(), bottom = padding.calculateBottomPadding() + 24.dp), content)
    }
}

/** A pushed page: a 20fp title beside the back chevron, over the list, as in HdsNavDestination pages. */
@Composable
internal fun SubPage(title: String, content: LazyListScope.() -> Unit) {
    val navigator = LocalNavigator.current
    HmPageScaffold(titleBar = { HmTitleBar(title, mode = HmTitleMode.Mini, onBack = navigator::pop) }) { top ->
        // Edge to edge: the list runs under the system navigation bar and pads its end above it.
        val navBar = with(LocalDensity.current) { WindowInsets.safeDrawing.getBottom(this).toDp() }
        PageList(PaddingValues(start = 16.dp, end = 16.dp, top = top.calculateTopPadding(), bottom = 24.dp + navBar), content)
    }
}

@Composable
private fun PageList(padding: PaddingValues, content: LazyListScope.() -> Unit, modifier: Modifier = Modifier) {
    val state = rememberLazyListState()
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            // ArkUI lists show a scroll bar by default.
            modifier.widthIn(max = 720.dp).fillMaxSize().hmScrollbar(state),
            state = state,
            flingBehavior = HmScrollDefaults.flingBehavior(),
            contentPadding = padding,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content,
        )
    }
}

/** A titled group of items, like the sections of the miuix sample. */
internal fun LazyListScope.section(title: String, content: @Composable () -> Unit) {
    item(key = title) {
        Column {
            HmSubHeader(title)
            content()
        }
    }
}

/** Padding for free-standing content inside a list card. */
internal val CardPadding = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
