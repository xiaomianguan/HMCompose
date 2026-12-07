**English** | [简体中文](Verification.zh-CN.md)

# Verification report

This report records how each component was checked against HarmonyOS 7 and what was measured. Values from the HarmonyOS theme tables and the OpenHarmony source were treated as hypotheses; where HarmonyOS 7 renders something different, the library follows the emulator.

**Reference:** Huawei's Linux emulator (Command Line Tools 26.0.1, phone image HarmonyOS 7.0.0.107, 1080×2340 at 480 dpi, so 1vp = 3px). Compose output is rendered headlessly at the same geometry with `--render` and `--record`. Android checks use a Moto G54 (1080×2400, 120Hz) over ADB. The tools are described in [Tooling](Tooling.md).

**Reading the numbers:** "pixels differ" is the share of pixels whose color differs by more than 12% between the native capture and the Compose render (4% where stated as strict). Remaining differences are mostly 1px anti-aliasing offsets.

## App shell (`AppShell.ets` ↔ `AppShell.kt`)

A settings-style screen with a Full-mode title bar, grouped list rows, and the floating glass tab bar. Static frame, light theme: 0.31% of pixels differ.

| Element | HarmonyOS 7 | HMCompose |
| --- | --- | --- |
| Title bar | 56vp menu row + 56vp title row; 40vp buttons 8vp apart, 16vp margin; 30fp bold title | identical glyph boxes |
| List rows (`ComposeListItem`) | 48vp rows, 145.5px pitch with 0.5vp dividers | 145.5px (fractional divider layout) |
| Switch in a list row | track ends 14vp from the card edge | same |
| Floating tab bar width | 168 / 248 / 328vp for 2 / 3 / 4+ tabs | `80vp × n + 8vp`, capped |
| Tab bar layout | 56vp tall, 10vp bottom margin, 12vp end padding, 24vp symbol, 10vp medium label | same |
| Glass over a gradient | blurred content + ≈65% white, ≈1.25× saturation, 1px white rim | same parameters |
| Content mask | page color, ≈0.8 alpha at the bottom easing to 0 over 72vp | same |

Tab selection, recorded at 60fps: the bar shrinks to ≈0.986× while pressed; colors switch within one frame on release; the selected symbol dips to ≈0.90 and settles after a small overshoot (HM Symbol `bounce`, stiffness 328, damping 16). The Compose symbol reaches its dip ≈50ms later and overshoots ≈2% less. The native frame stream updates only every 2–3 frames, so this is within about one frame and one pixel.

## Overscroll

Pulling a list past its top and releasing: the release follows ArkUI's scroll spring (stiffness 228, damping 30). Normalized remaining offset after release:

| ms | ~100 | ~150 | ~200 | ~250 | ~340 |
| --- | --- | --- | --- | --- | --- |
| HarmonyOS 7 | 0.56 | 0.36 | 0.21 | 0.12 | 0.036 |
| HMCompose | 0.64 | 0.40 | 0.24 | 0.13 | 0.044 |

Drag resistance uses ArkUI's `exp(-1.848 × overscroll / viewport)`. On Android this replaces the platform stretch effect, which left a white afterimage while scrolling.

Rapid back-and-forth swipes (headless, five alternating 100ms swipes 250ms apart): every swipe follows the finger 1:1 and every release flings. An earlier version did not cancel the spring-back after a bounce when the next touch arrived. It kept animating against the finger (a 500px drag moved the list only 255px) and left a few pixels of stretch, after which releases only sprang back. A new touch now catches a running bounce, and a release moving back into the content flings normally.

## Fling

Recorded on an 80-row list whose row colors encode their index (`LongList.ets` ↔ `LongListScene.kt`, `tools/scroll-offset.py`). HarmonyOS 7 flings start at the finger's velocity and decay exponentially at ≈4.2/s (ArkUI's `-4.2 × friction` with friction 1), leaving a long, soft glide. `HmScrollDefaults.flingBehavior()` uses the same decay. Fraction of the total glide covered after release:

| ms after release | 185 | 385 | 585 | 685 |
| --- | --- | --- | --- | --- |
| HarmonyOS 7 | 0.49 | 0.76 | 0.90 | 0.95 |
| HMCompose | 0.50 | 0.79 | 0.93 | 0.96 |

Android's default spline fling brakes harder and stops abruptly.

Scroll smoothness on the Moto G54 (120Hz, six swipes, optimized `release` build):

