package hmcompose.example.gallery

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import hmcompose.*

private data class Message(val id: Int, val sender: String, val subject: String, val time: String)

private val Senders = listOf("Lina Chen", "Travel desk", "Mia Wong", "Photo backup", "Team calendar", "Leo Park")
private val Subjects = listOf(
    "Dinner on Friday?", "Your boarding pass is ready", "Slides for Monday", "1,024 photos backed up",
    "Weekly sync moved to 3 PM", "Re: Weekend hike",
)

/** An inbox: rows with swipe actions, ArkUI's default list scroll bar, and a bottom toolbar. */
@Composable
internal fun InboxPage() {
    val navigator = LocalNavigator.current
    val toast = LocalToast.current
    val messages = remember {
        List(24) { Message(it, Senders[it % Senders.size], Subjects[it % Subjects.size], "${9 + it % 12}:${(it * 7 % 60).toString().padStart(2, '0')}") }
            .toMutableStateList()
    }
    val colors = HmTheme.colors
    Column(Modifier.fillMaxSize().background(colors.background).windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))) {
        HmTitleBar("Inbox", mode = HmTitleMode.Mini, onBack = navigator::pop)
        val list = rememberLazyListState()
        LazyColumn(
            Modifier.weight(1f).fillMaxWidth().graphicsLayer { clip = true }.hmScrollbar(list),
            state = list,
            flingBehavior = HmScrollDefaults.flingBehavior(),
            contentPadding = PaddingValues(16.dp),
        ) {
            itemsIndexed(messages, key = { _, m -> m.id }) { index, message ->
                val top = if (index == 0) 20.dp else 0.dp
                val bottom = if (index == messages.lastIndex) 20.dp else 0.dp
                HmSwipeActionItem(
                    listOf(
                        HmSwipeAction("Delete", { messages.remove(message); toast.show("Deleted") }),
                    ),
                    Modifier.animateItem().clip(RoundedCornerShape(top, top, bottom, bottom)),
                ) {
                    HmListItem(
                        message.sender,
                        Modifier.background(colors.listCard),
                        subtitle = message.subject,
                        value = message.time,
                        arrow = false,
                        onClick = { toast.show(message.subject) },
                    )
                }
            }
        }
        HmToolBar(
            listOf(
                HmToolBarItem(HmIcon.Edit, "Compose", { toast.show("New message") }),
                HmToolBarItem(HmIcon.Refresh, "Refresh", { toast.show("Up to date") }),
                HmToolBarItem(HmIcon.Folder, "Move", {}, enabled = false),
                HmToolBarItem(HmIcon.Delete, "Delete all", { messages.clear() }),
                HmToolBarItem(HmIcon.Star, "Starred", { toast.show("No starred mail") }),
                HmToolBarItem(HmIcon.Settings, "Settings", { toast.show("Mail settings") }),
            ),
            Modifier.background(colors.background),
        )
        // Edge to edge: the toolbar sits above the transparent system navigation bar.
        Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
    }
}

/** An edit page: EditableTitleBar (cancel / save) over a form, asking before discarding changes. */
@Composable
internal fun EditProfilePage() {
    val navigator = LocalNavigator.current
    val toast = LocalToast.current
    var name by rememberSaveable { mutableStateOf("Lina Chen") }
    var bio by rememberSaveable { mutableStateOf("Hiking, film photography, and noodles.") }
    var password by rememberSaveable { mutableStateOf("") }
    var online by rememberSaveable { mutableStateOf(true) }
    var discard by rememberSaveable { mutableStateOf(false) }
    val changed = name != "Lina Chen" || bio != "Hiking, film photography, and noodles." || password.isNotEmpty() || !online
    val colors = HmTheme.colors
    Column(Modifier.fillMaxSize().background(colors.background).windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))) {
        HmEditableTitleBar(
            "Edit profile",
            onCancel = { if (changed) discard = true else navigator.pop() },
            onSave = if (name.isBlank()) null else ({ toast.show("Profile saved"); navigator.pop() }),
        )
        val scroll = rememberScrollState()
        Column(
            Modifier.weight(1f).fillMaxWidth().hmScrollbar(scroll).verticalScroll(scroll)
                .padding(horizontal = 16.dp).windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom)),
        ) {
            HmSubHeader("Name")
            HmTextField(name, { name = it }, Modifier.fillMaxWidth(), placeholder = "Name", error = if (name.isBlank()) "Enter a name" else null)
            HmSubHeader("Bio")
            HmTextField(bio, { bio = it }, Modifier.fillMaxWidth(), placeholder = "About you", maxLength = 60, showCounter = true)
            HmSubHeader("New password")
            HmTextField(password, { password = it }, Modifier.fillMaxWidth(), placeholder = "Leave empty to keep", password = true)
            HmSubHeader("Privacy")
            HmListGroup {
                HmListItem("Show online status", trailing = { HmSwitch(online, { online = it }) })
            }
            Spacer(Modifier.height(24.dp))
        }
    }
    HmAlertDialog(
        discard, { discard = false },
        title = "Discard changes?",
        message = "Your edits to this profile will be lost.",
        buttons = listOf(HmDialogButton("Keep editing", {}), HmDialogButton("Discard", { navigator.pop() }, destructive = true)),
    )
}
