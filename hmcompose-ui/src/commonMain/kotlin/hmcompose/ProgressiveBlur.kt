package hmcompose

import androidx.compose.ui.graphics.RenderEffect

/**
 * A variable-radius Gaussian blur as a GPU shader, used by the gradient-blur scroll effect: the blur
 * sigma follows the measured HDS profile by row (strongest at the top, easing to none ≈75vp below
 * [startY]), scaled by [strength]. Two separable passes (horizontal, then vertical); the same source
 * runs as AGSL on Android 13+ and as SkSL on Skia platforms. Returns null where runtime shaders are
 * unavailable.
 */
internal expect fun progressiveBlurEffect(startY: Float, vp: Float, strength: Float, width: Float, height: Float): RenderEffect?

/** Whether a layer's blur ([androidx.compose.ui.graphics.BlurEffect]) draws: not before Android 12. */
internal expect val layerBlurAvailable: Boolean

/** Android 12.0: a layer's effect is applied again only when the effect object changes. */
internal expect val layerFiltersOnlyNewEffects: Boolean

/** The shader source; `dir` selects the pass. Sigma stops are the measured profile (vp). */
internal val ProgressiveBlurShader: String by lazy { buildString {
    appendLine("uniform shader content;")
    appendLine("uniform float startY;")
    appendLine("uniform float vp;")
    appendLine("uniform float strength;")
    appendLine("uniform float2 dir;")
    appendLine("uniform float2 size;")
    appendLine("float sigmaVp(float d) {")
    appendLine("  if (d <= ${SigmaStopsVpShader[0]}) return ${SigmaVpShader[0]};")
    for (i in 1 until SigmaStopsVpShader.size) {
        val x0 = SigmaStopsVpShader[i - 1]; val x1 = SigmaStopsVpShader[i]
        val y0 = SigmaVpShader[i - 1]; val y1 = SigmaVpShader[i]
        appendLine("  if (d <= $x1) return mix($y0, $y1, (d - $x0) / ($x1 - $x0));")
    }
    appendLine("  return 0.0;")
    appendLine("}")
    appendLine("half4 main(float2 p) {")
    appendLine("  float s = sigmaVp((p.y - startY) / vp) * vp * strength;")
    appendLine("  if (s < 0.35) return content.eval(p);")
    // 13 taps spanning ±3σ (bilinear sampling between them).
    appendLine("  float stepPx = s * 3.0 / 6.0;")
    appendLine("  half4 acc = half4(0.0);")
    appendLine("  float wsum = 0.0;")
    appendLine("  for (int i = -6; i <= 6; i++) {")
    appendLine("    float x = float(i) * stepPx;")
    appendLine("    float w = exp(-0.5 * x * x / (s * s));")
    appendLine("    acc += content.eval(clamp(p + dir * x, float2(0.5), size - 0.5)) * half(w);")
    appendLine("    wsum += w;")
    appendLine("  }")
    appendLine("  return acc / half(wsum);")
    appendLine("}")
} }

private val SigmaStopsVpShader = floatArrayOf(0f, 30f, 46f, 54f, 62f, 68f, 72f, 75f).map { "%.2f".format0(it) }
private val SigmaVpShader = floatArrayOf(2.2f, 1.9f, 1.45f, 1.1f, 0.75f, 0.4f, 0.15f, 0f).map { "%.2f".format0(it) }

/** Formats a float for shader source without platform-specific String.format. */
private fun String.format0(v: Float): String {
    val scaled = kotlin.math.round(v * 100f).toInt()
    val whole = scaled / 100
    val frac = kotlin.math.abs(scaled % 100)
    return "$whole.${frac.toString().padStart(2, '0')}"
}
