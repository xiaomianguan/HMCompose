**English** | [简体中文](README.zh-CN.md)

# ArkUI reference app

A native HarmonyOS app (`org.hmcompose.arkuicatalog`, Stage model, API 26) built from the real ArkUI components. Each page has a Compose counterpart in `example`, and the two are compared on Huawei's HarmonyOS 7 emulator. See [Tooling](../docs/Tooling.md) for the full workflow and the [verification report](../docs/Verification.md) for results.

## Build and install

Requires Huawei Command Line Tools 26.0.0 or later (Linux) and a running emulator.

```sh
../tools/build-arkui.sh install
```

The script runs `hvigorw assembleHap` and installs `entry/build/default/outputs/default/entry-default-unsigned.hap` with `hdc`.

## Pages

| Page | ArkUI components | Compose scene |
| --- | --- | --- |
| `Index` | Checkbox, Toggle, Radio, Button, Slider, Progress, LoadingProgress, TextInput, TextArea, Search, Counter, Select, Rating, Swiper, Stepper, Navigation, Tabs, Badge, AlertDialog | `compare` |
| `AppShell` | Navigation (Full title, menus), List with ComposeListItem, Tabs with a floating ImmersiveMaterial bar | `shell`, `shell2`–`shell5` |
| `Spinner` | LoadingProgress at 160, 32, 48, and 76vp | `spinner` |
| `Segments` | SubHeader, SegmentButton (tab and capsule) | `segments` |
| `Overlays` | showAlertDialog, showToast, bindSheet | `overlay-dialog`, `overlay-toast`, `overlay-sheet`, `overlay-button` |
| `Inputs` | Search, TextInput, TextArea, Select, bindMenu | `inputs`, `inputs-menu`, `inputs-tapmenu` |
| `Chips` | Chip (normal and small), ProgressButton | `chips` |
| `Pickers` | TextPicker, TimePicker, DatePicker | `pickers` |
| `LongList` | List with 80 rows whose colors encode the row index | `longlist` |
| `RefreshList` | Refresh around a List of colored rows | `refresh` |
| `Popups` | bindPopup tips (below and above), AlphabetIndexer | `popups` |
| `Controls` | Counter, Rating (default and indicator), Badge (count, 99+, dot), Progress (linear, capsule, eclipse), TextArea | `controls` |
| `Misc` | Hyperlink, Marquee, Slider (showSteps, InSet), PatternLock | `misc` |
| `Charts` | Gauge (default and monochrome), DataPanel (circle and line); tap to switch values | `charts` |

## Launch parameters

```sh
hdc -t 127.0.0.1:15555 shell aa start -b org.hmcompose.arkuicatalog -a EntryAbility --ps page Pickers
```

| Parameter | Effect |
| --- | --- |
| `page` | Page to open (default `Index`). |
| `variant` | Overlays: `dialog`, `toast`, `sheet`, `button` (tap to open the dialog), `sheetbutton`. Inputs: `menu` (open the menu after 300ms), `tapmenu` (tap to open). |
| `tabs` | AppShell tab count, `2`–`5`. |
| `long` | `1` uses a multi-line dialog message. |
| `dark` | `1` forces dark mode through the application color mode. |

Force-stop the app (`aa force-stop org.hmcompose.arkuicatalog`) before opening another page.
