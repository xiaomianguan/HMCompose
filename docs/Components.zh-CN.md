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

提供颜色、字体排印、图标、HarmonyOS 越界回弹以及浮层宿主。见[使用指南](Guide.zh-CN.md#主题)。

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

用当前 `HmIconSet`（默认为 HM Symbol）绘制语义图标。返回与箭头图标在从右到左布局中会镜像。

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

ArkUI `Checkbox` 与 `Radio`：20vp 圆形，选中后填充品牌色并显示白色对勾或圆点。与 ArkUI 的布局盒一样占用 29.33 × 48vp。

### HmSwitch

```kotlin
fun HmSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier = Modifier,
    enabled: Boolean = true, glassBackdrop: HmBackdropState? = null)
```

ArkUI `Toggle({ type: ToggleType.Switch })`：36 × 20vp 轨道、16vp 滑块，占用 40.67 × 48vp。传入 `glassBackdrop` 时，轨道以轻薄玻璃的形式绘制在该内容之上。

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

ArkUI 高级组件 `SegmentButton`（单选）。`Tab` 样式在灰色轨道上显示白色选中块；`Capsule` 样式为品牌色选中块配白色文字。选中块以 ArkUI 的 `springMotion(0.347, 0.99)` 滑动。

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
    placeholder: String = "", enabled: Boolean = true, singleLine: Boolean = true, search: Boolean = false)
```

对应 ArkUI `TextInput`（单行）、`TextArea`（`singleLine = false`，需要指定高度）和 `Search`（`search = true`）。输入框高 40vp，圆角 20vp，填充 #0C000000，内边距 16×8vp，16fp 文字，占位文字为 `font_secondary`。Search 占 56vp，40vp 输入框垂直居中，16vp 搜索图标距起始边 12vp。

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

## 导航

### HmTitleBar

```kotlin
enum class HmTitleMode { Full, Mini }
data class HmTitleBarMenu(val icon: HmIcon, val label: String, val onClick: () -> Unit)

fun HmTitleBar(title: String, modifier: Modifier = Modifier, mode: HmTitleMode = HmTitleMode.Full,
    onBack: (() -> Unit)? = null, menus: List<HmTitleBarMenu> = emptyList(), backdrop: HmBackdropState? = null)
```

ArkUI `Navigation` 标题栏。`Full` 高 112vp，30fp 粗体标题位于由 40vp 菜单按钮组成的 56vp 行下方；`Mini` 为单行 56vp，标题 26fp（HarmonyOS 7 实际绘制得比 20fp 令牌更大）。与 ArkUI 一致，标题不会随滚动收起。

### HmTitleBarButton

```kotlin
fun HmTitleBarButton(icon: HmIcon, description: String, onClick: () -> Unit, modifier: Modifier = Modifier,
    enabled: Boolean = true, backdrop: HmBackdropState? = null)
```

标题栏中使用的 40vp 圆形玻璃按钮。

### HmBottomTabs

```kotlin
data class HmNavigationItem(val label: String, val icon: HmIcon)

fun HmBottomTabs(items: List<HmNavigationItem>, selectedIndex: Int, onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier, maskColor: Color = HmTheme.colors.background,
    content: @Composable (PaddingValues) -> Unit)
```

ArkUI `Tabs`，配合 `BarPosition.End`、`barOverlap(true)` 以及使用 `ImmersiveMaterial` 的 `barFloatingStyle`。内容会被记录为标签栏的玻璃背景，并在标签栏后方渐隐为 `maskColor`；`content` 接收用于避开标签栏的内边距。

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
```

顶部标签（`SubTabBarStyle`）：高 56vp，16fp 标签距顶部 17vp，标签下方 8vp 处为 2vp 下划线，切换时滑动。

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

ArkUI `showAlertDialog`：圆角 32vp 的卡片，距屏幕两侧 16vp，下方为 #33000000 蒙层。文字排布在固定基线上；单行消息居中。打开时从 0.4 倍沿略有回弹的弹簧放大，自卡片下方生长而出；关闭时缩小并淡出。点击按钮会先执行其动作，再调用 `onDismissRequest`。

### HmBottomSheet

```kotlin
enum class HmSheetSize { Medium, Large }

fun HmBottomSheet(visible: Boolean, onDismissRequest: () -> Unit, title: String? = null,
    size: HmSheetSize = HmSheetSize.Medium, content: @Composable ColumnScope.() -> Unit)
```

ArkUI `bindSheet`：占窗口高度的 60%（`Medium`）或 90%（`Large`），顶部圆角 32vp，56vp 标题区包含 20vp 粗体标题与 40vp 关闭按钮，沿 ArkUI 的临界阻尼弹簧滑入。

### HmDropdownMenu

```kotlin
data class HmMenuItem(val text: String, val onClick: () -> Unit, val enabled: Boolean = true)

fun HmDropdownMenu(expanded: Boolean, onDismissRequest: () -> Unit, items: List<HmMenuItem>,
    modifier: Modifier = Modifier, selectedIndex: Int = -1)
```

ArkUI `Menu` / `bindMenu`。将其与锚点放在同一个 `Box` 中。菜单出现在锚点下方 8vp 处并与起始边对齐，宽度至少 144vp，圆角 20vp，选项高 48vp，以 ArkUI 的菜单弹簧从锚点一角展开。

### HmPopupTip

```kotlin
enum class HmPopupPlacement { Bottom, Top }

fun HmPopupTip(visible: Boolean, message: String, onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier, placement: HmPopupPlacement = HmPopupPlacement.Bottom)
```

ArkUI `bindPopup` 提示气泡。将其与锚点放在同一个 `Box` 中。浅色气泡（圆角 20vp，最小高度 48vp，内边距 16vp，14fp 文字）带 16×8vp 圆头箭头，以锚点为中心对齐，箭头尖端距锚点 8vp。出现时在 250ms 内淡入并向锚点滑动 8px，隐藏用时 100ms。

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

`HmOverscroll.Factory` 是 ArkUI 的弹簧边缘效果，由 `HmTheme` 安装。`HmScrollDefaults.flingBehavior()` 是 ArkUI 的惯性滑动（指数衰减）。见[使用指南](Guide.zh-CN.md#滚动)。

### HmSymbolEffects

`HmSymbolEffects.bounce(animatable)` 与 `rememberHmSymbolBounce(trigger)` 播放 HM Symbol 弹跳动效。
