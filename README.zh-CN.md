[English](README.md) | **简体中文**

# HMCompose

HMCompose 是一个复刻 HarmonyOS NEXT / ArkUI 设计语言的 Compose Multiplatform UI 组件库。组件、颜色、尺寸与动效均取自 HarmonyOS 7 系统镜像（主题资源、组件字节码以及开源的 ArkUI 引擎），并在华为 HarmonyOS 7 模拟器上逐像素、逐帧核对。

本项目为开源、非商业的研究项目，与华为无关，也未获华为认可。

| 模块 | 用途 |
| --- | --- |
| `hmcompose-ui` | 组件库本体：主题、图标、玻璃材质、控件、列表、导航、浮层、选择器。支持 Android、桌面 JVM 与 iOS。 |
| `example` | 示例应用（位于 `hmcompose.example.gallery`）、对照场景，以及带无界面渲染工具的桌面启动器。 |
| `example-android` | 示例应用与场景的 Android 启动器。 |
| `example-arkui` | 包含相同场景的原生 ArkUI 应用，在 HarmonyOS 模拟器上作为对照基准。参见[其 README](example-arkui/README.zh-CN.md)。 |

## 快速开始

环境要求：JDK 17 和 Android SDK（compile SDK 37）。通过 `ANDROID_HOME` 或 `local.properties` 中的 `sdk.dir` 指定 SDK 路径。

```sh
./gradlew :example:run                       # 桌面示例应用（--args="--catalog" 打开平铺式组件目录）
./gradlew :example-android:assembleRelease   # 优化后的 Android 构建（使用调试密钥签名）
./gradlew :example-android:assembleDebug     # Android 调试构建
```

评估滚动与动画流畅度时请使用 release 构建。调试版 Compose 未经优化，在中端手机上会大量掉帧。

在 Compose Multiplatform 模块中引入组件库：

```kotlin
commonMain.dependencies {
    implementation(project(":hmcompose-ui"))
}
```

```kotlin
HmTheme {
    HmBottomTabs(tabs, selected, onSelect = { selected = it }) { padding ->
        Column {
            HmTitleBar("设置", menus = listOf(HmTitleBarMenu(HmIcon.Search, "搜索") {}))
            LazyColumn(contentPadding = padding, flingBehavior = HmScrollDefaults.flingBehavior()) {
                item {
                    HmListGroup {
                        HmListItem("WLAN", trailing = { HmSwitch(wifi, { wifi = it }) })
                        HmListItem("存储", value = "64 GB", onClick = {})
                    }
                }
            }
        }
    }
}
```

## 组件

| 分类 | 组件 |
| --- | --- |
| 基础 | `HmTheme`、`HmText`、`HmIcon`、`HmDivider`、`HmCard`、`HmBadge`、`HmBadgedBox` |
| 按钮与选择 | `HmButton`、`HmIconButton`、`HmToggleButton`、`HmCheckbox`、`HmRadioButton`、`HmSwitch`、`HmChip`、`HmProgressButton`、`HmSegmentButton`、`HmRating`、`HmCounter` |
| 输入 | `HmTextField`（TextInput、TextArea、Search、密码、错误提示、计数）、`HmSelect`、`HmSlider`（OutSet、InSet、步长）、`HmTextPicker`、`HmTimePicker`、`HmDatePicker` |
| 列表 | `HmListGroup`、`HmListItem`、`HmSubHeader`、`HmAlphabetIndexer`、`HmSwipeActionItem`、`Modifier.hmScrollbar` |
| 导航 | `HmTitleBar`（Full、Mini、可收起的 Free）、`HmPageScaffold`（叠加在内容上、带 HDS 渐进模糊滚动效果的标题栏）、`HmNavHost`（HarmonyOS 页面转场）、`HmEditableTitleBar`、`HmTitleBarButton`、`HmToolBar`、`HmBottomTabs`、`HmFloatingTabBar`、`HmTabBar`、`HmTabContent`、`HmTabs`、`HmSwiper`、`HmStepper` |
| 反馈 | `HmProgress`（线性、环形、月食、胶囊）、`HmLoadingProgress`、`HmRefresh`、`HmToastHost` |
| 图表 | `HmGauge`、`HmDataPanel` |
| 文本与手势 | `HmHyperlink`、`HmMarquee`、`HmPatternLock` |
| 浮层 | `HmAlertDialog`、`HmSelectDialog`、`HmConfirmDialog`、`HmLoadingDialog`、`HmBottomSheet`、`HmDropdownMenu`、`HmPopupTip`、`HmOverlay` |
| 玻璃与动效 | `HmGlass`、`Modifier.hmBackdrop`、`HmOverscroll`、`HmScrollDefaults`、`HmSymbolEffects` |

