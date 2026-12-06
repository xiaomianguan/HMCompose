package hmcompose.example

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import hmcompose.*

@Composable
internal fun Comparison() {
    var checked by rememberSaveable { mutableStateOf(true) }
    var switched by rememberSaveable { mutableStateOf(false) }
    var selected by rememberSaveable { mutableIntStateOf(0) }
    var toggle by rememberSaveable { mutableStateOf(false) }
    var value by rememberSaveable { mutableFloatStateOf(0.6f) }
    var search by rememberSaveable { mutableStateOf("") }
    var text by rememberSaveable { mutableStateOf("") }
    var notes by rememberSaveable { mutableStateOf("") }
    var quantity by rememberSaveable { mutableIntStateOf(1) }
    var menu by rememberSaveable { mutableIntStateOf(0) }
    var dialog by rememberSaveable { mutableStateOf(false) }
    val options = listOf("First", "Second")
    var rating by rememberSaveable { mutableIntStateOf(3) }
    var step by rememberSaveable { mutableIntStateOf(0) }
    val pager = rememberPagerState { options.size }
    fun playTransitions() {
        checked = !checked
        switched = !switched
        toggle = !toggle
        selected = 1 - selected
        value = if (value < 0.5f) 0.75f else 0.25f
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        HmText("Component comparison", style = HmTheme.typography.title)
        ComparisonHeading("Selection")
        ComparisonRow("Checkbox") { HmCheckbox(checked, { checked = it }) }
        ComparisonRow("Switch") { HmSwitch(switched, { switched = it }) }
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            options.forEachIndexed { index, label ->
                ComparisonRow(label) { HmRadioButton(selected == index, { selected = index }) }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            HmToggleButton("Filter", toggle, { toggle = it })
            HmButton("Play transitions", ::playTransitions)
        }

        HmDivider()
        ComparisonHeading("Glass")
        val glassBackdrop = Brush.horizontalGradient(
            listOf(Color(0xFFA9C6FF), Color(0xFFE6C7F5), Color(0xFFA4DFD6)),
        )
        val switchBackdrop = rememberHmBackdrop()
        Box(Modifier.fillMaxWidth().height(64.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.matchParentSize().hmBackdrop(switchBackdrop).background(glassBackdrop, RoundedCornerShape(16.dp)))
            HmSwitch(switched, { switched = it }, glassBackdrop = switchBackdrop)
        }

        HmDivider()
        ComparisonHeading("Progress")
        HmSlider(value, { value = it })
        HmProgress(value)
        Row(horizontalArrangement = Arrangement.spacedBy(20.dp), verticalAlignment = Alignment.CenterVertically) {
            HmProgress(value, type = HmProgressType.Ring)
            HmLoadingProgress()
        }

        HmDivider()
        ComparisonHeading("Input")
        HmTextField(search, { search = it }, Modifier.fillMaxWidth(), placeholder = "Search", search = true)
        HmTextField(text, { text = it }, Modifier.fillMaxWidth(), placeholder = "Text field")
        HmTextField(
            notes,
            { notes = it },
            Modifier.fillMaxWidth().height(80.dp),
            placeholder = "Notes",
            singleLine = false,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            HmCounter(quantity, { quantity = it }, "Decrease", "Increase", range = 0..9)
            HmSelect(options, menu, { menu = it })
        }

        HmDivider()
        ComparisonHeading("Paging and rating")
        HmRating(rating, { "$it stars" }, Modifier.align(Alignment.CenterHorizontally),
            onRatingChange = { rating = it },
        )
        HmSwiper(pager, { options[it] }, Modifier.fillMaxWidth().height(100.dp)) {
            Box(Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) { HmText(options[it]) }
        }
        HmStepper(step, options.size, "Back", "Next", { step = it }, Modifier.height(100.dp), finishLabel = "Start") {
            HmText(options[it], Modifier.padding(10.dp))
        }

        HmDivider()
        ComparisonHeading("Navigation")
        NavigationComparison()
        HmDivider()
        ComparisonHeading("Overlays")
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            HmButton("Open dialog", { dialog = true })
            HmBadgedBox("3") { HmText("Inbox", Modifier.padding(8.dp)) }
        }
    }
    HmAlertDialog(
        visible = dialog,
        onDismissRequest = { dialog = false },
        title = "Reset controls?",
        message = "Restore the initial values.",
        buttons = listOf(
            HmDialogButton("Cancel", {}),
            HmDialogButton("Reset", {
                    checked = true
                    switched = false
                    selected = 0
                    toggle = false
                    value = 0.6f
                    search = ""
                    text = ""
                    notes = ""
                    quantity = 1
                    menu = 0
            }),
        ),
    )
}

@Composable
private fun ComparisonHeading(text: String) {
    HmText(text, style = HmTheme.typography.body.copy(fontSize = 18.sp, fontWeight = FontWeight.Medium))
}

@Composable
private fun ComparisonRow(label: String, control: @Composable RowScope.() -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(48.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HmText(label, Modifier.weight(1f))
        control()
    }
}

@Composable
fun ComparisonCatalog(initialScroll: Int = 0, dark: Boolean = isSystemInDarkTheme()) {
    HmTheme(dark = dark) {
        val scrollPx = with(LocalDensity.current) { initialScroll.dp.roundToPx() }
        Box(
            Modifier.fillMaxSize().background(HmTheme.colors.background).windowInsetsPadding(WindowInsets.safeDrawing),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                Modifier.widthIn(max = 680.dp).fillMaxWidth().verticalScroll(rememberScrollState(scrollPx), flingBehavior = HmScrollDefaults.flingBehavior()).padding(20.dp),
            ) {
                Comparison()
            }
        }
    }
}
