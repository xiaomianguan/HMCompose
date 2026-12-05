package hmcompose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot

/**
 * Content that glass surfaces sample from. Attach [hmBackdrop] to the content *behind* the glass
 * (a sibling, never an ancestor of the glass), then pass the state to [HmGlass] or a glass bar.
 *
 * This mirrors how ArkUI's immersive material samples the window content underneath a floating
 * component instead of a separately supplied image.
 */
@Stable
class HmBackdropState internal constructor(internal val layer: GraphicsLayer) {
    internal var origin by mutableStateOf(Offset.Zero)

    /** Bumped on every recording so glass surfaces redraw when the content underneath changes. */
    internal var version by mutableIntStateOf(0)
}

@Composable
fun rememberHmBackdrop(): HmBackdropState {
    val layer = rememberGraphicsLayer()
    return remember(layer) { HmBackdropState(layer) }
}

/** Records this node's drawing so [HmGlass] surfaces above it can blur what lies beneath them. */
fun Modifier.hmBackdrop(state: HmBackdropState): Modifier = this
    .onGloballyPositioned { state.origin = it.positionInRoot() }
    // An own layer means this only re-records when the content changes, not whenever a sibling
    // glass surface (which reads [HmBackdropState.version]) redraws; otherwise the two would
    // invalidate each other every frame.
    .graphicsLayer()
    .drawWithContent {
        state.layer.record { this@drawWithContent.drawContent() }
        drawLayer(state.layer)
        // Write without observing, so the source does not invalidate itself in a loop.
        Snapshot.withoutReadObservation { state.version++ }
    }
