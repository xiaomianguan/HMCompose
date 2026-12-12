package hmcompose

import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.asComposeRenderEffect
import org.jetbrains.skia.ImageFilter
import org.jetbrains.skia.RuntimeEffect
import org.jetbrains.skia.RuntimeShaderBuilder

private val effect by lazy { RuntimeEffect.makeForShader(ProgressiveBlurShader) }

internal actual val layerBlurAvailable: Boolean = true

internal actual val layerFiltersOnlyNewEffects: Boolean = false

internal actual fun progressiveBlurEffect(startY: Float, vp: Float, strength: Float, width: Float, height: Float): RenderEffect? {
    fun pass(dx: Float, dy: Float, input: ImageFilter?): ImageFilter {
        val builder = RuntimeShaderBuilder(effect).apply {
            uniform("startY", startY)
            uniform("vp", vp)
            uniform("strength", strength)
            uniform("dir", dx, dy)
            uniform("size", width, height)
        }
        return ImageFilter.makeRuntimeShader(builder, "content", input)
    }
    return pass(0f, 1f, pass(1f, 0f, null)).asComposeRenderEffect()
}
