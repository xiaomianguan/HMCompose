package hmcompose.example.gallery

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.fadeOut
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
import androidx.compose.ui.graphics.Color
import hmcompose.HmBottomTabs
import hmcompose.HmIcon
import hmcompose.HmIconPresets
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

/** ArkUI `Curves.FRICTION`, used by Navigation page transitions. */
private val Friction = CubicBezierEasing(0.2f, 0f, 0.2f, 1f)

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
            var tab by rememberSaveable { mutableIntStateOf(initialTab) }
            AnimatedContent(
                targetState = navigator.stack.size to navigator.stack.lastOrNull(),
                transitionSpec = {
                    if (targetState.first > initialState.first) {
                        slideInHorizontally(tween(400, easing = Friction)) { it } togetherWith
                            slideOutHorizontally(tween(400, easing = Friction)) { -it / 3 }
                    } else {
                        slideInHorizontally(tween(400, easing = Friction)) { -it / 3 } togetherWith
                            (slideOutHorizontally(tween(400, easing = Friction)) { it } + fadeOut(tween(400)))
                    }
                },
                label = "Navigation",
            ) { (_, route) ->
                // Each page keeps an opaque background so the sliding pages never show through.
                Box(Modifier.fillMaxSize().background(HmTheme.colors.background)) {
                    if (route == null) {
                        HmBottomTabs(TabItems, tab, { tab = it }) { padding ->
                            holder.SaveableStateProvider(tab) {
                                when (tab) {
                                    0 -> HomePage(padding)
                                    1 -> IconsPage(padding)
                                    2 -> ColorsPage(padding)
                                    else -> SettingsPage(padding)
                                }
                            }
                        }
                    } else {
                        holder.SaveableStateProvider(route.name) { RoutePage(route) }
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
