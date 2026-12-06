package hmcompose.example

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import hmcompose.HmHyperlink
import hmcompose.HmMarquee
import hmcompose.HmPatternLock
import hmcompose.HmSlider
import hmcompose.HmSliderStyle
import hmcompose.HmTheme

/** Mirrors `example-arkui/.../Misc.ets`. */
@Composable
fun MiscScene() {
    var steps by remember { mutableFloatStateOf(0.4f) }
    var inset by remember { mutableFloatStateOf(0.6f) }
    Column(
        Modifier.fillMaxSize().background(HmTheme.colors.background).windowInsetsPadding(WindowInsets.safeDrawing).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        HmHyperlink("Example link", {})
        HmMarquee("A long marquee text that keeps scrolling across", Modifier.width(200.dp))
        HmSlider(steps, { steps = it }, Modifier.fillMaxWidth(), steps = 5, showSteps = true)
        HmSlider(inset, { inset = it }, Modifier.fillMaxWidth(), style = HmSliderStyle.InSet)
        HmPatternLock(sideLength = 240.dp)
    }
}
