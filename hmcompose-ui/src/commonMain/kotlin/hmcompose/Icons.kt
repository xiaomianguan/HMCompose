package hmcompose

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import hmcompose.resources.Res
import hmcompose.resources.allDrawableResources
import hmcompose.resources.allFontResources
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.painterResource

enum class HmIcon(val harmonyCodePoint: Int, internal val fallback: String) {
    Chevron(0xF00D9, "M9 5 L16 12 L9 19"),
    Add(0xF0035, "M12 5 V19 M5 12 H19"),
    Close(0xF0056, "M6 6 L18 18 M18 6 L6 18"),
    Search(0xF0029, "M16 16 L21 21 M18 10.5 A7.5 7.5 0 1 1 3 10.5 A7.5 7.5 0 1 1 18 10.5"),
    Check(0xF0013, "M4 12 L9 17 L20 6"),
    Back(0xF00CA, "M19 12 H5 M11 6 L5 12 L11 18"),
    Home(0xF0027, "M3 11 L12 3 L21 11 M6 10 V21 H18 V10 M10 21 V15 H14 V21"),
    Favorites(0xF0025, "M12 20 C10 18 3 14 3 8 C3 3 9 2 12 7 C15 2 21 3 21 8 C21 14 14 18 12 20"),
    More(0xF0061, "M8 8 h.01 M16 8 h.01 M8 16 h.01 M16 16 h.01"),
    Bell(0xF01D5, "M6 17 V11 A6 6 0 0 1 18 11 V17 H6 M4 17 H20 M10 20 H14"),
    Settings(0xF0020, "M12 15 A3 3 0 1 1 12 9 A3 3 0 1 1 12 15 M12 3 V5 M12 19 V21 M3 12 H5 M19 12 H21"),
    DropDown(0xF023F, "M7 10 L12 15 L17 10 Z"),
    Profile(0xF05E5, "M16 7 A4 4 0 1 1 8 7 A4 4 0 1 1 16 7 M4 21 C4 13 20 13 20 21"),
}

fun interface HmIconSet {
    @Composable
    fun Draw(icon: HmIcon, tint: Color, size: Dp)
}

internal val LocalHmIcons = staticCompositionLocalOf { HmIconPresets.Harmony }

object HmIconPresets {
    val Harmony = HmIconSet { icon, tint, size ->
        val resource = Res.allFontResources["hm_symbol"]
        if (resource != null) {
            val supplementary = icon.harmonyCodePoint - 0x10000
            val glyph = charArrayOf(
                (0xD800 + (supplementary shr 10)).toChar(),
                (0xDC00 + (supplementary and 0x3FF)).toChar(),
            ).concatToString()
            BasicText(
                text = glyph,
                style = TextStyle(
                    color = tint,
                    fontSize = with(LocalDensity.current) { size.toSp() },
                    fontFamily = FontFamily(Font(resource)),
                ),
                maxLines = 1,
                softWrap = false,
            )
        } else {
            Canvas(Modifier.size(size)) {
                val path = PathParser().parsePathString(icon.fallback).toPath()
                val scale = this.size.width / 24f
                withTransform({ scale(scale, scale, pivot = androidx.compose.ui.geometry.Offset.Zero) }) {
                    drawPath(path, tint, style = Stroke(1.8f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
            }
        }
    }

    val Solar = vectorPreset("solar")
    val MingCute = vectorPreset("mingcute")

    private fun vectorPreset(prefix: String) = HmIconSet { icon, tint, size ->
        val resource = Res.allDrawableResources.get("${prefix}_${icon.name.lowercase()}")
        if (resource != null) {
            Image(painterResource(resource), null, Modifier.size(size), colorFilter = ColorFilter.tint(tint))
        } else {
            Harmony.Draw(icon, tint, size)
        }
    }
}

@Composable
fun HmIcon(
    icon: HmIcon,
    description: String?,
    modifier: Modifier = Modifier,
    tint: Color = HmTheme.colors.secondaryText,
    size: Dp = 24.dp,
) {
    val mirror = icon in setOf(HmIcon.Chevron, HmIcon.Back) && LocalLayoutDirection.current == LayoutDirection.Rtl
    Box(
        modifier.size(size).clearAndSetSemantics {
            if (description != null) {
                contentDescription = description
                role = Role.Image
            }
        },
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.graphicsLayer { scaleX = if (mirror) -1f else 1f }, contentAlignment = Alignment.Center) {
            LocalHmIcons.current.Draw(icon, tint, size)
        }
    }
}

@Composable
internal fun defaultHmTypography(): HmTypography {
    val resource = Res.allFontResources["harmony_sans"] ?: return HmTypography()
    // HarmonyOS Sans is a variable font (wght 40–900); bind each weight to the matching axis value
    // so Medium/Bold text uses the real instances instead of the regular outline.
    val fonts = (1..9).map { step ->
        val weight = FontWeight(step * 100)
        Font(resource, weight = weight, variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)))
    }
    return HmTypography(fontFamily = FontFamily(fonts))
}
