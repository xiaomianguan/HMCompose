package hmcompose.example

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import hmcompose.HmAlphabetIndexer
import hmcompose.HmButton
import hmcompose.HmPopupPlacement
import hmcompose.HmPopupTip
import hmcompose.HmTheme

/** Mirrors `example-arkui/.../Popups.ets`. */
@Composable
fun PopupsScene() {
    var show by remember { mutableStateOf(false) }
    var showTop by remember { mutableStateOf(false) }
    var selected by remember { mutableIntStateOf(3) }
    LaunchedEffect(Unit) {
        val start = withFrameMillis { it }
        while (withFrameMillis { it } - start < 300) Unit
        show = true
        showTop = true
    }
    val letters = listOf("#") + ('A'..'Z').map { it.toString() }
    Row(
        Modifier.fillMaxSize().background(HmTheme.colors.background).windowInsetsPadding(WindowInsets.safeDrawing),
        verticalAlignment = Alignment.Top,
    ) {
        Column(
            Modifier.weight(1f).padding(top = 120.dp),
            verticalArrangement = Arrangement.spacedBy(120.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box {
                HmButton("Below", { show = !show })
                HmPopupTip(show, "Tap here to add a widget", { })
            }
            Box {
                HmButton("Above", {})
                HmPopupTip(showTop, "Tip above", { showTop = false }, placement = HmPopupPlacement.Top)
            }
        }
        HmAlphabetIndexer(letters, selected, { selected = it }, Modifier.fillMaxHeight(0.8f), usingPopup = true)
    }
}
