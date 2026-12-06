package hmcompose.example

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import hmcompose.*

/** Mirrors `example-arkui/.../Paging.ets`: a full-width swiper with solid red, green, and blue pages. */
@Composable
fun PagingScene() {
    val colors = listOf(Color(0xFFE84026), Color(0xFF41BA41), Color(0xFF0A59F7))
    val pager = rememberPagerState { colors.size }
    Column(Modifier.fillMaxSize().background(HmTheme.colors.background).windowInsetsPadding(WindowInsets.safeDrawing)) {
        HmSwiper(pager, { "Page ${it + 1}" }, Modifier.fillMaxWidth().height(300.dp)) { page ->
            Box(Modifier.fillMaxSize().background(colors[page]))
        }
    }
}
