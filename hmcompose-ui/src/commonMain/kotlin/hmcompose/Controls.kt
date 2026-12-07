package hmcompose

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import androidx.compose.runtime.snapshotFlow
import kotlin.math.abs
import kotlinx.coroutines.delay
import androidx.compose.ui.graphics.Brush
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

enum class HmButtonStyle { Filled, Tonal, Text }

@Composable
fun HmButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    style: HmButtonStyle = HmButtonStyle.Filled,
    small: Boolean = false,
    destructive: Boolean = false,
    /** The capsule spans the width [modifier] gives it (ArkUI `Button` with a percentage width), not its text's. */
    fillWidth: Boolean = false,
) {
    val colors = HmTheme.colors
    val accent = if (destructive) colors.danger else colors.brand
    val content = when {
        style == HmButtonStyle.Filled -> colors.onBrand
        destructive -> colors.danger
        else -> colors.link
    }
    val container = when (style) {
        HmButtonStyle.Filled -> accent
        HmButtonStyle.Tonal -> colors.subtle
        HmButtonStyle.Text -> Color.Transparent
    }
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val focused by interaction.collectIsFocusedAsState()
    val pressedColor = if (HmTheme.dark) Color(0x26FFFFFF) else Color(0x19000000)
    // Measured on the Files app's buttons: 10% black within ≈80ms of the press, cleared ≈80ms after release.
    val overlay by animateColorAsState(if (pressed) pressedColor else Color.Transparent, tween(80))
    // ArkUI buttons lay out at their visible size (40vp, or 28vp small) with no larger touch box.
    Box(
        modifier
            .alpha(if (enabled) 1f else 0.4f)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.then(if (fillWidth) Modifier.fillMaxWidth() else Modifier)
                .defaultMinSize(minHeight = if (small) 28.dp else 40.dp)
                .clip(CircleShape)
                .background(container)
                .then(if (focused) Modifier.border(1.dp, colors.link, CircleShape) else Modifier)
                .drawWithContent {
                    drawRect(overlay)
                    drawContent()
                }
                .padding(PaddingValues(horizontal = if (small) 8.dp else 16.dp, vertical = 4.dp)),
            contentAlignment = Alignment.Center,
        ) {
            HmText(
                text,
                // `button_font_weight` 4 (medium).
                style = (if (small) HmTheme.typography.caption else HmTheme.typography.body).copy(fontWeight = FontWeight.Medium),
                color = content,
                maxLines = 2,
            )
        }
    }
}

/*
 * Layout boxes measured on HarmonyOS 7 (Checkbox/Radio/Toggle at the end of a 100%-wide Row): the
 * 20vp selection circle ends 4.67vp from the row end and the 36vp switch track 2.33vp from it, so
 * the controls occupy 29.33vp and 40.67vp horizontally (48vp tall) rather than a 48vp square.
 */
private fun Modifier.selectionBox() = width(29.33.dp).defaultMinSize(minHeight = 48.dp)
private fun Modifier.switchBox() = width(40.67.dp).defaultMinSize(minHeight = 48.dp)

@Composable
fun HmCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = HmTheme.colors
    val interaction = remember { MutableInteractionSource() }
    // Measured on HarmonyOS 7: the fill and check fade in together within ≈70ms of the release.
    val mark by animateFloatAsState(if (checked) 1f else 0f, tween(70, easing = LinearEasing))
    Box(
        modifier.selectionBox()
            .alpha(if (enabled) 1f else 0.4f)
            .toggleable(checked, interaction, indication = null, enabled = enabled, role = Role.Checkbox, onValueChange = onCheckedChange),
        contentAlignment = Alignment.Center,
    ) {
        val halo = pressHalo(interaction)
        Canvas(Modifier.size(24.dp)) {
            drawPressHalo(halo)
            val radius = 10.dp.toPx()
            drawCircle(colors.checkbox.copy(alpha = colors.checkbox.alpha * mark), radius)
            drawCircle(colors.outline.copy(alpha = colors.outline.alpha * (1f - mark)), radius,
                style = Stroke(1.dp.toPx()),
            )
            drawCheckmark(colors.thumb.copy(alpha = mark))
        }
    }
}

