**English** | [简体中文](Guide.zh-CN.md)

# Guide

## Setup

Add `hmcompose-ui` to a Compose Multiplatform module (Android, desktop JVM, or iOS) and wrap your UI in `HmTheme`:

```kotlin
commonMain.dependencies {
    implementation(project(":hmcompose-ui"))
}
```

```kotlin
@Composable
fun App() {
    HmTheme {
        // Your screens. HmTheme also hosts dialogs, sheets, and toasts, so put it at the root.
    }
}
```

`HmTheme` provides colors, typography, the icon set, HarmonyOS-style overscroll for every scrollable, and the overlay host used by dialogs, sheets, and toasts. Place one `HmTheme` at the root of each window; nested `HmTheme` calls (for example to switch to dark for one section) reuse the root's overlay host.

## Theme

```kotlin
HmTheme(
    dark = isSystemInDarkTheme(),          // default
    colors = if (dark) hmDarkColors() else hmLightColors(),
    typography = /* defaults to HarmonyOS Sans */,
    icons = HmIconPresets.Harmony,         // HM Symbol
) { ... }
```

Read values with `HmTheme.colors`, `HmTheme.typography`, and `HmTheme.dark`.

### Colors

`HmColors` holds the system tokens the components use. Light and dark values come from the HarmonyOS 7 system resources and product overlay; several were corrected after measuring the emulator (see the [verification report](Verification.md)).

| Field | Light | Dark | HarmonyOS token |
| --- | --- | --- | --- |
| `brand` | #0A59F7 | #317AF7 | `brand`, `comp_background_emphasize` |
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

### Typography

`HmTypography` uses HarmonyOS Sans with the HarmonyOS type scale: `title` (24sp medium), `body` (16sp, `Body_L`), `bodyM` (14sp, `Body_M`), and `caption` (12sp, `Body_S`). Line heights are left unspecified so text uses the font's natural metrics, as ArkUI `Text` does. HarmonyOS Sans is a variable font; each `FontWeight` is mapped to the matching weight axis value, so `FontWeight.Medium` and `FontWeight.Bold` render the real instances.

Components size some text in `vp` rather than `fp` where ArkUI does (for example the 10vp tab bar labels), so those labels do not scale with the system font size.

## Icons

`HmIcon` is a set of semantic icons used by the components: `Chevron`, `Add`, `Close`, `Search`, `Check`, `Back`, `Home`, `Favorites`, `More`, `Bell`, `Settings`, `DropDown`, `Profile`.

```kotlin
HmIcon(HmIcon.Search, description = "Search", tint = HmTheme.colors.text, size = 24.dp)
```

The default preset, `HmIconPresets.Harmony`, draws glyphs from Huawei's HM Symbol font. Two other presets are included:

```kotlin
HmTheme(icons = HmIconPresets.Solar) { ... }     // Solar Icons, CC BY 4.0
HmTheme(icons = HmIconPresets.MingCute) { ... }  // MingCute, Apache 2.0
```

To supply your own icons, implement `HmIconSet`:

```kotlin
val MyIcons = HmIconSet { icon, tint, size ->
    Image(painterResource(myResourceFor(icon)), null, Modifier.size(size), colorFilter = ColorFilter.tint(tint))
}
```

### Symbol effects

`rememberHmSymbolBounce(trigger)` returns a scale that plays the HM Symbol `bounce` effect (from `/system/fonts/hm_symbol_config_next.json`) each time `trigger` becomes true. The floating tab bar uses it on the newly selected icon.

```kotlin
val bounce by rememberHmSymbolBounce(selected)
HmIcon(HmIcon.Home, null, Modifier.graphicsLayer { scaleX = bounce; scaleY = bounce })
```

## Glass

HarmonyOS 7 floating bars and buttons use an immersive glass material that blurs the content behind them. In HMCompose, glass samples real content: mark the content with `Modifier.hmBackdrop` and pass the same state to glass drawn above it.

```kotlin
val backdrop = rememberHmBackdrop()
Box {
    LazyColumn(Modifier.fillMaxSize().hmBackdrop(backdrop)) { ... }
    HmGlass(backdrop, Modifier.align(Alignment.BottomCenter), shape = CircleShape) {
        // Bar content
    }
}
```

Rules:

- The backdrop must be a sibling of the glass, never one of its ancestors.
- `HmGlassDefaults.regular()` is the `ImmersiveMaterial(REGULAR)` look (40vp blur, ≈65% white overlay, 1.25× saturation, a bright rim, and a soft shadow). `HmGlassDefaults.thin()` is lighter, for small controls on images. Both have light and dark variants.
- Without a backdrop (`backdrop = null`) the glass draws its opaque fallback color.
- Glass reuses its blurred sample while it moves together with its backdrop, so scrolling stays cheap.

`HmBottomTabs`, `HmTitleBarButton`, and `HmSwitch(glassBackdrop = ...)` use this mechanism.

## Scrolling

`HmTheme` installs `HmOverscroll`, the ArkUI spring edge effect, for every scrollable: dragging past an edge moves the content with ArkUI's friction, and releasing springs it back with ArkUI's scroll spring. A new touch catches a bounce that is still running.

Compose has no theme-level hook for fling physics, so pass ArkUI's fling explicitly:

```kotlin
LazyColumn(flingBehavior = HmScrollDefaults.flingBehavior()) { ... }
Column(Modifier.verticalScroll(rememberScrollState(), flingBehavior = HmScrollDefaults.flingBehavior())) { ... }
```

`HmScrollDefaults.flingBehavior()` decays exponentially at the same rate as ArkUI (a long, soft glide). Android's default spline fling stops more abruptly.

## Overlays

Dialogs, bottom sheets, toasts, and the overlay primitive render through the host that `HmTheme` installs. They cover the whole window, including the status bar, as on HarmonyOS, and they keep the composition locals of the place they are called from.

```kotlin
var dialog by remember { mutableStateOf(false) }
HmAlertDialog(
    visible = dialog,
    onDismissRequest = { dialog = false },
    title = "Reset controls?",
    message = "Restore the initial values.",
    buttons = listOf(HmDialogButton("Cancel", {}), HmDialogButton("Reset", { reset() })),
)

val toast = rememberHmToastState()
HmToastHost(toast)
HmButton("Save", { toast.show("Saved to favorites") })
```

Pass `visible` and keep the composable in composition; the overlay stays composed until its exit animation finishes. `HmDropdownMenu` (and `HmSelect`, which uses it) is anchored to the element it is placed next to and uses a platform popup instead.

`HmOverlay { ... }` shows arbitrary content above the window for as long as it is composed.

## Dark mode

All components read `HmTheme.dark` and `HmTheme.colors`. Dark values were measured on the emulator with the native catalog forced into dark mode. A few HarmonyOS behaviors are reproduced as rendered, for example the tab-style segment button's nearly invisible selected label in dark mode.

## Platform notes

- Android: blur requires Android 12 (API 31) or later; older versions draw glass with its overlay color only.
- Judge motion on an optimized (release) build. Debug Compose builds are much slower.
- Many components lay out at their visible size like ArkUI (for example a 40vp button or a 29.33vp checkbox box), so touch targets can be smaller than Android's 48dp guideline. Add padding where your app needs larger targets.
