package hmcompose.example.gallery

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.runtime.key
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.graphics.Color
import hmcompose.HmBottomTabs
import hmcompose.HmIcon
import hmcompose.HmIconPresets
import hmcompose.HmNavHost
import hmcompose.HmNavigationItem
import hmcompose.HmTheme
import hmcompose.HmToastHost
import hmcompose.HmToastState
import hmcompose.rememberHmToastState

/** Pages that can be pushed above the tab pages. */
enum class Route(val title: String) {
    Inbox("Inbox"),
    EditProfile("Edit profile"),
    Refresh("Pull to refresh"),
    PatternLock("Pattern lock"),
    Contacts("Alphabet indexer"),
    TextStyles("Text styles"),
    Charts("Charts"),
    About("About"),
}

/** Back stack of the sample app. Platforms forward their system back gesture to [pop]. */
@Stable
class SampleNavigator {
    internal val stack = mutableStateListOf<Route>()
    val canPop: Boolean get() = stack.isNotEmpty()
    fun push(route: Route) { stack.add(route) }
    fun pop() { if (stack.isNotEmpty()) stack.removeAt(stack.lastIndex) }
}

@Composable
fun rememberSampleNavigator(): SampleNavigator = remember { SampleNavigator() }

/** App-wide settings shared by the pages. */
@Stable
class SampleSettings(colorMode: Int, iconPack: Int) {
    /** 0 = follow the system, 1 = light, 2 = dark. */
    var colorMode by androidx.compose.runtime.mutableIntStateOf(colorMode)
    /** 0 = HarmonyOS Symbol, 1 = Solar, 2 = MingCute. */
    var iconPack by androidx.compose.runtime.mutableIntStateOf(iconPack)
}

internal val LocalNavigator = staticCompositionLocalOf<SampleNavigator> { error("No navigator") }
internal val LocalSettings = staticCompositionLocalOf<SampleSettings> { error("No settings") }
internal val LocalToast = staticCompositionLocalOf<HmToastState> { error("No toast state") }

internal val TabItems = listOf(
    HmNavigationItem("Home", HmIcon.Home),
    HmNavigationItem("Icons", HmIcon.Favorites),
    HmNavigationItem("Colors", HmIcon.Palette),
    HmNavigationItem("Settings", HmIcon.Settings),
)

/** Back-stack key of the tab pages below every pushed route. */
private const val RootEntry = "root"

/**
 * The HMCompose sample app, laid out like the miuix sample: a floating glass tab bar over four pages
 * (components, icons, colors, settings), each with a large title, and pages pushed on top of them.
 */
@Composable
fun SampleApp(
    navigator: SampleNavigator = rememberSampleNavigator(),
    initialTab: Int = 0,
    initialColorMode: Int = 0,
    onDarkChange: (Boolean) -> Unit = {},
) {
    val settings = remember { SampleSettings(initialColorMode, 0) }
    val dark = when (settings.colorMode) { 1 -> false; 2 -> true; else -> isSystemInDarkTheme() }
    SideEffect { onDarkChange(dark) }
    val icons = listOf(HmIconPresets.Harmony, HmIconPresets.Solar, HmIconPresets.MingCute)[settings.iconPack]
    val toast = rememberHmToastState()
    HmTheme(dark = dark, icons = icons) {
        CompositionLocalProvider(LocalNavigator provides navigator, LocalSettings provides settings, LocalToast provides toast) {
            val holder = rememberSaveableStateHolder()
            val visited = remember { mutableStateListOf<Int>() }
            var tab by rememberSaveable { mutableIntStateOf(initialTab) }
            // HarmonyOS page transitions, back handling, and per-page saved state.
            HmNavHost(listOf<Any>(RootEntry) + navigator.stack, onBack = navigator::pop) { entry ->
                // Each page keeps an opaque background so the sliding pages never show through.
                Box(Modifier.fillMaxSize().background(HmTheme.colors.background)) {
                    if (entry == RootEntry) {
                        HmBottomTabs(TabItems, tab, { tab = it }) { padding ->
                            // Like ArkUI Tabs, a page stays composed once visited; only the selected one is
                            // measured and placed. Rebuilding a page on every switch cost a 60–100ms frame.
                            if (tab !in visited) visited += tab
                            Layout(content = {
                                visited.forEach { page ->
                                    // One Box per page, so each page is exactly one measurable.
                                    key(page) { Box {
                                        holder.SaveableStateProvider(page) {
                                            when (page) {
                                                0 -> HomePage(padding)
                                                1 -> IconsPage(padding)
                                                2 -> ColorsPage(padding)
                                                else -> SettingsPage(padding)
                                            }
                                        }
                                    } }
                                }
                            }) { measurables, constraints ->
                                val placeable = measurables[visited.indexOf(tab)].measure(constraints)
                                layout(placeable.width, placeable.height) { placeable.place(0, 0) }
                            }
                        }
                    } else {
                        RoutePage(entry as Route)
                    }
                }
            }
            HmToastHost(toast)
        }
    }
}

@Composable
private fun RoutePage(route: Route) {
    when (route) {
        Route.Inbox -> InboxPage()
        Route.EditProfile -> EditProfilePage()
        Route.Refresh -> RefreshPage()
        Route.PatternLock -> PatternLockPage()
        Route.Contacts -> ContactsPage()
        Route.TextStyles -> TextStylesPage()
        Route.Charts -> ChartsPage()
        Route.About -> AboutPage()
    }
}
