[English](Components.md) | **简体中文**

# 组件参考

所有组件都位于 `hmcompose` 包中，且必须在 `HmTheme` 内使用。除非另有说明，尺寸单位均为 vp（dp）。括号中注明了每个组件复刻的 ArkUI 组件。测量细节见[核对报告](Verification.zh-CN.md)。

- [基础](#基础)
- [按钮与选择](#按钮与选择)
- [输入](#输入)
- [选择器](#选择器)
- [列表](#列表)
- [导航](#导航)
- [反馈](#反馈)
- [图表](#图表)
- [浮层](#浮层)
- [文本与手势](#文本与手势)
- [玻璃与动效](#玻璃与动效)

## 基础

### HmTheme

```kotlin
fun HmTheme(
    dark: Boolean = isSystemInDarkTheme(),
    colors: HmColors = if (dark) hmDarkColors() else hmLightColors(),
    typography: HmTypography = /* HarmonyOS Sans */,
    icons: HmIconSet = /* 当前图标集，根部为 HM Symbol */,
    content: @Composable () -> Unit,
)
```

提供颜色、字体排印、图标、HarmonyOS 越界回弹、浮层宿主，并以 `LocalIndication` 提供 `HmIndication`：按下时叠加 #19000000（悬停 #0C000000，聚焦不着色），因此任何 `clickable` 都带有 HarmonyOS 的按压效果。见[使用指南](Guide.zh-CN.md#主题)。

### HmText

```kotlin
fun HmText(text: String, modifier: Modifier = Modifier, style: TextStyle = HmTheme.typography.body,
    color: Color = HmTheme.colors.text, maxLines: Int = Int.MAX_VALUE)
```

使用 HarmonyOS Sans 显示文字，超出部分以省略号截断。

### HmIcon

```kotlin
fun HmIcon(icon: HmIcon, description: String?, modifier: Modifier = Modifier,
    tint: Color = HmTheme.colors.secondaryText, size: Dp = 24.dp)
```

用当前 `HmIconSet`（默认为 HM Symbol）绘制语义图标。返回、前进与箭头图标在从右到左布局中会镜像。每个预设（HM Symbol、Solar Linear、MingCute regular）都覆盖全部条目：

Chevron、Add、Close、Search、Check、Back、Forward、Home、Favorites、More、Bell、Settings、DropDown、Profile、Edit、Delete、Share、Copy、Download、Upload、Refresh、Filter、Calendar、Clock、Camera、Image、Mail、Phone、Message、Location、Star、Lock、Unlock、Visible、Hidden、Info、Warning、Help、Link、Send、Mic、Play、Pause、Music、Video、Folder、Document、Cloud、Wifi、Bluetooth、Sun、Moon、Cart、Bookmark、Minus、ThumbUp、Scan、Grid、List、Menu、Palette。

`More` 即 HarmonyOS 的 `dot_grid_2x2`。与 Material 的三点图标一样，它只用于打开菜单的按钮。

### HmDivider

```kotlin
fun HmDivider(modifier: Modifier = Modifier)
```

ArkUI `Divider`：`comp_divider`（#33000000）颜色的 1px 细线。

### HmCard

```kotlin
fun HmCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit)
```

圆角 20vp、填充 `comp_background_list_card` 的卡片。

### HmBadge

```kotlin
fun HmBadge(text: String?, modifier: Modifier = Modifier)
```

ArkUI `Badge`：`text` 为 null 或空时显示 6vp 圆点，否则显示 16vp 高的胶囊，10vp 白色文字，底色 #E84026（深色 #D94838）。

### HmBadgedBox

```kotlin
fun HmBadgedBox(count: Int, modifier: Modifier = Modifier, maxCount: Int = 99, content: @Composable () -> Unit)
fun HmBadgedBox(value: String?, modifier: Modifier = Modifier, visible: Boolean = value != null,
    content: @Composable () -> Unit)
```

包裹内容的 ArkUI `Badge`，位于顶部末端。数字角标的起始边位于末端边缘内 14vp，并高出顶部 2vp；超过 `maxCount` 时显示为 "99+"，为 0 时隐藏。`value` 为空字符串时在角落绘制圆点。

## 按钮与选择

### HmButton

```kotlin
enum class HmButtonStyle { Filled, Tonal, Text }

fun HmButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true,
    style: HmButtonStyle = HmButtonStyle.Filled, small: Boolean = false, destructive: Boolean = false)
```

ArkUI `Button`：40vp 胶囊（`small` 时为 28vp），内边距 16vp（小号 8vp），中粗文字。`Filled` 使用品牌色，`Tonal` 使用 `subtle` 填充，`Text` 无填充。`destructive` 使用警示色。按下时叠加 `interactive_pressed`。布局尺寸即可见尺寸，不额外扩大触摸区域。

### HmIconButton

```kotlin
fun HmIconButton(icon: HmIcon, description: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true)
```

48vp 圆形图标按钮。

### HmToggleButton

```kotlin
fun HmToggleButton(text: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier, enabled: Boolean = true)
```

ArkUI `Toggle({ type: ToggleType.Button })`：28vp 胶囊，内边距 8vp；选中时为 20%（深色 40%）的品牌色。

### HmCheckbox、HmRadioButton

```kotlin
fun HmCheckbox(checked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true)
fun HmRadioButton(selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true)
```

ArkUI `Checkbox` 与 `Radio`：20vp 圆形，选中后填充品牌色并显示白色对勾。与 ArkUI 的布局盒一样占用 29.33 × 48vp。

- **按下：**12.67vp 的圆形光晕在约 170ms 内线性加深到按压色。列表行等 `clickable` 区域与设置应用的列表行一致：一帧内显示按压色，约 50ms 内消失。
- **Checkbox：**松手后约 70ms 内，填充与对勾一起淡入。
- **Radio：**失去选中的单选框立即清除；新选中的在松手约 100ms 后开始填充，以 200ms 缓入缓出完成。

### HmSwitch

```kotlin
fun HmSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier = Modifier,
    enabled: Boolean = true, glassBackdrop: HmBackdropState? = null)
```

ArkUI `Toggle({ type: ToggleType.Switch })`：36 × 20vp 轨道、16vp 滑块，占用 40.67 × 48vp。传入 `glassBackdrop` 时，轨道以轻薄玻璃的形式绘制在该内容之上。

动效依据设置应用中的开关实测：

- 按下时轨道略微变暗。
- 松手后滑块约 150ms 滑到另一端，起步迅速，轨道颜色随之变化。
- 滑块移动时带有柔和的白色光晕。
- 到位后不透明度短暂降至约 88%，持续约 60ms。

原生 ArkUI `Toggle` 则是让滑块淡出再淡入，第一方应用并非如此。

### HmChip

```kotlin
enum class HmChipSize { Normal, Small }

fun HmChip(text: String, modifier: Modifier = Modifier, selected: Boolean = false, size: HmChipSize = HmChipSize.Normal,
    enabled: Boolean = true, onClose: (() -> Unit)? = null, onClick: (() -> Unit)? = null)
```

ArkUI 高级组件 `Chip`：36vp（常规）或 28vp（小号）胶囊，内边距 16vp 或 12vp，填充 #0C000000（选中时为品牌色），14fp 文字（选中时中粗）。设置 `onClose` 时关闭图标紧跟在文字之后；ArkUI 默认显示该图标。

### HmProgressButton

```kotlin
fun HmProgressButton(progress: Float, text: String, modifier: Modifier = Modifier, width: Dp = 160.dp,
    enabled: Boolean = true, onClick: () -> Unit = {})
```

ArkUI 高级组件 `ProgressButton`：带 1vp 品牌色描边的 28vp 胶囊；`progress`（0–100）以 20% 品牌色从起始端填充，变化时以 300ms 动画过渡。12fp 文字居中。

### HmSegmentButton

```kotlin
enum class HmSegmentStyle { Tab, Capsule }

fun HmSegmentButton(items: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier, style: HmSegmentStyle = HmSegmentStyle.Tab)
```

ArkUI `SegmentButtonV2`（单选），即第一方应用（联系人）使用的版本。轨道高 40vp，选中块内缩 3vp。

- **`Tab`：**#0C000000 轨道（深色为 10% 白色）上的白色选中块（深色为 #666666），选中文字为黑色（深色为白色）。
- **`Capsule`：**品牌色选中块配白色文字。
- **未选中文字：**70% 黑色（深色为 70% 白色）。
- **动效：**选中块以 ArkUI 的 `springMotion(0.347, 0.99)` 滑动。

### HmRating

```kotlin
fun HmRating(rating: Int, starDescription: (Int) -> String, modifier: Modifier = Modifier,
    stars: Int = 5, indicator: Boolean = false, onRatingChange: ((Int) -> Unit)? = null)
```

ArkUI `Rating`，以整星为步进，使用系统星形轮廓：28vp 星形，点亮为 #F7CE00（深色 #D1A738），未点亮为 #19000000。`indicator = true` 时为 12vp 只读迷你评分。`onRatingChange` 为 null 时只读。按下的星形会显示淡淡的 4vp 圆角高亮。

### HmCounter

```kotlin
fun HmCounter(value: Int, onValueChange: (Int) -> Unit, decreaseDescription: String, increaseDescription: String,
    modifier: Modifier = Modifier, range: IntRange = 0..99)
```

ArkUI `Counter`：100×32vp，1vp 边框，4vp 圆角；宽 36vp 的数值格两侧为 32vp 的 "-" 与 "+" 按钮。按下时按钮短暂变暗，到达 `range` 两端时变为 40% 不透明度。

## 输入

### HmTextField

```kotlin
fun HmTextField(value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier,
    placeholder: String = "", enabled: Boolean = true, singleLine: Boolean = true, search: Boolean = false,
    password: Boolean = false, error: String? = null, maxLength: Int? = null, showCounter: Boolean = false)
```

对应 ArkUI `TextInput`（单行）、`TextArea`（`singleLine = false`，需要指定高度）和 `Search`（`search = true`）。输入框高 40vp，圆角 20vp，填充 #0C000000，内边距 16×8vp，16fp 文字，占位文字为 `font_secondary`。Search 占 56vp，40vp 输入框垂直居中，16vp 搜索图标距起始边 12vp；有文字后显示 16vp 的 xmark 清除按钮，其中心距末端 20vp。

- `password`（`InputType.Password`）用间距 16vp 的圆点遮盖文字，并在距末端 8vp 处添加 24vp 的眼睛切换按钮。
- `error`（`showError`）在输入框下方 8vp 处显示 12fp `warning` 色文字，左右缩进 16vp，文字下方留 8vp。
- `maxLength` 限制输入长度；开启 `showCounter` 时，输入框下方右对齐显示 10fp 的“5/20”计数。

### HmSelect

```kotlin
fun HmSelect(options: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier, placeholder: String = "")
```

ArkUI `Select`：带阴影的白色 40vp 胶囊，以 16fp 中粗显示当前值并附下拉三角。点击打开 `HmDropdownMenu`，已选项以品牌色标出。

### HmSlider

```kotlin
enum class HmSliderStyle { OutSet, InSet }

fun HmSlider(value: Float, onValueChange: (Float) -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true,
    steps: Int = 0, showSteps: Boolean = false, style: HmSliderStyle = HmSliderStyle.OutSet)
```

ArkUI `Slider`。`value` 范围为 0–1；`steps` 大于 0 时吸附到 `steps` 个等分区间，`showSteps` 会在轨道未填充部分绘制 4vp 的轨道色圆点。`OutSet`：16vp 白色滑块在距两端 12vp 的范围内移动，4vp 轨道的圆头超出该范围 2vp。`InSet`：20vp 轨道内缩 6vp，12vp 滑块在距轨道两端 10vp 的范围内移动，品牌色填充延伸至滑块之后 10vp。

## 选择器

### HmTextPicker

```kotlin
fun HmTextPicker(options: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier, loop: Boolean = true)
```

ArkUI `TextPicker`：200vp 高的滚轮，显示五个选项，56vp 选中区由两条细线界定。选中项为 20fp 品牌色，其余选项向边缘逐渐缩小、淡出。拖动直接移动滚轮；松手后沿弹簧滑到 ArkUI 摩擦力所能到达的选项。与 ArkUI 一样默认循环。

### HmTimePicker

```kotlin
fun HmTimePicker(hour: Int, minute: Int, onChange: (hour: Int, minute: Int) -> Unit, modifier: Modifier = Modifier)
```

12 小时制的 ArkUI `TimePicker`：小时、分钟与上午/下午三列。`hour` 范围为 0–23。

### HmDatePicker

```kotlin
fun HmDatePicker(year: Int, month: Int, day: Int, onChange: (year: Int, month: Int, day: Int) -> Unit,
    modifier: Modifier = Modifier, years: IntRange = 2000..2050)
```

包含月、日、年三列（美式英文顺序）的 ArkUI `DatePicker`。`month` 范围为 1–12。各列不循环，与模拟器一致。

### HmPickerColumn

```kotlin
fun HmPickerColumn(options: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier, wrap: Boolean = false)
```

各选择器所基于的滚轮列。可用于组合自定义的多列选择器。

## 列表

### HmListGroup

```kotlin
fun HmListGroup(modifier: Modifier = Modifier, dividerInset: Dp = 12.dp,
    dividerColor: Color = HmTheme.colors.divider, content: @Composable () -> Unit)
```

卡片样式的 ArkUI `ListItemGroup`：圆角 20vp，内边距 4vp，填充 `comp_background_list_card`，子项之间有缩进 12vp 的 0.5vp 分割线（与 ArkUI 一样按小数像素排布）。

### HmListItem

```kotlin
fun HmListItem(title: String, modifier: Modifier = Modifier, subtitle: String? = null, value: String? = null,
    leading: (@Composable () -> Unit)? = null, trailing: (@Composable () -> Unit)? = null,
    arrow: Boolean? = null, onClick: (() -> Unit)? = null)
```

HDS `ComposeListItem`：最小高度 48vp（带副标题时 64vp），内边距 12vp，16fp 中粗标题，14fp 次要色副标题与取值，以及导航箭头。`arrow` 默认在没有 `trailing` 控件的可点击行上显示。

### HmAlphabetIndexer

```kotlin
fun HmAlphabetIndexer(letters: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier,
    usingPopup: Boolean = false)
```

ArkUI `AlphabetIndexer`：宽 24vp、间距 16vp 的条目在可用高度内居中，字母为 10vp 灰色；选中字母为品牌色，底部为 10% 品牌色圆形。触摸时选中手指下的条目，并在松手前显示按下状态（16vp 灰色圆形）。开启 `usingPopup` 后，触摸期间在索引条顶部旁显示 56vp 字母气泡，松手 2s 后淡出。

### HmSubHeader

```kotlin
fun HmSubHeader(title: String, modifier: Modifier = Modifier, action: String? = null, onAction: (() -> Unit)? = null)
```

ArkUI 高级组件 `SubHeader`：56vp 分组标题，18fp 粗体标题，可选文字加箭头的操作。

### HmSwipeActionItem

```kotlin
data class HmSwipeAction(val label: String, val onClick: () -> Unit, val color: Color? = null)

fun HmSwipeActionItem(actions: List<HmSwipeAction>, modifier: Modifier = Modifier, content: @Composable () -> Unit)
```

ArkUI `ListItem.swipeAction({ end })`。向起始方向滑动时，在列表项末端露出 80vp 的操作单元（默认 `warning` 红色，白色 16fp 文字）。列表项 1:1 跟随手指；松手后弹到较近的展开或收起状态，约 380ms 稳定。点击操作后列表项收起。

### Modifier.hmScrollbar

```kotlin
fun Modifier.hmScrollbar(state: LazyListState): Modifier
fun Modifier.hmScrollbar(state: ScrollState): Modifier
```

ArkUI 默认的 `scrollBar(BarState.Auto)`，每个 ArkUI List 和 Scroll 都会显示：

- 滑块宽 4vp，距末端 4vp，40% 黑色（深色模式为白色）；轨道两端缩进 8vp，滑块最短 48vp。
- 滚动时 100ms 淡入，停止滚动后保持 2s，再以 250ms 淡出。
- 可滚动的列表在首次出现时也会闪现一次。

## 导航

### HmTitleBar

```kotlin
enum class HmTitleMode { Full, Mini, Free }
data class HmTitleBarMenu(val icon: HmIcon, val label: String, val onClick: () -> Unit)

fun HmTitleBar(title: String, modifier: Modifier = Modifier, mode: HmTitleMode = HmTitleMode.Full,
    onBack: (() -> Unit)? = null, menus: List<HmTitleBarMenu> = emptyList(), backdrop: HmBackdropState? = null,
    state: HmTitleBarState? = null, backIcon: HmIcon = HmIcon.Chevron)

fun rememberHmTitleBarState(): HmTitleBarState  // collapsedFraction、nestedScrollConnection
```

ArkUI `Navigation` 标题栏。

- `Full` 高 112vp，30fp 粗体标题位于由 40vp 菜单按钮组成的 56vp 行下方。
- `Mini` 为单行 56vp，标题 26fp，与第一方应用的顶层页面（设置、图库）一致。有返回按钮时（如设置 > WLAN 这类 HdsNavDestination 页面），标题为 20fp。
- 返回按钮为第一方应用使用的箭头（chevron）；`backIcon = HmIcon.Back` 则为原生 ArkUI Navigation 的箭头。
- `Free` 是 ArkUI 的默认模式，也是真实 HarmonyOS 应用使用的模式。它以 `Full` 形态开始，随内容滚动收进菜单行。传入 `state`，并为滚动内容添加 `Modifier.nestedScroll(state.nestedScrollConnection)`。
  - 标题栏从 112vp 缩至 56vp，标题从 30fp 缩到 26fp 并上移，与滚动 1:1 联动。
  - 停止滚动时，半收起的标题栏会弹到较近的状态。

`menus` 超过三个时，显示前两个以及一个“更多”按钮（`dot_grid_2x2`）。“更多”按钮会在与其末端对齐的菜单中列出其余项，与 ArkUI Navigation 一致。

```kotlin
val titleBar = rememberHmTitleBarState()
Column {
    HmTitleBar("设置", mode = HmTitleMode.Free, menus = menus, state = titleBar)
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

ArkUI 高级组件 `EditableTitleBar`，即编辑页面的标题栏。它是一行 56vp：

- 一个 40vp 的 xmark（或箭头）按钮，底为 `comp_background_tertiary` 圆形；
- 距起始边 64vp 的 20fp 粗体标题；
- 传入 `onSave` 时，在所有 `menus` 之后的末端显示对勾保存按钮。

### HmPageScaffold

```kotlin
enum class HmScrollEffect { None, GradientBlur }

fun HmPageScaffold(titleBar: @Composable () -> Unit, modifier: Modifier = Modifier,
    scrollEffect: HmScrollEffect = HmScrollEffect.GradientBlur, background: Color = HmTheme.colors.background,
    content: @Composable (PaddingValues) -> Unit)
```

按 HarmonyOS 第一方应用的方式布局页面（设置与图库中的 HdsNavigation）：标题栏叠加在内容之上，内容在其下方滚动。请把 `content` 收到的内边距作为滚动容器的内容内边距传入，使第一项从标题栏下方开始。

`GradientBlur` 即 HDS 的 `GRADIENT_BLUR` 搭配自适应系统材质，以可变半径的高斯着色器（Android 13+ 上为 AGSL，其他平台为 SkSL）在半分辨率下绘制。在 Moto G54 上于其下方滚动时，帧时间中位数为 11ms；10.7% 的帧未能按时完成，无该效果时为 3%。Android 12 回退为单级遮罩模糊。该效果依据测试条纹上的 HdsNavigation 与设置应用实测：

- 浅色模式下，状态栏区域变为不透明的页面颜色。深色模式下（在设置应用中测得）没有不透明区域：模糊和约 41% 的黑色蒙层一直延伸到状态栏，使其与渐变自然衔接。
- 其下方的内容被渐进模糊（σ 约 2.2vp，在约 75vp 内减为 0），上方叠加页面颜色的蒙层。蒙层约 86% → 约 75% 的平台 → 在约 82vp 处为 0。深色模式为黑色，约 41% → 38% → 0。
- 即使在模糊最强处，也有约 15% 的细节透出。
- 效果在滚动的前 8vp 内淡入。

在无法模糊的 Android 11 及更早版本上，只绘制蒙层。

```kotlin
HmPageScaffold(titleBar = { HmTitleBar("设置", mode = HmTitleMode.Mini) }) { padding ->
    LazyColumn(contentPadding = padding) { /* ... */ }
}
```

### HmTitleBarButton

```kotlin
fun HmTitleBarButton(icon: HmIcon, description: String, onClick: () -> Unit, modifier: Modifier = Modifier,
    enabled: Boolean = true, backdrop: HmBackdropState? = null)
```

标题栏中使用的 40vp 圆形玻璃按钮。与图库的标题栏按钮一致，按下时不着色：图标在按住时淡至约 40% 不透明度，松手后约 200ms 内恢复。

### HmBottomTabs

```kotlin
data class HmNavigationItem(val label: String, val icon: HmIcon)

fun HmBottomTabs(items: List<HmNavigationItem>, selectedIndex: Int, onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier, maskColor: Color = HmTheme.colors.background, edgeToEdge: Boolean = true,
    material: HmGlassMaterial = HmGlassDefaults.hdsTabBar(), content: @Composable (PaddingValues) -> Unit)
```

第一方应用的悬浮底部标签（HdsTabs `barFloatingStyle`，与图库一致），依据测试条纹实测：

- **标签栏：**通透的玻璃，下方内容以 σ 约 11vp 模糊，上方叠加约 35% 白色；深色模式下基本为通透的模糊玻璃。`HmGlassDefaults.regular()` 则为原生 ArkUI 更厚重的 `ImmersiveMaterial` 标签栏。
- **遮罩：**标签栏后方的内容在导航栏区域上方约 55vp 内渐变为 `maskColor`（深色模式为黑色），在导航栏区域处约 70%（深色约 50%），屏幕边缘约 80%。遮罩不含模糊。

按下时标签栏向手指方向拉伸，靠近触点的一端外移约 3vp，松手后回弹，与图库一致。

`content` 接收用于避开标签栏的内边距。

`edgeToEdge = true`（默认）时，内容延伸到透明的 Android 导航栏下方，标签栏悬浮在导航栏区域之上。请在 Activity 中调用 `enableEdgeToEdge()`。设为 `false` 时，所有内容都保持在导航栏区域之上。

### HmToolBar

```kotlin
data class HmToolBarItem(val icon: HmIcon, val label: String, val onClick: () -> Unit, val enabled: Boolean = true)

fun HmToolBar(items: List<HmToolBarItem>, modifier: Modifier = Modifier)
```

ArkUI 高级组件 `ToolBar`，即内容页面底部的操作栏：

- 高 56vp，上方有 1px 分割线，左右内边距 24vp。
- 各项平分宽度，每项为 24vp 图标加下方 10fp 中粗文字，距分割线 10vp。
- 禁用项以 40% 透明度绘制。
- 超过五项时，保留前四项，并由“更多”项在菜单中列出其余项。

请将它放在导航栏区域之上。

### HmFloatingTabBar

```kotlin
fun HmFloatingTabBar(items: List<HmNavigationItem>, selectedIndex: Int, onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier, backdrop: HmBackdropState? = null,
    material: HmGlassMaterial = HmGlassDefaults.regular())
```

单独使用的悬浮玻璃标签栏。高 56vp，宽 `80vp × n + 8vp`（四个及以上标签时占满宽度，左右各留 16vp）。按下时标签栏略微缩小，颜色即时切换，新选中的符号播放 HM Symbol 弹跳动效。`HmBottomTabsDefaults` 提供其尺寸。

### HmTabBar

```kotlin
fun HmTabBar(labels: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier, containerColor: Color = HmTheme.colors.surface)
fun HmTabBar(labels: List<String>, pagerState: PagerState, modifier: Modifier = Modifier,
    containerColor: Color = HmTheme.colors.surface)
fun HmTabContent(pagerState: PagerState, modifier: Modifier = Modifier, content: @Composable (page: Int) -> Unit)
```

使用 `SubTabBarStyle` 标签的 ArkUI `Tabs`：高 56vp，16fp 标签距顶部 17vp，标签下方 8vp 处为 2vp 下划线。切换标签的时长为 Tabs 默认的 300ms `animationDuration`，实测曲线与 cubic-bezier(0.15, 0, 0.1, 1) 吻合。

传入 `PagerState` 时，标签栏的行为与 ArkUI `Tabs` 一致：

- 滑动 `HmTabContent` 的页面时，下划线随之移动。
- 点击标签会将内容滚动过去，途经中间的页面。
- `HmTabContent` 使用 Swiper 的翻页规则与弹簧。

```kotlin
val tabs = rememberPagerState { 3 }
HmTabBar(listOf("最近", "已保存", "已共享"), tabs)
HmTabContent(tabs, Modifier.weight(1f)) { page -> /* ... */ }
```

### HmNavHost

```kotlin
fun <T : Any> HmNavHost(backStack: List<T>, onBack: () -> Unit, modifier: Modifier = Modifier,
    content: @Composable (T) -> Unit)
```

带有 ArkUI `Navigation` 页面转场的页面栈，依据 HarmonyOS 7 实测。压入或弹出条目时：

- 新页面的边缘从末端扫入，其内容只移动一半的距离。
- 下方页面向起始方向移动宽度的 20%，并被 10% 黑色蒙层压暗。
- 两者沿同一个临界阻尼弹簧（刚度 325，阻尼 36.5）运动，350ms 时完成约 99%。
- 弹出与压入完全相反。

宿主还会处理系统返回手势（有页面可弹出时调用 `onBack`），保存每个条目的状态，在转场期间屏蔽触摸，并在从右到左布局中镜像。条目同时用作状态保存的键，因此请使用稳定、可保存的值，例如字符串或枚举。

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

等宽的圆角标签按钮，用于页面内切换。

### HmSwiper

```kotlin
fun HmSwiper(state: PagerState, pageDescription: (Int) -> String, modifier: Modifier = Modifier,
    page: @Composable BoxScope.(Int) -> Unit)
```

带圆点指示器的 ArkUI `Swiper`：6vp 圆点与 12×6vp 选中胶囊，间距 8vp，中心位于底边上方 15.67vp。

根据 HarmonyOS 7 实测，拖动超过半页，或松手速度超过约 400vp/s 时翻页。之后页面沿 ArkUI 的 Swiper 弹簧（刚度 328，阻尼 34）停稳，没有过冲。

### HmStepper

```kotlin
fun HmStepper(step: Int, steps: Int, backLabel: String, nextLabel: String, onStepChange: (Int) -> Unit,
    modifier: Modifier = Modifier, finishLabel: String? = null, onFinish: () -> Unit = {},
    content: @Composable (Int) -> Unit)
```

ArkUI `Stepper`：步骤内容居中显示在 48vp 控制行上方。第一步隐藏 "‹ 上一步"；最后一步的末端按钮显示不带箭头的 `finishLabel`（ArkUI 显示 "Start"），为 null 时不显示；标签为 16fp 中等字重，带 6×12vp 箭头，距边缘 24vp，按下时显示 8vp 圆角背景。

## 反馈

### HmProgress

```kotlin
enum class HmProgressType { Linear, Ring, Eclipse, Capsule }

fun HmProgress(value: Float, modifier: Modifier = Modifier, type: HmProgressType = HmProgressType.Linear)
```

ArkUI `Progress`。`Linear`：4vp 轨道，品牌色填充。`Ring`：72vp 圆环，渐变由浅蓝到深蓝，圆头起点保持浅色。`Eclipse`：轨道色圆盘，由逐渐变大的月牙形填充。`Capsule`：20% 白色胶囊，带 1vp 强调色边框，从起始端以 20%（深色 40%）强调色填充。`value` 范围为 0–1，变化时有动画。

## 图表

### HmGauge

```kotlin
fun HmGauge(value: Float, modifier: Modifier = Modifier, min: Float = 0f, max: Float = 100f,
    startAngle: Float = 0f, endAngle: Float = 360f, colors: List<Color>? = null, strokeWidth: Dp = 4.dp,
    showIndicator: Boolean = true, shadow: Boolean = true)
```

ArkUI `Gauge`，移植自引擎。`colors = null` 时整条轨道显示默认的绿 → 黄 → 红渐变，只有指针移动。单一颜色时为单色仪表：轨道为该颜色的 20%，数值弧线叠加其上。轨道为圆头并带模糊阴影，圆角三角形指针位于轨道内侧 8vp。数值变化使用响应式弹簧（0.416, 0.99）。

### HmDataPanel

```kotlin
enum class HmDataPanelType { Circle, Line }

fun HmDataPanel(values: List<Float>, modifier: Modifier = Modifier, max: Float = 100f,
    type: HmDataPanelType = HmDataPanelType.Circle, colors: List<Pair<Color, Color>>? = null, shadow: Boolean = true)
```

ArkUI `DataPanel`，最多九个数值。`Circle`：24vp 圆环，各段圆头与引擎一样相互叠压，每段使用主题渐变并带紧贴的阴影。`Line`：裁剪为 4vp 圆角的条形，各段之间有 1vp 白色间隔。圆环在出现时和数值变化时，以引擎的时间缩放弹簧曲线在 1200ms 内扫入。

### HmLoadingProgress

```kotlin
fun HmLoadingProgress(modifier: Modifier = Modifier, size: Dp = 32.dp,
    color: Color = if (HmTheme.dark) Color(0x99FFFFFF) else Color(0xFF666666))
```

ArkUI `LoadingProgress`：彗星沿倾斜的三维轨道绕圆环运动，移植自 ArkUI 引擎并与模拟器逐帧核对。深色模式下使用默认颜色时，圆环会像 HarmonyOS 一样发光。

### HmRefresh

```kotlin
fun HmRefresh(refreshing: Boolean, onRefresh: () -> Unit, modifier: Modifier = Modifier, content: @Composable () -> Unit)
```

包裹可滚动组件的 ArkUI `Refresh`（下拉刷新）。在顶部向下拉动时，内容按 ArkUI 的刷新阻尼移动，并露出位于间隙中央、随下拉逐渐放大的 32vp `HmLoadingProgress`。下拉超过 64vp 后松手会调用 `onRefresh`，并在 `refreshing` 为 true 期间停留在 64vp；`refreshing` 变为 false 时，内容在 300ms 内回到顶部。

```kotlin
var refreshing by remember { mutableStateOf(false) }
HmRefresh(refreshing, onRefresh = { refreshing = true; reload { refreshing = false } }) {
    LazyColumn(flingBehavior = HmScrollDefaults.flingBehavior()) { ... }
}
```

`HmLoadingProgress(pullProgress = …)` 显示下拉过程中使用的静止“跟随”姿态。

### HmToastHost

```kotlin
fun rememberHmToastState(): HmToastState     // HmToastState.show(text, durationMillis = 1500)
fun HmToastHost(state: HmToastState)
```

ArkUI `promptAction.showToast`：浅色胶囊（最小高度 36vp），位于导航区上方 80vp，淡入淡出。

## 浮层

### HmAlertDialog

```kotlin
data class HmDialogButton(val text: String, val onClick: () -> Unit, val destructive: Boolean = false)

fun HmAlertDialog(visible: Boolean, onDismissRequest: () -> Unit, title: String? = null, message: String? = null,
    buttons: List<HmDialogButton> = emptyList(), content: (@Composable ColumnScope.() -> Unit)? = null)
```

ArkUI `showAlertDialog`：圆角 32vp 的卡片，距屏幕两侧 16vp，下方为 #33000000 蒙层。

所有对话框的位置由 `LocalHmDialogAlignment` 决定（`HmDialogAlignment.Default`、`Center`、`Bottom`）。`Default` 与 ArkUI 一致：手机上（窗口宽度小于 600vp）位于底部，距导航栏或键盘 16vp；更宽的窗口居中。卡片与状态栏也保持 16vp 距离；高度不够时标题和按钮固定，消息和内容在两者之间滚动（空间很小、不足 280vp 时标题也一起滚动）。因此内容位于可滚动的列中：自身可滚动（`LazyColumn`）或填满高度的内容须先限定高度（`heightIn(max = …)`），否则会以无限高度测量而出错。

- 文字排布在固定基线上，单行消息居中。只有消息时使用单独测量的布局。
- `content`（输入框、网格等）与 `HmSelectDialog` 的列表一样放在标题和消息下方：距上方最后一条基线 21.67vp，按钮基线在其下方 33vp。
- 打开时从 0.4 倍沿略有回弹的弹簧放大，自卡片下方生长而出；关闭时缩小并淡出。
- 点击按钮会先执行其动作，再调用 `onDismissRequest`。
- 系统返回手势也会关闭对话框。
- 打开时会清除焦点，下方的输入框因此收起键盘。
- **材质**（依据图库应用的对话框实测）：卡片颜色以约 91.5% 覆盖在下方内容之上，内容以 σ 约 10vp 模糊。

### HmSelectDialog

```kotlin
fun HmSelectDialog(visible: Boolean, onDismissRequest: () -> Unit, title: String, options: List<String>,
    selectedIndex: Int, onSelect: (Int) -> Unit, cancelText: String = "Cancel")
```

ArkUI 高级组件 `SelectDialog`：标题下方为单选行（48vp，16fp 中粗，1px 分割线）和“取消”按钮。与 HarmonyOS 7 一致，只有选中行显示单选标记，即一个 20vp 的实心对勾圆。选择一行会调用 `onSelect` 并关闭对话框。

### HmConfirmDialog

```kotlin
fun HmConfirmDialog(visible: Boolean, onDismissRequest: () -> Unit, title: String, message: String,
    checkLabel: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit, buttons: List<HmDialogButton>)
```

ArkUI 高级组件 `ConfirmDialog`：在 16fp 中粗消息下方带有“不再询问”复选框（20vp 圆形与 14fp 中粗文字）的提示对话框。

### HmLoadingDialog

```kotlin
fun HmLoadingDialog(visible: Boolean, message: String, onDismissRequest: () -> Unit = {})
```

ArkUI 高级组件 `LoadingDialog`：96vp 高的卡片，包含 16fp 消息，末端为 40vp 的 `HmLoadingProgress`。点击蒙层不会关闭它；返回手势会调用 `onDismissRequest`。

### HmBottomSheet

```kotlin
enum class HmSheetSize { Medium, Large }

fun HmBottomSheet(visible: Boolean, onDismissRequest: () -> Unit, title: String? = null,
    size: HmSheetSize = HmSheetSize.Medium, content: @Composable ColumnScope.() -> Unit)
```

ArkUI `bindSheet`：占窗口高度的 60%（`Medium`），或延伸到状态栏下方 8vp 处（`Large`，与文件管理应用的隐私面板一致），顶部圆角 32vp，56vp 标题区包含 20vp 粗体标题与 40vp 关闭按钮，沿 ArkUI 的临界阻尼弹簧滑入。

### HmDropdownMenu

```kotlin
data class HmMenuItem(val text: String, val onClick: () -> Unit, val enabled: Boolean = true, val icon: HmIcon? = null)

fun BoxScope.HmDropdownMenu(expanded: Boolean, onDismissRequest: () -> Unit, items: List<HmMenuItem>,
    modifier: Modifier = Modifier, selectedIndex: Int = -1)
```

HarmonyOS 菜单，依据图库应用的菜单实测。请在包含锚点的 `Box` 中调用。它绘制在主题的浮层中，因此可以模糊下方的内容。

- **材质：**下方内容经模糊（σ 约 10vp），上方叠加约 62% 的白色，不压暗页面。
- **打开：**以临界阻尼弹簧（从 0.1 倍开始）从锚点一角展开，约 50ms 内变为不透明；同时向远离对齐边的方向漂移约 14vp、向下约 8vp，再回到原位。
- **关闭：**约 120ms 内淡出，同时向锚点一角收缩。
- **关闭方式：**点击外部或系统返回手势都会关闭菜单。

- 菜单出现在锚点下方 8vp 处并与起始边对齐，宽度至少 144vp，圆角 20vp，选项高 48vp。
- 起始对齐放不下时（例如位于末端边缘的按钮下方），改为与锚点末端对齐，并从该角展开。
- 选项的 `icon` 以 24vp 绘制在文字前，间隔 8vp。

### HmPopupTip

```kotlin
enum class HmPopupPlacement { Bottom, Top }

fun BoxScope.HmPopupTip(visible: Boolean, message: String, onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier, placement: HmPopupPlacement = HmPopupPlacement.Bottom)
```

HarmonyOS 提示气泡，依据联系人应用的提示实测。请在包含锚点的 `Box` 中调用。

- **外形：**浅色气泡（圆角 20vp，高 40vp，两侧可见内边距约 10.5vp，14fp 文字），带 16×8vp 圆头箭头，箭头尖端距锚点 8vp。
- **位置：**以锚点为中心，但与窗口边缘至少保持 9.33vp，箭头仍指向锚点。
- **动效：**出现时在 250ms 内淡入并向锚点滑动 8px，隐藏用时 100ms。
- **层级：**绘制在主题的浮层中，阴影不会被裁剪。它不拦截触摸：点击外部会关闭气泡，触摸仍会传到下方内容。

### HmOverlay

```kotlin
fun HmOverlay(content: @Composable () -> Unit)
```

在其处于组合中期间，把 `content` 显示在整个窗口的最上层。上述浮层均基于它构建。

## 文本与手势

### HmHyperlink

```kotlin
fun HmHyperlink(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true)
```

ArkUI `Hyperlink`：16fp 文字，颜色 #0A59F7（深色 #5291FF），按下时显示 #19000000 背景。

### HmMarquee

```kotlin
fun HmMarquee(text: String, modifier: Modifier = Modifier, start: Boolean = true, step: Dp = 6.dp,
    loop: Int = -1, fromStart: Boolean = true)
```

ArkUI `Marquee`：超出容器宽度的文字每 85ms 线性滚动 `step`。开启 `fromStart` 时第一轮从起始边开始，之后每轮从末端边进入。`loop` 小于 0 表示无限循环。

### HmPatternLock

```kotlin
fun HmPatternLock(modifier: Modifier = Modifier, sideLength: Dp = 288.dp, onPatternComplete: (List<Int>) -> Unit = {})
```

ArkUI `PatternLock`，移植自引擎：3×3 的 6vp 圆点。被选中的圆点放大到 7vp，以响应式弹簧出现 11vp 背景圆，并发出模糊光环（500ms 内由 6vp 扩至 37.5vp）。选中的圆点之间以 12vp #33000000 路径相连，路径在圆点处镂空并跟随手指；被跨过的圆点会自动加入。松手时 `onPatternComplete` 收到索引 0–8（按行排列）；下一次触摸会清除图案。

## 玻璃与动效

### HmGlass

```kotlin
fun rememberHmBackdrop(): HmBackdropState
fun Modifier.hmBackdrop(state: HmBackdropState): Modifier

fun HmGlass(backdrop: HmBackdropState?, modifier: Modifier = Modifier, shape: Shape = RoundedCornerShape(24.dp),
    material: HmGlassMaterial = HmGlassDefaults.regular(), content: @Composable BoxScope.() -> Unit)
```

沉浸式玻璃，模糊由 `hmBackdrop` 记录的内容。`HmGlassMaterial` 包含模糊半径、饱和度、叠加色与兜底色、描边和阴影；`HmGlassDefaults.regular()` 与 `.thin()` 提供 HarmonyOS 预设。见[使用指南](Guide.zh-CN.md#玻璃材质)。

### HmOverscroll 与 HmScrollDefaults

`HmOverscroll.Factory` 是 ArkUI 的弹簧边缘效果，由 `HmTheme` 安装。只有真正到达边缘的惯性滑动才会回弹；滚动组件自身的惯性滑动始终会执行，因此在拉伸中松手的分页器仍会对齐到页面。`HmScrollDefaults.flingBehavior()` 是 ArkUI 的惯性滑动（指数衰减）。见[使用指南](Guide.zh-CN.md#滚动)。

### HmSymbolEffects

`HmSymbolEffects.bounce(animatable)` 与 `rememberHmSymbolBounce(trigger)` 播放 HM Symbol 弹跳动效。
