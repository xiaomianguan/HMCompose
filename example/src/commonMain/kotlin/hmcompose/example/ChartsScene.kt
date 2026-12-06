package hmcompose.example

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import hmcompose.HmDataPanel
import hmcompose.HmDataPanelType
import hmcompose.HmGauge
import hmcompose.HmTheme

/** Mirrors `example-arkui/.../Charts.ets`; tap anywhere to switch values. */
@Composable
fun ChartsScene() {
    var alt by remember { mutableStateOf(false) }
    Column(
        Modifier.fillMaxSize().background(HmTheme.colors.background)
            .clickable(remember { MutableInteractionSource() }, indication = null) { alt = !alt }
            .windowInsetsPadding(WindowInsets.safeDrawing).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            HmGauge(if (alt) 20f else 60f, Modifier.size(140.dp))
            HmGauge(if (alt) 80f else 30f, Modifier.size(140.dp), colors = listOf(Color(0xFF007DFF)), strokeWidth = 12.dp)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            HmDataPanel(if (alt) listOf(10f, 30f, 25f) else listOf(30f, 20f, 10f), Modifier.size(140.dp))
            HmDataPanel(if (alt) listOf(80f) else listOf(50f), Modifier.size(140.dp))
        }
        HmDataPanel(if (alt) listOf(10f, 25f, 20f, 30f) else listOf(30f, 20f, 10f, 15f), Modifier.fillMaxWidth().height(10.dp), type = HmDataPanelType.Line)
    }
}