| Scene | Janky frames | Median frame |
| --- | --- | --- |
| Long list | 0.3% | 5ms |
| Compare catalog, before caching the glass sample | 1.6% | 10ms |
| Compare catalog, after | 0.3% | 8ms |

The debug build of the same catalog is far slower (61% janky, 30ms median) because debug Compose is unoptimized. Glass surfaces reuse their blurred sample while they move together with their backdrop and re-record only when the content beneath them changes.

## LoadingProgress

Ported from ArkUI's `LoadingProgressModifier`: the orbit is projected through Skia `Camera3D` rotations of −116°, 30°, and 22°, with a 20-dot comet and 1200ms keyframes. The emulator showed two differences from the OpenHarmony source: the ring is drawn opaque, and the comet travels the orbit in the reflected direction. With both applied, phase-aligned 60fps recordings of a 160vp spinner differ by 0.45/255 on average (96×96 grayscale; maximum 1.4).

## SubHeader and SegmentButton (`Segments.ets` ↔ `SegmentsScene.kt`)

Tokens come from the bytecode embedded in `libsubheader.z.so` and `libsegmentbutton.z.so` (theme fields mapped to `sys.*` resources). Static frame: 0.24% of pixels differ; text and arrow boxes agree within 2px. The segment track renders as #19000000 on the emulator, not the #0C000000 its token resolves to, so the measured color is used.

The selected pill slides with `springMotion(0.347, 0.99)` from the component. Fraction of the distance covered after the slide starts:

| ms | 84 | 168 | 251 | 351 |
| --- | --- | --- | --- | --- |
| HarmonyOS 7 | 0.455 | 0.772 | 0.912 | 0.988 |
| springMotion(0.347, 0.99) | 0.449 | 0.807 | 0.941 | 0.990 |

## Overlays (`Overlays.ets` ↔ `OverlaysScene.kt`)

Rendered through an in-tree overlay host that `HmTheme` installs, so the #33000000 mask covers the whole window as on HarmonyOS.

| Overlay | Static difference | Notes |
| --- | --- | --- |
| Alert dialog | 0.32% of pixels | 328×138.7vp card (16vp margins), 32vp radius, #F3F5F4 material; baselines at 35.3 / 71.3 / 108.7vp; button row inset 8vp |
| Toast | position checked on device | 36vp light pill, 16×8vp padding, bottom 80vp above the navigation area |
| Bottom sheet (medium) | 0.14% of pixels | 60% of the window, 32vp corners, 8vp inset + 56vp header, 40vp close button |

Dialog motion (60fps, two dialog heights) does not follow the `dialog_scale_start`/250ms tokens. It opens from 0.4× on a spring that overshoots ≈3.4% and settles by ≈450ms (fit: stiffness 175, damping 18, 1.3% rms), scaling about a point 1.1× its height below its top; the mask fades in linearly over ≈150ms. It closes in 200ms, shrinking linearly toward 0.77× about its center while fading over ≈240ms (see below). The Compose dialog stays within ≈0.03 of the native scale through the opening.

The sheet slides up on a critically damped spring (stiffness ≈328, damping ratio ≈0.99), with the mask tracking the slide. Measured progress is 0.70 at 132ms and 0.94 at 247ms, against 0.69 and 0.94 for the spring.

## Inputs and menus (`Inputs.ets` ↔ `InputsScene.kt`)

Static frames: 0.24% of pixels differ with the menu closed and 0.24% with it open; text boxes agree within 1px.

- Text fields: 40vp (`textfield_height`: 24vp content + 8vp padding), 20vp radius, #0C000000 fill, 16fp text and placeholder. Search occupies 56vp (`search_height`) with the 40vp field centered and a 16vp icon 12vp from the start.
- Select: white 40vp capsule with a soft shadow, 16fp medium value, 16vp `arrowtriangle_down_fill` symbol, 16vp from the symbol to the trailing edge.
- Menu (`bindMenu`): 8vp below the anchor, start-aligned, at least 144vp wide (wraps its items), 20vp radius (fitted to the corner curve), #FCFDFF fill with a shadow, 4vp vertical padding, 48vp items with 16vp insets and 1px dividers inset 16vp.

