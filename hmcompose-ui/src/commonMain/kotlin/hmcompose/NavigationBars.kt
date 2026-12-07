package hmcompose

import androidx.compose.ui.util.lerp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.geometry.Offset
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.Stable
import androidx.compose.runtime.SideEffect
import androidx.compose.foundation.layout.offset
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.pow

// ---------------------------------------------------------------------------------------------
// Title bar (ArkUI Navigation title, HDS navigation pattern)
// ---------------------------------------------------------------------------------------------

/** Navigation title modes, matching ArkUI `NavigationTitleMode`. */
/**
 * ArkUI `NavigationTitleMode`. [Free] (ArkUI's default) shows the large title and collapses it into the
 * top row as content scrolls; [Full] keeps the large title; [Mini] shows only the single row.
 */
enum class HmTitleMode { Full, Mini, Free }

@Immutable
data class HmTitleBarMenu(val icon: HmIcon, val label: String, val onClick: () -> Unit, val enabled: Boolean = true)

/**
 * Scroll state of a [HmTitleMode.Free] title bar. Attach [nestedScrollConnection] to the scrolling content
 * (`Modifier.nestedScroll(state.nestedScrollConnection)`) so scrolling collapses and expands the title.
 */
@Stable
class HmTitleBarState {
    /** How far the title has collapsed, in pixels (0 = expanded). */
    var collapsedPx by mutableFloatStateOf(0f)
        private set
    internal var rangePx by mutableFloatStateOf(0f)

    /** 0 when expanded, 1 when collapsed into the top row. */
    val collapsedFraction: Float get() = if (rangePx <= 0f) 0f else (collapsedPx / rangePx).coerceIn(0f, 1f)

    private val settle = Animatable(0f)

    val nestedScrollConnection: NestedScrollConnection = object : NestedScrollConnection {
        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
            // Content moving up collapses the title before the content itself scrolls.
            if (available.y >= 0f || collapsedPx >= rangePx) return Offset.Zero
            val delta = maxOf(available.y, -(rangePx - collapsedPx))
            collapsedPx -= delta
            return Offset(0f, delta)
        }

        override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
            // Once the content is back at its top, the remaining pull expands the title.
            if (available.y <= 0f || collapsedPx <= 0f) return Offset.Zero
            val delta = minOf(available.y, collapsedPx)
            collapsedPx -= delta
            return Offset(0f, delta)
        }

        override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
            // A release part-way springs to the nearer state (measured ≈200ms on HarmonyOS 7).
            if (collapsedPx > 0f && collapsedPx < rangePx) {
                val target = if (collapsedPx > rangePx / 2) rangePx else 0f
                settle.snapTo(collapsedPx)
                settle.animateTo(target, spring(dampingRatio = 1f, stiffness = 600f, visibilityThreshold = 0.5f)) { collapsedPx = value }
            }
            return Velocity.Zero
        }
    }
}

@Composable
fun rememberHmTitleBarState(): HmTitleBarState = remember { HmTitleBarState() }

/**
 * HarmonyOS navigation title bar.
 *
 * Geometry from `hmos_hds_navigation_pattern`: a 56vp row holding the back button and 40vp menu buttons
 * (8vp apart, 16vp from the edge), plus, in [HmTitleMode.Full] and expanded [HmTitleMode.Free], a second
 * 56vp row with the 30fp bold title (`full_titlebar_height` 112vp). [HmTitleMode.Mini] and collapsed Free
 * show a 26fp bold title in the single row (measured). In Free mode the title scales from 30 to 26fp and
 * slides up as [state] collapses, and the bar shrinks from 112 to 56vp.
 *
 * At most three menu buttons are shown: with more [menus], the first two stay and a "more" button
 * (`dot_grid_2x2`) opens the rest in a menu aligned to its end, as ArkUI Navigation does.
 */
