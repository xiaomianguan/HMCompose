package hmcompose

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
enum class HmTitleMode { Full, Mini }

@Immutable
data class HmTitleBarMenu(val icon: HmIcon, val label: String, val onClick: () -> Unit)

/**
 * HarmonyOS navigation title bar.
 *
 * Geometry from `hmos_hds_navigation_pattern`: a 56vp row holding the back button and 40vp
 * menu buttons (8vp apart, 16vp from the edge), plus, in [HmTitleMode.Full], a second 56vp row
 * with the 30fp bold title (`full_titlebar_height` 112vp, `title_primary_size` 30fp,
 * `title_primary_weight` 6). Mini mode uses a 26fp bold title in the single row.
 *
 * As in ArkUI's default, the title does not collapse; content scrolls beneath it.
 */
@Composable
fun HmTitleBar(
    title: String,
    modifier: Modifier = Modifier,
    mode: HmTitleMode = HmTitleMode.Full,
    onBack: (() -> Unit)? = null,
    menus: List<HmTitleBarMenu> = emptyList(),
    backdrop: HmBackdropState? = null,
) {
    val colors = HmTheme.colors
    val density = LocalDensity.current
    Column(modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onBack != null) {
                HmTitleBarButton(HmIcon.Back, "Back", onBack, backdrop = backdrop)
                Spacer(Modifier.width(8.dp))
            }
            if (mode == HmTitleMode.Mini) {
                HmText(
                    title,
                    Modifier.weight(1f),
                    style = HmTheme.typography.body.copy(
                        // HarmonyOS 7 draws the Mini title at 26fp (measured), not the 20fp
                        // `navigation_mini_title_font_size` token.
                        fontSize = with(density) { 26.dp.toSp() },
                        fontWeight = FontWeight.Bold,
                    ),
                    color = colors.text,
                    maxLines = 1,
                )
            } else {
                Spacer(Modifier.weight(1f))
            }
            menus.forEachIndexed { index, menu ->
                if (index > 0) Spacer(Modifier.width(8.dp))
                HmTitleBarButton(menu.icon, menu.label, menu.onClick, backdrop = backdrop)
            }
        }
        if (mode == HmTitleMode.Full) {
            Box(Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 16.dp), contentAlignment = Alignment.CenterStart) {
                HmText(
                    title,
                    style = HmTheme.typography.body.copy(
                        fontSize = with(density) { 30.dp.toSp() },
                        fontWeight = FontWeight.Bold,
                    ),
                    color = colors.text,
                    maxLines = 1,
                )
            }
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
    HmGlass(backdrop, modifier.size(40.dp), CircleShape, material) {
        Box(
            Modifier.matchParentSize().clickable(enabled = enabled, role = Role.Button, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            HmIcon(icon, description, tint = colors.text.copy(alpha = if (enabled) colors.text.alpha else 0.4f))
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
    // ImmersiveMaterial(interactive = true): the whole bar shrinks while pressed (≈0.986× measured
    // on HarmonyOS 7, applied within a frame) and springs back on release.
    val press = remember { MutableInteractionSource() }
    val pressed by press.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.986f else 1f, spring(dampingRatio = 1f, stiffness = 3000f))
    BoxWithConstraints(modifier.fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
        val width = HmBottomTabsDefaults.barWidth(items.size, maxWidth - HmBottomTabsDefaults.BarSideMargin * 2)
        HmGlass(
            backdrop,
            Modifier.width(width).height(HmBottomTabsDefaults.BarHeight).graphicsLayer { scaleX = scale; scaleY = scale },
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
        }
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
    content: @Composable (PaddingValues) -> Unit,
) {
    val backdrop = rememberHmBackdrop()
    val insets = WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom)
    val clearance = HmBottomTabsDefaults.BarHeight + HmBottomTabsDefaults.BarBottomMargin
    Box(modifier.windowInsetsPadding(insets)) {
        Box(Modifier.fillMaxSize().hmBackdrop(backdrop)) {
            content(PaddingValues(bottom = clearance))
            val mask = remember(maskColor) {
                // HDS tab mask: ~0.8 alpha at the bottom easing to 0 at the top (measured on HarmonyOS 7).
                val stops: Array<Pair<Float, Color>> = Array(9) { step ->
                    val fromTop = step / 8f
                    val t = 1f - fromTop
                    fromTop to maskColor.copy(alpha = maskColor.alpha * 0.8f * (1f - t.pow(1.6f)))
                }
                Brush.verticalGradient(*stops)
            }
            Box(
                Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                    .height(HmBottomTabsDefaults.MaskHeight).background(mask),
            )
        }
        HmFloatingTabBar(
            items,
            selectedIndex,
            onSelect,
            Modifier.align(Alignment.BottomCenter).padding(bottom = HmBottomTabsDefaults.BarBottomMargin),
            backdrop = backdrop,
        )
    }
}
