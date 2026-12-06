package hmcompose.example

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.height
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import hmcompose.*

@Composable
fun Catalog() {
    var darkOverride by rememberSaveable { mutableStateOf<Boolean?>(null) }
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var iconPack by rememberSaveable { mutableIntStateOf(0) }
    val pages = rememberSaveableStateHolder()
    val dark = darkOverride ?: isSystemInDarkTheme()
    val iconSets = listOf(HmIconPresets.Harmony, HmIconPresets.Solar, HmIconPresets.MingCute)
    HmTheme(dark = dark, icons = iconSets[iconPack]) {
        Box(
            Modifier.fillMaxSize().background(HmTheme.colors.background).windowInsetsPadding(WindowInsets.safeDrawing),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                Modifier.widthIn(max = 680.dp).fillMaxWidth().verticalScroll(rememberScrollState(), flingBehavior = HmScrollDefaults.flingBehavior()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    HmText("HMCompose", Modifier.weight(1f), style = HmTheme.typography.title)
                    HmText("Dark theme")
                    HmSwitch(dark, { darkOverride = it })
                }
                HmTabs(listOf("Controls", "Surfaces", "Icons", "Compare", "App shell"), tab, { tab = it })
                pages.SaveableStateProvider(tab) {
                    when (tab) {
                        0 -> ControlsPage()
                        1 -> SurfacesPage()
                        2 -> IconsPage(iconPack) { iconPack = it }
                        3 -> Comparison()
                        4 -> Box(Modifier.fillMaxWidth().height(720.dp).clip(RoundedCornerShape(24.dp))) { AppShell() }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ControlsPage() {
    var checked by rememberSaveable { mutableStateOf(true) }
    var selected by rememberSaveable { mutableIntStateOf(0) }
    var value by rememberSaveable { mutableFloatStateOf(0.6f) }
    var query by rememberSaveable { mutableStateOf("") }
    var dialog by rememberSaveable { mutableStateOf(false) }
    var sheet by rememberSaveable { mutableStateOf(false) }
    val toast = rememberHmToastState()
    HmToastHost(toast)
    HmBottomSheet(visible = sheet, onDismissRequest = { sheet = false }, title = "Share") {
        HmListGroup(Modifier.padding(horizontal = 16.dp)) {
            HmListItem("Copy link", onClick = { sheet = false })
            HmListItem("Send to device", onClick = { sheet = false })
        }
    }
    HmTextField(query, { query = it }, Modifier.fillMaxWidth(), placeholder = "Search", search = true)
    HmCard {
        HmListItem("Checkbox", trailing = { HmCheckbox(checked, { checked = it }) })
        HmDivider(Modifier.padding(horizontal = 16.dp))
        Column(Modifier.selectableGroup()) {
            HmListItem("First option", trailing = { HmRadioButton(selected == 0, { selected = 0 }) })
            HmListItem("Second option", trailing = { HmRadioButton(selected == 1, { selected = 1 }) })
        }
    }
    HmCard {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            HmText("Progress · ${(value * 100).toInt()}%")
            HmSlider(value, { value = it })
            HmProgress(value)
            HmProgress(value, Modifier.align(Alignment.CenterHorizontally), type = HmProgressType.Ring)
        }
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        HmButton("Open dialog", { dialog = true })
        HmButton("Show toast", { toast.show("Saved to favorites") }, style = HmButtonStyle.Tonal)
        HmButton("Open sheet", { sheet = true }, style = HmButtonStyle.Tonal)
        HmButton("Reset progress", { value = 0f }, style = HmButtonStyle.Tonal)
        HmButton("Complete", { value = 1f }, style = HmButtonStyle.Text)
    }
    HmAlertDialog(
        visible = dialog,
        onDismissRequest = { dialog = false },
        title = "Reset controls?",
        message = "Restore the default values on the Controls tab.",
        buttons = listOf(
            HmDialogButton("Cancel", {}),
            HmDialogButton("Reset", {
                    checked = true
                    selected = 0
                    value = 0.6f
                    query = ""
            }),
        ),
    )
}

@Composable
private fun SurfacesPage() {
    val dark = HmTheme.dark
    var read by rememberSaveable { mutableStateOf(false) }
    HmCard {
        HmListItem(
            "Notifications",
            subtitle = if (read) "Everything is read" else "Tap to mark as read",
            leading = { HmIcon(HmIcon.Check, null) },
            trailing = { if (!read) HmBadge("3") },
            onClick = { read = !read },
        )
    }
    var fruit by rememberSaveable { mutableIntStateOf(3) }
    HmSubHeader("Picker")
    HmTextPicker(listOf("Apple", "Banana", "Cherry", "Grape", "Lemon", "Mango", "Orange", "Peach"), fruit, { fruit = it })
    var chips by rememberSaveable { mutableStateOf(setOf("Photos")) }
    var downloaded by rememberSaveable { mutableFloatStateOf(0f) }
    HmSubHeader("Chips")
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("Photos", "Videos", "Documents").forEach { label ->
            HmChip(label, selected = label in chips, onClick = { chips = if (label in chips) chips - label else chips + label })
        }
    }
    HmProgressButton(downloaded, if (downloaded >= 100f) "Open" else if (downloaded > 0f) "${downloaded.toInt()}%" else "Download",
        onClick = { downloaded = if (downloaded >= 100f) 0f else downloaded + 25f })
    var segment by rememberSaveable { mutableIntStateOf(0) }
    HmSubHeader("Segments", action = "More", onAction = {})
    HmSegmentButton(listOf("Day", "Week", "Month"), segment, { segment = it })
    HmSegmentButton(listOf("One", "Two", "Three"), segment, { segment = it }, style = HmSegmentStyle.Capsule)
    val palette = if (dark) listOf(Color(0xFF142448), Color(0xFF344A51), Color(0xFF412544))
    else listOf(Color(0xFFB7CDFB), Color(0xFFE0F3EB), Color(0xFFF9D1DD))
    val backdrop = rememberHmBackdrop()
    Box(Modifier.fillMaxWidth().height(160.dp)) {
        Box(Modifier.fillMaxSize().hmBackdrop(backdrop).background(Brush.linearGradient(palette)))
        HmGlass(backdrop, Modifier.align(Alignment.Center).padding(16.dp).fillMaxWidth()) {
            HmText("Immersive glass", Modifier.padding(24.dp))
        }
    }
}

@Composable
private fun IconsPage(selected: Int, onSelect: (Int) -> Unit) {
    HmTabs(listOf("Harmony", "Solar", "MingCute"), selected, onSelect)
    HmCard {
        HmIcon.entries.forEach { icon ->
            HmListItem(icon.name, leading = { HmIcon(icon, null) })
        }
    }
}
