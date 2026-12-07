[English](Tooling.md) | **简体中文**

# 工具说明

HMCompose 的核对方式是：在原生（`example-arkui`）和 Compose 中运行相同的场景，再比较静态画面与 60fps 录像。本页说明如何搭建这套环境。结果见[核对报告](Verification.zh-CN.md)。

## 环境要求

- 支持 KVM 的 Linux x64，约 10 GB 可用磁盘空间，16 GB 内存。
- 华为 HarmonyOS 命令行工具 **26.0.0 或更高版本**（Linux）。更早的版本不包含 Linux 模拟器。下载可能需要华为开发者账号，模拟器镜像通过华为中国区下载服务分发。
- JDK 17、Python 3、ImageMagick 7（`magick`）和 FFmpeg。
- 可选：开启 USB 调试的 Android 手机，用于真机检查。

脚本通过环境变量读取路径：

| 变量 | 默认值 | 使用者 |
| --- | --- | --- |
| `HM_TOOLS` | `~/.cache/hmcompose-tools/sdk-26.0.1/command-line-tools` | `build-arkui.sh` |
| `HDC` | `$HM_TOOLS/sdk/default/openharmony/toolchains/hdc` | `hm-shot.sh`、`hm-record.py` |
| `HM_TARGET` | `127.0.0.1:15555` | `hm-shot.sh` |
| `JAVA_HOME` | `~/.local/opt/jdk17` | `build-arkui.sh` |
| `ANDROID_SERIAL` | （单台设备） | `android-shot.sh`、`adb` |

## HarmonyOS 模拟器

使用命令行工具中的 `Emulator` 程序创建 HarmonyOS 7 手机实例（`Emulator -install` 下载镜像，`Emulator -create` 创建实例），然后开启画面流输出启动：

```sh
T=$HM_TOOLS
$T/emulator/Emulator -start HMCompose -instancePath <实例目录> -imageRoot <镜像目录> \
    -hdcPort 15555 -streamOutput
```

`-streamOutput` 会把画面发布到 `/dev/shm/emu-shm-frame-15555`，供 `hm-record.py` 读取。用 `Emulator -stop HMCompose` 停止。模拟器占用 2–3 GB 内存；在 16 GB 的机器上进行较重的 Android 构建前，请先停止模拟器。

## 原生对照应用

```sh
./tools/build-arkui.sh install
```

该命令用 hvigor 构建 `example-arkui`，并把未签名的 HAP 安装到模拟器。通过启动参数打开场景：

```sh
hdc -t 127.0.0.1:15555 shell aa start -b org.hmcompose.arkuicatalog -a EntryAbility \
    --ps page AppShell --ps dark 1
```

| 参数 | 取值 |
| --- | --- |
| `page` | `Index`、`AppShell`、`Spinner`、`Segments`、`Overlays`、`Inputs`、`Chips`、`Pickers`、`LongList`、`RefreshList`、`Popups`、`Controls`、`Charts`、`Misc`、`NavFree`、`Forms`、`AppDialogs`、`Paging`、`NavPush`、`Toggles`、`HdsNav`、`HdsTab`、`SegV2`、`SeedPhotos`（每次点击保存 10 张生成的照片，让图库有内容） |
| `variant` | Overlays：`dialog`、`toast`、`sheet`、`button`、`sheetbutton`。Inputs：`menu`、`tapmenu`。AppShell：`mini`（Mini 标题）。AppDialogs：`select`、`confirm`、`loading`、`edit`、`msgonly`。Paging：`noloop`。HdsNav：`settings`（设置应用的配置）、`wide`（60px 条纹）、`gradual`、`common`、`gradient`、`none`。HdsTab：`narrow`、`wide` |
| `tabs` | AppShell 的标签数量，`2`–`5` |
| `long` | `1` 表示使用较长的对话框消息 |
| `scroll` | Index：初始滚动偏移（vp） |
| `rtl` | Controls：`1` 表示所有组件从右向左布局 |
| `dark` | `1` 表示强制深色模式 |

切换页面前先执行 `aa force-stop org.hmcompose.arkuicatalog`，并等待约一秒。另见 [ArkUI 对照应用 README](../example-arkui/README.zh-CN.md)。

## Compose 场景

桌面启动器会以模拟器的尺寸（1080×2340、3 倍密度，含 39vp 状态栏和 28vp 导航区）在无界面环境下渲染对应的 Compose 场景：

```sh
./gradlew :example:run --args="--render shell out.png"            # 静态画面
./gradlew :example:run --args="--render shell out.png --dark"
./gradlew :example:run --args="--record pickers dir 540,560"      # 点击，输出 60fps 帧
./gradlew :example:run --args="--record longlist dir drag:540,1700,540,1000,200"
./gradlew :example:run --args="--record longlist dir drags:540,1700,540,1200,0,100;540,1200,540,1700,250,100"
```

