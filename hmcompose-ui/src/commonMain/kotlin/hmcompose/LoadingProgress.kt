package hmcompose

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.ui.zIndex
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

/*
 * Port of ArkUI's LoadingProgressModifier / LoadingProgressUtill (OpenHarmony arkui_ace_engine,
 * components_ng/pattern/loading_progress). All constants below are the engine's.
 */
private const val LoadingDuration = 1200
private const val TailAngle = 3f // COMET_TAIL_ANGLE
private const val TailLength = 60f // TOTAL_TAIL_LENGTH -> 20 points
private const val TailAlphaRatio = 0.82f
private const val MoveStep = 0.06f

// LoadingProgressUtill: metrics for diameters 16/24/32/40/48/76vp.
private val Diameters = floatArrayOf(16f, 24f, 32f, 40f, 48f, 76f)
private val RingStrokeWidths = floatArrayOf(1.12f, 1.5f, 1.76f, 1.9f, 2.16f, 2.28f)
private val CometRadii = floatArrayOf(1.2f, 1.8f, 2.4f, 3f, 3.36f, 4.18f)

/**
 * The orbit is projected through Skia's `Camera3D` with RotateY(30°), RotateX(−116°), RotateZ(22°)
 * (camera at z = −576), after which the engine swaps the matrix's SKEW_Y and SCALE_Y entries.
 * Solving `SkCamera3D::patchToMatrix` for those rotations (Skia's clockwise rotation convention)
 * gives this affine part plus a small perspective term in pixels. The result was checked against
 * the HarmonyOS 7 emulator: a flat orbit (minor/major ≈ 0.11) tilted ≈24° up to the right, traversed
 * in the direction the emulator shows (the y column is reflected relative to the plain solution).
 */
private const val Mxx = 0.97131f
private const val Mxy = -0.09225f
private const val Myx = -0.40645f
private const val Myy = 0.16422f
private const val Pwx = 0.00029862f
private const val Pwy = 0.00157813f

/**
 * HarmonyOS `LoadingProgress`: a tilted comet orbiting a ring that bobs up and down.
 *
 * Timeline per 1200ms cycle:
 * - orbit angle: 0→360° with cubic-bezier(0.25, 0.30, 0.50, 0.14);
 * - ring offset: 0 → −6% (cubic 0.33,0,0.67,1, to 25%) → +6% (cubic 0.33,0,1,1, to 75%) → 0;
 * - comet opacity/size: 0.7/0.825 → 0.2/0.65 (25%) → 1/0.93 (65%) → 1/1 (75%) → 1/0.93 (85%) → 0.7/0.825.
 * The comet is 20 dots spaced 3° apart, each 0.82× the opacity of the one ahead of it.
 *
 * Verified against the HarmonyOS 7 emulator by phase-aligning 60fps recordings of a 160vp spinner:
 * mean per-frame difference 0.45/255 (96×96 grayscale), max 1.4.
 */
