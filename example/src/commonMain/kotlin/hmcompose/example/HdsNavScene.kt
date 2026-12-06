package hmcompose.example

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import hmcompose.*

/**
 * Mirrors `example-arkui/.../HdsNav.ets` (variants `settings` and `wide`): a Mini title bar over vertical
 * black/white stripes (10.8px, or 60px when [wide]) with the gradient-blur scroll effect.
 */
@Composable
fun HdsNavScene(wide: Boolean = false) {
    HmPageScaffold(
        titleBar = { HmTitleBar("Settings", mode = HmTitleMode.Mini, menus = listOf(HmTitleBarMenu(HmIcon.Search, "Search") {})) },
    ) { padding ->
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState(), flingBehavior = HmScrollDefaults.flingBehavior())) {
            Box(Modifier.padding(padding).fillMaxWidth().height(3000.dp).drawBehind {
                val period = if (wide) 120f else 10.8f
                var x = 0f
                while (x < size.width) {
                    drawRect(Color.Black, topLeft = androidx.compose.ui.geometry.Offset(x, 0f), size = androidx.compose.ui.geometry.Size(period / 2, size.height))
                    drawRect(Color.White, topLeft = androidx.compose.ui.geometry.Offset(x + period / 2, 0f), size = androidx.compose.ui.geometry.Size(period / 2, size.height))
                    x += period
                }
            })
        }
    }
}
