package hmcompose

import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.asComposeRenderEffect

internal actual val layerBlurAvailable: Boolean = Build.VERSION.SDK_INT >= 31

internal actual val layerFiltersOnlyNewEffects: Boolean = Build.VERSION.SDK_INT == 31

internal actual fun progressiveBlurEffect(startY: Float, vp: Float, strength: Float, width: Float, height: Float): RenderEffect? {
    if (Build.VERSION.SDK_INT < 33) return null
    fun pass(dx: Float, dy: Float): android.graphics.RenderEffect {
        val shader = RuntimeShader(ProgressiveBlurShader).apply {
            setFloatUniform("startY", startY)
            setFloatUniform("vp", vp)
            setFloatUniform("strength", strength)
            setFloatUniform("dir", dx, dy)
            setFloatUniform("size", width, height)
        }
        return android.graphics.RenderEffect.createRuntimeShaderEffect(shader, "content")
    }
    // Horizontal first (inner), then vertical.
    return android.graphics.RenderEffect.createChainEffect(pass(0f, 1f), pass(1f, 0f)).asComposeRenderEffect()
}
