package hmcompose

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

/*
 * ArkUI's advanced dialogs (`@kit.ArkUI` SelectDialog, ConfirmDialog, LoadingDialog). They share the
 * AlertDialog card and motion; the offsets below were measured on HarmonyOS 7 (example-arkui
 * `AppDialogs` page) and differ slightly from AlertDialog's (e.g. 30.67vp below the buttons, not 30vp).
 */

/**
 * ArkUI `SelectDialog`: a title over single-choice rows (48vp, 16fp, 1px dividers). Only the chosen
 * row shows its radio (a filled 20vp check circle). Choosing a row calls [onSelect] and closes.
 */
@Composable
fun HmSelectDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    title: String,
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    cancelText: String = "Cancel",
) {
    val colors = HmTheme.colors
    val density = LocalDensity.current
    DialogHost(visible, onDismissRequest) { modifier ->
        DialogCard(
            modifier, title, null, listOf(HmDialogButton(cancelText, {})), onDismissRequest,
            content = {
                Column(Modifier.padding(top = 21.67.dp)) {
                    options.forEachIndexed { index, option ->
                        if (index > 0) {
                            Box(Modifier.padding(end = 4.33.dp).fillMaxWidth().height(with(density) { 1f.toDp() }).background(colors.divider))
                        }
                        Box(
                            Modifier.fillMaxWidth().height(48.dp).selectable(index == selectedIndex, role = Role.RadioButton) {
                                onSelect(index)
                                onDismissRequest()
                            },
                        ) {
                            HmText(option, Modifier.padding(end = 40.dp).baselineSlot(29.dp), style = HmTheme.typography.body.copy(fontWeight = FontWeight.Medium), color = colors.text, maxLines = 1)
                            if (index == selectedIndex) {
                                Canvas(Modifier.align(Alignment.CenterEnd).padding(end = 9.dp).size(20.dp)) {
                                    drawCircle(colors.brand)
                                    // drawCheckmark is laid out for the 24vp radio canvas.
                                    inset(-2.dp.toPx()) { drawCheckmark(colors.thumb) }
                                }
                            }
                        }
                    }
                }
            },
            titleBaseline = 34.67.dp,
            buttonsBelowContent = 33.dp,
            trailing = 30.67.dp,
        )
    }
}

/**
 * ArkUI `ConfirmDialog`: an AlertDialog with a "don't ask again" style checkbox ([checkLabel], 14fp)
 * under the message.
 */
@Composable
fun HmConfirmDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    title: String,
    message: String,
    checkLabel: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    buttons: List<HmDialogButton>,
) {
    val colors = HmTheme.colors
    val density = LocalDensity.current
    val ring = if (HmTheme.dark) Color(0x33FFFFFF) else Color(0x33000000)
    DialogHost(visible, onDismissRequest) { modifier ->
        DialogCard(
            modifier, title, message, buttons, onDismissRequest,
            content = {
                // Ends at the label baseline, 33vp below the message baseline; the circle starts 18.33vp below it.
                Box(
                    Modifier.fillMaxWidth()
                        .layout { m, c ->
                            val p = m.measure(c.copy(minHeight = 0))
                            layout(p.width, 33.dp.roundToPx()) { p.place(0, 0) }
                        }
                        .toggleable(checked, role = Role.Checkbox, onValueChange = onCheckedChange),
                ) {
                    Canvas(Modifier.offset(y = 18.dp).size(20.dp)) {
                        if (checked) {
                            drawCircle(colors.checkbox)
                            inset(-2.dp.toPx()) { drawCheckmark(colors.thumb) }
                        } else {
                            // icon_fourth, lighter than the standalone checkbox outline.
                            drawCircle(ring, style = Stroke(1.dp.toPx()), radius = size.minDimension / 2 - 0.5.dp.toPx())
                        }
                    }
                    HmText(
                        checkLabel,
                        Modifier.padding(start = 28.dp).baselineSlot(33.dp),
                        style = HmTheme.typography.body.copy(fontSize = with(density) { 14.dp.toSp() }, fontWeight = FontWeight.Medium),
                        color = colors.text,
                    )
                }
            },
            titleBaseline = 33.33.dp,
            messageBaseline = 70.67.dp,
            messageWeight = FontWeight.Medium,
            buttonsBelowContent = 52.33.dp,
            trailing = 30.67.dp,
        )
    }
}

/**
 * A determinate progress dialog in [HmLoadingDialog]'s form: the start-aligned 16fp [message] on the
 * untitled message baseline (38.67vp), the linear progress bar under it spanning the same width as
 * the text, then the alert dialog's text [buttons] (none: the 24vp bottom of a buttonless card).
 * Tapping the mask doesn't dismiss it; the system back gesture calls [onDismissRequest].
 */
@Composable
fun HmProgressDialog(
    visible: Boolean,
    message: String,
    progress: Float,
    buttons: List<HmDialogButton> = emptyList(),
    onDismissRequest: () -> Unit = {},
) {
    val colors = HmTheme.colors
    DialogHost(visible, onDismissRequest, dismissOnMask = false) { modifier ->
        DialogCard(
            modifier, null, null, buttons, onDismissRequest,
            content = {
                // 16vp from the text's baseline to the bar: 12vp clear below the descenders.
                HmText(message, Modifier.fillMaxWidth().baselineSlot(38.67.dp, trailing = 16.dp), color = colors.text, maxLines = 3)
                HmProgress(progress, Modifier.fillMaxWidth())
            },
            // 16vp clear from the bar to the button text, a touch more than the 12vp above it.
            buttonsBelowContent = 28.dp,
        )
    }
}

/**
 * ArkUI `LoadingDialog`: a 96vp card with a 16fp [message] and a 40vp loading spinner at the end.
 * Tapping the mask doesn't dismiss it; the system back gesture calls [onDismissRequest].
 */
@Composable
fun HmLoadingDialog(
    visible: Boolean,
    message: String,
    onDismissRequest: () -> Unit = {},
    /** Text buttons under it (a Cancel), as far below the text as an untitled alert's are below its message. */
    buttons: List<HmDialogButton> = emptyList(),
) {
    val colors = HmTheme.colors
    DialogHost(visible, onDismissRequest, dismissOnMask = false) { modifier ->
        DialogCard(
            modifier, null, null, buttons, onDismissRequest,
            content = {
                // DialogCard adds 24vp below content without buttons.
                Box(Modifier.fillMaxWidth().height(72.dp)) {
                    HmText(message, Modifier.padding(end = 56.dp).baselineSlot(53.33.dp), color = colors.text, maxLines = 2)
                    // Measured: the ring is centered on the whole card (DialogCard adds a 24vp bottom spacer).
                    HmLoadingProgress(Modifier.align(Alignment.TopEnd).offset(y = 29.67.dp), size = 40.dp)
                }
            },
            // Button baseline 37.33vp below the text baseline (the untitled alert's message-to-buttons distance);
            // the text baseline is 53.33vp into the 72vp box above (Verification.md, loading dialog).
            buttonsBelowContent = (53.33 + 37.33 - 72).dp,
        )
    }
}
