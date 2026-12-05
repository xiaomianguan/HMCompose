package hmcompose.example

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import hmcompose.HmDropdownMenu
import hmcompose.HmMenuItem
import hmcompose.HmSelect
import hmcompose.HmText
import hmcompose.HmTextField
import hmcompose.HmTheme
import kotlinx.coroutines.delay

/** Mirrors `example-arkui/.../Inputs.ets`; [menu] opens the popup menu after 300ms. */
@Composable
fun InputsScene(menu: Boolean = false, tapToOpen: Boolean = false) {
    var search by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var typed by remember { mutableStateOf("Typed text") }
    var notes by remember { mutableStateOf("") }
    var selected by remember { mutableIntStateOf(0) }
    var showMenu by remember { mutableStateOf(false) }
    LaunchedEffect(menu) {
        if (menu) {
            delay(300)
            showMenu = true
        }
    }
    Column(
        Modifier.fillMaxSize().background(HmTheme.colors.background).windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(start = 16.dp, end = 16.dp, top = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        HmTextField(search, { search = it }, Modifier.fillMaxWidth(), placeholder = "Search", search = true)
        HmTextField(name, { name = it }, Modifier.fillMaxWidth(), placeholder = "Name")
        HmTextField(typed, { typed = it }, Modifier.fillMaxWidth())
        HmTextField(notes, { notes = it }, Modifier.fillMaxWidth().height(96.dp), placeholder = "Notes", singleLine = false)
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            HmSelect(listOf("First", "Second", "Third"), selected, { selected = it })
            Box {
                HmText("More actions", if (tapToOpen) Modifier.clickable { showMenu = true } else Modifier)
                HmDropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false },
                    items = listOf(HmMenuItem("Copy", {}), HmMenuItem("Share", {}), HmMenuItem("Delete", {})),
                )
            }
        }
    }
}
