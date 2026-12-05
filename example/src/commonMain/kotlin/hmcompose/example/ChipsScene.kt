package hmcompose.example

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import hmcompose.HmChip
import hmcompose.HmChipSize
import hmcompose.HmProgressButton
import hmcompose.HmTheme

/** Mirrors `example-arkui/.../Chips.ets`. */
@Composable
fun ChipsScene() {
    Column(
        Modifier.fillMaxSize().background(HmTheme.colors.background).windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(start = 16.dp, end = 16.dp, top = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HmChip("Normal", onClose = {})
            HmChip("Selected", selected = true, onClose = {})
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HmChip("Small", size = HmChipSize.Small, onClose = {})
            HmChip("Selected", selected = true, size = HmChipSize.Small, onClose = {})
        }
        HmProgressButton(0f, "Download")
        HmProgressButton(40f, "40%")
        HmProgressButton(100f, "Open")
    }
}
