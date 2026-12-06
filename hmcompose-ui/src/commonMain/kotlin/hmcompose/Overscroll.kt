package hmcompose

import androidx.compose.animation.core.AnimationState
import androidx.compose.animation.core.DecayAnimationSpec
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateDecay
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.animation.core.spring
import androidx.compose.foundation.OverscrollEffect
import androidx.compose.foundation.OverscrollFactory
import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.gestures.ScrollScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Velocity
import kotlin.math.abs
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.math.exp
import kotlin.math.sign
import kotlin.math.sqrt

/**
 * ArkUI's default `EdgeEffect.Spring` for scrollables.
 *
 * - Dragging past an edge moves the content with friction `exp(-1.848 × overscroll / viewport)`
 *   (ArkUI `ScrollablePattern::CalculateFriction`).
 * - On release the content springs back from rest with ArkUI's scroll spring
 *   (mass 1, stiffness 228, damping 30; ζ≈0.99). Measured on the HarmonyOS 7 emulator, a 187px
 *   pull returned along a critically damped curve with ω≈15.5 rad/s, matching this spring.
 * - A fling reaching an edge carries its remaining velocity into the same spring, bouncing out and back.
 */
object HmOverscroll {
    const val FrictionRatio = 1.848f
    const val SpringStiffness = 228f
    const val SpringDamping = 30f
    val SpringDampingRatio = SpringDamping / (2f * sqrt(SpringStiffness))

    /** Install with `LocalOverscrollFactory provides HmOverscroll.Factory` (done by [HmTheme]). */
    val Factory: OverscrollFactory = object : OverscrollFactory {
        override fun createOverscrollEffect(): OverscrollEffect = HmSpringOverscrollEffect()
        override fun equals(other: Any?) = other === this
        override fun hashCode() = 1848
    }
}

private const val MinFlingVelocity = 50f

private class HmSpringOverscrollEffect : OverscrollEffect {
    private var offsetX by mutableFloatStateOf(0f)
    private var offsetY by mutableFloatStateOf(0f)
    private var animating by mutableStateOf(false)
    private var viewportWidth = 1
    private var viewportHeight = 1

    override val isInProgress: Boolean get() = animating || offsetX != 0f || offsetY != 0f

    override fun applyToScroll(
        delta: Offset,
        source: NestedScrollSource,
        performScroll: (Offset) -> Offset,
    ): Offset {
        // A new touch catches a running bounce. The spring-back runs after the fling has handed
        // off, outside the scrollable's own cancellation, so without this it would keep fighting
        // the finger (stiff, jerky drags and leftover stretch that swallowed later flings).
        if (source == NestedScrollSource.UserInput) springJob?.cancel()
        // 1. Undo existing overscroll first when scrolling back toward the content.
        val relaxX = relaxPortion(offsetX, delta.x)
        val relaxY = relaxPortion(offsetY, delta.y)
        offsetX += relaxX
        offsetY += relaxY
        val afterRelax = Offset(delta.x - relaxX, delta.y - relaxY)
        // 2. Let the scrollable consume what it can.
        val consumed = performScroll(afterRelax)
        val left = afterRelax - consumed
        // 3. Drag leftovers stretch past the edge with ArkUI's friction.
        if (source == NestedScrollSource.UserInput) {
            if (left.x != 0f) offsetX += left.x * friction(offsetX, viewportWidth)
            if (left.y != 0f) offsetY += left.y * friction(offsetY, viewportHeight)
            return delta
        }
        // A fling that could not be consumed has reached an edge.
        if (abs(left.x) > 0.5f) edgeX = true
        if (abs(left.y) > 0.5f) edgeY = true
        return Offset(relaxX, relaxY) + consumed
    }

    private var edgeX = false
    private var edgeY = false

    override suspend fun applyToFling(velocity: Velocity, performFling: suspend (Velocity) -> Velocity) {
        edgeX = false
        edgeY = false
        val stretched = offsetX != 0f || offsetY != 0f
        // Released while stretched and moving further out (or barely moving): spring back from rest
        // instead of flinging outward. Released moving back into the content (e.g. a new swipe that
        // interrupted a bounce): fling normally; the first fling deltas take up the remaining stretch.
        val outward = outward(offsetX, velocity.x) || outward(offsetY, velocity.y)
        val still = abs(velocity.x) < MinFlingVelocity && abs(velocity.y) < MinFlingVelocity
        if (stretched && (outward || still)) {
            coroutineScope {
                // The scrollable's own fling must still run: a pager released between pages has to snap.
                launch { performFling(Velocity.Zero) }
                springBack(0f, 0f)
            }
            return
        }
        val left = performFling(velocity)
        // Only a fling that actually hit an edge carries its leftover velocity into the bounce. Snapping
        // flings (pagers) report leftover velocity after every snap; bouncing on that made pages lurch.
        val vx = if (edgeX) left.x else 0f
        val vy = if (edgeY) left.y else 0f
        if (vx != 0f || vy != 0f || offsetX != 0f || offsetY != 0f) springBack(vx, vy)
    }

