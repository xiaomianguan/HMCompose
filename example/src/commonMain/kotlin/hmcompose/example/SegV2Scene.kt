package hmcompose.example

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import hmcompose.*

/** Mirrors `example-arkui/.../SegV2.ets`: tab and capsule segment buttons. */
@Composable
fun SegV2Scene() {
    var tab by remember { mutableIntStateOf(0) }
    var capsule by remember { mutableIntStateOf(1) }
    Column(
        Modifier.fillMaxSize().background(HmTheme.colors.background).windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(start = 16.dp, end = 16.dp, top = 16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        HmSegmentButton(listOf("Day", "Week", "Month"), tab, { tab = it }, Modifier.fillMaxWidth())
        HmSegmentButton(listOf("List", "Grid", "Map"), capsule, { capsule = it }, Modifier.fillMaxWidth(), style = HmSegmentStyle.Capsule)
    }
}
