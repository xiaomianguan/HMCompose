package hmcompose

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * ArkUI `Refresh` (pull to refresh), measured on HarmonyOS 7 (60fps, `RefreshList.ets`).
 *
 * - Pulling down at the top moves the content with friction `exp(-5 × pull / viewport)`
 *   (`refresh_over_edge_following_ratio_api_twenty`); an 800px drag pulled the list ≈151vp.
 * - A 32vp LoadingProgress stays centered in the revealed gap. While pulling it holds the
 *   engine's follow pose and grows from 0.707× to 1× between 16vp and 64vp of pull.
 * - Released beyond 64vp (`default_refreshing_distance`) it starts refreshing: the content
 *   springs to 64vp on ArkUI's scroll spring (stiffness 228, damping 30) and the spinner spins.
 *   Released earlier, it springs back to 0.
 * - When [refreshing] turns false the content returns over 300ms with the friction curve
 *   cubic-bezier(0.2, 0, 0.2, 1) (fit to the emulator at 1.4% rms).
 *
 * Put a scrollable (for example a `LazyColumn`) in [content]; this composable reads its nested scroll.
 */
@Composable
fun HmRefresh(
    refreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val refreshingPx = with(density) { 64.dp.toPx() }
    val loadingPx = with(density) { 16.dp.toPx() }
    var pull by remember { mutableFloatStateOf(0f) }
    var viewport by remember { mutableFloatStateOf(1f) }
    val scope = rememberCoroutineScope()
    val job = remember { arrayOfNulls<Job>(1) }
    val currentRefreshing by rememberUpdatedState(refreshing)
    val currentOnRefresh by rememberUpdatedState(onRefresh)
    val scrollSpring = spring<Float>(dampingRatio = 30f / (2f * kotlin.math.sqrt(228f)), stiffness = 228f)

    fun animateTo(target: Float, velocity: Float = 0f, finish: Boolean = false) {
        job[0]?.cancel()
        job[0] = scope.launch {
            val spec = if (finish) tween(300, easing = Friction) else scrollSpring
            animate(pull, target, velocity, spec) { value, _ -> pull = value }
        }
    }

    LaunchedEffect(refreshing) {
        if (refreshing) animateTo(refreshingPx) else if (pull > 0f) animateTo(0f, finish = true)
    }

    val connection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                // Scrolling back up while pulled: take back the pull first.
                if (source != NestedScrollSource.UserInput || available.y >= 0f || pull <= 0f) return Offset.Zero
                job[0]?.cancel()
                val used = maxOf(available.y, -pull)
                pull += used
                return Offset(0f, used)
            }

            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (source != NestedScrollSource.UserInput || available.y <= 0f) return Offset.Zero
                job[0]?.cancel()
                val friction = exp(-5f * pull / viewport)
                pull += available.y * friction
                return available
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (pull <= 0f) return Velocity.Zero
                if (currentRefreshing) {
                    animateTo(refreshingPx)
                } else if (pull >= refreshingPx) {
                    currentOnRefresh()
                    animateTo(refreshingPx)
                } else {
                    animateTo(0f)
                }
                return available
            }
        }
    }

    BoxWithConstraints(modifier.nestedScroll(connection)) {
        viewport = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)
        val pullValue = pull
        Box(Modifier.matchParentSize().graphicsLayer { translationY = pull }) { content() }
        if (pullValue > loadingPx || refreshing) {
            val progress = ((pullValue - loadingPx) / (refreshingPx - loadingPx)).coerceIn(0f, 1f)
            val spinnerPx = with(density) { 32.dp.toPx() }
            HmLoadingProgress(
                Modifier.align(Alignment.TopCenter)
                    .offset { IntOffset(0, (pull / 2f - spinnerPx / 2f).roundToInt()) },
                size = 32.dp,
                pullProgress = if (refreshing) null else progress,
            )
        }
    }
}

/** ArkUI `Curves.FRICTION`. */
private val Friction = CubicBezierEasing(0.2f, 0f, 0.2f, 1f)
