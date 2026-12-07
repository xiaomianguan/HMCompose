package hmcompose

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Immutable
data class HmMenuItem(val text: String, val onClick: () -> Unit, val enabled: Boolean = true, val icon: HmIcon? = null)

/**
 * A HarmonyOS menu (ArkUI `Menu` / `bindMenu`, as in first-party apps). Place it in a `Box` with its
 * anchor. Measured against the Gallery app on HarmonyOS 7:
 *
 * - It opens 8vp below the anchor (`menu_target_security_space`), start-aligned, or aligned to the
 *   anchor's end when it would not fit (title-bar overflow menus); at least 144vp wide; 20vp corners;
 *   48vp items with 16vp text insets and 1px dividers.
 * - Material: the content beneath, blurred (σ ≈ 10vp), under white at ≈62% (fit rms 6 levels), with a
 *   soft shadow; no mask over the page.
 * - Opening: it grows from the anchor corner on a critically damped spring (stiffness ≈1240, from
 *   0.1×), opaque within ≈50ms, while drifting ≈14vp away from its aligned edge and ≈8vp down and
 *   back (≈150ms peak, rest by ≈500ms).
 * - Closing: it fades out linearly over ≈120ms while shrinking toward the anchor corner to ≈0.68×.
 */
@Composable
fun BoxScope.HmDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    items: List<HmMenuItem>,
    modifier: Modifier = Modifier,
    selectedIndex: Int = -1,
) {
    var anchor by remember { mutableStateOf(Rect.Zero) }
    // Sits in the anchor's Box and tracks its bounds.
    Box(Modifier.matchParentSize().onGloballyPositioned { anchor = it.boundsInRoot() })
    HmBackHandler(enabled = expanded, onBack = onDismissRequest)
    var present by remember { mutableStateOf(expanded) }
    LaunchedEffect(expanded) { if (expanded) present = true }
    if (!present) return
    val backdrop = LocalHmRootBackdrop.current
    HmOverlay {
        val scale = remember { Animatable(0.1f) }
        val alpha = remember { Animatable(0f) }
        val elapsed = remember { Animatable(0f) }
        LaunchedEffect(expanded) {
            if (expanded) {
                launch { elapsed.animateTo(MenuDrift.last().t, tween(MenuDrift.last().t.toInt(), easing = LinearEasing)) }
                launch { alpha.animateTo(1f, tween(50, easing = LinearEasing)) }
                scale.animateTo(1f, spring(dampingRatio = 1f, stiffness = 1240f))
            } else {
                launch { scale.animateTo(0.68f, tween(140, easing = LinearEasing)) }
                alpha.animateTo(0f, tween(120, easing = LinearEasing))
                present = false
            }
        }
        val density = LocalDensity.current
        var origin by remember { mutableStateOf(Offset.Zero) }
        Box(
            Modifier.fillMaxSize()
                .onGloballyPositioned { origin = it.positionInRoot() }
                // A tap outside closes the menu without reaching what is underneath.
                .then(
                    if (expanded) Modifier.pointerInput(Unit) {
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false).consume()
                            onDismissRequest()
                        }
                    } else Modifier,
                ),
        ) {
            val ltr = LocalLayoutDirection.current == LayoutDirection.Ltr
            var endAligned by remember { mutableStateOf(false) }
            val gap = with(density) { 8.dp.roundToPx() }
            Layout(
                content = {
                    // Glass samples from the untransformed position, shifted by the drift (see hmGlassTransform).
                    val glassRoot = remember { HmGlassRoot() }
                    glassRoot.translation = {
                        val fromEnd = endAligned == ltr
                        val (dx, dy) = menuDrift(elapsed.value)
                        with(density) { Offset((if (fromEnd) -dx else dx).dp.toPx(), dy.dp.toPx()) }
                    }
                    CompositionLocalProvider(LocalHmGlassRoot provides glassRoot) { MenuSurface(
                        modifier.hmGlassTransform(glassRoot) {
                            this.alpha = alpha.value
                            scaleX = scale.value
                            scaleY = scale.value
                            val fromEnd = endAligned == ltr
                            transformOrigin = TransformOrigin(if (fromEnd) 1f else 0f, 0f)
                            val (dx, dy) = menuDrift(elapsed.value)
                            // The drift moves away from the aligned edge.
                            translationX = (if (fromEnd) -dx else dx).dp.toPx()
                            translationY = dy.dp.toPx()
                        },
                        items, selectedIndex, onDismissRequest, backdrop,
                    ) }
                },
            ) { measurables, constraints ->
                val p = measurables.first().measure(constraints.copy(minWidth = 0, minHeight = 0))
                val a = anchor.translate(-origin)
                val fitsFromStart = if (ltr) a.left + p.width <= constraints.maxWidth else a.right - p.width >= 0
                endAligned = !fitsFromStart
                val x = when {
                    ltr && fitsFromStart -> a.left
                    ltr -> a.right - p.width
                    fitsFromStart -> a.right - p.width
                    else -> a.left
                }.toInt().coerceIn(0, (constraints.maxWidth - p.width).coerceAtLeast(0))
                val below = a.bottom.toInt() + gap
                val y = if (below + p.height <= constraints.maxHeight) below
                else (a.top.toInt() - gap - p.height).coerceAtLeast(0)
                layout(constraints.maxWidth, constraints.maxHeight) { p.place(x, y) }
            }
        }
    }
}

/**
 * The opening drift, measured (60fps, stall frames dropped): away from the aligned edge, peaking near
 * 150ms; down, peaking near 60ms; both back to rest by ≈500ms. The Gallery menu drifts ≈14vp sideways.
 */
private class DriftKey(val t: Float, val dx: Float, val dy: Float)

