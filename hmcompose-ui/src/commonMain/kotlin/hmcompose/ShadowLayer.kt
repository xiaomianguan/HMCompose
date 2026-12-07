package hmcompose

import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp

/**
 * A soft drop shadow rendered once into an offscreen layer together with the content, sized to
 * include the shadow ([room] on every side) without changing this node's layout size.
 *
 * Overlays scale and fade while they open and close; a plain `dropShadow` there is re-blurred on every
 * frame, which measured as the main cost of dialog animations on a Moto G54 (24ms median frames vs
 * 14ms without it). Inside a cached layer the blur happens once and the animation only transforms the
 * texture. Only Android's renderer caches offscreen layers between frames; on Skia platforms an
 * offscreen layer is redrawn every frame anyway, so there this is a plain `dropShadow`.
 *
 * [room] should cover the blur's visible reach: about twice its radius plus its offset.
 */
internal fun Modifier.hmShadowLayer(room: Dp, shape: Shape, shadow: Shadow): Modifier =
    if (!CachesOffscreenLayers) this.dropShadow(shape, shadow) else this
    .layout { measurable, constraints ->
        val r = room.roundToPx()
        val loose = Constraints(
            minWidth = constraints.minWidth + 2 * r,
            maxWidth = if (constraints.hasBoundedWidth) constraints.maxWidth + 2 * r else Constraints.Infinity,
            minHeight = constraints.minHeight + 2 * r,
            maxHeight = if (constraints.hasBoundedHeight) constraints.maxHeight + 2 * r else Constraints.Infinity,
        )
        val p = measurable.measure(loose)
        layout(p.width - 2 * r, p.height - 2 * r) { p.place(-r, -r) }
    }
    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
    .padding(room)
    .dropShadow(shape, shadow)

/** Whether the platform's renderer keeps offscreen layers cached between frames (Android's RenderNodes do). */
internal expect val CachesOffscreenLayers: Boolean
