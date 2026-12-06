package hmcompose.example

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import hmcompose.HmGlassDefaults
import hmcompose.HmBottomTabs
import hmcompose.HmIcon
import hmcompose.HmListGroup
import hmcompose.HmListItem
import hmcompose.HmNavigationItem
import hmcompose.HmScrollDefaults
import hmcompose.HmSwitch
import hmcompose.HmTheme
import hmcompose.HmTitleBar
import hmcompose.HmTitleBarMenu
import hmcompose.HmTitleMode

/**
 * Full-screen benchmark matching `example-arkui/.../AppShell.ets`: a Full-mode title bar with
 * menu buttons, grouped settings rows and the floating glass bottom tab bar.
 */
@Composable
fun AppShell(tabCount: Int = 3, modifier: Modifier = Modifier, mini: Boolean = false) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val items = (shellTabs + listOf(
        HmNavigationItem("Messages", HmIcon.Bell),
        HmNavigationItem("Me", HmIcon.Settings),
    )).take(tabCount)
    // The window background (white, or black in dark mode, on HarmonyOS) shows in the system bar areas.
    HmBottomTabs(items, tab, { tab = it }, modifier.fillMaxSize().background(if (HmTheme.dark) Color.Black else Color.White), edgeToEdge = false, material = HmGlassDefaults.regular()) { padding ->
        SettingsPage(listOf("Settings", "Favorites", "Profile", "Messages", "Me")[tab], padding, mini)
    }
}

@Composable
private fun SettingsPage(title: String, padding: PaddingValues, mini: Boolean, state: LazyListState = rememberLazyListState()) {
    var wifi by rememberSaveable { mutableStateOf(true) }
    var bluetooth by rememberSaveable { mutableStateOf(false) }
    Column(
        Modifier.fillMaxSize().background(HmTheme.colors.background)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top)),
    ) {
        HmTitleBar(
            title,
            mode = if (mini) HmTitleMode.Mini else HmTitleMode.Full,
            menus = listOf(
                HmTitleBarMenu(HmIcon.Search, "Search") {},
                HmTitleBarMenu(HmIcon.More, "More") {},
            ),
        )
        LazyColumn(
            // Content is clipped at the title bar, as with ArkUI Navigation.
            Modifier.fillMaxSize().graphicsLayer { clip = true },
            state = state,
            flingBehavior = HmScrollDefaults.flingBehavior(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = padding.calculateBottomPadding() + 30.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                HmListGroup {
                    HmListItem("WLAN", trailing = { HmSwitch(wifi, { wifi = it }) })
                    HmListItem("Bluetooth", trailing = { HmSwitch(bluetooth, { bluetooth = it }) })
                    HmListItem("Mobile network", value = "On", onClick = {})
                }
            }
            item {
                HmListGroup {
                    HmListItem("Display & brightness", onClick = {})
                    HmListItem("Sounds & vibration", onClick = {})
                    HmListItem("Notifications", value = "3", onClick = {})
                    HmListItem("Storage", value = "64 GB", onClick = {})
                    HmListItem("Battery", value = "82%", onClick = {})
                }
            }
            item {
                HmListGroup {
                    HmListItem("Apps", onClick = {})
                    HmListItem("Security", onClick = {})
                    HmListItem("Privacy", onClick = {})
                    HmListItem("About phone", onClick = {})
                }
            }
        }
    }
}
