**English** | [简体中文](Components.zh-CN.md)

# Component reference

All components are in the `hmcompose` package and must be used inside `HmTheme`. Sizes are in vp (dp) unless noted. The ArkUI component each one reproduces is given in parentheses. Measured details are in the [verification report](Verification.md).

- [Foundation](#foundation)
- [Buttons and selection](#buttons-and-selection)
- [Input](#input)
- [Pickers](#pickers)
- [Lists](#lists)
- [Navigation](#navigation)
- [Feedback](#feedback)
- [Charts](#charts)
- [Overlays](#overlays)
- [Text and gestures](#text-and-gestures)
- [Glass and motion](#glass-and-motion)

## Foundation

### HmTheme

```kotlin
fun HmTheme(
    dark: Boolean = isSystemInDarkTheme(),
    colors: HmColors = if (dark) hmDarkColors() else hmLightColors(),
    typography: HmTypography = /* HarmonyOS Sans */,
    icons: HmIconSet = /* current, HM Symbol at the root */,
    content: @Composable () -> Unit,
)
```

Provides colors, typography, icons, HarmonyOS overscroll, the overlay host, and `HmIndication` as `LocalIndication`: a #19000000 press tint (#0C000000 on hover, no focus tint), so any `clickable` gets the HarmonyOS press effect. See the [guide](Guide.md#theme).

### HmText

```kotlin
fun HmText(text: String, modifier: Modifier = Modifier, style: TextStyle = HmTheme.typography.body,
    color: Color = HmTheme.colors.text, maxLines: Int = Int.MAX_VALUE)
```

Text in HarmonyOS Sans with ellipsis overflow.

### HmIcon

```kotlin
fun HmIcon(icon: HmIcon, description: String?, modifier: Modifier = Modifier,
    tint: Color = HmTheme.colors.secondaryText, size: Dp = 24.dp)
```

Draws a semantic icon with the current `HmIconSet` (HM Symbol by default). Back, forward, and chevron icons mirror in right-to-left layouts. Every preset (HM Symbol, Solar Linear, MingCute regular) covers all entries:

Chevron, Add, Close, Search, Check, Back, Forward, Home, Favorites, More, Bell, Settings, DropDown, Profile, Edit, Delete, Share, Copy, Download, Upload, Refresh, Filter, Calendar, Clock, Camera, Image, Mail, Phone, Message, Location, Star, Lock, Unlock, Visible, Hidden, Info, Warning, Help, Link, Send, Mic, Play, Pause, Music, Video, Folder, Document, Cloud, Wifi, Bluetooth, Sun, Moon, Cart, Bookmark, Minus, ThumbUp, Scan, Grid, List, Menu, Palette.

`More` is HarmonyOS's `dot_grid_2x2`. As with Material's three dots, use it only for a button that opens a menu.

### HmDivider

```kotlin
fun HmDivider(modifier: Modifier = Modifier)
```

ArkUI `Divider`: a 1px hairline in `comp_divider` (#33000000).

### HmCard

```kotlin
fun HmCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit)
```

A 20vp-radius card in `comp_background_list_card`.

### HmBadge

```kotlin
fun HmBadge(text: String?, modifier: Modifier = Modifier)
```

ArkUI `Badge`: a 6vp dot when `text` is null or empty, otherwise a 16vp pill with 10vp white text on #E84026 (dark #D94838).

### HmBadgedBox

```kotlin
fun HmBadgedBox(count: Int, modifier: Modifier = Modifier, maxCount: Int = 99, content: @Composable () -> Unit)
fun HmBadgedBox(value: String?, modifier: Modifier = Modifier, visible: Boolean = value != null,
    content: @Composable () -> Unit)
```

ArkUI `Badge` around content, at the top end. A count badge starts 14vp inside the end edge and sits 2vp above the top; a count over `maxCount` shows as "99+", and 0 hides it. An empty `value` draws the dot flush in the corner.

## Buttons and selection

### HmButton

```kotlin
enum class HmButtonStyle { Filled, Tonal, Text }

fun HmButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true,
    style: HmButtonStyle = HmButtonStyle.Filled, small: Boolean = false, destructive: Boolean = false)
```

ArkUI `Button`: a 40vp capsule (28vp when `small`) with 16vp padding (8vp small) and medium text. `Filled` uses the brand color, `Tonal` the `subtle` fill, `Text` no fill. `destructive` uses the warning color. Pressing blends `interactive_pressed` over the button. The layout size is the visible size, with no larger touch box.

### HmIconButton

```kotlin
fun HmIconButton(icon: HmIcon, description: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true)
```

A 48vp circular icon button.

### HmToggleButton

```kotlin
fun HmToggleButton(text: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier, enabled: Boolean = true)
```

ArkUI `Toggle({ type: ToggleType.Button })`: a 28vp capsule with 8vp padding; brand at 20% (40% dark) when checked.

### HmCheckbox, HmRadioButton

```kotlin
fun HmCheckbox(checked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true)
fun HmRadioButton(selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true)
```

ArkUI `Checkbox` and `Radio`: 20vp circles that fill with the brand color and show a white check. They occupy 29.33 × 48vp, like ArkUI's layout box.

- **Press:** a 12.67vp circular halo darkens linearly toward the press color over about 170ms. List rows and other `clickable` surfaces show their press color within a frame and clear it over about 50ms, as Settings' rows do.
- **Checkbox:** the fill and check fade in within about 70ms of release.
- **Radio:** a radio losing its selection clears at once. The newly selected one fills about 100ms after release, easing in and out over 200ms.

### HmSwitch

```kotlin
fun HmSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier = Modifier,
    enabled: Boolean = true, glassBackdrop: HmBackdropState? = null)
```

ArkUI `Toggle({ type: ToggleType.Switch })`: a 36 × 20vp track with a 16vp thumb, occupying 40.67 × 48vp. With `glassBackdrop`, the track is drawn as thin glass over that content.

Motion measured on the switches in the Settings app:

- While pressed, the track darkens slightly.
- From the release, the thumb slides to the other end in about 150ms, fast off the mark, and the track recolors with it.
- The thumb is wrapped in a soft white glow while it moves.
- Just after arriving, it dips to about 88% opacity for about 60ms.

A bare ArkUI `Toggle` fades its thumb out and in instead. First-party apps don't.

### HmChip

```kotlin
enum class HmChipSize { Normal, Small }

fun HmChip(text: String, modifier: Modifier = Modifier, selected: Boolean = false, size: HmChipSize = HmChipSize.Normal,
    enabled: Boolean = true, onClose: (() -> Unit)? = null, onClick: (() -> Unit)? = null)
```

ArkUI advanced `Chip`: 36vp (normal) or 28vp (small) capsules with 16vp or 12vp padding, a #0C000000 fill (brand when selected), and a 14fp label (medium when selected). The close icon follows the label when `onClose` is set; ArkUI shows it by default.

### HmProgressButton

```kotlin
fun HmProgressButton(progress: Float, text: String, modifier: Modifier = Modifier, width: Dp = 160.dp,
    enabled: Boolean = true, onClick: () -> Unit = {})
```

ArkUI advanced `ProgressButton`: a 28vp capsule with a 1vp brand border; `progress` (0–100) fills from the start in brand at 20%, animating over 300ms. The 12fp label is centered.

### HmSegmentButton

```kotlin
enum class HmSegmentStyle { Tab, Capsule }

fun HmSegmentButton(items: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier, style: HmSegmentStyle = HmSegmentStyle.Tab)
```

ArkUI `SegmentButtonV2` (single selection), the version first-party apps use (Contacts). It has a 40vp track with the selected pill inset 3vp.

- **`Tab`:** a white pill (dark: #666666) on a #0C000000 track (dark: white at 10%). The selected label is black (dark: white).
- **`Capsule`:** a brand pill with a white label.
- **Unselected labels:** 70% black (dark: 70% white).
- **Motion:** the pill slides with ArkUI's `springMotion(0.347, 0.99)`.

### HmRating

```kotlin
fun HmRating(rating: Int, starDescription: (Int) -> String, modifier: Modifier = Modifier,
    stars: Int = 5, indicator: Boolean = false, onRatingChange: ((Int) -> Unit)? = null)
```

ArkUI `Rating` with whole-star steps, drawn with the system star outline: 28vp stars in #F7CE00 (dark #D1A738) over #19000000. `indicator = true` gives the 12vp read-only mini rating. Read-only when `onRatingChange` is null. A pressed star shows a faint 4vp-rounded highlight.

### HmCounter

```kotlin
fun HmCounter(value: Int, onValueChange: (Int) -> Unit, decreaseDescription: String, increaseDescription: String,
    modifier: Modifier = Modifier, range: IntRange = 0..99)
```

ArkUI `Counter`: 100×32vp with a 1vp border and 4vp radius; 32vp "-" and "+" buttons around a 36vp value cell. Buttons darken briefly when pressed and fade to 40% at the ends of `range`.

## Input

### HmTextField

```kotlin
fun HmTextField(value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier,
    placeholder: String = "", enabled: Boolean = true, singleLine: Boolean = true, search: Boolean = false,
    password: Boolean = false, error: String? = null, maxLength: Int? = null, showCounter: Boolean = false)
```

ArkUI `TextInput` (single line), `TextArea` (`singleLine = false`, give it a height), and `Search` (`search = true`). Fields are 40vp tall with a 20vp radius, a #0C000000 fill, 16×8vp padding, 16fp text, and a `font_secondary` placeholder. Search occupies 56vp with the 40vp field centered and a 16vp search icon 12vp from the start. Once it has text, a 16vp xmark clear button appears, centered 20vp from the end.

- `password` (`InputType.Password`) masks the text with dots on a 16vp pitch and adds a 24vp eye toggle 8vp from the end.
- `error` (`showError`) shows 12fp `warning` text 16vp in from the edges, 8vp below the field, with 8vp below the text.
- `maxLength` limits the input. With `showCounter`, a 10fp "5/20" counter is right-aligned under the field.

### HmSelect

```kotlin
fun HmSelect(options: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier, placeholder: String = "")
```

ArkUI `Select`: a white 40vp capsule with a shadow, the value in 16fp medium, and a dropdown triangle. Opens an `HmDropdownMenu`; the selected option is tinted.

### HmSlider

```kotlin
enum class HmSliderStyle { OutSet, InSet }

fun HmSlider(value: Float, onValueChange: (Float) -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true,
    steps: Int = 0, showSteps: Boolean = false, style: HmSliderStyle = HmSliderStyle.OutSet)
```

ArkUI `Slider`. `value` is 0–1; with `steps` > 0 it snaps to `steps` equal intervals, and `showSteps` draws 4vp track-colored dots on the empty part of the track. `OutSet`: a 16vp white block that travels 12vp inside the edges, on a 4vp track whose round caps reach 2vp past that travel. `InSet`: a 20vp track inset 6vp, with a 12vp block traveling 10vp inside its ends and the brand fill running to the block plus 10vp.

## Pickers

### HmTextPicker

```kotlin
fun HmTextPicker(options: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier, loop: Boolean = true)
```

ArkUI `TextPicker`: a 200vp wheel showing five options, with a 56vp selection band between two hairlines. The selected option is 20fp brand; others shrink and fade toward the edges. Drags move the wheel directly; on release it moves on a spring to the option ArkUI's friction would reach. It loops by default, like ArkUI.

### HmTimePicker

```kotlin
fun HmTimePicker(hour: Int, minute: Int, onChange: (hour: Int, minute: Int) -> Unit, modifier: Modifier = Modifier)
```

ArkUI `TimePicker` in 12-hour format: hour, minute, and AM/PM columns. `hour` is 0–23.

### HmDatePicker

```kotlin
fun HmDatePicker(year: Int, month: Int, day: Int, onChange: (year: Int, month: Int, day: Int) -> Unit,
    modifier: Modifier = Modifier, years: IntRange = 2000..2050)
```

ArkUI `DatePicker` with month, day, and year columns (en-US order). `month` is 1–12. The columns do not loop, matching the emulator.

### HmPickerColumn

```kotlin
fun HmPickerColumn(options: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier, wrap: Boolean = false)
```

The wheel column the pickers are built from. Use it to compose custom multi-column pickers.

## Lists

### HmListGroup

```kotlin
fun HmListGroup(modifier: Modifier = Modifier, dividerInset: Dp = 12.dp,
    dividerColor: Color = HmTheme.colors.divider, content: @Composable () -> Unit)
```

ArkUI `ListItemGroup` styled as a card: 20vp radius, 4vp inner padding, `comp_background_list_card` fill, and 0.5vp dividers inset 12vp between children (placed at fractional pixels, like ArkUI).

### HmListItem

```kotlin
fun HmListItem(title: String, modifier: Modifier = Modifier, subtitle: String? = null, value: String? = null,
    leading: (@Composable () -> Unit)? = null, trailing: (@Composable () -> Unit)? = null,
    arrow: Boolean? = null, onClick: (() -> Unit)? = null)
```

HDS `ComposeListItem`: at least 48vp tall (64vp with a subtitle), 12vp padding, a 16fp medium title, a 14fp secondary subtitle and value, and a navigation arrow. `arrow` defaults to showing on clickable rows without a `trailing` control.

### HmAlphabetIndexer

```kotlin
fun HmAlphabetIndexer(letters: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier,
    usingPopup: Boolean = false)
```

ArkUI `AlphabetIndexer`: 24vp-wide items on a 16vp pitch, centered in the available height, with 10vp gray letters; the selected letter is brand on a 10% brand circle. Touching selects the item under the finger and shows it pressed (a 16vp gray circle) until release. With `usingPopup`, a 56vp bubble shows the letter beside the top of the bar while touching, then fades out 2s after release.

### HmSubHeader

```kotlin
fun HmSubHeader(title: String, modifier: Modifier = Modifier, action: String? = null, onAction: (() -> Unit)? = null)
```

ArkUI advanced `SubHeader`: a 56vp section header with an 18fp bold title and an optional text-and-arrow action.

### HmSwipeActionItem

```kotlin
data class HmSwipeAction(val label: String, val onClick: () -> Unit, val color: Color? = null)

fun HmSwipeActionItem(actions: List<HmSwipeAction>, modifier: Modifier = Modifier, content: @Composable () -> Unit)
```

ArkUI `ListItem.swipeAction({ end })`. Swiping toward the start reveals 80vp action cells attached to the item's end (`warning` red by default, white 16fp labels). The item follows the finger 1:1. On release it springs open or closed, whichever is nearer, settling in about 380ms. Tapping an action closes the item.

### Modifier.hmScrollbar

```kotlin
fun Modifier.hmScrollbar(state: LazyListState): Modifier
fun Modifier.hmScrollbar(state: ScrollState): Modifier
```

ArkUI's default `scrollBar(BarState.Auto)`, which every ArkUI List and Scroll shows:

- The thumb is 4vp wide, 4vp from the end edge, black at 40% (white in dark mode), with an 8vp track inset and a 48vp minimum length.
- It fades in over 100ms while scrolling, stays for 2s after scrolling stops, and fades out over 250ms.
- A scrollable list also flashes it once when it first appears.

## Navigation

### HmTitleBar

```kotlin
enum class HmTitleMode { Full, Mini, Free }
data class HmTitleBarMenu(val icon: HmIcon, val label: String, val onClick: () -> Unit)

fun HmTitleBar(title: String, modifier: Modifier = Modifier, mode: HmTitleMode = HmTitleMode.Full,
    onBack: (() -> Unit)? = null, menus: List<HmTitleBarMenu> = emptyList(), backdrop: HmBackdropState? = null,
    state: HmTitleBarState? = null, backIcon: HmIcon = HmIcon.Chevron)

fun rememberHmTitleBarState(): HmTitleBarState  // collapsedFraction, nestedScrollConnection
```

ArkUI `Navigation` title.

- `Full` is 112vp: a 30fp bold title under a 56vp row of 40vp menu buttons.
- `Mini` is a single 56vp row with a 26fp title, as on first-party top-level pages (Settings, Gallery). Beside a back button, as on HdsNavDestination pages such as Settings > WLAN, the title is 20fp.
- The back button is a chevron, as in first-party apps. `backIcon = HmIcon.Back` gives bare ArkUI Navigation's arrow.
- `Free` is ArkUI's default mode, the one real HarmonyOS apps use. It starts as `Full` and collapses into the menu row as the content scrolls. Pass a `state` and add `Modifier.nestedScroll(state.nestedScrollConnection)` to the scrolling content.
  - The bar shrinks from 112 to 56vp, and the title scales from 30 to 26fp while it slides up, following the scroll 1:1.
  - A partial collapse settles to the nearer state when scrolling stops.

With more than three `menus`, the bar shows the first two plus a More button (`dot_grid_2x2`). The More button opens the rest in a menu aligned to its end, as ArkUI Navigation does.

```kotlin
val titleBar = rememberHmTitleBarState()
Column {
    HmTitleBar("Settings", mode = HmTitleMode.Free, menus = menus, state = titleBar)
    LazyColumn(Modifier.nestedScroll(titleBar.nestedScrollConnection)) { /* ... */ }
}
```

### HmEditableTitleBar

```kotlin
enum class HmEditableIcon { Cancel, Back }

fun HmEditableTitleBar(title: String, onCancel: () -> Unit, modifier: Modifier = Modifier,
    onSave: (() -> Unit)? = null, icon: HmEditableIcon = HmEditableIcon.Cancel,
    menus: List<HmTitleBarMenu> = emptyList())
```

ArkUI advanced component `EditableTitleBar`, the title bar of edit pages. It is a 56vp row:

- a 40vp xmark (or chevron) button on a `comp_background_tertiary` circle;
- a 20fp bold title 64vp from the start;
- with `onSave`, a checkmark save button at the end, after any `menus`.

### HmPageScaffold

```kotlin
enum class HmScrollEffect { None, GradientBlur }

fun HmPageScaffold(titleBar: @Composable () -> Unit, modifier: Modifier = Modifier,
    scrollEffect: HmScrollEffect = HmScrollEffect.GradientBlur, background: Color = HmTheme.colors.background,
    content: @Composable (PaddingValues) -> Unit)
```

A page laid out like first-party HarmonyOS apps (HdsNavigation in Settings and Gallery): the title bar is layered over the content, which scrolls underneath it. Pass the padding `content` receives to the scrolling container as content padding, so the first item starts below the bar.

`GradientBlur` is HDS's `GRADIENT_BLUR` with the adaptive system material. It's drawn with a variable-radius Gaussian shader (AGSL on Android 13+, SkSL on other platforms) at half resolution. On a Moto G54, scrolling under it renders at an 11ms median frame time; 10.7% of frames miss their deadline, against 3% without the effect. Android 12 falls back to a single masked blur level. Its profile, measured against an HdsNavigation over test stripes and the Settings app:

- In light mode the status bar strip turns opaque page color. In dark mode (measured in the Settings app) there is no opaque strip: the blur and a ≈41% black wash continue through the status bar, so it blends into the gradient.
- Below it, content is progressively blurred (σ ≈ 2.2vp, easing to 0 about 75vp further down) under a page-colored wash. The wash runs ≈86% → a ≈75% plateau → 0 by ≈82vp. In dark mode it's black, ≈41% → 38% → 0.
- About 15% of the fine detail shows through even where the blur is strongest.
- The effect fades in over the first 8vp of scrolling.

On Android 11 and earlier, which can't blur, only the wash is drawn.

```kotlin
HmPageScaffold(titleBar = { HmTitleBar("Settings", mode = HmTitleMode.Mini) }) { padding ->
    LazyColumn(contentPadding = padding) { /* ... */ }
}
```

### HmTitleBarButton

```kotlin
fun HmTitleBarButton(icon: HmIcon, description: String, onClick: () -> Unit, modifier: Modifier = Modifier,
    enabled: Boolean = true, backdrop: HmBackdropState? = null)
```

The 40vp circular glass button used in title bars. As on Gallery's title-bar buttons, pressing adds no tint. The icon fades toward 40% opacity while pressed and returns within about 200ms of release.

### HmBottomTabs

```kotlin
data class HmNavigationItem(val label: String, val icon: HmIcon)

fun HmBottomTabs(items: List<HmNavigationItem>, selectedIndex: Int, onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier, maskColor: Color = HmTheme.colors.background, edgeToEdge: Boolean = true,
    material: HmGlassMaterial = HmGlassDefaults.hdsTabBar(), content: @Composable (PaddingValues) -> Unit)
```

The floating bottom tabs of first-party apps (HdsTabs `barFloatingStyle`, as in Gallery), measured over test stripes:

- **The bar:** clear glass, the content beneath blurred at σ ≈ 11vp under about 35% white. In dark mode it's essentially clear blurred glass. `HmGlassDefaults.regular()` gives bare ArkUI's denser `ImmersiveMaterial` bar.
- **The mask:** behind the bar, content fades toward `maskColor` (black in dark mode) over about 55vp above the navigation area. It reaches about 70% there (dark: about 50%) and about 80% at the screen's edge. There's no blur in the mask.

Pressing stretches the bar toward the finger: the end nearest the touch moves out about 3vp, and it springs back on release, as in Gallery.

`content` receives padding that clears the bar.

With `edgeToEdge = true` (the default), content runs under the transparent Android navigation bar, and the bar floats above the bar's inset. Call `enableEdgeToEdge()` in the activity. `false` keeps everything above the inset.

### HmToolBar

```kotlin
data class HmToolBarItem(val icon: HmIcon, val label: String, val onClick: () -> Unit, val enabled: Boolean = true)

fun HmToolBar(items: List<HmToolBarItem>, modifier: Modifier = Modifier)
```

ArkUI advanced component `ToolBar`, the bottom action bar of content pages:

- 56vp tall, under a 1px divider, with 24vp side padding.
- Items share the width equally. Each is a 24vp icon over a 10fp medium label, 10vp below the divider.
- Disabled items are drawn at 40%.
- With more than five items, the first four stay and a More item opens the rest in a menu.

Place it above the navigation-bar inset.

### HmFloatingTabBar

```kotlin
fun HmFloatingTabBar(items: List<HmNavigationItem>, selectedIndex: Int, onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier, backdrop: HmBackdropState? = null,
    material: HmGlassMaterial = HmGlassDefaults.regular())
```

The floating glass bar on its own. It is 56vp tall and `80vp × n + 8vp` wide (full width from four tabs, with 16vp margins). Pressing shrinks the bar slightly, colors switch instantly, and the selected symbol plays the HM Symbol bounce. `HmBottomTabsDefaults` exposes its dimensions.

### HmTabBar

```kotlin
fun HmTabBar(labels: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier, containerColor: Color = HmTheme.colors.surface)
fun HmTabBar(labels: List<String>, pagerState: PagerState, modifier: Modifier = Modifier,
    containerColor: Color = HmTheme.colors.surface)
fun HmTabContent(pagerState: PagerState, modifier: Modifier = Modifier, content: @Composable (page: Int) -> Unit)
```

ArkUI `Tabs` with `SubTabBarStyle` tabs: 56vp tall, with the 16fp label 17vp from the top and a 2vp underline 8vp below the label. Switching tabs moves over Tabs' default 300ms `animationDuration`. The measured curve fits cubic-bezier(0.15, 0, 0.1, 1).

With a `PagerState`, the bar behaves like ArkUI `Tabs`:

- The underline follows `HmTabContent` while its pages are swiped.
- Tapping a tab scrolls the content there, passing through the pages in between.
- `HmTabContent` swipes with the Swiper's page-turn rules and spring.

```kotlin
val tabs = rememberPagerState { 3 }
HmTabBar(listOf("Recent", "Saved", "Shared"), tabs)
HmTabContent(tabs, Modifier.weight(1f)) { page -> /* ... */ }
```

### HmNavHost

```kotlin
fun <T : Any> HmNavHost(backStack: List<T>, onBack: () -> Unit, modifier: Modifier = Modifier,
    content: @Composable (T) -> Unit)
```

A page stack with ArkUI `Navigation`'s page transition, measured on HarmonyOS 7. Pushing or popping an entry animates it:

- The new page's edge sweeps in from the end while its content moves only half as far.
- The page below slides 20% of the width toward the start and dims under a 10% black mask.
- Both follow one critically damped spring (stiffness 325, damping 36.5), about 99% complete at 350ms.
- Pop is the exact reverse.

The host also handles the system back gesture (calling `onBack` while there is a page to pop), keeps each entry's saved state, blocks touches during a transition, and mirrors in RTL. Entries double as saved-state keys, so use stable, saveable values such as strings or enums.

```kotlin
val stack = remember { mutableStateListOf("home") }
HmNavHost(stack, onBack = { stack.removeAt(stack.lastIndex) }) { entry ->
    when (entry) {
        "home" -> HomePage(onOpen = { stack.add("detail") })
        else -> DetailPage()
    }
}
```

### HmTabs

```kotlin
fun HmTabs(labels: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier)
```

Equal-width rounded tab buttons, used for in-page switching.

### HmSwiper

```kotlin
fun HmSwiper(state: PagerState, pageDescription: (Int) -> String, modifier: Modifier = Modifier,
    page: @Composable BoxScope.(Int) -> Unit)
```

ArkUI `Swiper` with its dot indicator: 6vp dots and a 12×6vp selected pill, 8vp apart, centered 15.67vp above the bottom edge.

As measured on HarmonyOS 7, a release turns the page when the page is dragged past half its width, or when it's released faster than about 400vp/s. The page then settles on ArkUI's Swiper spring (stiffness 328, damping 34), with no overshoot.

### HmStepper

```kotlin
fun HmStepper(step: Int, steps: Int, backLabel: String, nextLabel: String, onStepChange: (Int) -> Unit,
    modifier: Modifier = Modifier, finishLabel: String? = null, onFinish: () -> Unit = {},
    content: @Composable (Int) -> Unit)
```

ArkUI `Stepper`: the step content is centered above a 48vp control row. "‹ Back" is hidden on the first step; on the last step the end button shows `finishLabel` without a chevron (ArkUI shows "Start"), or nothing when it is null; labels are 16fp medium with 6×12vp chevrons, 24vp from the edges, and show an 8vp-rounded pressed background.

## Feedback

### HmProgress

```kotlin
enum class HmProgressType { Linear, Ring, Eclipse, Capsule }

fun HmProgress(value: Float, modifier: Modifier = Modifier, type: HmProgressType = HmProgressType.Linear)
```

ArkUI `Progress`. `Linear`: a 4vp track with a brand fill. `Ring`: a 72vp ring with a gradient (light to dark blue) whose rounded start cap stays light. `Eclipse`: a disc in the track color filled by a growing crescent. `Capsule`: a capsule in white at 20% with a 1vp emphasize border, filled from the start in emphasize at 20% (dark 40%). `value` is 0–1; changes animate.

## Charts

### HmGauge

```kotlin
fun HmGauge(value: Float, modifier: Modifier = Modifier, min: Float = 0f, max: Float = 100f,
    startAngle: Float = 0f, endAngle: Float = 360f, colors: List<Color>? = null, strokeWidth: Dp = 4.dp,
    showIndicator: Boolean = true, shadow: Boolean = true)
```

ArkUI `Gauge`, ported from the engine. With `colors = null` the whole track carries the default green → yellow → red gradient and only the indicator moves. One color gives the monochrome gauge: the track in that color at 20% with the value arc on top. The track has round caps and a blurred shadow, and a rounded triangle indicator sits 8vp inside it. Value changes use a responsive spring (0.416, 0.99).

### HmDataPanel

```kotlin
enum class HmDataPanelType { Circle, Line }

fun HmDataPanel(values: List<Float>, modifier: Modifier = Modifier, max: Float = 100f,
    type: HmDataPanelType = HmDataPanelType.Circle, colors: List<Pair<Color, Color>>? = null, shadow: Boolean = true)
```

ArkUI `DataPanel`, up to nine values. `Circle`: a 24vp ring whose round-capped segments overlap like the engine's, each with its theme gradient and a tight shadow. `Line`: a bar clipped to a 4vp radius with 1vp white gaps. The circle sweeps in over 1200ms on the engine's time-scaled spring curve when it appears and when its values change.

### HmLoadingProgress

```kotlin
fun HmLoadingProgress(modifier: Modifier = Modifier, size: Dp = 32.dp,
    color: Color = if (HmTheme.dark) Color(0x99FFFFFF) else Color(0xFF666666))
```

ArkUI `LoadingProgress`: a comet orbiting a ring on a tilted 3D path, ported from the ArkUI engine and matched to the emulator frame by frame. In dark mode with the default color, the ring glows like HarmonyOS.

### HmRefresh

```kotlin
fun HmRefresh(refreshing: Boolean, onRefresh: () -> Unit, modifier: Modifier = Modifier, content: @Composable () -> Unit)
```

ArkUI `Refresh` (pull to refresh) around a scrollable. Pulling down at the top moves the content with ArkUI's refresh friction and reveals a 32vp `HmLoadingProgress`, centered in the gap, that grows as you pull. Released beyond 64vp it calls `onRefresh` and holds at 64vp while `refreshing` is true; when `refreshing` turns false the content returns to the top over 300ms.

```kotlin
var refreshing by remember { mutableStateOf(false) }
HmRefresh(refreshing, onRefresh = { refreshing = true; reload { refreshing = false } }) {
    LazyColumn(flingBehavior = HmScrollDefaults.flingBehavior()) { ... }
}
```

`HmLoadingProgress(pullProgress = …)` shows the still "follow" pose used during the pull.

### HmToastHost

```kotlin
fun rememberHmToastState(): HmToastState     // HmToastState.show(text, durationMillis = 1500)
fun HmToastHost(state: HmToastState)
```

ArkUI `promptAction.showToast`: a light pill (36vp minimum height) 80vp above the navigation area, fading in and out.

## Overlays

### HmAlertDialog

```kotlin
data class HmDialogButton(val text: String, val onClick: () -> Unit, val destructive: Boolean = false)

fun HmAlertDialog(visible: Boolean, onDismissRequest: () -> Unit, title: String? = null, message: String? = null,
    buttons: List<HmDialogButton> = emptyList(), content: (@Composable ColumnScope.() -> Unit)? = null)
```

ArkUI `showAlertDialog`: a 32vp-radius card 16vp from the screen edges over a #33000000 mask.

Every dialog follows `LocalHmDialogAlignment` (`HmDialogAlignment.Default`, `Center`, `Bottom`). `Default` is ArkUI's: at the bottom on phones (windows under 600vp wide), 16vp above the navigation bar or keyboard, and centered on wider windows. The card stays 16vp clear of the status bar too; when it runs out of height the title and buttons stay put and the message and content scroll between them (with very little room, under 280vp, the title scrolls too). Content therefore sits in a scrolling column: give anything that scrolls on its own (a `LazyColumn`) or fills the height a bounded height first (`heightIn(max = …)`), or it is measured with an infinite height and fails.

- Text sits on fixed baselines, and a single-line message is centered. A dialog with only a message has its own measured layout.
- `content` (a text field, a grid) goes under the title and message as in `HmSelectDialog`: 21.67vp below the last baseline above it, with the button baseline 33vp below it.
- It opens from 0.4× on a spring that overshoots slightly, growing from just below the card. It closes by shrinking and fading.
- Tapping a button calls its action and then `onDismissRequest`.
- The system back gesture also dismisses it.
- Opening it clears focus, so a text field underneath hides the keyboard.
- **Material,** measured against Gallery's dialogs: the card color at about 91.5% over the content beneath, blurred at σ ≈ 10vp.

### HmSelectDialog

```kotlin
fun HmSelectDialog(visible: Boolean, onDismissRequest: () -> Unit, title: String, options: List<String>,
    selectedIndex: Int, onSelect: (Int) -> Unit, cancelText: String = "Cancel")
```

ArkUI advanced component `SelectDialog`: a title over single-choice rows (48vp, 16fp medium, 1px dividers) and a Cancel button. As on HarmonyOS 7, only the chosen row shows its radio, a filled 20vp check circle. Choosing a row calls `onSelect` and closes the dialog.

### HmConfirmDialog

```kotlin
fun HmConfirmDialog(visible: Boolean, onDismissRequest: () -> Unit, title: String, message: String,
    checkLabel: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit, buttons: List<HmDialogButton>)
```

ArkUI advanced component `ConfirmDialog`: an alert dialog with a "don't ask again" checkbox (a 20vp circle and a 14fp medium label) under its 16fp medium message.

### HmLoadingDialog

```kotlin
fun HmLoadingDialog(visible: Boolean, message: String, onDismissRequest: () -> Unit = {})
```

ArkUI advanced component `LoadingDialog`: a 96vp card with a 16fp message and a 40vp `HmLoadingProgress` at its end. Tapping the mask does not dismiss it. The back gesture calls `onDismissRequest`.

### HmBottomSheet

```kotlin
enum class HmSheetSize { Medium, Large }

fun HmBottomSheet(visible: Boolean, onDismissRequest: () -> Unit, title: String? = null,
    size: HmSheetSize = HmSheetSize.Medium, content: @Composable ColumnScope.() -> Unit)
```

ArkUI `bindSheet`: 60% of the window (`Medium`), or up to 8vp below the status bar (`Large`, as the Files app's privacy sheet is), 32vp top corners, a 56vp header with a 20vp bold title and a 40vp close button, sliding up on ArkUI's critically damped spring.

### HmDropdownMenu

```kotlin
data class HmMenuItem(val text: String, val onClick: () -> Unit, val enabled: Boolean = true, val icon: HmIcon? = null)

fun BoxScope.HmDropdownMenu(expanded: Boolean, onDismissRequest: () -> Unit, items: List<HmMenuItem>,
    modifier: Modifier = Modifier, selectedIndex: Int = -1)
```

A HarmonyOS menu, measured against the Gallery app's menus. Call it inside the `Box` that holds its anchor. It renders in the theme's overlay layer, so it can blur the content beneath it.

- **Material:** the content beneath, blurred (σ ≈ 10vp), under about 62% white. There's no mask over the page.
- **Opening:** it grows from the anchor corner on a critically damped spring (from 0.1×) and is opaque within about 50ms. Meanwhile it drifts about 14vp away from its aligned edge and about 8vp down, then back.
- **Closing:** it fades out over about 120ms while shrinking toward the anchor corner.
- **Dismissing:** a tap outside closes it, and the system back gesture does too.

- It opens 8vp below the anchor, start-aligned, at least 144vp wide, with a 20vp radius and 48vp items.
- When it doesn't fit start-aligned (for example, under a button at the end edge), it aligns to the anchor's end and grows from that corner instead.
- An item `icon` is drawn at 24vp, 8vp before the text.

### HmPopupTip

```kotlin
enum class HmPopupPlacement { Bottom, Top }

fun BoxScope.HmPopupTip(visible: Boolean, message: String, onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier, placement: HmPopupPlacement = HmPopupPlacement.Bottom)
```

A HarmonyOS tip bubble, measured against the Contacts app's tip. Call it inside the `Box` that holds its anchor.

- **Shape:** a light bubble (20vp radius, 40vp tall, about 10.5vp of side padding, 14fp text) with a 16×8vp rounded arrow whose tip is 8vp from the anchor.
- **Position:** centered on the anchor but kept 9.33vp from the window edges. The arrow still points at the anchor.
- **Motion:** it fades in over 250ms while sliding 8px toward the anchor, and hides in 100ms.
- **Layering:** it renders in the theme's overlay layer, so its shadow isn't clipped. It doesn't block touches: a tap outside dismisses it and still reaches the content beneath.

### HmOverlay

```kotlin
fun HmOverlay(content: @Composable () -> Unit)
```

Shows `content` above the whole window while it is composed. The building block for the overlays above.

## Text and gestures

### HmHyperlink

```kotlin
fun HmHyperlink(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true)
```

ArkUI `Hyperlink`: 16fp text in #0A59F7 (dark #5291FF) with a #19000000 pressed background.

### HmMarquee

```kotlin
fun HmMarquee(text: String, modifier: Modifier = Modifier, start: Boolean = true, step: Dp = 6.dp,
    loop: Int = -1, fromStart: Boolean = true)
```

ArkUI `Marquee`: text wider than the box scrolls linearly by `step` every 85ms. With `fromStart` the first pass starts at the start edge; later passes enter from the end edge. `loop` < 0 repeats forever.

### HmPatternLock

```kotlin
fun HmPatternLock(modifier: Modifier = Modifier, sideLength: Dp = 288.dp, onPatternComplete: (List<Int>) -> Unit = {})
```

ArkUI `PatternLock`, ported from the engine: a 3×3 grid of 6vp dots. A chosen dot grows to 7vp, gains an 11vp background circle on a responsive spring, and sends out a blurred light ring (6→37.5vp over 500ms). Chosen dots are joined by a 12vp path in #33000000 that is cut out under the dots and follows the finger; dots jumped over are added. `onPatternComplete` receives the indices 0–8 (row-major) on release; the next touch clears the pattern.

## Glass and motion

### HmGlass

```kotlin
fun rememberHmBackdrop(): HmBackdropState
fun Modifier.hmBackdrop(state: HmBackdropState): Modifier

fun HmGlass(backdrop: HmBackdropState?, modifier: Modifier = Modifier, shape: Shape = RoundedCornerShape(24.dp),
    material: HmGlassMaterial = HmGlassDefaults.regular(), content: @Composable BoxScope.() -> Unit)
```

Immersive glass that blurs the content recorded by `hmBackdrop`. `HmGlassMaterial` holds the blur radius, saturation, overlay and fallback colors, rim, and shadow; `HmGlassDefaults.regular()` and `.thin()` provide the HarmonyOS presets. See the [guide](Guide.md#glass).

### HmOverscroll and HmScrollDefaults

`HmOverscroll.Factory` is the ArkUI spring edge effect, installed by `HmTheme`. A fling bounces only when it actually hits an edge. The scrollable's own fling always runs, so a pager released mid-stretch still snaps to a page. `HmScrollDefaults.flingBehavior()` is ArkUI's fling (exponential decay). See the [guide](Guide.md#scrolling).

### HmSymbolEffects

`HmSymbolEffects.bounce(animatable)` and `rememberHmSymbolBounce(trigger)` play the HM Symbol bounce effect.