### 示例应用

示例应用参照 miuix 示例的布局：悬浮玻璃标签栏下有四个页面（首页、图标、颜色、设置），每个页面带大标题，并在页面滚动时收进顶部行（ArkUI 默认的 Free 模式），其他页面从右侧滑入叠加在上方。内容延伸到透明的 Android 导航栏下方。

- **首页**带有可筛选分区的搜索框，并按分区展示全部组件：按钮、选择控件、标签与分段按钮、输入（含密码、错误提示与计数输入框）、进度、选择器（在底部面板中）、浮层（提示、单选、确认与加载对话框，底部面板，Toast，菜单与提示气泡）与分页。“更多页面”可打开收件箱（滑动操作、滚动条与工具栏）、编辑页（可编辑标题栏、表单与放弃更改对话框）、下拉刷新、图表、图案锁、带字母索引条的联系人列表、文字样式和“关于”。
- **图标**展示所选图标包（HarmonyOS Symbol、Solar 或 MingCute）中的全部 `HmIcon`。
- **颜色**列出主题中各颜色角色在当前模式下的取值。
- **设置**可在跟随系统、浅色和深色之间切换，并选择图标包。

在 Android 上，系统返回手势会先关闭对话框和底部面板，再返回上一页。标题栏的“更多”按钮（四个点）只用于打开放不下的操作组成的菜单。

[组件参考](docs/Components.zh-CN.md)列出了全部参数和示例。[使用指南](docs/Guide.zh-CN.md)介绍主题、图标、玻璃材质、滚动和浮层。

## 字体与图标

HMCompose 附带华为的 HarmonyOS Sans（`harmony_sans.ttf`）与 HM Symbol 图标字体（`hm_symbol.ttf`），两者均未经修改，取自 HarmonyOS 7 系统镜像（`/system/fonts/`）。它们归华为所有，详见[第三方声明](THIRD_PARTY_NOTICES.zh-CN.md)。HM Symbol 提供默认图标，`HmIcon` 的各个名称对应其中的字形。

如需使用其他图标集，可传入 `HmTheme(icons = HmIconPresets.Solar)` 或 `HmIconPresets.MingCute`，也可以自行实现 `HmIconSet`。若删除字体文件，组件库会回退到内置的线条图标和平台字体。

## 如何核对

每个组件都与 `example-arkui` 中的原生 ArkUI 场景配对。静态画面以模拟器的精确尺寸在无界面环境下渲染并逐像素比对；动效在两端以 60 fps 录制，并按时间轴比较。HarmonyOS 主题表中的数值只作为起点：当 HarmonyOS 7 的实际渲染与之不同时，组件库以模拟器的实际效果为准，测量结果记录在[核对报告](docs/Verification.zh-CN.md)中。相关工具见[工具说明](docs/Tooling.zh-CN.md)。

## 文档

- [使用指南](docs/Guide.zh-CN.md)：入门、主题、图标、玻璃材质、滚动、浮层
- [组件参考](docs/Components.zh-CN.md)
- [核对报告](docs/Verification.zh-CN.md)
- [工具说明](docs/Tooling.zh-CN.md)：模拟器、录制、渲染与比对工具
- [ArkUI 对照应用](example-arkui/README.zh-CN.md)
- [第三方声明](THIRD_PARTY_NOTICES.zh-CN.md)

## 许可证

HMCompose 依据 [MIT 许可证](LICENSE)发布。该许可证适用于本项目自身的代码与文档。随附的华为字体以及 Solar、MingCute 图标仍遵循各自的条款，详见[第三方声明](THIRD_PARTY_NOTICES.zh-CN.md)。

设计参考：[ArkUI 文档](https://developer.huawei.com/consumer/cn/doc/harmonyos-guides/arkui-overview) · [Miuix](https://github.com/compose-miuix-ui/miuix)
