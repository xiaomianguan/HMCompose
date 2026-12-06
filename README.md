**English** | [简体中文](README.zh-CN.md)

# HMCompose

HMCompose is a Compose Multiplatform UI library that recreates the HarmonyOS NEXT / ArkUI design language. Components, colors, sizes, and motion are taken from a HarmonyOS 7 system image (theme resources, component bytecode, and the open-source ArkUI engine) and checked pixel by pixel and frame by frame against Huawei's HarmonyOS 7 emulator.

It is an open-source, non-commercial research project. It is not affiliated with or endorsed by Huawei.

| Module | Purpose |
| --- | --- |
| `hmcompose-ui` | The library: theme, icons, glass, controls, lists, navigation, overlays, pickers. Targets Android, desktop JVM, and iOS. |
| `example` | The sample app (in `hmcompose.example.gallery`), the comparison scenes, and the desktop launcher with headless rendering tools. |
| `example-android` | Android launcher for the sample app and scenes. |
| `example-arkui` | Native ArkUI app with the same scenes, used as the reference on the HarmonyOS emulator. See [its README](example-arkui/README.md). |

## Quick start

Requirements: JDK 17 and the Android SDK (compile SDK 37). Point `ANDROID_HOME` or `sdk.dir` in `local.properties` at your SDK.

```sh
./gradlew :example:run                       # desktop sample app (--args="--catalog" for the flat catalog)
./gradlew :example-android:assembleRelease   # optimized Android build (signed with the debug key)
./gradlew :example-android:assembleDebug     # debug Android build
```

Use the release build to judge scrolling and animation smoothness. Debug Compose builds are unoptimized and drop many frames on mid-range phones.

Add the library to a Compose Multiplatform module:

```kotlin
commonMain.dependencies {
    implementation(project(":hmcompose-ui"))
}
```

```kotlin
HmTheme {
    HmBottomTabs(tabs, selected, onSelect = { selected = it }) { padding ->
        Column {
            HmTitleBar("Settings", menus = listOf(HmTitleBarMenu(HmIcon.Search, "Search") {}))
            LazyColumn(contentPadding = padding, flingBehavior = HmScrollDefaults.flingBehavior()) {
                item {
                    HmListGroup {
                        HmListItem("WLAN", trailing = { HmSwitch(wifi, { wifi = it }) })
                        HmListItem("Storage", value = "64 GB", onClick = {})
                    }
                }
            }
        }
    }
}
```

## Components

