package hmcompose.example

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import hmcompose.HmLoadingProgress
import hmcompose.HmTheme

/** Mirrors `example-arkui/.../Spinner.ets`. */
@Composable
fun SpinnerScene() {
    Column(
        Modifier.fillMaxSize().background(HmTheme.colors.background).windowInsetsPadding(WindowInsets.safeDrawing).padding(top = 40.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        HmLoadingProgress(size = 160.dp)
        Row(horizontalArrangement = Arrangement.spacedBy(24.dp), verticalAlignment = Alignment.CenterVertically) {
            HmLoadingProgress(size = 32.dp)
            HmLoadingProgress(size = 48.dp)
            HmLoadingProgress(size = 76.dp)
        }
    }
}