@Composable
fun HmRadioButton(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = HmTheme.colors
    val interaction = remember { MutableInteractionSource() }
    // Measured on HarmonyOS 7: a radio losing its selection clears at once; the newly selected one
    // fills ≈100ms after the release (once the press halo has faded), easing in and out over ≈200ms.
    val amount = remember { Animatable(if (selected) 1f else 0f) }
    LaunchedEffect(selected) {
        if (selected) {
            if (amount.value < 1f) {
                delay(100)
                amount.animateTo(1f, tween(200, easing = FastOutSlowInEasing))
            }
        } else {
            amount.snapTo(0f)
        }
    }
    Box(
        modifier.selectionBox()
            .alpha(if (enabled) 1f else 0.4f)
            .selectable(selected, interaction, indication = null, enabled = enabled, role = Role.RadioButton, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        val halo = pressHalo(interaction)
        Canvas(Modifier.size(24.dp)) {
            drawPressHalo(halo)
            val radius = 10.dp.toPx()
            val a = amount.value
            drawCircle(colors.outline.copy(alpha = colors.outline.alpha * (1f - a)), radius,
                style = Stroke(1.dp.toPx()),
            )
            drawCircle(colors.brand.copy(alpha = a), radius)
            drawCheckmark(colors.thumb.copy(alpha = a))
        }
    }
}

/**
 * The press halo of HarmonyOS checkboxes and radios (measured): a 12.67vp circle around the 20vp
 * control that darkens linearly toward the press color over ≈170ms and fades out over ≈100ms.
 */
@Composable
private fun pressHalo(interaction: MutableInteractionSource): HaloState {
    val pressed by interaction.collectIsPressedAsState()
    val amount by animateFloatAsState(
        if (pressed) 1f else 0f,
        if (pressed) tween(170, easing = LinearEasing) else tween(100, easing = LinearEasing),
    )
    return HaloState(amount, if (HmTheme.dark) Color(0x26FFFFFF) else Color(0x19000000))
}

private class HaloState(val amount: Float, val color: Color)

private fun DrawScope.drawPressHalo(halo: HaloState) {
    if (halo.amount > 0f) drawCircle(halo.color.copy(alpha = halo.color.alpha * halo.amount), 12.67.dp.toPx())
}

@Composable
fun HmSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    /** Content to sample when the switch sits on imagery, rendering its track as thin glass. */
    glassBackdrop: HmBackdropState? = null,
) {
    val colors = HmTheme.colors
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    // Measured on the Settings app's switches (HarmonyOS 7, 60fps): while pressed the track darkens
    // slightly; from the release the thumb slides to the other end in ≈150ms, fast off the mark, as the
    // track recolors with it, wrapped in a soft white glow while moving; just after arriving the thumb
    // dips to ≈88% opacity for ≈60ms. (A bare ArkUI Toggle instead fades its thumb out and in.)
    val position = remember { Animatable(if (checked) 1f else 0f) }
    val dip = remember { Animatable(0f) }
    LaunchedEffect(checked) {
        val target = if (checked) 1f else 0f
        if (position.value == target) return@LaunchedEffect
        coroutineScope {
            launch {
                // The dip starts as the thumb arrives, not when the spring's tail settles.
                snapshotFlow { abs(position.value - target) < 0.02f }.first { it }
                dip.animateTo(1f, tween(30, easing = LinearEasing))
                dip.animateTo(0f, tween(50, easing = LinearEasing))
            }
            position.animateTo(target, spring(dampingRatio = 1f, stiffness = 1500f, visibilityThreshold = 0.002f))
        }
    }
    val press by animateFloatAsState(if (pressed) 1f else 0f, tween(if (pressed) 50 else 100, easing = LinearEasing))
    Box(
        modifier.switchBox()
            .alpha(if (enabled) 1f else 0.4f)
            .toggleable(checked, interaction, indication = null, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange),
        contentAlignment = Alignment.Center,
    ) {
        if (glassBackdrop != null) {
            HmGlass(glassBackdrop, Modifier.size(36.dp, 20.dp), CircleShape, HmGlassDefaults.thin()) {}
        }
        val pressTint = if (HmTheme.dark) Color(0x14FFFFFF) else Color(0x0C000000)
        Canvas(Modifier.size(36.dp, 20.dp)) {
            val p = position.value.coerceIn(0f, 1f)
            val base = androidx.compose.ui.graphics.lerp(colors.track, colors.brand, p)
            val track = if (glassBackdrop != null && p < 0.5f) base.copy(alpha = base.alpha * 0.75f) else base
            drawRoundRect(track, cornerRadius = CornerRadius(size.height / 2))
            if (press > 0f && p < 0.5f) drawRoundRect(pressTint.copy(alpha = pressTint.alpha * press), cornerRadius = CornerRadius(size.height / 2))
            val fraction = if (rtl) 1f - position.value else position.value
            val x = size.height / 2 + (size.width - size.height) * fraction
            val c = Offset(x, center.y)
            // The glow peaks mid-slide (≈2vp wider than the thumb).
            val moving = 4f * p * (1f - p)
            if (moving > 0.01f) {
                drawCircle(
                    Brush.radialGradient(
                        0.75f to colors.thumb.copy(alpha = moving),
                        1f to colors.thumb.copy(alpha = 0f),
                        center = c, radius = 10.dp.toPx(),
                    ),
                    10.dp.toPx(), c,
                )
            }
            drawCircle(Color(0x0C000000), 8.5.dp.toPx(), Offset(x, center.y + 1.dp.toPx()))
            drawCircle(colors.thumb.copy(alpha = colors.thumb.alpha * (1f - 0.12f * dip.value)), 8.dp.toPx(), c)
        }
    }
}


internal fun DrawScope.drawCheckmark(ink: Color) {
    val start = Offset(size.width * 0.28f, size.height * 0.51f)
    val joint = Offset(size.width * 0.44f, size.height * 0.67f)
    val end = Offset(size.width * 0.73f, size.height * 0.35f)
    drawLine(ink, start, joint, 1.8.dp.toPx(), StrokeCap.Round)
    drawLine(ink, joint, end, 1.8.dp.toPx(), StrokeCap.Round)
}
