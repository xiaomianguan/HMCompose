package hmcompose.example

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import hmcompose.*

/** Mirrors `example-arkui/.../Toggles.ets`: Switch, Checkbox, two Radios, and sub-tab Tabs over solid pages. */
@Composable
fun TogglesScene() {
    var on by remember { mutableStateOf(false) }
    var checked by remember { mutableStateOf(false) }
    var radio by remember { mutableIntStateOf(0) }
    val colors = listOf(Color(0xFFE84026), Color(0xFF41BA41), Color(0xFF0A59F7))
    val pager = rememberPagerState { 3 }
    Column(
        Modifier.fillMaxSize().background(HmTheme.colors.background).windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(start = 16.dp, end = 16.dp, top = 16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Row(Modifier.fillMaxWidth().height(48.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            HmSwitch(on, { on = it })
            Box(Modifier.padding(start = SwitchGap)) { HmCheckbox(checked, { checked = it }) }
            Box(Modifier.padding(start = RadioGap)) { HmRadioButton(radio == 0, { radio = 0 }) }
            Box(Modifier.padding(start = RadioGap)) { HmRadioButton(radio == 1, { radio = 1 }) }
        }
        Column(Modifier.height(360.dp)) {
            HmTabBar(listOf("Recent", "Saved", "Shared"), pager, containerColor = HmTheme.colors.background)
            HmTabContent(pager, Modifier.fillMaxSize()) { page -> Box(Modifier.fillMaxSize().background(colors[page])) }
        }
    }
}

private val SwitchGap = 40.dp
private val RadioGap = 40.dp