@Composable
fun HmTitleBar(
    title: String,
    modifier: Modifier = Modifier,
    mode: HmTitleMode = HmTitleMode.Full,
    onBack: (() -> Unit)? = null,
    menus: List<HmTitleBarMenu> = emptyList(),
    backdrop: HmBackdropState? = null,
    state: HmTitleBarState? = null,
    /**
     * Icon of the [onBack] button. First-party HarmonyOS apps (HdsNavDestination) use a chevron, drawn
     * like EditableTitleBar's; [HmIcon.Back] gives bare ArkUI Navigation's arrow.
     */
    backIcon: HmIcon = HmIcon.Chevron,
    /** Accessibility label of the [onBack] button; defaults to "Back" ("Cancel" for [HmIcon.Close]). */
    backDescription: String? = null,
) {
    val colors = HmTheme.colors
    val density = LocalDensity.current
    val rowHeight = 56.dp
    if (state != null) SideEffect { state.rangePx = with(density) { rowHeight.toPx() } }
    val fraction = when (mode) {
        HmTitleMode.Mini -> 1f
        HmTitleMode.Full -> 0f
        HmTitleMode.Free -> state?.collapsedFraction ?: 0f
    }
    val titleStyle = HmTheme.typography.body.copy(fontSize = with(density) { 30.dp.toSp() }, fontWeight = FontWeight.Bold)
    val shown = if (menus.size > 3) menus.take(2) else menus
    val overflow = if (menus.size > 3) menus.drop(2) else emptyList()
    val menuCount = shown.size + if (overflow.isEmpty()) 0 else 1
    val menusWidth = if (menuCount == 0) 0.dp else 40.dp * menuCount + 8.dp * (menuCount - 1) + 8.dp
    val titleStart = lerp(16.dp, if (onBack != null) 64.dp else 16.dp, fraction)
    val height = rowHeight + rowHeight * (1f - fraction)
    BoxWithConstraints(modifier.fillMaxWidth().height(height)) {
        Row(
            Modifier.fillMaxWidth().height(rowHeight).padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onBack != null) {
                val description = backDescription ?: if (backIcon == HmIcon.Close) "Cancel" else "Back"
                when (backIcon) {
                    // Measured in Settings: a 16.7vp-tall chevron, the same glyph as EditableTitleBar's.
                    HmIcon.Chevron -> TitleBarButton(backIcon, description, onBack, Modifier, true, backdrop, iconSize = 30.75.dp, mirrored = true, shift = (-1.33).dp)
                    else -> HmTitleBarButton(backIcon, description, onBack, backdrop = backdrop)
                }
            }
            Spacer(Modifier.weight(1f))
            shown.forEachIndexed { index, menu ->
                if (index > 0) Spacer(Modifier.width(8.dp))
                HmTitleBarButton(menu.icon, menu.label, menu.onClick, enabled = menu.enabled, backdrop = backdrop)
            }
            if (overflow.isNotEmpty()) {
                if (shown.isNotEmpty()) Spacer(Modifier.width(8.dp))
                var open by remember { mutableStateOf(false) }
                Box {
                    HmTitleBarButton(HmIcon.More, "More", { open = true }, backdrop = backdrop)
                    HmDropdownMenu(open, { open = false }, overflow.map { HmMenuItem(it.label, it.onClick, it.enabled, icon = it.icon) })
                }
            }
        }
        // The title: 30fp scaled into the first row, to 26fp on a top-level page (Settings) and to 20fp
        // beside a back button (HdsNavDestination pages such as Settings > WLAN; measured).
        val miniSize = if (onBack != null) 20f else 26f
        val scale = lerp(1f, miniSize / 30f, fraction)
        val endReserve = menusWidth * fraction + 16.dp
        Box(
            Modifier.offset(x = titleStart, y = rowHeight * (1f - fraction)).height(rowHeight)
                .width((maxWidth - titleStart - endReserve).coerceAtLeast(0.dp) / scale)
                .graphicsLayer { scaleX = scale; scaleY = scale; transformOrigin = TransformOrigin(0f, 0.5f) },
            contentAlignment = Alignment.CenterStart,
        ) {
            HmText(title, style = titleStyle, color = colors.text, maxLines = 1)
        }
    }
}

/**
 * The 40vp circular title-bar button (`button_item_size` 40vp, 24vp symbol). HarmonyOS 7 renders
 * it as a small immersive-material disc: lighter than the page, with a white rim and soft shadow.
 */
@Composable
fun HmTitleBarButton(
    icon: HmIcon,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    backdrop: HmBackdropState? = null,
) = TitleBarButton(icon, description, onClick, modifier, enabled, backdrop)

