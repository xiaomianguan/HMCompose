package hmcompose

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import kotlin.math.sqrt

/**
 * HM Symbol effects, transcribed from `/system/fonts/hm_symbol_config_next.json` (HarmonyOS 7).
 */
object HmSymbolEffects {
    /**
     * `bounce` (whole-symbol, "down"): scale 1→0.99 linearly over 16ms, then a spring back to 1 with
     * mass 1, stiffness 328, damping 16 and a normalized initial velocity of −300 (i.e. −300 × the
     * 0.01 travel). The spring is underdamped (ζ≈0.44): the symbol dips to ≈0.91 after ~0.1s and
     * settles with a slight overshoot, matching the selected-tab icon on HarmonyOS 7.
     */
    suspend fun bounce(scale: Animatable<Float, *>) {
        scale.animateTo(0.99f, tween(16, easing = LinearEasing))
        scale.animateTo(
            1f,
            spring(dampingRatio = 16f / (2f * sqrt(328f)), stiffness = 328f),
            initialVelocity = -300f * 0.01f,
        )
    }
}

/** Scale for a symbol that bounces whenever [trigger] becomes true (not on first composition). */
@Composable
fun rememberHmSymbolBounce(trigger: Boolean): State<Float> {
    val scale = remember { Animatable(1f) }
    val firstComposition = remember { booleanArrayOf(true) }
    LaunchedEffect(trigger) {
        if (firstComposition[0]) {
            firstComposition[0] = false
        } else if (trigger) {
            HmSymbolEffects.bounce(scale)
        }
    }
    return scale.asState()
}
