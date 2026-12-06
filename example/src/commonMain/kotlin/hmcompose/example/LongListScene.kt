package hmcompose.example

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import hmcompose.HmScrollDefaults
import hmcompose.HmText

/** Mirrors `example-arkui/.../LongList.ets`: 80 rows of 56vp, red channel = row index × 3. */
@Composable
fun LongListScene() {
    LazyColumn(Modifier.fillMaxSize(), flingBehavior = HmScrollDefaults.flingBehavior()) {
        items(80) { i ->
            Box(
                Modifier.fillMaxWidth().height(56.dp).background(Color(i * 3, 120, 200)),
                contentAlignment = Alignment.Center, // ArkUI ListItem centers its child.
            ) {
                HmText("Row $i", Modifier.padding(start = 16.dp))
            }
        }
    }
}