private val MenuDrift = listOf(
    DriftKey(0f, 0f, 0f), DriftKey(17f, 4.5f, 5.3f), DriftKey(50f, 6.5f, 8.3f), DriftKey(83f, 9.5f, 8.3f),
    DriftKey(117f, 12.5f, 7.5f), DriftKey(150f, 14f, 6.2f), DriftKey(184f, 14f, 6.2f), DriftKey(217f, 12.5f, 5f),
    DriftKey(250f, 9.5f, 3f), DriftKey(300f, 6.5f, 1.5f), DriftKey(350f, 4.5f, 1.3f), DriftKey(400f, 3f, 1f),
    DriftKey(450f, 1.5f, 1f), DriftKey(500f, 0f, 0f),
)

private fun menuDrift(t: Float): Pair<Float, Float> {
    val i = MenuDrift.indexOfLast { it.t <= t }.coerceIn(0, MenuDrift.size - 2)
    val a = MenuDrift[i]
    val b = MenuDrift[i + 1]
    val f = ((t - a.t) / (b.t - a.t)).coerceIn(0f, 1f)
    return (a.dx + (b.dx - a.dx) * f) to (a.dy + (b.dy - a.dy) * f)
}

/** The measured menu material: content blurred at σ ≈ 10vp under white at ≈62% (dark: #1D1D1D at ≈62%, reading #121212 over black as in Gallery). */
@Composable
private fun menuMaterial(): HmGlassMaterial {
    val dark = HmTheme.dark
    return HmGlassDefaults.regular(dark).copy(
        blurRadius = 17.dp,
        overlay = if (dark) Color(0x9E1D1D1D) else Color(0x9EFFFFFF),
        fallback = if (dark) Color(0xFF121212) else Color(0xFFFCFDFF),
        saturation = 1f,
        rimWidth = if (dark) 0.67.dp else 0.dp,
        rim = androidx.compose.ui.graphics.SolidColor(if (dark) Color(0x33FFFFFF) else Color.Transparent),
        shadowRadius = 24.dp,
        shadowOffset = 6.dp,
        shadowColor = if (dark) Color(0x40000000) else Color(0x1F000000),
    )
}

@Composable
private fun MenuSurface(
    modifier: Modifier,
    items: List<HmMenuItem>,
    selectedIndex: Int,
    onDismissRequest: () -> Unit,
    backdrop: HmBackdropState?,
) {
    val colors = HmTheme.colors
    val shape = RoundedCornerShape(20.dp)
    GlassSurface(backdrop, modifier.width(IntrinsicSize.Max).widthIn(min = 144.dp, max = 280.dp).heightIn(max = 400.dp), shape, menuMaterial(), cacheShadow = true) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(vertical = 4.dp)) {
            items.forEachIndexed { index, item ->
                if (index > 0) {
                    Box(Modifier.padding(horizontal = 16.dp).fillMaxWidth().height(with(LocalDensity.current) { 1f.toDp() }).background(colors.divider))
                }
                val selected = index == selectedIndex
                Row(
                    Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                        .padding(horizontal = 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .then(if (selected) Modifier.background(colors.brand.copy(alpha = 0.1f)) else Modifier)
                        .clickable(enabled = item.enabled, role = Role.Button) {
                            item.onClick()
                            onDismissRequest()
                        }
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (item.icon != null) {
                        // `menu_icon_side_length` 24vp, `icon_content_padding` 8vp before the label.
                        HmIcon(item.icon, null, tint = colors.text.copy(alpha = if (item.enabled) colors.text.alpha else 0.4f))
                        Spacer(Modifier.width(8.dp))
                    }
                    HmText(
                        item.text,
                        style = HmTheme.typography.body,
                        color = when {
                            !item.enabled -> colors.text.copy(alpha = 0.4f)
                            selected -> colors.link
                            else -> colors.text
                        },
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/**
 * ArkUI `Select`: a white 40vp pill (radius 20vp, `bg_color` #FFFFFF with a soft shadow) showing
 * the value in 16fp medium and a 16vp `arrowtriangle_down_fill` spinner 8vp after it, opening an
 * [HmDropdownMenu] whose selected option is tinted with the brand color.
 */
@Composable
fun HmSelect(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
) {
    var expanded by remember { mutableStateOf(false) }
    val colors = HmTheme.colors
    val dark = HmTheme.dark
    Box(modifier) {
        Row(
            Modifier.dropShadow(RoundedCornerShape(20.dp), Shadow(12.dp, Color(if (dark) 0x33000000 else 0x14000000), offset = DpOffset(0.dp, 4.dp)))
                .clip(RoundedCornerShape(20.dp))
                .background(if (dark) Color(0xFF141414) else Color.White)
                .then(if (dark) Modifier.border(0.67.dp, Color(0x33FFFFFF), RoundedCornerShape(20.dp)) else Modifier)
                .clickable(enabled = options.isNotEmpty(), role = Role.DropdownList) { expanded = true }
                .defaultMinSize(minWidth = 68.dp, minHeight = 40.dp)
                // 16vp both sides of the content; the icon box's ≈2.7vp side bearing counts toward the end.
                .padding(start = 16.dp, end = 13.33.dp),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HmText(
                options.getOrNull(selectedIndex) ?: placeholder,
                style = HmTheme.typography.body.copy(fontWeight = FontWeight.Medium),
                color = colors.text,
                maxLines = 1,
            )
            // 8vp to the symbol's advance box; our 16vp icon box adds ≈2.7vp of side bearing.
            Spacer(Modifier.width(5.3.dp))
            HmIcon(HmIcon.DropDown, null, tint = colors.text, size = 16.dp)
        }
        HmDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            items = options.mapIndexed { index, option -> HmMenuItem(option, { onSelect(index) }) },
            selectedIndex = selectedIndex,
        )
    }
}

