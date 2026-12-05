[English](Guide.md) | **简体中文**

# 使用指南

## 引入

将 `hmcompose-ui` 加入 Compose Multiplatform 模块（Android、桌面 JVM 或 iOS），并用 `HmTheme` 包裹界面：

```kotlin
commonMain.dependencies {
    implementation(project(":hmcompose-ui"))
}
```

```kotlin
@Composable
fun App() {
    HmTheme {
        // 你的页面。HmTheme 同时承载对话框、半模态面板和 Toast，因此请放在根部。
    }
}
```

`HmTheme` 提供颜色、字体排印、图标集，为所有可滚动组件安装 HarmonyOS 风格的越界回弹，并提供对话框、半模态面板和 Toast 使用的浮层宿主。每个窗口的根部放置一个 `HmTheme` 即可；嵌套的 `HmTheme`（例如为某一部分切换深色）会复用根部的浮层宿主。

## 主题

```kotlin
HmTheme(
    dark = isSystemInDarkTheme(),          // 默认值
    colors = if (dark) hmDarkColors() else hmLightColors(),
    typography = /* 默认使用 HarmonyOS Sans */,
    icons = HmIconPresets.Harmony,         // HM Symbol
) { ... }
```

通过 `HmTheme.colors`、`HmTheme.typography` 和 `HmTheme.dark` 读取主题值。

### 颜色

`HmColors` 包含组件使用的系统令牌。浅色与深色取值来自 HarmonyOS 7 的系统资源与产品覆盖层；其中若干项在模拟器实测后做了修正（见[核对报告](Verification.zh-CN.md)）。

| 字段 | 浅色 | 深色 | HarmonyOS 令牌 |
| --- | --- | --- | --- |
| `brand` | #0A59F7 | #317AF7 | `brand`、`comp_background_emphasize` |
| `link` | #0A59F7 | #5291FF | `font_emphasize` |
| `background` | #F1F3F5 | #000000 | `background_secondary` |
| `surface` | #FFFFFF | #202224 | `comp_background_primary` |
| `listCard` | #FFFFFF | #19FFFFFF | `comp_background_list_card` |
| `text` | #E5000000 | #DBFFFFFF | `font_primary` |
| `secondaryText` | #99000000 | #99FFFFFF | `font_secondary` |
| `subtle` | #0C000000 | #19FFFFFF | `comp_background_tertiary` |
| `track` | #19000000 | #19FFFFFF | `comp_background_secondary` |
| `outline` | #66000000 | #66FFFFFF | `icon_tertiary` |
| `divider` | #33000000 | #33FFFFFF | `comp_divider` |
| `arrow` | #33000000 | #33FFFFFF | `icon_fourth` |
| `danger` | #E84026 | #D94838 | `warning` |

### 字体排印

`HmTypography` 使用 HarmonyOS Sans 和 HarmonyOS 字号体系：`title`（24sp 中粗）、`body`（16sp，`Body_L`）、`bodyM`（14sp，`Body_M`）、`caption`（12sp，`Body_S`）。行高不做指定，文字按字体自身的度量排布，与 ArkUI `Text` 的默认行为一致。HarmonyOS Sans 是可变字体，每个 `FontWeight` 都映射到对应的字重轴数值，因此 `FontWeight.Medium`、`FontWeight.Bold` 渲染的是真实字重。

在 ArkUI 使用 `vp` 而非 `fp` 的地方（例如 10vp 的标签栏文字），组件也按 `vp` 设定字号，这些文字不会随系统字体大小缩放。

## 图标

`HmIcon` 是组件使用的一组语义图标：`Chevron`、`Add`、`Close`、`Search`、`Check`、`Back`、`Home`、`Favorites`、`More`、`Bell`、`Settings`、`DropDown`、`Profile`。

```kotlin
HmIcon(HmIcon.Search, description = "搜索", tint = HmTheme.colors.text, size = 24.dp)
```

默认预设 `HmIconPresets.Harmony` 从华为 HM Symbol 字体绘制字形。另外内置两套预设：

```kotlin
HmTheme(icons = HmIconPresets.Solar) { ... }     // Solar Icons，CC BY 4.0
HmTheme(icons = HmIconPresets.MingCute) { ... }  // MingCute，Apache 2.0
```

如需自定义图标，实现 `HmIconSet` 即可：

```kotlin
val MyIcons = HmIconSet { icon, tint, size ->
    Image(painterResource(myResourceFor(icon)), null, Modifier.size(size), colorFilter = ColorFilter.tint(tint))
}
```

### 符号动效

