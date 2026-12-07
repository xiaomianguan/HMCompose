**English** | [简体中文](Tooling.zh-CN.md)

# Tooling

HMCompose is checked against HarmonyOS 7 by running the same scenes natively (in `example-arkui`) and in Compose, then comparing still frames and 60fps recordings. This page explains how to set that up. Results are in the [verification report](Verification.md).

## Requirements

- Linux x64 with KVM, about 10 GB of free disk space, and 16 GB of RAM.
- Huawei Command Line Tools for HarmonyOS **26.0.0 or later** (Linux). Earlier releases do not include the Linux emulator. The download may require a Huawei developer account, and emulator images are distributed through Huawei's China download service.
- JDK 17, Python 3, ImageMagick 7 (`magick`), and FFmpeg.
- Optional: an Android phone with USB debugging for on-device checks.

The scripts read their locations from environment variables:

| Variable | Default | Used by |
| --- | --- | --- |
| `HM_TOOLS` | `~/.cache/hmcompose-tools/sdk-26.0.1/command-line-tools` | `build-arkui.sh` |
| `HDC` | `$HM_TOOLS/sdk/default/openharmony/toolchains/hdc` | `hm-shot.sh`, `hm-record.py` |
| `HM_TARGET` | `127.0.0.1:15555` | `hm-shot.sh` |
| `JAVA_HOME` | `~/.local/opt/jdk17` | `build-arkui.sh` |
| `ANDROID_SERIAL` | (single device) | `android-shot.sh`, `adb` |

## The HarmonyOS emulator

Create a phone instance for HarmonyOS 7 with the `Emulator` binary in the command line tools (`Emulator -install` downloads the image, `Emulator -create` creates the instance), then start it with frame streaming enabled:

```sh
T=$HM_TOOLS
$T/emulator/Emulator -start HMCompose -instancePath <instances-dir> -imageRoot <images-dir> \
    -hdcPort 15555 -streamOutput
```

`-streamOutput` publishes frames to `/dev/shm/emu-shm-frame-15555`, which `hm-record.py` reads. Stop it with `Emulator -stop HMCompose`. The emulator uses 2–3 GB of RAM; stop it before heavy Android builds on a 16 GB machine.

## Native reference app

```sh
./tools/build-arkui.sh install
```

builds `example-arkui` with hvigor and installs the unsigned HAP on the emulator. Open a scene with launch parameters:

```sh
hdc -t 127.0.0.1:15555 shell aa start -b org.hmcompose.arkuicatalog -a EntryAbility \
    --ps page AppShell --ps dark 1
```