@Composable
private fun TitleBarButton(
    icon: HmIcon,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    backdrop: HmBackdropState?,
    iconSize: Dp = 24.dp,
    mirrored: Boolean = false,
    shift: Dp = 0.dp,
) {
    val colors = HmTheme.colors
    val dark = HmTheme.dark
    val base = HmGlassDefaults.regular(dark)
    val material = base.copy(
        overlay = if (dark) Color(0x1FFFFFFF) else Color(0x59FFFFFF),
        fallback = lerp(colors.background, Color.White, if (dark) 0.12f else 0.35f),
        shadowRadius = 16.dp,
        shadowOffset = 2.dp,
        shadowColor = if (dark) Color(0x33000000) else Color(0x14000000),
    )
    // Measured on Gallery's title-bar buttons (HarmonyOS 7): no tint; while pressed the icon fades
    // toward 40% opacity (fast at first, ≈400ms), and returns within ≈200ms of release.
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressFade by animateFloatAsState(
        if (pressed) 0.4f else 1f,
        tween(if (pressed) 400 else 200, easing = LinearOutSlowInEasing),
    )
    HmGlass(backdrop, modifier.size(40.dp), CircleShape, material) {
        Box(
            Modifier.matchParentSize().clickable(interaction, indication = null, enabled = enabled, role = Role.Button, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            HmIcon(
                icon, description,
                Modifier.offset(x = shift).graphicsLayer { if (mirrored) scaleX = -1f; alpha = pressFade },
                size = iconSize,
                tint = colors.text.copy(alpha = if (enabled) colors.text.alpha else 0.4f),
            )
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Floating bottom tab bar (ArkUI Tabs, BarPosition.End + barFloatingStyle + ImmersiveMaterial)
// ---------------------------------------------------------------------------------------------

object HmBottomTabsDefaults {
    val BarHeight: Dp = 56.dp
    val BarBottomMargin: Dp = 10.dp
    val BarSideMargin: Dp = 16.dp

    /** Height of the content-fade mask above the bottom edge. */
    val MaskHeight: Dp = 72.dp

    /**
     * Floating bar width measured on HarmonyOS 7: 168vp for two tabs, 248vp for three and the
     * full width for four or more, i.e. `80vp × n + 8vp`, capped by the side margins.
     */
    fun barWidth(count: Int, available: Dp): Dp = minOf(available, 80.dp * count + 8.dp)
}

/**
 * Floating glass tab bar. Items share the bar width after 12vp end padding; each shows a 24vp
 * symbol 10vp from the top, 2vp of space, then a 10vp medium label. Selected items use the brand
 * color (`bottom_tab_symbol`), the others render in solid black/white as on HarmonyOS 7.
 */
@Composable
fun HmFloatingTabBar(
    items: List<HmNavigationItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    backdrop: HmBackdropState? = null,
    material: HmGlassMaterial = HmGlassDefaults.regular(),
) {
    if (items.isEmpty()) return
    val colors = HmTheme.colors
    val density = LocalDensity.current
    // Measured on Gallery's HDS tab bar (HarmonyOS 7): pressing stretches the bar toward the finger,
    // the end nearest the touch moving out ≈3vp over ≈130ms, and it springs back on release.
    val press = remember { MutableInteractionSource() }
    val pressed by press.collectIsPressedAsState()
    val stretchAnim = animateFloatAsState(if (pressed) 1f else 0f, spring(dampingRatio = 1f, stiffness = 900f))
    val stretch = { stretchAnim.value }
    var touchFraction by remember { mutableFloatStateOf(0.5f) }
    // The stretch is a scale about the far edge (a transform, not a layout change), and the glass
    // samples from the bar's untransformed position, so pressing re-lays out and re-blurs nothing.
    val glassRoot = remember { HmGlassRoot() }
    BoxWithConstraints(modifier.fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
        val width = HmBottomTabsDefaults.barWidth(items.size, maxWidth - HmBottomTabsDefaults.BarSideMargin * 2)
        val widthPx = with(density) { width.toPx() }
        val extraPx = with(density) { 3.6.dp.toPx() }
        CompositionLocalProvider(LocalHmGlassRoot provides glassRoot) { HmGlass(
            backdrop,
            Modifier
                .hmGlassTransform(glassRoot) {
                    // Both ends together move out 3.6vp, split by where the touch landed (absolute coordinates).
                    scaleX = 1f + extraPx * stretch() / widthPx
                    transformOrigin = TransformOrigin(1f - touchFraction, 0.5f)
                }
                .width(width).height(HmBottomTabsDefaults.BarHeight)
                .pointerInput(Unit) {
                    // Only the gesture's first finger decides where the bar stretches.
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                        touchFraction = (down.position.x / size.width).coerceIn(0f, 1f)
                    }
                },
            CircleShape,
            material,
        ) {
            Row(Modifier.fillMaxSize().padding(horizontal = 12.dp).selectableGroup()) {
                items.forEachIndexed { index, item ->
                    val selected = index == selectedIndex
                    // Colors switch instantly; the newly selected symbol plays the HM Symbol bounce.
                    val ink = if (selected) colors.brand else if (HmTheme.dark) Color.White else Color.Black
                    val bounce = rememberHmSymbolBounce(selected)
                    Column(
                        Modifier.weight(1f).fillMaxSize()
                            .selectable(
                                selected,
                                interactionSource = press,
                                indication = null,
                                role = Role.Tab,
                                onClick = { onSelect(index) },
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Top,
                    ) {
                        Spacer(Modifier.height(10.dp))
                        HmIcon(item.icon, null, Modifier.graphicsLayer { scaleX = bounce.value; scaleY = bounce.value }, tint = ink, size = 24.dp)
                        Spacer(Modifier.height(2.dp))
                        HmText(
                            item.label,
                            style = HmTheme.typography.caption.copy(
                                fontSize = with(density) { 10.dp.toSp() },
                                fontWeight = FontWeight.Medium,
                            ),
                            color = ink,
                            maxLines = 1,
                        )
                    }
                }
            }
        } }
    }
}

/**
 * Bottom tabs with a floating glass bar laid over the content, like ArkUI
 * `Tabs({ barPosition: BarPosition.End }).barOverlap(true).barFloatingStyle(...)`.
 *
 * [content] receives padding that clears the bar; the content is recorded as the bar's glass
 * backdrop and faded into [maskColor] behind the bar.
 */
@Composable
fun HmBottomTabs(
    items: List<HmNavigationItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    maskColor: Color = HmTheme.colors.background,
    edgeToEdge: Boolean = true,
    /** The bar's glass; [HmGlassDefaults.regular] gives bare ArkUI's `ImmersiveMaterial` bar. */
    material: HmGlassMaterial = HmGlassDefaults.hdsTabBar(),
    content: @Composable (PaddingValues) -> Unit,
) {
    val backdrop = rememberHmBackdrop()
    val dark = HmTheme.dark
    val insets = WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom)
    val navBar = with(LocalDensity.current) { insets.getBottom(this).toDp() }
    // Edge to edge (the Android default): content and the fade mask run under the system navigation bar and
    // the floating bar sits above it. Without it, as ArkUI Tabs do on HarmonyOS, everything stops above the
    // navigation area and the window background shows there.
    val bottom = if (edgeToEdge) navBar else 0.dp
    val clearance = HmBottomTabsDefaults.BarHeight + HmBottomTabsDefaults.BarBottomMargin + bottom
    Box(if (edgeToEdge) modifier else modifier.windowInsetsPadding(insets)) {
        Box(Modifier.fillMaxSize().hmBackdrop(backdrop)) {
            content(PaddingValues(bottom = clearance))
            // HDS tab gradient mask, measured (HdsTabs over test stripes and Gallery): a wash toward the page
            // color (dark: black) easing in over ≈55vp above the navigation area, reaching ≈70% (dark ≈50%)
            // at its top and ≈80% (≈57%) at the screen's bottom edge. No blur.
            val density = LocalDensity.current
            val maskHeight = MaskReachVp.dp + bottom
            val mask = remember(maskColor, dark, bottom, density) {
                val total = with(density) { maskHeight.toPx() }
                val reach = with(density) { MaskReachVp.dp.toPx() }
                val wash = if (dark) Color.Black else maskColor
                val scale = if (dark) 0.72f else 1f
                val stops = ArrayList<Pair<Float, Color>>()
                for (i in MaskStopsVp.indices) {
                    val y = reach - with(density) { MaskStopsVp[i].dp.toPx() }
                    stops += (y / total).coerceIn(0f, 1f) to wash.copy(alpha = MaskAlpha[i] * scale)
                }
                stops += 1f to wash.copy(alpha = (if (bottom > 0.dp) 0.8f else MaskAlpha.last()) * scale)
                Brush.verticalGradient(*stops.toTypedArray())
            }
            Box(
                Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                    .height(maskHeight).background(mask),
            )
        }
        HmFloatingTabBar(
            items,
            selectedIndex,
            onSelect,
            Modifier.align(Alignment.BottomCenter).padding(bottom = HmBottomTabsDefaults.BarBottomMargin + bottom),
            backdrop = backdrop,
            material = material,
        )
    }
}

/** Distance (vp) above the navigation area over which the tab mask fades in, and its measured alpha. */
private const val MaskReachVp = 55f
private val MaskStopsVp = floatArrayOf(55f, 50.7f, 44f, 37.3f, 30.7f, 24f, 17.3f, 10.7f, 4f, 0f)
private val MaskAlpha = floatArrayOf(0f, 0.026f, 0.078f, 0.155f, 0.267f, 0.38f, 0.5f, 0.6f, 0.67f, 0.70f)

/** Start button of [HmEditableTitleBar] (ArkUI `EditableLeftIconType`). */
enum class HmEditableIcon { Cancel, Back }

/**
 * ArkUI `EditableTitleBar`, the title bar of edit pages. Measured on HarmonyOS 7: a 56vp row with a
 * 40vp cancel (xmark) or back (chevron) button on a `comp_background_tertiary` circle 16vp from the
 * start, the 20fp bold title 64vp from the start, and, with [onSave], a checkmark save button at
 * the end after any [menus] (40vp buttons, 8vp apart, 16vp from the end).
 */
@Composable
fun HmEditableTitleBar(
    title: String,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    onSave: (() -> Unit)? = null,
    icon: HmEditableIcon = HmEditableIcon.Cancel,
    menus: List<HmTitleBarMenu> = emptyList(),
) {
    val colors = HmTheme.colors
    val density = LocalDensity.current
    val all = if (onSave != null) menus + HmTitleBarMenu(HmIcon.Check, "Save", onSave) else menus
    Row(
        modifier.fillMaxWidth().height(56.dp).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Measured: the xmark ink spans 18vp and the chevron 16.7vp tall, larger than the 24vp menu glyphs.
        if (icon == HmEditableIcon.Cancel) EditableButton(HmIcon.Close, "Cancel", onCancel, size = 27.dp)
        else EditableButton(HmIcon.Chevron, "Back", onCancel, mirrored = true, size = 30.75.dp, shift = (-1.33).dp)
        HmText(
            title,
            Modifier.weight(1f).padding(start = 8.dp, end = 8.dp),
            style = HmTheme.typography.body.copy(fontSize = with(density) { 20.dp.toSp() }, fontWeight = FontWeight.Bold),
            color = colors.text,
            maxLines = 1,
        )
        all.forEachIndexed { index, menu ->
            if (index > 0) Spacer(Modifier.width(8.dp))
            EditableButton(menu.icon, menu.label, menu.onClick)
        }
    }
}

@Composable
private fun EditableButton(
    icon: HmIcon,
    description: String,
    onClick: () -> Unit,
    mirrored: Boolean = false,
    size: Dp = 24.dp,
    shift: Dp = 0.dp,
) {
    val tertiary = if (HmTheme.dark) Color(0x19FFFFFF) else Color(0x0C182431)
    Box(
        Modifier.size(40.dp).clip(CircleShape).background(tertiary).clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        // HmIcon already mirrors the chevron in RTL; flipping it again yields the back direction.
        HmIcon(
            icon, description,
            Modifier.offset(x = shift).graphicsLayer { if (mirrored) scaleX = -1f },
            size = size, tint = HmTheme.colors.text,
        )
    }
}