`rememberHmSymbolBounce(trigger)` 返回一个缩放值，每当 `trigger` 变为 true 时播放 HM Symbol 的 `bounce` 动效（参数取自 `/system/fonts/hm_symbol_config_next.json`）。悬浮标签栏在新选中的图标上使用该效果。

```kotlin
val bounce by rememberHmSymbolBounce(selected)
HmIcon(HmIcon.Home, null, Modifier.graphicsLayer { scaleX = bounce; scaleY = bounce })
```

## 玻璃材质

HarmonyOS 7 的悬浮栏和按钮使用沉浸式玻璃材质，模糊其后方的内容。在 HMCompose 中，玻璃采样的是真实内容：用 `Modifier.hmBackdrop` 标记内容，并把同一个状态传给绘制在其上方的玻璃。

```kotlin
val backdrop = rememberHmBackdrop()
Box {
    LazyColumn(Modifier.fillMaxSize().hmBackdrop(backdrop)) { ... }
    HmGlass(backdrop, Modifier.align(Alignment.BottomCenter), shape = CircleShape) {
        // 栏内容
    }
}
```

规则：

- 背景内容必须是玻璃的兄弟节点，不能是其祖先节点。
- `HmGlassDefaults.regular()` 对应 `ImmersiveMaterial(REGULAR)` 的效果（40vp 模糊、约 65% 白色叠加、1.25 倍饱和度、明亮描边和柔和阴影）。`HmGlassDefaults.thin()` 更轻薄，适合放在图片上的小控件。两者都有浅色与深色版本。
- 不提供背景（`backdrop = null`）时，玻璃绘制不透明的兜底颜色。
- 玻璃与其背景一同移动时会复用已模糊的采样，因此滚动开销很低。

`HmBottomTabs`、`HmTitleBarButton` 和 `HmSwitch(glassBackdrop = ...)` 都使用这一机制。

## 滚动

`HmTheme` 为所有可滚动组件安装 `HmOverscroll`，即 ArkUI 的弹簧边缘效果：拖动越过边界时内容按 ArkUI 的阻尼移动，松手后按 ArkUI 的滚动弹簧回弹。仍在回弹时再次触摸会接住内容。

Compose 没有主题级的惯性滑动设置，因此需要显式传入 ArkUI 的惯性滑动：

```kotlin
LazyColumn(flingBehavior = HmScrollDefaults.flingBehavior()) { ... }
Column(Modifier.verticalScroll(rememberScrollState(), flingBehavior = HmScrollDefaults.flingBehavior())) { ... }
```

`HmScrollDefaults.flingBehavior()` 以与 ArkUI 相同的速率指数衰减（滑行较长、收尾柔和）。Android 默认的样条曲线惯性滑动停得更突然。

## 浮层

对话框、半模态面板、Toast 和浮层基础组件都通过 `HmTheme` 安装的宿主渲染。它们与 HarmonyOS 一样覆盖整个窗口（包括状态栏），并保留调用位置的 CompositionLocal。

```kotlin
var dialog by remember { mutableStateOf(false) }
HmAlertDialog(
    visible = dialog,
    onDismissRequest = { dialog = false },
    title = "重置控件？",
    message = "恢复初始值。",
    buttons = listOf(HmDialogButton("取消", {}), HmDialogButton("重置", { reset() })),
)

val toast = rememberHmToastState()
HmToastHost(toast)
HmButton("保存", { toast.show("已加入收藏") })
```

通过 `visible` 控制显示，并让该组件保持在组合中；浮层会在退出动画结束后才移除。`HmDropdownMenu`（以及基于它的 `HmSelect`）锚定在其旁边的元素上，使用的是平台弹出窗口。

`HmOverlay { ... }` 会在其处于组合中期间，将任意内容显示在窗口最上层。

## 深色模式

所有组件都读取 `HmTheme.dark` 和 `HmTheme.colors`。深色取值是在原生目录强制深色模式后于模拟器上测得的。部分 HarmonyOS 行为按实际渲染原样复现，例如深色模式下标签样式分段按钮中几乎看不见的选中文字。

## 平台说明

- Android：模糊需要 Android 12（API 31）及以上；更低版本的玻璃只绘制叠加颜色。
- 请在优化后的（release）构建上评估动效。Compose 调试构建要慢得多。
- 许多组件与 ArkUI 一样按可见尺寸布局（例如 40vp 的按钮、29.33vp 的复选框盒子），因此触摸区域可能小于 Android 的 48dp 建议值。需要更大的触摸区域时请自行添加内边距。