场景：`compare`、`shell`（或 `shell2`–`shell5`）、`spinner`、`segments`、`overlay-dialog`、`overlay-toast`、`overlay-sheet`、`overlay-button`、`inputs`、`inputs-menu`、`inputs-tapmenu`、`longlist`、`chips`、`pickers`、`refresh`、`popups`、`controls`、`controls-rtl`、`charts`、`misc`、`shellmini`、`navfree`、`navfree-search`、`forms`、`appdialogs-select`、`appdialogs-confirm`、`appdialogs-loading`、`appdialogs-edit`、`appdialogs-msgonly`、`paging`、`navpush`、`navpush-pop`（从已压入的页面开始）、`toggles`、`hdsnav`、`hdsnav-wide`、`hdstab`、`hdstab-wide`、`tip`、`segv2`、`glassalign`（对话框玻璃对齐检查）、`sample[:TAB][:ROUTE]`（示例应用，如 `sample:0:Inbox`），以及 `compare@N`（对照页滚动 N vp）。

`--record` 可在手势之后附加裁剪区域 `WxH+X+Y`。点击在 0ms 按下、230ms 抬起。`drag:x1,y1,x2,y2,ms` 线性移动后抬起；`drags:` 接受多段 `x1,y1,x2,y2,startMs,durationMs`，以 `;` 分隔。输入类型为触摸，因此可滚动组件的响应与手机一致。每次运行输出 `frame-NNN.png` 与 `times.txt`。

`--compare` 和 `--shell [tabs]` 则打开手机尺寸的窗口；不带参数时启动器打开示例应用，`--catalog` 打开平铺式组件目录。示例应用可按 `sample[:tab][:Route]` 无界面渲染，例如 `sample:2` 或 `sample:0:Refresh`。

在 Android 上，用 Intent 附加参数启动相同场景：

```sh
adb shell am start -n hmcompose.example/.MainActivity --es scene pickers --ez dark true
adb shell am start -n hmcompose.example/.MainActivity --ei shell 3
adb shell am start -n hmcompose.example/.MainActivity --ez compare true
```

## 截图与比对工具

| 工具 | 用途 |
| --- | --- |
| `tools/hm-shot.sh OUT.png` | 模拟器全分辨率截图。 |
| `tools/android-shot.sh OUT.png` | 手机截图。 |
| `tools/hm-record.py DIR (--tap X Y \| --swipe X1 Y1 X2 Y2 SPEED \| --shell CMD) [--crop WxH+X+Y] [--frames N]` | 围绕一次输入以 60fps 录制模拟器画面。裁剪坐标使用设备像素；画面流约为 0.65 倍尺寸。 |
| `tools/align-frames.py NATIVE_DIR COMPOSE_DIR [--period MS]` | 寻找使两段录像最匹配的相位偏移，并输出逐帧差异。循环动画请使用 `--period`。 |
| `tools/scroll-offset.py DIR` | 从每一帧读取 `LongList` 场景的绝对滚动偏移（行颜色编码了行号）。 |

典型的静态比对流程：

```sh
./tools/hm-shot.sh native.png
./gradlew :example:run --args="--render shell compose.png"
magick compare -metric AE -fuzz 12% native.png compose.png diff.png
```

## Android 检查

```sh
./gradlew :example-android:assembleDebug :example-android:assembleDebugAndroidTest
adb install -r example-android/build/outputs/apk/debug/example-android-debug.apk
adb install -r example-android/build/outputs/apk/androidTest/debug/example-android-debug-androidTest.apk
adb shell am instrument -w -r hmcompose.example.test/hmcompose.example.CatalogSmokeInstrumentation
```

冒烟测试会打开对照目录，检查选择、分页、越界回弹和导航，并把截图保存到应用的 files 目录。请针对调试构建运行：release 构建会移除测试依赖的 Kotlin 类。

在 release 构建上测量流畅度：

```sh
adb shell dumpsys gfxinfo hmcompose.example reset
adb shell input swipe 540 1700 540 700 120
adb shell dumpsys gfxinfo hmcompose.example
```

## 提取设计数据

令牌表与组件数值提取自 HarmonyOS 7 系统镜像：

- 用 OpenHarmony SDK 的 `restool dump` 解码 `SystemResources.hap`、`SystemResourcesExt.hap` 以及产品覆盖层 `SystemResourcesOverlay.hap` 并合并（按限定符以覆盖层为准），再将组件 pattern 解析为具体的浅色与深色值。
- ArkTS 组件（例如 `libsegmentbutton.z.so` 和 `HdsComponent.hsp`）内嵌方舟字节码，用 `ark_disasm` 反汇编后读取主题字段与动画曲线。
- 引擎行为（例如 `LoadingProgress`）移植自开源的 ArkUI 引擎，再对照模拟器核对，因为 HarmonyOS 7 在部分地方与开源代码不同。
