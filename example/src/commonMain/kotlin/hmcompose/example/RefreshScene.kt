package hmcompose.example

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import hmcompose.HmRefresh
import hmcompose.HmScrollDefaults
import hmcompose.HmText
import hmcompose.HmTheme

/** Mirrors `example-arkui/.../RefreshList.ets`: 40 colored rows; refreshing lasts 1.5s. */
@Composable
fun RefreshScene() {
    var refreshing by remember { mutableStateOf(false) }
    LaunchedEffect(refreshing) {
        if (refreshing) {
            // Wait on the frame clock so headless recordings (virtual time) see the full 1.5s.
            val start = withFrameMillis { it }
            while (withFrameMillis { it } - start < 1500) Unit
            refreshing = false
        }
    }
    HmRefresh(
        refreshing = refreshing,
        onRefresh = { refreshing = true },
        modifier = Modifier.fillMaxSize().background(HmTheme.colors.background).windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        LazyColumn(Modifier.fillMaxSize(), flingBehavior = HmScrollDefaults.flingBehavior()) {
            items(40) { i ->
                Box(Modifier.fillMaxWidth().height(56.dp).background(Color(i * 3, 120, 200)), contentAlignment = Alignment.Center) { // ArkUI ListItem centers its child.
                    HmText("Row $i", Modifier.padding(start = 16.dp))
                }
            }
        }
    }
}
