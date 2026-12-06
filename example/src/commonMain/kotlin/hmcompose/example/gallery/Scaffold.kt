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
import hmcompose.HmTitleBarMenu
import hmcompose.HmTitleMode
import hmcompose.rememberHmTitleBarState

/** A tab page: a Full title bar over a scrolling column, padded for the floating tab bar. */
@Composable
internal fun TabPage(
    title: String,
    padding: PaddingValues,
    menus: List<HmTitleBarMenu> = emptyList(),
    content: LazyListScope.() -> Unit,
) {
    // Tab pages use ArkUI's default Free title: large, collapsing into the top row as the list scrolls.
    val state = rememberHmTitleBarState()
    PageColumn {
        HmTitleBar(title, mode = HmTitleMode.Free, menus = menus, state = state)
        PageList(PaddingValues(start = 16.dp, end = 16.dp, bottom = padding.calculateBottomPadding() + 24.dp), content,
            Modifier.nestedScroll(state.nestedScrollConnection))
    }
}

/** A pushed page: a Mini title bar with a back button. */
@Composable
internal fun SubPage(title: String, content: LazyListScope.() -> Unit) {
    val navigator = LocalNavigator.current
    PageColumn {
        HmTitleBar(title, mode = HmTitleMode.Mini, onBack = navigator::pop)
        // Edge to edge: the list runs under the system navigation bar and pads its end above it.
        val navBar = with(LocalDensity.current) { WindowInsets.safeDrawing.getBottom(this).toDp() }
        PageList(PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp + navBar), content)
    }
}

@Composable
private fun PageColumn(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize().background(HmTheme.colors.background), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier.widthIn(max = 720.dp).fillMaxWidth().fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)),
        ) { content() }
    }
}

@Composable
private fun PageList(padding: PaddingValues, content: LazyListScope.() -> Unit, modifier: Modifier = Modifier) {
    val state = rememberLazyListState()
    LazyColumn(
        // Content is clipped at the title bar, as with ArkUI Navigation; ArkUI lists show a scroll bar by default.
        modifier.fillMaxSize().graphicsLayer { clip = true }.hmScrollbar(state),
        state = state,
        flingBehavior = HmScrollDefaults.flingBehavior(),
        contentPadding = padding,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content,
    )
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
