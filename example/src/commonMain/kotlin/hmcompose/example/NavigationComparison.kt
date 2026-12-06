package hmcompose.example

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import hmcompose.HmFloatingTabBar
import hmcompose.HmIcon
import hmcompose.HmNavigationItem
import hmcompose.HmTabBar
import hmcompose.HmText
import hmcompose.HmTheme
import hmcompose.HmTitleBar
import hmcompose.HmTitleMode
import hmcompose.hmBackdrop
import hmcompose.rememberHmBackdrop

internal val shellTabs = listOf(
    HmNavigationItem("Home", HmIcon.Home),
    HmNavigationItem("Favorites", HmIcon.Favorites),
    HmNavigationItem("Profile", HmIcon.Profile),
)

/** Mirrors the "Navigation" section of the native ArkUI catalog. */
@Composable
internal fun NavigationComparison() {
    var category by rememberSaveable { mutableIntStateOf(0) }
    var destination by rememberSaveable { mutableIntStateOf(0) }
    val sections = listOf("Recent", "Saved")
    val landscape = Brush.horizontalGradient(listOf(Color(0xFFA9C6FF), Color(0xFFE6C7F5), Color(0xFFA4DFD6)))
    // Two children of the catalog column on the native side (Navigation 112vp, then Tabs), 12vp apart.
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.fillMaxWidth().height(112.dp)) {
            HmTitleBar("Library", mode = HmTitleMode.Mini)
            HmTabBar(sections, category, { category = it }, containerColor = HmTheme.colors.background)
        }
        Box(Modifier.fillMaxWidth().height(170.dp)) {
            val backdrop = rememberHmBackdrop()
            Box(Modifier.fillMaxSize().hmBackdrop(backdrop).background(landscape), contentAlignment = Alignment.TopCenter) {
                HmText(
                    "${shellTabs[destination].label} · ${sections[category]}",
                    Modifier.padding(top = 28.dp),
                    color = Color(0xE5000000),
                )
            }
            HmFloatingTabBar(
                shellTabs, destination, { destination = it },
                Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp),
                backdrop = backdrop,
            )
        }
    }
}
