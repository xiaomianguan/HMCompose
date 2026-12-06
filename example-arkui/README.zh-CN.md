[English](README.md) | **简体中文**

# ArkUI 对照应用

一个使用真实 ArkUI 组件构建的原生 HarmonyOS 应用（`org.hmcompose.arkuicatalog`，Stage 模型，API 26）。每个页面在 `example` 中都有对应的 Compose 场景，两者在华为 HarmonyOS 7 模拟器上进行比对。完整流程见[工具说明](../docs/Tooling.zh-CN.md)，结果见[核对报告](../docs/Verification.zh-CN.md)。

## 构建与安装

需要华为命令行工具 26.0.0 或更高版本（Linux）以及正在运行的模拟器。

```sh
../tools/build-arkui.sh install
```

该脚本运行 `hvigorw assembleHap`，并用 `hdc` 安装 `entry/build/default/outputs/default/entry-default-unsigned.hap`。

## 页面

| 页面 | ArkUI 组件 | Compose 场景 |
| --- | --- | --- |
| `Index` | Checkbox、Toggle、Radio、Button、Slider、Progress、LoadingProgress、TextInput、TextArea、Search、Counter、Select、Rating、Swiper、Stepper、Navigation、Tabs、Badge、AlertDialog | `compare` |
| `AppShell` | Navigation（Full 标题、菜单）、使用 ComposeListItem 的 List、带 ImmersiveMaterial 悬浮栏的 Tabs | `shell`、`shell2`–`shell5` |
| `Spinner` | 160、32、48、76vp 的 LoadingProgress | `spinner` |
| `Segments` | SubHeader、SegmentButton（标签与胶囊样式） | `segments` |
| `Overlays` | showAlertDialog、showToast、bindSheet | `overlay-dialog`、`overlay-toast`、`overlay-sheet`、`overlay-button` |
| `Inputs` | Search、TextInput、TextArea、Select、bindMenu | `inputs`、`inputs-menu`、`inputs-tapmenu` |
| `Chips` | Chip（常规与小号）、ProgressButton | `chips` |
| `Pickers` | TextPicker、TimePicker、DatePicker | `pickers` |
| `LongList` | 80 行、行颜色编码行号的 List | `longlist` |
| `RefreshList` | 包裹彩色行 List 的 Refresh | `refresh` |
| `Popups` | bindPopup 提示（下方与上方）、AlphabetIndexer | `popups` |
| `Controls` | Counter、Rating（默认与指示器）、Badge（数字、99+、圆点）、Progress（线性、胶囊、月食）、TextArea | `controls` |
| `Misc` | Hyperlink、Marquee、Slider（showSteps、InSet）、PatternLock | `misc` |
| `Charts` | Gauge（默认与单色）、DataPanel（圆环与线性）；点击切换数值 | `charts` |

## 启动参数

```sh
hdc -t 127.0.0.1:15555 shell aa start -b org.hmcompose.arkuicatalog -a EntryAbility --ps page Pickers
```

| 参数 | 作用 |
| --- | --- |
| `page` | 要打开的页面（默认 `Index`）。 |
| `variant` | Overlays：`dialog`、`toast`、`sheet`、`button`（点击打开对话框）、`sheetbutton`。Inputs：`menu`（300ms 后打开菜单）、`tapmenu`（点击打开）。 |
| `tabs` | AppShell 的标签数量，`2`–`5`。 |
| `long` | `1` 表示使用多行对话框消息。 |
| `dark` | `1` 表示通过应用颜色模式强制深色。 |

打开其他页面前，先强制停止应用（`aa force-stop org.hmcompose.arkuicatalog`）。
