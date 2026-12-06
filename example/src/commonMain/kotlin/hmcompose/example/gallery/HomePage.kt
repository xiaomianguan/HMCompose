package hmcompose.example.gallery

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import hmcompose.*

/** The component gallery: one section per component family, like the miuix sample's home page. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun HomePage(padding: PaddingValues) {
    val navigator = LocalNavigator.current
    val toast = LocalToast.current
    var query by rememberSaveable { mutableStateOf("") }
    val sections = listOf(
        GallerySection("Buttons", "button toggle progress download") { ButtonsCard() },
        GallerySection("Selection", "switch checkbox radio list") { SelectionCard() },
        GallerySection("Chips and segments", "chip segment tab capsule") { ChipsCard() },
        GallerySection("Input", "search text field password error area select counter slider rating") { InputCard() },
        GallerySection("Progress", "progress ring loading spinner capsule eclipse") { ProgressCard() },
        GallerySection("Pickers", "time date text picker sheet") { PickersCard() },
        GallerySection("Overlays", "dialog select confirm loading sheet toast menu popup tip") { OverlaysCard() },
        GallerySection("Paging", "tabs swiper stepper") { PagingCard() },
        GallerySection("More pages", "refresh charts gauge data panel pattern lock indexer contacts text styles about inbox swipe toolbar scrollbar edit profile") {
            HmListGroup {
                HmListItem("Inbox", subtitle = "Swipe actions, scroll bar, and toolbar", onClick = { navigator.push(Route.Inbox) })
                HmListItem("Edit profile", subtitle = "Editable title bar and form fields", onClick = { navigator.push(Route.EditProfile) })
                HmListItem("Pull to refresh", subtitle = "Refresh with the HarmonyOS spinner", onClick = { navigator.push(Route.Refresh) })
                HmListItem("Charts", subtitle = "Gauge and DataPanel", onClick = { navigator.push(Route.Charts) })
                HmListItem("Pattern lock", onClick = { navigator.push(Route.PatternLock) })
                HmListItem("Alphabet indexer", subtitle = "A contact list with an index bar", onClick = { navigator.push(Route.Contacts) })
                HmListItem("Text styles", onClick = { navigator.push(Route.TextStyles) })
                HmListItem("About", onClick = { navigator.push(Route.About) })
            }
        },
    )
    val words = query.trim().lowercase().split(" ").filter { it.isNotEmpty() }
    val shown = sections.filter { section -> words.all { it in section.title.lowercase() || it in section.keywords } }
    TabPage(
        "HMCompose",
        padding,
        // More than three actions: ArkUI keeps two and moves the rest behind the "more" button.
        menus = listOf(
            HmTitleBarMenu(HmIcon.Share, "Share") { toast.show("Shared the HMCompose repository link") },
            HmTitleBarMenu(HmIcon.Star, "Star") { toast.show("Thanks for the star") },
            HmTitleBarMenu(HmIcon.Document, "Text styles") { navigator.push(Route.TextStyles) },
            HmTitleBarMenu(HmIcon.Info, "About") { navigator.push(Route.About) },
        ),
    ) {
        item(key = "search") {
            HmTextField(query, { query = it }, Modifier.fillMaxWidth(), placeholder = "Search components", search = true)
        }
        if (shown.isEmpty()) {
            item(key = "empty") {
                Box(Modifier.fillMaxWidth().padding(vertical = 48.dp), contentAlignment = Alignment.Center) {
                    HmText("No components match \"${query.trim()}\"", color = HmTheme.colors.secondaryText)
                }
            }
        }
        shown.forEach { section(it.title, it.content) }
    }
}

private class GallerySection(val title: String, val keywords: String, val content: @Composable () -> Unit)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ButtonsCard() {
    var toggle by rememberSaveable { mutableStateOf(false) }
    var download by rememberSaveable { mutableFloatStateOf(0f) }
    var downloading by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(downloading) {
        if (!downloading) return@LaunchedEffect
        var last = withFrameMillis { it }
        while (download < 1f) {
            val now = withFrameMillis { it }
            download = (download + (now - last) / 3000f).coerceAtMost(1f)
            last = now
        }
        downloading = false
    }
    HmCard(Modifier.fillMaxWidth()) {
        FlowRow(CardPadding, horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            HmButton("Filled", {})
            HmButton("Tonal", {}, style = HmButtonStyle.Tonal)
            HmButton("Text", {}, style = HmButtonStyle.Text)
            HmButton("Delete", {}, destructive = true)
            HmButton("Small", {}, small = true)
            HmButton("Disabled", {}, enabled = false)
            HmToggleButton("Filter", toggle, { toggle = it })
            HmProgressButton(
                download,
                when {
                    download >= 1f -> "Installed"
                    downloading -> "${(download * 100).toInt()}%"
                    else -> "Download"
                },
            ) {
                if (download >= 1f) download = 0f else downloading = !downloading
            }
        }
    }
}

@Composable
private fun SelectionCard() {
    var wifi by rememberSaveable { mutableStateOf(true) }
    var bluetooth by rememberSaveable { mutableStateOf(false) }
    var checked by rememberSaveable { mutableStateOf(true) }
    var choice by rememberSaveable { mutableIntStateOf(0) }
    HmListGroup {
        HmListItem("WLAN", trailing = { HmSwitch(wifi, { wifi = it }) })
        HmListItem("Bluetooth", subtitle = if (bluetooth) "On" else "Off", trailing = { HmSwitch(bluetooth, { bluetooth = it }) })
        HmListItem("Remember choice", trailing = { HmCheckbox(checked, { checked = it }) })
        listOf("Standard", "Large").forEachIndexed { index, label ->
            HmListItem("$label text", trailing = { HmRadioButton(choice == index, { choice = index }) }, onClick = { choice = index })
        }
        HmListItem("Disabled", trailing = { HmSwitch(true, {}, enabled = false) })
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChipsCard() {
    var segment by rememberSaveable { mutableIntStateOf(0) }
    var capsule by rememberSaveable { mutableIntStateOf(1) }
    var chips by rememberSaveable { mutableStateOf(listOf("Photos", "Videos", "Music", "Documents")) }
    var selected by rememberSaveable { mutableIntStateOf(0) }
    HmCard(Modifier.fillMaxWidth()) {
        Column(CardPadding, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            HmSegmentButton(listOf("Day", "Week", "Month"), segment, { segment = it }, Modifier.fillMaxWidth())
            HmSegmentButton(listOf("List", "Grid", "Map"), capsule, { capsule = it }, Modifier.fillMaxWidth(), style = HmSegmentStyle.Capsule)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                chips.forEachIndexed { index, chip ->
                    HmChip(chip, selected = index == selected, onClick = { selected = index }, onClose = { chips = chips - chip })
                }
                if (chips.size < 4) HmChip("Reset", size = HmChipSize.Small, onClick = { chips = listOf("Photos", "Videos", "Music", "Documents") })
            }
        }
    }
}

@Composable
private fun InputCard() {
    var search by rememberSaveable { mutableStateOf("") }
    var name by rememberSaveable { mutableStateOf("") }
    var notes by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var nickname by rememberSaveable { mutableStateOf("Ab") }
    var city by rememberSaveable { mutableIntStateOf(0) }
    var quantity by rememberSaveable { mutableIntStateOf(1) }
    var volume by rememberSaveable { mutableFloatStateOf(0.4f) }
    var brightness by rememberSaveable { mutableFloatStateOf(0.7f) }
    var rating by rememberSaveable { mutableIntStateOf(4) }
    HmCard(Modifier.fillMaxWidth()) {
        Column(CardPadding, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            HmTextField(search, { search = it }, Modifier.fillMaxWidth(), placeholder = "Search", search = true)
            HmTextField(name, { name = it }, Modifier.fillMaxWidth(), placeholder = "Name")
            HmTextField(password, { password = it }, Modifier.fillMaxWidth(), placeholder = "Password", password = true)
            HmTextField(
                nickname, { nickname = it }, Modifier.fillMaxWidth(), placeholder = "Nickname",
                error = if (nickname.length < 3) "At least 3 characters" else null, maxLength = 20, showCounter = true,
            )
            HmTextField(notes, { notes = it }, Modifier.fillMaxWidth().height(80.dp), placeholder = "Notes", singleLine = false)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                HmSelect(listOf("Shanghai", "Shenzhen", "Hangzhou"), city, { city = it })
                HmCounter(quantity, { quantity = it }, "Decrease", "Increase", range = 0..9)
            }
            HmSlider(volume, { volume = it }, steps = 5, showSteps = true)
            HmSlider(brightness, { brightness = it }, style = HmSliderStyle.InSet)
            HmRating(rating, { "$it stars" }, onRatingChange = { rating = it })
        }
    }
}

@Composable
private fun ProgressCard() {
    var value by rememberSaveable { mutableFloatStateOf(0.6f) }
    HmCard(Modifier.fillMaxWidth()) {
        Column(CardPadding, verticalArrangement = Arrangement.spacedBy(16.dp)) {
            HmSlider(value, { value = it })
            HmProgress(value)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                HmProgress(value, Modifier.size(56.dp), type = HmProgressType.Ring)
                HmProgress(value, Modifier.size(40.dp), type = HmProgressType.Eclipse)
                HmLoadingProgress()
                HmProgress(value, Modifier.width(120.dp).height(32.dp), type = HmProgressType.Capsule)
            }
        }
    }
}

@Composable
private fun PickersCard() {
    var sheet by rememberSaveable { mutableIntStateOf(-1) }
    var hour by rememberSaveable { mutableIntStateOf(9) }
    var minute by rememberSaveable { mutableIntStateOf(41) }
    var year by rememberSaveable { mutableIntStateOf(2026) }
    var month by rememberSaveable { mutableIntStateOf(12) }
    var day by rememberSaveable { mutableIntStateOf(6) }
    val fruits = listOf("Apple", "Banana", "Cherry", "Grape", "Lemon", "Mango", "Orange", "Peach")
    var fruit by rememberSaveable { mutableIntStateOf(3) }
    HmListGroup {
        HmListItem("Time", value = "$hour:${minute.toString().padStart(2, '0')}", onClick = { sheet = 0 })
        HmListItem("Date", value = "$year-$month-$day", onClick = { sheet = 1 })
        HmListItem("Fruit", value = fruits[fruit], onClick = { sheet = 2 })
    }
    HmBottomSheet(sheet >= 0, { sheet = -1 }, title = listOf("Time", "Date", "Fruit").getOrElse(sheet) { "" }) {
        when (sheet) {
            0 -> HmTimePicker(hour, minute, { h, m -> hour = h; minute = m }, Modifier.fillMaxWidth())
            1 -> HmDatePicker(year, month, day, { y, m, d -> year = y; month = m; day = d }, Modifier.fillMaxWidth())
            2 -> HmTextPicker(fruits, fruit, { fruit = it }, Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun OverlaysCard() {
    val toast = LocalToast.current
    var dialog by rememberSaveable { mutableStateOf(false) }
    var sheet by rememberSaveable { mutableStateOf(false) }
    var menu by rememberSaveable { mutableStateOf(false) }
    var tip by rememberSaveable { mutableStateOf(false) }
    var select by rememberSaveable { mutableStateOf(false) }
    var ringtone by rememberSaveable { mutableIntStateOf(0) }
    var confirm by rememberSaveable { mutableStateOf(false) }
    var dontAsk by rememberSaveable { mutableStateOf(false) }
    var loading by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(loading) {
        if (loading) { kotlinx.coroutines.delay(2000); loading = false }
    }
    val ringtones = listOf("Default", "Chimes", "Ripples")
    HmListGroup {
        HmListItem("Alert dialog", onClick = { dialog = true })
        HmListItem("Select dialog", value = ringtones[ringtone], onClick = { select = true })
        HmListItem("Confirm dialog", onClick = { confirm = true })
        HmListItem("Loading dialog", onClick = { loading = true })
        HmListItem("Bottom sheet", onClick = { sheet = true })
        HmListItem("Toast", onClick = { toast.show("Saved to gallery") })
        Box {
            HmListItem("Menu", onClick = { menu = true })
            HmDropdownMenu(
                menu, { menu = false },
                listOf(
                    HmMenuItem("Copy", { menu = false; toast.show("Copied") }),
                    HmMenuItem("Share", { menu = false }),
                    HmMenuItem("Delete", { menu = false }, enabled = false),
                ),
            )
        }
        Box {
            HmListItem("Popup tip", onClick = { tip = !tip })
            HmPopupTip(tip, "Tap here to add a widget", { tip = false })
        }
    }
    HmAlertDialog(
        dialog, { dialog = false },
        title = "Reset settings?",
        message = "This restores the default values.",
        buttons = listOf(HmDialogButton("Cancel", { dialog = false }), HmDialogButton("Reset", { dialog = false }, destructive = true)),
    )
    HmSelectDialog(select, { select = false }, "Ringtone", ringtones, ringtone, { ringtone = it })
    HmConfirmDialog(
        confirm, { confirm = false }, "Delete file?", "This file will be permanently deleted.", "Don't ask again",
        dontAsk, { dontAsk = it },
        listOf(HmDialogButton("Cancel", {}), HmDialogButton("Delete", { toast.show("Deleted") }, destructive = true)),
    )
    HmLoadingDialog(loading, "Loading...", onDismissRequest = { loading = false })
    HmBottomSheet(sheet, { sheet = false }, title = "Share") {
        HmListGroup {
            HmListItem("Copy link", onClick = { sheet = false })
            HmListItem("Send to device", onClick = { sheet = false })
            HmListItem("Save image", onClick = { sheet = false })
        }
    }
}

@Composable
private fun PagingCard() {
    val pages = listOf("Mountains", "Lakes", "Forests")
    val pager = rememberPagerState { pages.size }
    val tabs = rememberPagerState { 3 }
    var step by rememberSaveable { mutableIntStateOf(0) }
    val toast = LocalToast.current
    val gradients = listOf(
        listOf(Color(0xFFA9C6FF), Color(0xFFE6C7F5)),
        listOf(Color(0xFFA4DFD6), Color(0xFFA9C6FF)),
        listOf(Color(0xFFE6C7F5), Color(0xFFA4DFD6)),
    )
    HmCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(vertical = 8.dp)) {
            // ArkUI Tabs: the underline follows the swipeable content; tapping a tab scrolls to it.
            HmTabBar(listOf("Recent", "Saved", "Shared"), tabs, containerColor = Color.Transparent)
            HmTabContent(tabs, Modifier.fillMaxWidth().height(72.dp)) { page ->
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    HmText(listOf("3 recent files", "12 saved items", "Nothing shared yet")[page], color = HmTheme.colors.secondaryText)
                }
            }
            HmSwiper(pager, { pages[it] }, Modifier.fillMaxWidth().height(140.dp).padding(horizontal = 12.dp)) { page ->
                Box(
                    Modifier.fillMaxSize().background(Brush.horizontalGradient(gradients[page]), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center,
                ) { HmText(pages[page], color = Color(0xE5000000)) }
            }
            HmStepper(step, 3, "Back", "Next", { step = it }, Modifier.height(120.dp), finishLabel = "Done", onFinish = { toast.show("All set"); step = 0 }) {
                HmText(listOf("Choose a theme", "Pick your apps", "Sign in")[it], Modifier.padding(10.dp))
            }
        }
    }
}
