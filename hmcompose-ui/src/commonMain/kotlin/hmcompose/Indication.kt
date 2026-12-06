package hmcompose

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.interaction.HoverInteraction
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.Modifier
import kotlinx.coroutines.launch

/**
 * HarmonyOS press feedback for `clickable` surfaces: `ohos_id_color_click_effect` (#19000000, dark
 * #26FFFFFF) while pressed and `ohos_id_color_hover` (#0C000000, dark #19FFFFFF) under a mouse pointer,
 * appearing within a frame and clearing over ≈50ms, as on Settings' list rows (measured, HarmonyOS 7;
 * hover fades over 250ms). Unlike Compose's default there is no focus tint.
 */
internal class HmIndication(private val dark: Boolean) : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode = HmIndicationNode(interactionSource, dark)
    override fun equals(other: Any?) = other is HmIndication && other.dark == dark
    override fun hashCode() = dark.hashCode()
}

private val Sharp = CubicBezierEasing(0.33f, 0f, 0.67f, 1f)

private class HmIndicationNode(private val source: InteractionSource, private val dark: Boolean) :
    Modifier.Node(), DrawModifierNode {
    private val pressed = Animatable(0f)
    private val hovered = Animatable(0f)

    override fun onAttach() {
        coroutineScope.launch {
            var presses = 0
            var hovers = 0
            source.interactions.collect { interaction ->
                when (interaction) {
                    is PressInteraction.Press -> presses++
                    is PressInteraction.Release, is PressInteraction.Cancel -> presses = (presses - 1).coerceAtLeast(0)
                    is HoverInteraction.Enter -> hovers++
                    is HoverInteraction.Exit -> hovers = (hovers - 1).coerceAtLeast(0)
                }
                launch { pressed.animateTo(if (presses > 0) 1f else 0f, tween(if (presses > 0) 16 else 50, easing = Sharp)) { invalidateDraw() } }
                launch { hovered.animateTo(if (hovers > 0) 1f else 0f, tween(250, easing = Sharp)) { invalidateDraw() } }
            }
        }
    }

    override fun ContentDrawScope.draw() {
        drawContent()
        val press = if (dark) Color(0x26FFFFFF) else Color(0x19000000)
        val hover = if (dark) Color(0x19FFFFFF) else Color(0x0C000000)
        if (hovered.value > 0f) drawRect(hover.copy(alpha = hover.alpha * hovered.value))
        if (pressed.value > 0f) drawRect(press.copy(alpha = press.alpha * pressed.value))
    }
}