@Composable
fun HmLoadingProgress(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
    color: Color = if (HmTheme.dark) Color(0x99FFFFFF) else Color(0xFF666666),
    /**
     * Refresh "follow" pose (0–1): when set, the spinner is still, shows a single comet dot at
     * 72% + 10% × [pullProgress] of the orbit, and scales from 0.707× to 1× (ArkUI
     * `ChangeRefreshFollowData`). `null` spins normally.
     */
    pullProgress: Float? = null,
) {
    val transition = rememberInfiniteTransition(label = "Loading")
    val spinDate by transition.animateFloat(
        0f, 360f,
        infiniteRepeatable(tween(LoadingDuration, easing = CubicBezierEasing(0.25f, 0.30f, 0.50f, 0.14f))),
        label = "Orbit",
    )
    val spinDeviation by transition.animateFloat(
        0f, 0f,
        infiniteRepeatable(keyframes {
            durationMillis = LoadingDuration
            0f at 0 using CubicBezierEasing(0.33f, 0f, 0.67f, 1f)
            -MoveStep at 300 using CubicBezierEasing(0.33f, 0f, 1f, 1f)
            MoveStep at 900 using CubicBezierEasing(0.33f, 0f, 1f, 1f)
        }),
        label = "Ring offset",
    )
    val spinOpacity by transition.animateFloat(
        0.7f, 0.7f,
        infiniteRepeatable(keyframes {
            durationMillis = LoadingDuration
            0.2f at 300 using LinearEasing
            1f at 780 using LinearEasing
            1f at 900 using LinearEasing
            1f at 1020 using LinearEasing
        }),
        label = "Comet opacity",
    )
    val spinSizeScale by transition.animateFloat(
        0.825f, 0.825f,
        infiniteRepeatable(keyframes {
            durationMillis = LoadingDuration
            0.825f at 0 using LinearEasing
            0.65f at 300 using LinearEasing
            0.93f at 780 using LinearEasing
            1f at 900 using LinearEasing
            0.93f at 1020 using LinearEasing
        }),
        label = "Comet size",
    )
    val follow = pullProgress?.coerceIn(0f, 1f)
    val date = if (follow != null) 360f * (72f + 10f * follow) / 100f else spinDate
    val deviation = if (follow != null) 0f else spinDeviation
    val opacity = if (follow != null) 1f else spinOpacity
    val sizeScale = if (follow != null) 1f else spinSizeScale
    val tailPoints = if (follow != null) 1 else (TailLength / TailAngle).toInt()
    val poseScale = if (follow != null) 0.707f + 0.293f * follow else 1f
    val dark = HmTheme.dark
    // ArkUI's dark branch applies when the color is the default 0x99FFFFFF: an opaque white ring
    // with a slight blur over a wider blurred white halo ring, and a fully opaque comet.
    val darkDefault = dark && color == Color(0x99FFFFFF)
    val ringAbove = date <= 180f
    val diameterVp = size.value
    val scaleVp = diameterVp / 40f
    Box(
        modifier.size(size).graphicsLayer { scaleX = poseScale; scaleY = poseScale }
            .semantics { progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate },
    ) {
        val ring: DrawScope.(Color, Float) -> Unit = { ink, width ->
            val ringRadius = this.size.minDimension * 10.5f / 40f
            val stroke = metric(diameterVp, RingStrokeWidths).dp.toPx()
            val centerY = center.y + (ringRadius * 2 + stroke) * deviation
            drawCircle(ink, ringRadius, Offset(center.x, centerY), style = Stroke(width))
        }
        val ringStroke = metric(diameterVp, RingStrokeWidths).dp
        val ringZ = if (ringAbove) 1f else 0f
        if (darkDefault) {
            val haloWidth = (if (diameterVp <= 40f) 3f else 2f) * scaleVp
            val haloSigma = 2f * scaleVp
            val ringSigma = when {
                diameterVp <= 16f -> 0.5f
                diameterVp >= 76f -> 0.1f
                else -> 0.2f
            } * scaleVp
            Canvas(Modifier.matchParentSize().zIndex(ringZ).blur(sigmaToRadius(haloSigma).dp, BlurredEdgeTreatment.Unbounded)) {
                // The engine blends 150/255 into the halo; HarmonyOS 7 draws it opaque (measured ≈1.7× brighter).
                ring(Color.White, haloWidth.dp.toPx())
            }
            Canvas(Modifier.matchParentSize().zIndex(ringZ).blur(sigmaToRadius(ringSigma).dp, BlurredEdgeTreatment.Unbounded)) {
                ring(Color.White, ringStroke.toPx())
            }
        } else {
            // The engine blends RING_ALPHA (200/255) into the ring color, but HarmonyOS 7 renders the
            // ring opaque (#666666 measured on the emulator), so the color is used as-is.
            Canvas(Modifier.matchParentSize().zIndex(ringZ)) { ring(color, ringStroke.toPx()) }
        }
        Canvas(Modifier.matchParentSize().zIndex(0.5f)) {
            val orbitRadius = this.size.minDimension * 17f / 40f
            val cometRadius = metric(diameterVp, CometRadii).dp.toPx() * sizeScale
            val points = tailPoints
            val ink = if (darkDefault) Color.White else color
            val baseAlpha = (if (darkDefault) 1f else color.alpha) * opacity
            for (i in 0 until points) {
                val index = points - i // 1 = head
                val angle = ((date - (index - 1) * TailAngle) % 360f) * PI.toFloat() / 180f
                val px = cos(angle) * orbitRadius
                val py = -sin(angle) * orbitRadius
                val w = 1f + Pwx * px + Pwy * py
                val position = center + Offset((Mxx * px + Mxy * py) / w, (Myx * px + Myy * py) / w)
                val alpha = baseAlpha * TailAlphaRatio.pow(index - 1)
                if (alpha > 0.001f) drawCircle(ink.copy(alpha = alpha), cometRadius, position)
            }
        }
    }
}

/** Skia mask-filter sigma to the radius Compose's blur expects (radius × 0.57735 + 0.5 = sigma). */
private fun sigmaToRadius(sigmaVp: Float): Float = ((sigmaVp - 0.5f) / 0.57735f).coerceAtLeast(0.1f)

/** LoadingProgressUtill's per-size interpolation, extrapolated proportionally beyond the table. */
private fun metric(diameter: Float, values: FloatArray): Float {
    val upper = Diameters.indexOfFirst { diameter <= it }
    return when (upper) {
        0 -> values[0] * diameter / Diameters[0]
        -1 -> values.last() * diameter / Diameters.last()
        else -> {
            val lower = upper - 1
            val fraction = (diameter - Diameters[lower]) / (Diameters[upper] - Diameters[lower])
            values[lower] + (values[upper] - values[lower]) * fraction
        }
    }
}
