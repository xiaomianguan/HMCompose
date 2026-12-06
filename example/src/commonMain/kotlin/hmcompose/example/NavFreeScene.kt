package hmcompose.example

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import hmcompose.*

/** Mirrors `example-arkui/.../NavFree.ets`: a Free-mode title with an overflowing menu over a list. */
@Composable
fun NavFreeScene(initialQuery: String = "") {
    val state = rememberHmTitleBarState()
    var query by remember { mutableStateOf(initialQuery) }
    Column(Modifier.fillMaxSize().background(HmTheme.colors.background).windowInsetsPadding(WindowInsets.safeDrawing)) {
        HmTitleBar(
            "Settings", mode = HmTitleMode.Free, state = state,
            menus = listOf(
                HmTitleBarMenu(HmIcon.Add, "Add") {}, HmTitleBarMenu(HmIcon.Share, "Share") {},
                HmTitleBarMenu(HmIcon.Edit, "Edit") {}, HmTitleBarMenu(HmIcon.Delete, "Delete") {},
                HmTitleBarMenu(HmIcon.Settings, "Settings") {},
            ),
        )
        LazyColumn(
            Modifier.fillMaxSize().nestedScroll(state.nestedScrollConnection).graphicsLayer { clip = true },
            flingBehavior = HmScrollDefaults.flingBehavior(),
            contentPadding = PaddingValues(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { HmTextField(query, { query = it }, Modifier.fillMaxWidth(), placeholder = "Search", search = true) }
            item {
                Column(Modifier.clip(RoundedCornerShape(20.dp)).background(HmTheme.colors.listCard).padding(4.dp)) {
                    repeat(30) { i ->
                        Box(Modifier.fillMaxWidth().height(48.dp).padding(start = 12.dp), contentAlignment = Alignment.CenterStart) {
                            HmText("Item $i")
                        }
                    }
                }
            }
        }
    }
}
