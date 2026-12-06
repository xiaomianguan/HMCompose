package hmcompose.example

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import hmcompose.*

/** Mirrors `example-arkui/.../Forms.ets`. */
@Composable
fun FormsScene() {
    var password by remember { mutableStateOf("secret123") }
    var name by remember { mutableStateOf("Ab") }
    var bio by remember { mutableStateOf("Hello") }
    val list = rememberLazyListState()
    Column(
        Modifier.fillMaxSize().background(HmTheme.colors.background).windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(start = 16.dp, end = 16.dp, top = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        HmTextField(password, { password = it }, Modifier.fillMaxWidth(), placeholder = "Password", password = true)
        HmTextField(name, { name = it }, Modifier.fillMaxWidth(), placeholder = "Name", error = "At least 3 characters")
        HmTextField(bio, { bio = it }, Modifier.fillMaxWidth(), placeholder = "Bio", maxLength = 20, showCounter = true)
        LazyColumn(
            Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(20.dp)).hmScrollbar(list),
            state = list,
            flingBehavior = HmScrollDefaults.flingBehavior(),
        ) {
            items(20) { i ->
                HmSwipeActionItem(listOf(HmSwipeAction("Delete", {}))) {
                    Box(Modifier.fillMaxWidth().height(48.dp).background(HmTheme.colors.listCard).padding(start = 16.dp), contentAlignment = Alignment.CenterStart) {
                        HmText("Row $i")
                    }
                }
            }
        }
        HmToolBar(
            listOf(
                HmToolBarItem(HmIcon.Share, "Share", {}), HmToolBarItem(HmIcon.Copy, "Copy", {}, enabled = false),
                HmToolBarItem(HmIcon.Delete, "Delete", {}), HmToolBarItem(HmIcon.More, "More", {}),
            ),
        )
    }
}
