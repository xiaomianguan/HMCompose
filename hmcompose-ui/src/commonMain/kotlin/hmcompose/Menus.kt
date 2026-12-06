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
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import kotlin.math.sqrt
import kotlinx.coroutines.launch

@Immutable
data class HmMenuItem(val text: String, val onClick: () -> Unit, val enabled: Boolean = true, val icon: HmIcon? = null)

/**
 * ArkUI `Menu` / `bindMenu`. Measured on HarmonyOS 7: the menu opens 8vp below its anchor
 * (`menu_target_security_space`), start-aligned; at least 144vp wide (two phone grid columns);
 * 20vp corner radius; near-white fill (white at `menu_bg_color_alpha` 0.85 over a blurred backdrop
 * reads #FCFDFF on a light page) with a soft shadow; 4vp vertical padding; 48vp items
 * (`option_min_height`) with 16vp text insets and 1px `comp_divider` lines inset 16vp.
 */
@Composable
fun HmDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    items: List<HmMenuItem>,
    modifier: Modifier = Modifier,
    selectedIndex: Int = -1,
) {
    if (!expanded) return
    val density = LocalDensity.current
    val gap = with(density) { 8.dp.roundToPx() }
    val shadowRoom = with(density) { 24.dp.roundToPx() }
    val endAligned = remember { mutableStateOf(false) }
    val position = remember(gap, shadowRoom) { MenuPosition(gap, shadowRoom) { endAligned.value = it } }
    Popup(popupPositionProvider = position, onDismissRequest = onDismissRequest, properties = PopupProperties(focusable = true)) {
        val scale = remember { Animatable(0f) }
        val alpha = remember { Animatable(0f) }
        val elapsed = remember { Animatable(0f) }
        // A menu that would leave the window aligns its end with the anchor's end (title-bar overflow menus).
        val rtl = (LocalLayoutDirection.current == LayoutDirection.Rtl) != endAligned.value
        LaunchedEffect(Unit) {
            launch { elapsed.animateTo(MenuDrift.last().t + 33f, tween(MenuDrift.last().t.toInt() + 33, easing = LinearEasing)) }
            // Measured on HarmonyOS 7 (60fps): the menu grows from its anchor corner, overshooting ≈2%
            // around 200ms and settling by ≈360ms; interpolatingSpring(0, 1, 528, 35) from scale 0
            // fits at 1.5% rms. It is opaque from its first visible frame. See [MenuDrift] for the offset.
            launch { alpha.animateTo(1f, tween(60, easing = LinearEasing)) }
            scale.animateTo(1f, spring(dampingRatio = 35f / (2f * sqrt(528f)), stiffness = 528f))
        }
        MenuSurface(
            modifier.graphicsLayer {
                this.alpha = alpha.value
                scaleX = scale.value
                scaleY = scale.value
                transformOrigin = TransformOrigin(if (rtl) 1f else 0f, 0f)
                // The drift starts two frames after the scale on HarmonyOS 7.
                val (dx, dy) = menuDrift(elapsed.value - 33f)
                translationX = (if (rtl) -dx else dx).dp.toPx()
                translationY = dy.dp.toPx()
            },
            items, selectedIndex, onDismissRequest,
        )
    }
}

/**
 * While opening, HarmonyOS 7 also translates the menu: ≈9vp toward the end (peak near 150ms) and ≈8vp down
 * (peak near 60ms), both back to rest by ≈500ms, separately from the scale spring. No engine curve was
 * found that produces it, so these keyframes are the measured offsets (60fps, stall frames dropped).
 */
private class DriftKey(val t: Float, val dx: Float, val dy: Float)

private val MenuDrift = listOf(
    DriftKey(0f, 0f, 0f), DriftKey(17f, 3f, 5.3f), DriftKey(50f, 4.3f, 8.3f), DriftKey(83f, 6.3f, 8.3f),
    DriftKey(117f, 8.3f, 7.5f), DriftKey(150f, 9.3f, 6.2f), DriftKey(184f, 9.3f, 6.2f), DriftKey(217f, 8.3f, 5f),
    DriftKey(250f, 6.3f, 3f), DriftKey(300f, 4.3f, 1.5f), DriftKey(350f, 3f, 1.3f), DriftKey(400f, 2f, 1f),
    DriftKey(450f, 1f, 1f), DriftKey(500f, 0f, 0f),
)

private fun menuDrift(t: Float): Pair<Float, Float> {
    val i = MenuDrift.indexOfLast { it.t <= t }.coerceIn(0, MenuDrift.size - 2)
    val a = MenuDrift[i]
    val b = MenuDrift[i + 1]
    val f = ((t - a.t) / (b.t - a.t)).coerceIn(0f, 1f)
    return (a.dx + (b.dx - a.dx) * f) to (a.dy + (b.dy - a.dy) * f)
}

@Composable
private fun MenuSurface(modifier: Modifier, items: List<HmMenuItem>, selectedIndex: Int, onDismissRequest: () -> Unit) {
    val colors = HmTheme.colors
    val dark = HmTheme.dark
    val shape = RoundedCornerShape(20.dp)
    // The shadow needs room inside the popup window.
    Box(Modifier.padding(start = 0.dp, end = 24.dp, bottom = 32.dp)) {
        Column(
            modifier.width(IntrinsicSize.Max).widthIn(min = 144.dp, max = 280.dp).heightIn(max = 400.dp)
                .dropShadow(shape, Shadow(24.dp, Color(if (dark) 0x40000000 else 0x1F000000), offset = DpOffset(0.dp, 6.dp)))
                .clip(shape)
                .background(if (dark) Color(0xFF121212) else Color(0xFFFCFDFF))
                .then(if (dark) Modifier.border(0.67.dp, Color(0x33FFFFFF), shape) else Modifier)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 4.dp),
        ) {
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

private class MenuPosition(
    private val gap: Int,
    private val shadowRoom: Int,
    private val onEndAligned: (Boolean) -> Unit,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        // The popup content carries [shadowRoom] past the menu's end for its shadow.
        val menuWidth = popupContentSize.width - shadowRoom
        val ltr = layoutDirection == LayoutDirection.Ltr
        val fitsFromStart = if (ltr) anchorBounds.left + menuWidth <= windowSize.width else anchorBounds.right - menuWidth >= 0
        onEndAligned(!fitsFromStart)
        val x = when {
            ltr && fitsFromStart -> anchorBounds.left
            ltr -> anchorBounds.right - menuWidth
            fitsFromStart -> anchorBounds.right - popupContentSize.width
            else -> anchorBounds.left - shadowRoom
        }
        val below = anchorBounds.bottom + gap
        val y = if (below + popupContentSize.height <= windowSize.height) below
        else (anchorBounds.top - gap - popupContentSize.height).coerceAtLeast(0)
        return IntOffset(x.coerceIn(0, (windowSize.width - menuWidth).coerceAtLeast(0)), y)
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

