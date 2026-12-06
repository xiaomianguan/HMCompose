package hmcompose.example.gallery

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import hmcompose.*
import kotlinx.coroutines.launch

@Composable
internal fun RefreshPage() {
    var refreshing by remember { mutableStateOf(false) }
    var round by rememberSaveable { mutableIntStateOf(0) }
    LaunchedEffect(refreshing) {
        if (!refreshing) return@LaunchedEffect
        val start = withFrameMillis { it }
        while (withFrameMillis { it } - start < 1500) Unit
        round++
        refreshing = false
    }
    val navigator = LocalNavigator.current
    Column(Modifier.fillMaxSize().background(HmTheme.colors.background).windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))) {
        HmTitleBar("Pull to refresh", mode = HmTitleMode.Mini, onBack = navigator::pop)
        HmRefresh(refreshing, { refreshing = true }, Modifier.fillMaxSize().graphicsLayer { clip = true }) {
            LazyColumn(
                Modifier.fillMaxSize(),
                flingBehavior = HmScrollDefaults.flingBehavior(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item { HmText("Refreshed $round times. Pull down to refresh.", color = HmTheme.colors.secondaryText) }
                item {
                    HmListGroup {
                        repeat(12) { HmListItem("Message ${it + 1 + round}", subtitle = "Just now", onClick = {}) }
                    }
                }
            }
        }
    }
}

@Composable
internal fun ChartsPage() {
    var value by rememberSaveable { mutableStateOf(60f) }
    SubPage("Charts") {
        section("Gauge") {
            HmCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        HmGauge(value, Modifier.size(140.dp))
                        HmGauge(value, Modifier.size(140.dp), colors = listOf(HmTheme.colors.brand), strokeWidth = 12.dp)
                    }
                    HmSlider(value / 100f, { value = it * 100f })
                }
            }
        }
        section("DataPanel") {
            HmCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(24.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        HmDataPanel(listOf(30f, 20f, 10f), Modifier.size(140.dp))
                        HmDataPanel(listOf(value), Modifier.size(140.dp))
                    }
                    HmDataPanel(listOf(30f, 20f, 10f, 15f), Modifier.fillMaxWidth().height(10.dp), type = HmDataPanelType.Line)
                }
            }
        }
    }
}

@Composable
internal fun PatternLockPage() {
    var result by rememberSaveable { mutableStateOf("Draw a pattern") }
    SubPage("Pattern lock") {
        item {
            Column(Modifier.fillMaxWidth().padding(top = 24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(32.dp)) {
                HmText(result, color = HmTheme.colors.secondaryText)
                HmPatternLock(sideLength = 288.dp, onPatternComplete = { points ->
                    result = if (points.size < 4) "Connect at least 4 dots" else "Pattern: " + points.joinToString("-") { (it + 1).toString() }
                })
            }
        }
    }
}

private val Names = listOf(
    "Aaron", "Abigail", "Benjamin", "Bella", "Charlotte", "Chen Wei", "Daniel", "Diana", "Ethan", "Emma",
    "Fang Yu", "Felix", "Grace", "Gabriel", "Hannah", "Hao Ran", "Isaac", "Iris", "Jack", "Jia Hui",
    "Kevin", "Kai", "Liam", "Li Na", "Mason", "Mei Lin", "Noah", "Nora", "Olivia", "Oscar", "Peter",
    "Qian Qian", "Ryan", "Ruby", "Sophia", "Sun Yang", "Thomas", "Tian", "Uma", "Victor", "Wang Lei",
    "William", "Xavier", "Xiao Ming", "Yuki", "Yang Fan", "Zoe", "Zhang Wei",
)

@Composable
internal fun ContactsPage() {
    val navigator = LocalNavigator.current
    val letters = listOf("#") + ('A'..'Z').map { it.toString() }
    val list = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var selected by rememberSaveable { mutableIntStateOf(1) }
    val groups = Names.sorted().groupBy { it.first().uppercase() }
    Column(Modifier.fillMaxSize().background(HmTheme.colors.background).windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))) {
        HmTitleBar("Contacts", mode = HmTitleMode.Mini, onBack = navigator::pop)
        Row(Modifier.fillMaxSize()) {
            LazyColumn(
                Modifier.weight(1f).fillMaxHeight().graphicsLayer { clip = true },
                state = list,
                flingBehavior = HmScrollDefaults.flingBehavior(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 16.dp, bottom = 24.dp),
            ) {
                groups.forEach { (letter, names) ->
                    item(key = letter) { HmSubHeader(letter) }
                    item(key = "$letter-names") {
                        HmListGroup { names.forEach { HmListItem(it, onClick = {}) } }
                    }
                }
            }
            HmAlphabetIndexer(letters, selected, { index ->
                selected = index
                val keys = groups.keys.toList()
                val target = keys.indexOfFirst { it >= letters[index] }.takeIf { it >= 0 }
                if (target != null) scope.launch { list.scrollToItem(target * 2) }
            }, Modifier.fillMaxHeight(0.85f).padding(horizontal = 4.dp), usingPopup = true)
        }
    }
}

@Composable
internal fun TextStylesPage() {
    val t = HmTheme.typography
    SubPage("Text styles") {
        section("Typography") {
            HmListGroup {
                HmListItem("Title", subtitle = "24sp medium", trailing = { HmText("Aa", style = t.title) })
                HmListItem("Body", subtitle = "16sp", trailing = { HmText("Aa", style = t.body) })
                HmListItem("Body medium", subtitle = "14sp", trailing = { HmText("Aa", style = t.bodyM) })
                HmListItem("Caption", subtitle = "12sp", trailing = { HmText("Aa", style = t.caption) })
            }
        }
        section("HarmonyOS Sans weights") {
            HmCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(FontWeight.Light, FontWeight.Normal, FontWeight.Medium, FontWeight.Bold).forEach { weight ->
                        HmText("The quick brown fox · 你好，鸿蒙", style = t.body.copy(fontSize = 18.sp, fontWeight = weight))
                    }
                }
            }
        }
        section("Marquee") {
            HmCard(Modifier.fillMaxWidth()) {
                Box(Modifier.padding(16.dp)) {
                    HmMarquee("Text that is wider than its box scrolls across it, like ArkUI Marquee.", Modifier.widthIn(max = 240.dp))
                }
            }
        }
    }
}

@Composable
internal fun AboutPage() {
    val uri = LocalUriHandler.current
    SubPage("About") {
        item {
            Column(Modifier.fillMaxWidth().padding(vertical = 32.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.size(72.dp).background(HmTheme.colors.brand, androidx.compose.foundation.shape.RoundedCornerShape(20.dp)), contentAlignment = Alignment.Center) {
                    HmText("HM", style = HmTheme.typography.title, color = Color.White)
                }
                HmText("HMCompose", style = HmTheme.typography.title)
                HmText("HarmonyOS NEXT design for Compose Multiplatform", color = HmTheme.colors.secondaryText, style = HmTheme.typography.bodyM)
            }
        }
        section("Links") {
            HmListGroup {
                HmListItem("Source code", value = "GitHub", onClick = { uri.openUri("https://github.com/xiaomianguan/HMCompose") })
                HmListItem("Inspired by", value = "miuix", onClick = { uri.openUri("https://github.com/compose-miuix-ui/miuix") })
            }
        }
        item {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                HmHyperlink("Licensed under MIT", { uri.openUri("https://github.com/xiaomianguan/HMCompose/blob/main/LICENSE") })
            }
        }
    }
}
