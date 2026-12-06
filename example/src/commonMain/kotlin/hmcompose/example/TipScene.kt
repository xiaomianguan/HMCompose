package hmcompose.example

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import hmcompose.*

/** Mirrors the Contacts dialer's tip, "Tap here to block unwanted calls.", under the title bar's More button. */
@Composable
fun TipScene() {
    Box(Modifier.fillMaxSize().background(HmTheme.colors.background)) {
        HmTitleBar("Phone", mode = HmTitleMode.Mini, menus = listOf(HmTitleBarMenu(HmIcon.More, "More") {}))
        // The More button's bounds (40vp, 16vp from the end, centered in the 56vp row).
        Box(Modifier.align(Alignment.TopEnd).padding(end = 16.dp, top = 8.dp).size(40.dp)) {
            HmPopupTip(true, "Tap here to block unwanted calls.", {})
        }
    }
}
