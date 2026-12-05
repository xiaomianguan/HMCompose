package hmcompose.example

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import hmcompose.HmSegmentButton
import hmcompose.HmSegmentStyle
import hmcompose.HmSubHeader
import hmcompose.HmTheme

/** Mirrors `example-arkui/.../Segments.ets`. */
@Composable
fun SegmentsScene() {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var capsule by rememberSaveable { mutableIntStateOf(1) }
    Column(
        Modifier.fillMaxSize().background(HmTheme.colors.background).windowInsetsPadding(WindowInsets.safeDrawing).padding(start = 16.dp, end = 16.dp, top = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        HmSubHeader("Connections")
        HmSubHeader("Display", action = "More", onAction = {})
        HmSegmentButton(listOf("Day", "Week", "Month"), tab, { tab = it })
        HmSegmentButton(listOf("One", "Two", "Three"), capsule, { capsule = it }, style = HmSegmentStyle.Capsule)
    }
}
