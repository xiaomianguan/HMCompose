package hmcompose.example

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import hmcompose.*

/** Mirrors `example-arkui/.../HdsTab.ets`: bottom tabs over vertical stripes (10.8px, or 60px when [wide]). */
@Composable
fun HdsTabScene(wide: Boolean = false) {
    var tab by remember { mutableIntStateOf(0) }
    val items = listOf(HmNavigationItem("Home", HmIcon.Home), HmNavigationItem("Favorites", HmIcon.Favorites), HmNavigationItem("Profile", HmIcon.Profile))
    HmBottomTabs(items, tab, { tab = it }) {
        Box(Modifier.fillMaxSize().drawBehind {
            val period = if (wide) 120f else 10.8f
            var x = 0f
            while (x < size.width) {
                drawRect(Color.Black, Offset(x, 0f), Size(period / 2, size.height))
                drawRect(Color.White, Offset(x + period / 2, 0f), Size(period / 2, size.height))
                x += period
            }
        })
    }
}
