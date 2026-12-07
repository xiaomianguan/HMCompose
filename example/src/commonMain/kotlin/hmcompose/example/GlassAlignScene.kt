package hmcompose.example

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import hmcompose.*

/** A dialog over 120px stripes: the blurred stripes inside the card must line up with the sharp ones outside. */
@Composable
fun GlassAlignScene() {
    Box(Modifier.fillMaxSize().drawBehind {
        var x = 0f
        while (x < size.width) {
            drawRect(Color.Black, Offset(x, 0f), Size(60f, size.height))
            drawRect(Color.White, Offset(x + 60f, 0f), Size(60f, size.height))
            x += 120f
        }
    })
    HmAlertDialog(true, {}, title = "Aligned?", message = "Stripes")
}
