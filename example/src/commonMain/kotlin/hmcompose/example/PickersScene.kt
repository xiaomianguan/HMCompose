package hmcompose.example

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import hmcompose.HmDatePicker
import hmcompose.HmTextPicker
import hmcompose.HmTheme
import hmcompose.HmTimePicker

/** Mirrors `example-arkui/.../Pickers.ets`. */
@Composable
fun PickersScene() {
    val fruits = listOf("Apple", "Banana", "Cherry", "Grape", "Lemon", "Mango", "Orange", "Peach")
    var fruit by rememberSaveable { mutableIntStateOf(3) }
    var hour by rememberSaveable { mutableIntStateOf(9) }
    var minute by rememberSaveable { mutableIntStateOf(41) }
    var year by rememberSaveable { mutableIntStateOf(2026) }
    var month by rememberSaveable { mutableIntStateOf(12) }
    var day by rememberSaveable { mutableIntStateOf(5) }
    Column(
        Modifier.fillMaxSize().background(HmTheme.colors.background).windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(start = 16.dp, end = 16.dp, top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        HmTextPicker(fruits, fruit, { fruit = it })
        HmTimePicker(hour, minute, { h, m -> hour = h; minute = m })
        HmDatePicker(year, month, day, { y, mo, d -> year = y; month = mo; day = d })
    }
}