| Area | Components |
| --- | --- |
| Foundation | `HmTheme`, `HmText`, `HmIcon`, `HmDivider`, `HmCard`, `HmBadge`, `HmBadgedBox` |
| Buttons and selection | `HmButton`, `HmIconButton`, `HmToggleButton`, `HmCheckbox`, `HmRadioButton`, `HmSwitch`, `HmChip`, `HmProgressButton`, `HmSegmentButton`, `HmRating`, `HmCounter` |
| Input | `HmTextField` (TextInput, TextArea, Search, password, error, counter), `HmSelect`, `HmSlider` (OutSet, InSet, steps), `HmTextPicker`, `HmTimePicker`, `HmDatePicker` |
| Lists | `HmListGroup`, `HmListItem`, `HmSubHeader`, `HmAlphabetIndexer`, `HmSwipeActionItem`, `Modifier.hmScrollbar` |
| Navigation | `HmTitleBar` (Full, Mini, collapsing Free), `HmPageScaffold` (title bar over content with HDS's progressive-blur scroll effect), `HmNavHost` (HarmonyOS page transitions), `HmEditableTitleBar`, `HmTitleBarButton`, `HmToolBar`, `HmBottomTabs`, `HmFloatingTabBar`, `HmTabBar`, `HmTabContent`, `HmTabs`, `HmSwiper`, `HmStepper` |
| Feedback | `HmProgress` (linear, ring, eclipse, capsule), `HmLoadingProgress`, `HmRefresh`, `HmToastHost` |
| Charts | `HmGauge`, `HmDataPanel` |
| Text and gestures | `HmHyperlink`, `HmMarquee`, `HmPatternLock` |
| Overlays | `HmAlertDialog`, `HmSelectDialog`, `HmConfirmDialog`, `HmLoadingDialog`, `HmBottomSheet`, `HmDropdownMenu`, `HmPopupTip`, `HmOverlay` |
| Glass and motion | `HmGlass`, `Modifier.hmBackdrop`, `HmOverscroll`, `HmScrollDefaults`, `HmSymbolEffects` |

### Sample app

The sample app follows the layout of the miuix sample: a floating glass tab bar over four pages (Home, Icons, Colors, Settings), each with a large title that collapses into the top row as the page scrolls (ArkUI's default Free mode), and pages that slide in on top of them. Content runs edge to edge under the transparent Android navigation bar.

- **Home** has a search field that filters the sections, and shows every component family in them: buttons, selection, chips and segments, input (including password, error, and counter fields), progress, pickers (in bottom sheets), overlays (alert, select, confirm, and loading dialogs, a sheet, a toast, a menu, and a popup tip), and paging. "More pages" opens an inbox (swipe actions, scroll bar, and toolbar), an edit page (editable title bar, form, and a discard-changes dialog), pull to refresh, charts, the pattern lock, a contact list with an alphabet indexer, text styles, and About.
- **Icons** shows every `HmIcon` in the selected pack (HarmonyOS Symbol, Solar, or MingCute).
- **Colors** lists the theme's color roles with their values in the current mode.
- **Settings** switches between system, light, and dark themes and selects the icon pack.

On Android the system back gesture closes dialogs and sheets first, then pops the pushed page. The title bar's More button (four dots) only ever opens a menu of the actions that don't fit.

The [component reference](docs/Components.md) lists every parameter with examples. The [guide](docs/Guide.md) covers theming, icons, glass, scrolling, and overlays.

## Fonts and icons

HMCompose ships Huawei's HarmonyOS Sans (`harmony_sans.ttf`) and HM Symbol icon font (`hm_symbol.ttf`), both taken unmodified from a HarmonyOS 7 system image (`/system/fonts/`). They are Huawei's property; see [Third-party notices](THIRD_PARTY_NOTICES.md). HM Symbol supplies the default icons, and `HmIcon` names map to its glyphs.

To use another icon set, pass `HmTheme(icons = HmIconPresets.Solar)` or `HmIconPresets.MingCute`, or implement `HmIconSet`. If the font files are removed, the library falls back to built-in line icons and the platform font.

## How it is verified

Every component is paired with a native ArkUI scene in `example-arkui`. Static frames are rendered headlessly at the emulator's exact geometry and diffed; motion is recorded at 60 fps on both sides and compared over time. Values in the HarmonyOS theme tables are treated as a starting point only. Where HarmonyOS 7 renders something different, the library follows what the emulator shows, and the [verification report](docs/Verification.md) records the measurements. The tools are described in [Tooling](docs/Tooling.md).

## Documentation

- [Guide](docs/Guide.md): getting started, theming, icons, glass, scrolling, overlays
- [Component reference](docs/Components.md)
- [Verification report](docs/Verification.md)
- [Tooling](docs/Tooling.md): emulator, recording, rendering, and comparison tools
- [ArkUI reference app](example-arkui/README.md)
- [Third-party notices](THIRD_PARTY_NOTICES.md)

## License

HMCompose is released under the [MIT License](LICENSE). The license covers the project's own code and documentation. The bundled Huawei fonts and the Solar and MingCute icons keep their own terms; see [Third-party notices](THIRD_PARTY_NOTICES.md).

Design references: [ArkUI documentation](https://developer.huawei.com/consumer/en/doc/harmonyos-guides/arkui-overview) · [Miuix](https://github.com/compose-miuix-ui/miuix)