    private fun outward(offset: Float, velocity: Float) =
        offset != 0f && abs(velocity) >= MinFlingVelocity && sign(offset) == sign(velocity)

    private var springJob: Job? = null

    private suspend fun springBack(velocityX: Float, velocityY: Float) {
        coroutineScope {
            val job = launch {
                animating = true
                try {
                    // Ends within half a pixel: the default 0.01px tail kept the list "scrolling" for up to a
                    // second after it looked still, and Compose swallows a tap on a scrolling list.
                    val spec = spring(HmOverscroll.SpringDampingRatio, HmOverscroll.SpringStiffness, visibilityThreshold = 0.5f)
                    if (offsetX != 0f || velocityX != 0f) {
                        animate(offsetX, 0f, velocityX, spec) { value, _ -> offsetX = value }
                    }
                    if (offsetY != 0f || velocityY != 0f) {
                        animate(offsetY, 0f, velocityY, spec) { value, _ -> offsetY = value }
                    }
                } finally {
                    animating = false
                }
            }
            springJob = job
            job.join()
            if (springJob === job) springJob = null
        }
    }

    /** Part of [delta] (same sign as delta) spent pulling an opposite-signed [offset] back to 0. */
    private fun relaxPortion(offset: Float, delta: Float): Float =
        if (offset == 0f || delta == 0f || sign(offset) == sign(delta)) 0f
        else if (abs(delta) >= abs(offset)) -offset
        else delta

    private fun friction(offset: Float, viewport: Int): Float {
        val gamma = (abs(offset) / viewport.coerceAtLeast(1)).coerceAtMost(1f)
        return exp(-HmOverscroll.FrictionRatio * gamma)
    }

    override val node: DelegatableNode = object : Modifier.Node(), LayoutModifierNode {
        override fun MeasureScope.measure(measurable: Measurable, constraints: Constraints): MeasureResult {
            val placeable = measurable.measure(constraints)
            viewportWidth = placeable.width
            viewportHeight = placeable.height
            return layout(placeable.width, placeable.height) {
                placeable.placeWithLayer(0, 0) {
                    translationX = offsetX
                    translationY = offsetY
                }
            }
        }
    }
}

/**
 * ArkUI fling physics. Measured on the HarmonyOS 7 emulator (60fps, 80-row list, 3500px/s swipe):
 * the fling starts at the finger's velocity and decays exponentially at ≈4.2/s — ArkUI's
 * `-4.2 × friction` with friction 1 — gliding about v/4.2 further with a long, soft tail. This is
 * Compose's `exponentialDecay(frictionMultiplier = 1)`; Android's default spline decay brakes
 * harder and stops abruptly, which feels stiff next to HarmonyOS.
 */
object HmScrollDefaults {
    @Composable
    fun flingBehavior(): FlingBehavior = remember {
        // Stop below 20px/s (≈⅓px per frame). The default 0.1px/s let the invisible tail run ≈1.3s longer,
        // and Compose treats a tap during a fling as "stop scrolling", so items needed a second tap.
        HmFlingBehavior(exponentialDecay(frictionMultiplier = 1f, absVelocityThreshold = 20f))
    }
}

private class HmFlingBehavior(private val decay: DecayAnimationSpec<Float>) : FlingBehavior {
    override suspend fun ScrollScope.performFling(initialVelocity: Float): Float {
        if (abs(initialVelocity) < 1f) return initialVelocity
        var velocityLeft = initialVelocity
        var last = 0f
        AnimationState(initialValue = 0f, initialVelocity = initialVelocity).animateDecay(decay) {
            val delta = value - last
            val consumed = scrollBy(delta)
            last = value
            velocityLeft = velocity
            // Hit an edge: hand the remaining velocity to the overscroll spring.
            if (abs(delta - consumed) > 0.5f) cancelAnimation()
        }
        return velocityLeft
    }
}
