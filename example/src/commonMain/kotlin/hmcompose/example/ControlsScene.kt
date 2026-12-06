package hmcompose.example

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import hmcompose.HmBadgedBox
import hmcompose.HmCounter
import hmcompose.HmProgress
import hmcompose.HmProgressType
import hmcompose.HmRating
import hmcompose.HmTextField
import hmcompose.HmTheme

/** Mirrors `example-arkui/.../Controls.ets`. */
@Composable
fun ControlsScene() {
    var quantity by remember { mutableIntStateOf(3) }
    var rating by remember { mutableIntStateOf(3) }
    var notes by remember { mutableStateOf("") }
    var text by remember { mutableStateOf("Two lines of text\nin a text area") }
    Column(
        Modifier.fillMaxSize().background(HmTheme.colors.background).windowInsetsPadding(WindowInsets.safeDrawing).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        HmCounter(quantity, { quantity = it }, "Decrease", "Increase", range = 0..9)
        HmRating(rating, { "$it stars" }, onRatingChange = { rating = it })
        HmRating(4, { "$it stars" }, indicator = true)
        Row(horizontalArrangement = Arrangement.spacedBy(40.dp)) {
            HmBadgedBox(3) { Tile() }
            HmBadgedBox(120) { Tile() }
            HmBadgedBox("") { Tile() }
        }
        HmProgress(0.4f)
        HmProgress(0.4f, Modifier.width(200.dp).height(40.dp), type = HmProgressType.Capsule)
        HmProgress(0.4f, Modifier.size(48.dp), type = HmProgressType.Eclipse)
        HmTextField(notes, { notes = it }, Modifier.fillMaxWidth().height(80.dp), placeholder = "Notes", singleLine = false)
        HmTextField(text, { text = it }, Modifier.fillMaxWidth(), singleLine = false)
    }
}

@Composable
private fun Tile() = Box(Modifier.size(48.dp).background(Color(0x33007DFF), RoundedCornerShape(12.dp)))