| Parameter | Values |
| --- | --- |
| `page` | `Index`, `AppShell`, `Spinner`, `Segments`, `Overlays`, `Inputs`, `Chips`, `Pickers`, `LongList`, `RefreshList`, `Popups`, `Controls`, `Charts`, `Misc`, `NavFree`, `Forms`, `AppDialogs`, `Paging`, `NavPush`, `Toggles`, `HdsNav`, `HdsTab`, `SegV2`, `SeedPhotos` (saves 10 generated photos per tap, so Gallery has content) |
| `variant` | Overlays: `dialog`, `toast`, `sheet`, `button`, `sheetbutton`. Inputs: `menu`, `tapmenu`. AppShell: `mini` (Mini title). AppDialogs: `select`, `confirm`, `loading`, `edit`, `msgonly`. Paging: `noloop`. HdsNav: `settings` (Settings' configuration), `wide` (60px stripes), `gradual`, `common`, `gradient`, `none`. HdsTab: `narrow`, `wide` |
| `tabs` | AppShell tab count, `2`–`5` |
| `long` | `1` for the long dialog message |
| `scroll` | Index: initial scroll offset in vp |
| `rtl` | Controls: `1` lays out every component right to left |
| `dark` | `1` to force dark mode |

Run `aa force-stop org.hmcompose.arkuicatalog` and wait about a second before starting a different page. See the [ArkUI reference app README](../example-arkui/README.md).

## Compose scenes

The desktop launcher renders the matching Compose scenes headlessly at the emulator's geometry (1080×2340 at 3×, with a 39vp status bar and a 28vp navigation area):

```sh
./gradlew :example:run --args="--render shell out.png"            # still frame
./gradlew :example:run --args="--render shell out.png --dark"
./gradlew :example:run --args="--record pickers dir 540,560"      # tap, 60fps frames
./gradlew :example:run --args="--record longlist dir drag:540,1700,540,1000,200"
./gradlew :example:run --args="--record longlist dir drags:540,1700,540,1200,0,100;540,1200,540,1700,250,100"
```

Scenes: `compare`, `shell` (or `shell2`–`shell5`), `spinner`, `segments`, `overlay-dialog`, `overlay-toast`, `overlay-sheet`, `overlay-button`, `inputs`, `inputs-menu`, `inputs-tapmenu`, `longlist`, `chips`, `pickers`, `refresh`, `popups`, `controls`, `controls-rtl`, `charts`, `misc`, `shellmini`, `navfree`, `navfree-search`, `forms`, `appdialogs-select`, `appdialogs-confirm`, `appdialogs-loading`, `appdialogs-edit`, `appdialogs-msgonly`, `paging`, `navpush`, `navpush-pop` (starts on the pushed page), `toggles`, `hdsnav`, `hdsnav-wide`, `hdstab`, `hdstab-wide`, `tip`, `segv2`, `glassalign` (dialog glass alignment check), `sample[:TAB][:ROUTE]` (the sample app, e.g. `sample:0:Inbox`), and `compare@N` (the Compare page scrolled by N vp).

`--record` takes an optional crop, `WxH+X+Y`, after the gesture. A tap presses at 0ms and releases at 230ms. `drag:x1,y1,x2,y2,ms` moves linearly and releases; `drags:` takes several segments of `x1,y1,x2,y2,startMs,durationMs` separated by `;`. Touch input is used, so scrollables respond as on a phone. Each run writes `frame-NNN.png` and `times.txt`.

`--compare` and `--shell [tabs]` open a phone-sized window instead; with no arguments the launcher opens the sample app, and `--catalog` opens the flat catalog. The sample app renders headlessly as `sample[:tab][:Route]`, for example `sample:2` or `sample:0:Refresh`.

On Android, launch the same scenes with intent extras:

```sh
adb shell am start -n hmcompose.example/.MainActivity --es scene pickers --ez dark true
adb shell am start -n hmcompose.example/.MainActivity --ei shell 3
adb shell am start -n hmcompose.example/.MainActivity --ez compare true
```

## Capture and comparison tools

| Tool | Purpose |
| --- | --- |
| `tools/hm-shot.sh OUT.png` | Full-resolution emulator screenshot. |
| `tools/android-shot.sh OUT.png` | Phone screenshot. |
| `tools/hm-record.py DIR (--tap X Y \| --swipe X1 Y1 X2 Y2 SPEED \| --shell CMD) [--crop WxH+X+Y] [--frames N]` | Records emulator frames at 60fps around an input. Crops are given in device pixels; stream frames are about 0.65× scale. |
| `tools/align-frames.py NATIVE_DIR COMPOSE_DIR [--period MS]` | Finds the phase offset that best aligns two recordings and prints per-frame differences. Use `--period` for looping animations. |
| `tools/scroll-offset.py DIR` | Reads the absolute scroll offset of the `LongList` scene from each frame (row colors encode the row index). |

Typical static comparison:

```sh
./tools/hm-shot.sh native.png
./gradlew :example:run --args="--render shell compose.png"
magick compare -metric AE -fuzz 12% native.png compose.png diff.png
```

## Android checks

```sh
./gradlew :example-android:assembleDebug :example-android:assembleDebugAndroidTest
adb install -r example-android/build/outputs/apk/debug/example-android-debug.apk
adb install -r example-android/build/outputs/apk/androidTest/debug/example-android-debug-androidTest.apk
adb shell am instrument -w -r hmcompose.example.test/hmcompose.example.CatalogSmokeInstrumentation
```

The smoke test opens the comparison catalog, checks selection, paging, overscroll, and navigation, and saves screenshots in the app's files directory. Run it against the debug build: the release build strips Kotlin classes the test relies on.

Measure smoothness on the release build:

```sh
adb shell dumpsys gfxinfo hmcompose.example reset
adb shell input swipe 540 1700 540 700 120
adb shell dumpsys gfxinfo hmcompose.example
```

## Extracting design data

The token tables and component values were extracted from a HarmonyOS 7 system image:

- `SystemResources.hap`, `SystemResourcesExt.hap`, and the product overlay `SystemResourcesOverlay.hap` were decoded with the OpenHarmony SDK's `restool dump` and merged (the overlay wins per qualifier), then component patterns were resolved to concrete light and dark values.
- ArkTS components (for example `libsegmentbutton.z.so` and `HdsComponent.hsp`) embed Ark bytecode; it was disassembled with `ark_disasm` to read theme fields and animation curves.
- Engine behavior (for example `LoadingProgress`) was ported from the open-source ArkUI engine and then checked against the emulator, because HarmonyOS 7 differs from the open-source code in places.
