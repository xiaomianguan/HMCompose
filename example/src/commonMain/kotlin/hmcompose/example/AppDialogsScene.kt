package hmcompose.example

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import hmcompose.*

/** Mirrors `example-arkui/.../AppDialogs.ets` (`variant`: select, confirm, loading, edit, msgonly). */
@Composable
fun AppDialogsScene(variant: String) {
    var open by remember { mutableStateOf(true) }
    var selected by remember { mutableIntStateOf(1) }
    var checked by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().background(HmTheme.colors.background).windowInsetsPadding(WindowInsets.safeDrawing)) {
        if (variant == "edit") {
            HmEditableTitleBar("Edit profile", onCancel = {}, onSave = {})
            HmEditableTitleBar("Edit profile", onCancel = {}, icon = HmEditableIcon.Back)
        }
    }
    when (variant) {
        "select" -> HmSelectDialog(open, { open = false }, "Ringtone", listOf("Default", "Chimes", "Ripples"), selected, { selected = it })
        "confirm" -> HmConfirmDialog(
            open, { open = false }, "Delete file?", "This file will be permanently deleted.", "Don't ask again",
            checked, { checked = it },
            listOf(HmDialogButton("Cancel", {}), HmDialogButton("Delete", {})),
        )
        "loading" -> HmLoadingDialog(open, "Loading...")
        "msgonly" -> HmAlertDialog(
            open, { open = false }, message = "Your edits to this profile will be lost.",
            buttons = listOf(HmDialogButton("Keep editing", {}), HmDialogButton("Discard", {})),
        )
    }
}
