package hmcompose.example

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import hmcompose.*

/**
 * Mirrors `example-arkui/.../NavPush.ets`: tap the red root page to push the blue detail page, tap the
 * blue page to pop (no press effect, like ArkUI `onClick`). Both carry a 20vp white bar 100vp from their start edge. [pushed] starts on the detail page.
 */
@Composable
fun NavPushScene(pushed: Boolean = false) {
    val stack = remember { mutableStateListOf("root").apply { if (pushed) add("detail") } }
    HmNavHost(stack, onBack = { stack.removeAt(stack.lastIndex) }) { entry ->
        val root = entry == "root"
        Column(Modifier.fillMaxSize().background(HmTheme.colors.background).windowInsetsPadding(WindowInsets.safeDrawing)) {
            HmTitleBar(if (root) "Root" else "Detail", mode = HmTitleMode.Mini, onBack = if (root) null else ({ stack.removeAt(stack.lastIndex) }))
            Box(
                Modifier.fillMaxSize().background(if (root) Color(0xFFE84026) else Color(0xFF0A59F7))
                    .clickable(remember { MutableInteractionSource() }, indication = null) { if (root) stack.add("detail") else stack.removeAt(stack.lastIndex) },
            ) {
                Box(Modifier.padding(start = 100.dp).width(20.dp).fillMaxHeight().background(Color.White))
            }
        }
    }
}