Menu opening (tap on the anchor, 60fps): the menu grows from its anchor corner and overshoots ≈2% around 200–250ms, settling by ≈360ms. `interpolatingSpring(0, 1, 528, 35)` from scale 0 fits the native width trace at 1.5% rms and is what HMCompose uses; the Compose trace reaches each stage within ≈2 frames of native. Native also translates the menu during the opening (see below); HMCompose reproduces it.

## Compare scene, first screen (`Index.ets` ↔ `Comparison.kt`)

The original controls were re-measured against a fresh capture: 1.79% of pixels differed, now 0.19%.

| Fix | Measured on HarmonyOS 7 |
| --- | --- |
| Checkbox and Radio layout box | the 20vp circle ends 4.67vp from the row end, so the control occupies 29.33vp, not a 48vp square |
| Switch layout box | the 36vp track ends 2.33vp from the row end (40.67vp wide); list rows compensate to keep their 14vp |
| Buttons and toggle buttons | laid out at their visible size (40vp / 28vp) with no extra touch box; button text is medium (`button_font_weight` 4) |
| Divider | a 1px hairline (#33000000), not 1vp |
| Slider | the visible track, rounded caps included, spans exactly the thumb's travel (8vp insets) |
| Ring progress | the rounded start cap keeps the light start color of the gradient |

## Chip and ProgressButton (`Chips.ets` ↔ `ChipsScene.kt`)

Tokens come from the bytecode in `libchip.z.so`; ProgressButton's geometry was measured. Static frame: 0.20% of pixels differ (light) and 0.29% at the strict 4% tolerance (dark); chip edges agree within 1–3px.

- Chip: 36vp / 28vp capsules with 16vp / 12vp padding, #0C000000 fill (brand when selected), 14fp label (medium when selected). ArkUI shows the close icon by default, directly after the label, with 16.67vp of padding past its 16vp box.
- ProgressButton: 28vp capsule #F6F7F9 (dark #292929), 1vp brand border at ≈35%, progress in brand at 20% composited over the container (this solves exactly to the measured color in both themes), centered 12fp label.

## Pickers (`Pickers.ets` ↔ `PickersScene.kt`)

TextPicker, TimePicker (12-hour), and DatePicker share one wheel column. Static frame: 0.23% of pixels differ; every row and both dividers sit on the same pixel rows as native.

- A 200vp column with a 56vp selection band between 2px #33000000 lines whose top edges sit on the band boundary.
- Option text centers sit 54.67vp and 91.33vp from the selection center (not centered in 36vp/56vp slots). The selected option is 20fp brand medium, its neighbors 16fp, the outer rows 14fp; a two-option column (AM/PM) draws its neighbor at 14fp.
- Rows stay opaque; the column fades out over ≈28vp at its top and bottom edges (ink alpha ≈0.11, 0.20, and 0.38 at 3, 5.7, and 11vp from the edge).
- TextPicker and TimePicker loop; DatePicker does not (nothing is shown below December).

Gestures: drags move the wheel synchronously, and a single settle job (canceled by any new touch) springs from the release velocity to the option ArkUI's friction would reach (position + v/4.2), so the wheel always ends on an option. An earlier version moved the wheel from per-event coroutines that could run after release and cancel the settle, leaving it between options; rapid interrupted swipes now always end centered.

A 180px swipe recorded at 60fps on both sides passes the same options at the same times (one option at ≈120ms, two at ≈240ms) and settles three options on at ≈420–440ms.

## Refresh (`RefreshList.ets` ↔ `RefreshScene.kt`)

Recorded at 60fps: an 800px drag at the top of a list, release, a 1.5s refresh, and the return.

- Pull: the content follows with friction `exp(-5 × pull / viewport)` (`refresh_over_edge_following_ratio_api_twenty` = 5). The same drag pulled native 151vp and Compose 158vp; the overscroll ratio of 1.848 would give ≈186vp.
- Spinner: 32vp, centered in the revealed gap during the pull and while refreshing (center ≈33.5vp below the top when the gap is 64vp).
- Release: the content springs to the 64vp refreshing position on ArkUI's scroll spring. Remaining fraction: native 0.40 / 0.20 / 0.126 / 0.057 at ≈122 / 190 / 238 / 304ms, Compose 0.45 / 0.22 / 0.13 / 0.06.
- Finish: when refreshing ends, the content returns in ≈300ms with the friction curve cubic-bezier(0.2, 0, 0.2, 1), fit to the emulator at 1.4% rms (Compose ≈270ms to settle).

## Popup tips and AlphabetIndexer (`Popups.ets` ↔ `PopupsScene.kt`)

Static frame: 0.19% of pixels differ.

- Tip bubble: the same pixel bounds as native (48vp tall for one line, 16vp horizontal padding, 20vp radius), a light material fill rather than the dark #4D4D4D of the older `bg_color` token, and a soft shadow. The arrow tip sits within 2px of native, 8vp from the target.
- AlphabetIndexer: letters land on the same pixel rows as native (16vp pitch, 10vp letters, centered in the available height); the selected letter sits on a brand circle at 10%.

## Controls (`Controls.ets` ↔ `ControlsScene.kt`)

Static frame: 0.03% of pixels differ in light mode and 0.04% in dark mode.

- Counter: 100×32vp as in the engine (32vp buttons, a 36vp value cell). The border reads as #33000000 on light and #C4FFFFFF on dark backgrounds. The "-" and "+" glyphs sit 1vp right of and below the button center, because the engine lays out the text inside the button's 1vp border. Pressing darkens a button by 19 levels within ≈50ms and fades out over ≈70ms; Compose matches both.
- Rating: drawn with the system star outline (`ohos_rate_star_big_*`). HarmonyOS 7 draws the big star 2.6% larger and the mini star 9% smaller than their viewports; ink area and centroid now match exactly. A pressed star gets a 4vp-rounded highlight that peaks at about 3% (Compose −9 levels, native −8).
- Badge: the count badge's start edge is 14vp inside the content's end and 2vp above its top; "99+" for counts over `maxCount`; the dot sits flush in the corner.
- Progress: the Capsule fill solves exactly to emphasize at 20% (dark 40%) over the background, inside a 1vp border at the same alpha. The Eclipse disc uses the 10% track color.
- TextArea: the same bounds and text rows as native, within 1px.

## Charts (`Charts.ets` ↔ `ChartsScene.kt`)

Static frame: 0.015% of pixels differ in light mode and 0.004% in dark mode.

- Gauge: ported from `GaugeModifier` (sweep gradient, rounded triangle indicator, shadow with a 20px blur and a 5px offset in raw pixels). The shadow falloff matches native to within a few levels.
- DataPanel: ported from `DataPanelModifier`. The theme asks for a 20vp shadow radius, but HarmonyOS 7 draws a tight shadow; it was fitted from the falloff outside the ring to a 5px sigma and a 5px offset.
- Motion: the gauge's responsive spring matches native within a frame. The DataPanel sweep follows the engine's `SpringCurve(0, 1, 110, 17)` played over 1200ms, which samples the spring at fraction × estimate. Fitted on native frames, the estimate is 0.96s (ζ 0.81); the curve reaches the end at ≈510ms and holds there rather than overshooting. Compose is within 0.015 of native on every frame the emulator actually rendered; its earliest frames stall after a tap.

## Lower Compare sections, RTL, and the line DataPanel

Static frames (light and dark), with the native page scrolled by the `scroll` launch parameter and the Compose page by `compare@N`:

| Capture | Before | After |
| --- | --- | --- |
| Compare, top | 0.07% | 0.07% |
| Compare, scrolled 600vp | 0.04% | 0.04% |
| Compare, bottom (paging, navigation, overlays) | 1.3% | 0.17% (dark 0.23%) |
| Controls in RTL | not measured | 0.17% |
| AppShell with a Mini title | not measured | 0.20% |

- Mini title: HarmonyOS 7 draws it at 26fp, 30% larger than the 20fp `navigation_mini_title_font_size` token (measured on the full-screen AppShell).
- SubTabBar: 56vp tall (`subtab_top_padding` 17 + label + `subtab_bottom_padding` 18). The label's cap top lands 22.3vp down and the 2vp indicator 45.67vp down. The catalog previously forced the bar to 48vp, which clips the label on HarmonyOS; both catalogs now use the natural height.
- Swiper indicator: 12×6vp selected pill and 6vp dots, 8vp apart, centered 15.67vp above the bottom (Compose used 15vp spacing and sat 4vp lower).
- Stepper: content centered above the 48vp control row; no back button on the first step; "Next" with a 6×12vp chevron (1.33vp stroke) 8vp after the label and 24vp from the edge.
- RTL: with `direction(Rtl)` set on each component (ArkUI does not inherit it), Counter, Rating, Badge, Progress, and TextArea all mirror, and Compose matches. The only gap was "99+", which Compose's bidi reordered to "+99"; badge counts now use LTR text direction.
- Line DataPanel: on a value change both native and Compose redraw in a single frame (the engine's line path does not use the sweep animation).

## Misc (`Misc.ets` ↔ `MiscScene.kt`)

Static frame: 0.29% of pixels differ in light mode and 0.28% in dark mode, most of it the marquee caught at a different scroll position.

- Slider: re-measured against two pages. The block travels 12vp inside the edges (not 8vp) and the track's round caps reach 2vp past that travel; step dots are track-colored 4vp circles at each step on the empty part. InSet: a 20vp track inset 6vp, the 12vp block traveling 10vp inside its ends, the fill reaching the block plus 10vp. The Compare page's slider moved with this (its top screen stays at 0.07%).
- Marquee: 213px/s on the emulator, exactly `step` (6vp) per 85ms (`DEFAULT_MARQUEE_SCROLL_DELAY`); Compose 212px/s. The first pass starts at the start edge (`fromStart`), later passes enter from the end edge.
- PatternLock: matched frames at the same finger position agree on dot sizes (6 → 7vp), the 11vp background circles, the 12vp path and its cut-outs, and the light ring.
- Hyperlink: same glyph bounds as native. In light mode native glyph cores render darker than #0A59F7 (≈(5, 67, 204)); dark mode matches #5291FF. HarmonyOS's text rasterizer darkens thin light-background text in the same way elsewhere (for example the Counter digits), so the color is kept at the token.

## Dark theme

The native catalog forces dark mode with `--ps dark 1` (the application color mode); Compose renders with `--dark`. With the measured colors applied, sampled fills match exactly and whole frames differ in 0.19–0.5% of pixels at the strict 4% tolerance (app shell, segments, dialog, sheet, inputs with menu, chips).

Measured dark values that differ from a straight token lookup: page #000000; list cards and fields white at 10% (#19FFFFFF) over black; dialog #1F1F1F with a 1vp white rim at 36%; menu #121212 and Select #141414 with a thin white outline at 20%; segment track white at 19%. The tab-style segment keeps its #DBFFFFFF label on the light selected pill, so the label is nearly invisible on HarmonyOS 7; HMCompose reproduces this.

LoadingProgress uses ArkUI's dark branch: an opaque white ring with a slight blur over a wider blurred halo ring, and a fully opaque white comet. As in light mode, HarmonyOS 7 skips the engine's opacity blend, so the halo is opaque; its brightness profile then matches the emulator within ≈5 levels.

## Closing the remaining items

| Item | Native behavior (HarmonyOS 7) | Result |
| --- | --- | --- |
| Stepper, last step | "‹ Back" plus a plain "Start" label at the end (no chevron) | `finishLabel` added; page matches at 0.17% |
| Pickers, dark mode | — | 0.14% of pixels differ |
| Pickers, fast fling | The engine's toss, not a decay: floor(30 × speed / 5) options (speed = px/ms, capped at 5) on `InterpolatingSpring(speed, 1, 20, 10)`, ≈2.5s of motion | Ported; motion lasts ≈2.5s on both. The landing option differs only because the injected swipe's measured speed differs between the two input paths |
| Refresh, dark mode | — | 0.05% of pixels differ (the list rows were left-aligned in the Compose scene; ArkUI `ListItem` centers its child) |
| Refresh, release short of the threshold | Springs back from ≈53vp | Normalized return within ≈0.01 of native on every frame native rendered |
| Popup tip motion | `BubblePattern`: fade in 250ms on Curves.SHARP while sliding 8px toward the target on Curves.FRICTION; hide in 100ms | Ported; alpha samples within ≈0.05 |
| AlphabetIndexer popup | Off by default (`usingPopup`). The bubble's top sits 48vp below the indexer's top and its end edge 60vp before the indexer's center; it fades in over 200ms, stays 2s after release, and fades out over 400ms (Sharp). The touched item shows a 16vp #19000000 circle until release, then turns brand | Ported; bubble bounds within 1px, shadow profile within ≈3 levels on all sides |
| Dialog close | 200ms: the card shrinks linearly toward 0.77×, fading over ≈240ms; the mask clears on Curves.SHARP | Ported; mask and scale within one frame. The earlier ≈75ms reading came from stalled emulator frames |
| Menu opening drift | A translation separate from the scale: ≈9vp toward the end (peak near 150ms) and ≈8vp down (peak near 60ms), back to rest by ≈500ms | Reproduced from the measured keyframes; left edge within 2.3px per frame |
| Glass under motion | — | At matched scroll offsets, the floating tab bar's mean error (1.9–2.5%) equals its error at rest; the blur follows the content with no stale samples |

## Navigation Free title (`NavFree.ets` ↔ `NavFreeScene.kt`)

ArkUI Navigation's default title mode is `Free`: the 30fp title sits under the menu row and collapses into it as the content scrolls. HMCompose previously treated the title as fixed.

| Check | HarmonyOS 7 | HMCompose |
| --- | --- | --- |
| First screen (title, Search, menus) | — | 0.03% of pixels differ (dark 0.08%) |
| Search with text | 16vp xmark clear button centered 20vp from the end | 0.03% |
| Collapse while scrolling | bar 112 → 56vp, title 30 → 26fp sliding into the menu row, 1:1 with the scroll | title position within 2–4px over the whole drag |
| Partial collapse released | springs to the nearer state in ≈200ms | same |
| Five menus | first two plus a `dot_grid_2x2` More button; its menu is end-aligned under it, rows with a 24vp icon 16vp in and 8vp before the label | same layout |

## Forms (`Forms.ets` ↔ `FormsScene.kt`)

Static frame: 0.31% of pixels differ (dark 0.39%). Most of the difference is the scroll bar's fade state at capture time. In dark mode, the native ToolBar draws its symbols black because the test page sets no font color.

| Element | HarmonyOS 7 | HMCompose |
| --- | --- | --- |
| Password dots | 10px dots on a 48px (16vp) pitch | identical columns and rows |
| Error text | 12fp `warning`, 16vp in, 8vp below the field, 8vp below the text | identical rows |
| Counter "5/20" | 10fp at #66000000, right-aligned in a 22.33vp row | identical box |
| Scroll bar | 4vp thumb 4vp from the end, black at 40% (dark: white at 40%, sampled (117, 117, 117) on both); fades in over 100ms while scrolling, holds ≈2s, fades out over 250ms; a scrollable list flashes it on first appearance (200ms fade-in) | thumb ends within 2px (anti-aliasing); same timing |
| Swipe action | 1:1 follow; 80vp cell; release springs to the nearer state | peak 330px on both; the settle curve agrees within ≈2px per frame |
| ToolBar | 1px divider at the top of the 56vp bar; icons 10vp below it; labels 10fp medium | icon and label rows identical relative to the divider |

## Advanced dialogs and EditableTitleBar (`AppDialogs.ets` ↔ `AppDialogsScene.kt`)

| Component | Light | Dark | Measured |
| --- | --- | --- | --- |
| SelectDialog | 0.05% | 0.08% | title baseline 34.67vp; rows 48vp with a 1px divider, 16fp medium; only the selected row shows its 20vp radio (unselected radios are hidden); Cancel 33vp below the rows; 30.67vp below the button |
| ConfirmDialog | 0.17% | 0.19% | title 33.33vp, message (16fp medium) 70.67vp; a 20vp circle checkbox (#33000000 outline) 18vp under the message, with a 14fp medium label 8vp after it; buttons 52.33vp below the label |
| LoadingDialog | 0.01% | 0.04% | 96vp card; 16fp text with its baseline at 53.33vp; 40vp LoadingProgress centered on the card at its end |
| EditableTitleBar | 0.02% | 0.04% | Mini-height row; 40vp buttons on a `comp_background_tertiary` circle; 20fp bold title at 64vp; the xmark and chevron are drawn larger than the 24vp menu glyphs |
| Alert with only a message | 0.09% | — | message baseline 38.67vp, buttons 76vp, 30.67vp below the buttons (not the titled layout) |

The titled AlertDialog was re-measured after the shared card was refactored and still matches native exactly.

## Motion tuning (`Paging.ets`, `NavPush.ets`, `Toggles.ets` ↔ `PagingScene.kt`, `NavPushScene.kt`, `TogglesScene.kt`)

Each motion was recorded at 60fps on the emulator and replayed with the same gesture in Compose. Emulator recordings drop frames, but the positions they do capture repeat exactly between takes. So curves were fitted on the distinct positions, treated as consecutive frames.

| Motion | HarmonyOS 7 | Before | Now |
| --- | --- | --- | --- |
| Swiper release (page turn) | past half a page or above ≈400vp/s (300vp/s returns, 500vp/s turns even after 50px); settles on stiffness 328, damping 34, no overshoot | Compose's default spring (400, ζ 1), 3–4% ahead | ArkUI's spring; return within 0.007 per frame, turn within ≈0.02 |
| Pager bounce | — | A snap's leftover velocity fed the edge bounce mid-list, so pages lurched sideways after settling. Touching during that lurch froze it, and the next release skipped the snap, leaving the pager between pages | bounce only on a fling that hit an edge; the scrollable's fling always runs (reproduced with rapid gesture sequences, gone after the fix) |
| Navigation push / pop | edge sweeps in while the content moves half as far; the page below moves 20% and dims under a 10% black mask; one spring (stiffness 325, damping 36.5; fit rms 0.0014 for both directions) | 400ms friction tween sliding whole pages, no dimming | `HmNavHost`: edge positions within ≈0.005 of native per frame, the same dim ramp, and a smooth tail (the default 0.01 spring threshold had ended it with a 13px jump) |
| Sub-tab switch | content and underline move together over 300ms; curve fits cubic-bezier(0.15, 0, 0.1, 1) (rms 0.004) | 200ms underline tween, not linked to any content | pager-linked `HmTabBar` + `HmTabContent`; within ≈0.02 |
| Switch | the thumb fades out in place (0–160ms), the track crossfades (≈150–310ms), the thumb fades in at the other end (≈250–450ms); no press effect | thumb slid over 200ms; rectangular press tint | same phases, each within about a frame |
| Checkbox, Radio | 12.67vp circular press halo; the checkbox fills within ≈70ms of release; the radio fills ≈100ms after release over ≈200ms while the deselected one clears at once | rectangular press tint; 100ms fades for both | measured halo and timings |
| Bottom tabs | content switches without animation | same | unchanged |
| Taps after scrolling | a list counts as scrolling only while it visibly moves | The fling decay ran down to 0.1px/s, and the edge bounce and title settle to 0.01px, so a list that looked still stayed "scrolling" for over a second. Compose turns a tap on a scrolling list into "stop scrolling", so items needed two taps | The decay stops below 20px/s (⅓px per frame) and the springs within 0.5px. In a recorded fling to the bottom of Home, a tap opens About once the motion ends (≈1.5s), down from 1.8s+; `HmNavHost` accepts touches from 98% of a transition |

## First-party app comparison (Settings, Gallery ↔ `HdsNav.ets`, `HdsNavScene.kt`, sample app)

From here on the reference is the first-party apps on the emulator (`com.huawei.hmos.settings`, `com.huawei.hmos.photos`). Their behavior was read from their disassembled code and matched against 60fps recordings. Bare ArkUI pages are no longer the reference, because they don't follow the HarmonyOS design guidelines.

| Item | First-party behavior | HMCompose |
| --- | --- | --- |
| Title bar scroll effect | Settings and Gallery use HdsNavigation `GRADIENT_BLUR` with the adaptive material: an opaque status strip, then a progressive blur and wash ending ≈82vp below it | `HmPageScaffold`: per-row wash within 1–3 levels of native, wide-stripe blur edge widths within ≈10%, fine-detail contrast within a few levels |
| Top-level and sub-page titles | single-row 26fp title (Settings, Albums); 20fp beside a chevron back button (Settings > WLAN) | chevron within 1px, title within 2px |
| Menus (Gallery overflow) | blurred glass (σ ≈ 10vp under ≈62% white); grows from the anchor corner, opaque in ≈50ms, ≈14vp sideways and ≈8vp down drift; closes in ≈120ms, fading while shrinking toward the anchor | same motion and material; previously no close animation, no blur, and a 9vp drift |
| Dialogs (Gallery "New album") | card color at ≈91.5% over the content blurred at σ ≈ 10vp | same (fit rms ≈1 level) |
| Page push / pop (Settings > WLAN) | same mechanism as `HmNavHost`: clipped reveal, 20% parallax, dim | old-page offsets agree within emulator-stall noise |
| Bottom tab bar (Gallery, HdsTabs) | clear glass: σ ≈ 11vp blur under ≈35% white (dark: clear); behind it a wash toward the page color over ≈55vp, ≈70% at the navigation area (dark ≈50%), with no blur | `HmGlassDefaults.hdsTabBar()` and the measured mask: wash within 1–4 levels per row, bar blur contrast equal on wide stripes |
| Popup tip (Contacts) | 40vp tall, ≈10.5vp side padding, kept 9.33vp from the screen edge with the arrow still on the anchor | text and bubble within 3px; drawn in the overlay so the shadow isn't clipped |
| Dialog motion (Settings "Restore defaults?") | opens from 0.5× on a spring (stiffness 460, damping 27; ≈3.5% overshoot near 200ms) about a pivot near its bottom; mask in ≈90ms; closes in ≈120ms to ≈0.85× | same parameters (fit rms 1.5%); the old fit to a bare ArkUI dialog was far slower |
| Dark materials (Gallery) | menu reads #121212 over black; dialog #222222 at ≈91.5% with the same show-through as light | dialog fitted (rms ≈1 level); the dark menu's transparency is assumed equal to light mode's |
| Switch (Settings) | the thumb slides in ≈150ms with a soft glow, the track recolors with it, the thumb dips to ≈88% just after arriving; the track darkens while pressed | per-frame position within a few hundredths; glow and dip timing match (a bare ArkUI Toggle fades instead) |
| List row press (Settings) | 10% black on a 16vp-rounded row inset 4vp, on within a frame, off within a frame or two | press color now appears within a frame and clears over ≈50ms |
| Large sheet (Files privacy sheet) | top 8vp below the status bar; slides on a critically damped spring | `HmSheetSize.Large` now reaches the status bar + 8vp |
| Title-bar blur performance (Moto G54) | — | variable-radius Gaussian shader at half resolution: 11ms median frame, 10.7% janky frames while scrolling (3% without the effect); the first layered implementation ran at 27–53ms |
| Segment buttons (Contacts, SegmentButtonV2) | 40vp track, pill inset 3vp; dark: #666666 pill, white label (the original SegmentButton put near-white text on a light pill) | within 0.5–0.6% of a native SegmentButtonV2 page in both modes |
| Title-bar button press (Gallery) | no tint; icon fades toward 40% while held, back in ≈170ms | same |
| Tab bar press (Gallery) | bar stretches ≈3vp toward the touch, springs back | same, as a transform (no relayout, no re-blur) |
| Button press (Files) | 10% black within ≈80ms, cleared in ≈80ms | same |

Frame rates on a Moto G54 (Android 15, 120Hz: an 8.3ms deadline per frame), `dumpsys gfxinfo` during each animation, after this round's fixes. "Janky" counts frames that missed their deadline. The median spans input to frame completion, so with the render thread pipelined it can exceed 8.3ms on time.

| Animation | Before | After |
| --- | --- | --- |
| Scroll under the title-bar blur | 27–53ms median, 50–98% janky | 11ms median, ≈11% janky (3% without the effect) |
| Alert / select / confirm dialog | 24 / 18 / 16ms, 44 / 34 / 34% janky | 12–14ms, 12–21% janky |
| Menu, bottom sheet | 14 / 13ms, 20 / 22% janky | 9–11ms, 2–4% janky |
| Segment slides, switch, radio | 12–13ms, 8–28% janky | 9–11ms, 0% janky |
| Page push / pop | 20 / 15ms, 46 / 38% janky | 12–15ms, 5–18% janky (the first frame composes the new page) |
| Bottom tab switch (sample app), swiper | a 60–100ms frame on every tab switch | 8–11ms, ≈4% janky; the slowest frame on a revisited tab is 16–30ms |

What made the difference:

- **Cached shadows:** the shadows of animated overlays are cached in an offscreen layer instead of being re-blurred every frame.
- **Stable glass samples:** a glass surface under an animated transform samples from its untransformed position, so its blur isn't re-recorded every frame.
- **Static glass:** the tab bar keeps a plain shadow.
- **Page transitions:** pages render into cached layers only during a transition, and the part of the lower page that the upper page covers isn't drawn.
- **Sample tabs:** a visited tab stays composed, as ArkUI `Tabs` keeps its pages, instead of being rebuilt on every switch. The Icons grid is lazy, one row per item.
- **Title-bar blur:** a half-resolution variable-radius shader.
- **Scroll bar:** its first flash waits for the page transition to end.

## Not yet verified

- Swiper looping: ArkUI's `Swiper` loops by default (`loop(true)`), while `HmSwiper` stops at its first and last pages with the edge bounce. A looping option is still to be added.

New components are verified as they are added.
