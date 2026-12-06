package hmcompose.example.gallery

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import hmcompose.*

internal val IconPackNames = listOf("HarmonyOS Symbol", "Solar", "MingCute")

/** Every [HmIcon] in the selected icon pack, like the miuix sample's icon page. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun IconsPage(padding: PaddingValues) {
    val settings = LocalSettings.current
    TabPage("Icons", padding) {
        item {
            HmSegmentButton(listOf("Symbol", "Solar", "MingCute"), settings.iconPack, { settings.iconPack = it }, Modifier.fillMaxWidth(), style = HmSegmentStyle.Capsule)
        }
        section(IconPackNames[settings.iconPack]) {
            HmCard(Modifier.fillMaxWidth()) {
                FlowRow(Modifier.padding(8.dp), maxItemsInEachRow = 4) {
                    HmIcon.entries.forEach { icon ->
                        Column(
                            Modifier.weight(1f).padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            HmIcon(icon, icon.name, tint = HmTheme.colors.text, size = 28.dp)
                            HmText(icon.name, style = HmTheme.typography.caption, color = HmTheme.colors.secondaryText, maxLines = 1)
                        }
                    }
                }
            }
        }
        section("Sizes") {
            HmCard(Modifier.fillMaxWidth()) {
                FlowRow(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(20.dp), itemVerticalAlignment = Alignment.CenterVertically) {
                    listOf(16, 20, 24, 32, 40).forEach { HmIcon(HmIcon.Favorites, null, tint = HmTheme.colors.brand, size = it.dp) }
                }
            }
        }
    }
}

/** The theme's color roles, with their values in the current mode. */
@Composable
internal fun ColorsPage(padding: PaddingValues) {
    val c = HmTheme.colors
    val roles = listOf(
        "brand" to c.brand, "link" to c.link, "background" to c.background, "surface" to c.surface,
        "listCard" to c.listCard, "text" to c.text, "secondaryText" to c.secondaryText, "subtle" to c.subtle,
        "track" to c.track, "outline" to c.outline, "divider" to c.divider, "arrow" to c.arrow,
        "danger" to c.danger, "onBrand" to c.onBrand, "thumb" to c.thumb, "checkbox" to c.checkbox,
    )
    val mode = if (HmTheme.dark) "Dark theme" else "Light theme"
    TabPage("Colors", padding) {
        section(mode) {
            HmListGroup {
                roles.forEach { (name, color) ->
                    HmListItem(name, value = color.hex(), leading = { Swatch(color) })
                }
            }
        }
        section("DataPanel palette") {
            HmCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    HmDataPanel(List(9) { 100f / 9f }, Modifier.fillMaxWidth().height(12.dp), type = HmDataPanelType.Line)
                }
            }
        }
    }
}

@Composable
private fun Swatch(color: Color) {
    Box(Modifier.size(28.dp).background(color, CircleShape).border(1.dp, HmTheme.colors.divider, CircleShape))
}

private fun Color.hex(): String = "#" + toArgb().toUInt().toString(16).uppercase().padStart(8, '0')

/** App settings: color mode and icon pack, plus links to the other pages. */
@Composable
internal fun SettingsPage(padding: PaddingValues) {
    val settings = LocalSettings.current
    val navigator = LocalNavigator.current
    TabPage("Settings", padding) {
        section("Appearance") {
            HmCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    HmSegmentButton(listOf("System", "Light", "Dark"), settings.colorMode, { settings.colorMode = it }, Modifier.fillMaxWidth(), style = HmSegmentStyle.Capsule)
                }
            }
        }
        section("Icons") {
            HmListGroup {
                IconPackNames.forEachIndexed { index, name ->
                    HmListItem(name, trailing = { HmRadioButton(settings.iconPack == index, { settings.iconPack = index }) }, onClick = { settings.iconPack = index })
                }
            }
        }
        section("More") {
            HmListGroup {
                HmListItem("Text styles", onClick = { navigator.push(Route.TextStyles) })
                HmListItem("About", value = "1.0", onClick = { navigator.push(Route.About) })
            }
        }
    }
}
