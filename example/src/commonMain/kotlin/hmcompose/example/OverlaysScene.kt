package hmcompose.example

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import hmcompose.HmAlertDialog
import hmcompose.HmBottomSheet
import hmcompose.HmDialogButton
import hmcompose.HmText
import hmcompose.HmTheme
import hmcompose.HmToastHost
import hmcompose.rememberHmToastState
import kotlinx.coroutines.delay

/** Mirrors `example-arkui/.../Overlays.ets`: [variant] is `dialog`, `toast` or `sheet`, opened after 300ms. */
@Composable
fun OverlaysScene(variant: String) {
    var dialog by remember { mutableStateOf(false) }
    var sheet by remember { mutableStateOf(false) }
    val toast = rememberHmToastState()
    LaunchedEffect(variant) {
        delay(300)
        when (variant) {
            "button" -> Unit
            "toast" -> toast.show("Saved to favorites", 10_000)
            "sheet" -> sheet = true
            else -> dialog = true
        }
    }
    Column(
        Modifier.fillMaxSize().background(HmTheme.colors.background).windowInsetsPadding(WindowInsets.safeDrawing)
            .then(if (variant == "button") Modifier.clickable { dialog = true } else Modifier),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        HmText("Overlay backdrop", Modifier.padding(top = 24.dp))
    }
    HmAlertDialog(
        visible = dialog,
        onDismissRequest = { dialog = false },
        title = "Reset controls?",
        message = "Restore the initial values.",
        buttons = listOf(HmDialogButton("Cancel", {}), HmDialogButton("Reset", {})),
    )
    HmToastHost(toast)
    HmBottomSheet(visible = sheet, onDismissRequest = { sheet = false }, title = "Sheet title") {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            HmText("Share", style = HmTheme.typography.body.copy(fontSize = HmTheme.typography.title.fontSize * 20f / 24f, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold))
            HmText("Choose where to send this item.", style = HmTheme.typography.bodyM, color = HmTheme.colors.secondaryText)
        }
    }
}
