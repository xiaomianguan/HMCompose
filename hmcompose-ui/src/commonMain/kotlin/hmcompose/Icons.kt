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
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import hmcompose.resources.Res
import hmcompose.resources.allDrawableResources
import hmcompose.resources.allFontResources
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.painterResource

/**
 * Icons available in every preset. Each entry maps to a HarmonyOS Symbol glyph (by code point), a Solar
 * "Linear" icon, and a MingCute "regular" icon; the trailing comments name the source glyphs.
 */
enum class HmIcon(val harmonyCodePoint: Int, internal val fallback: String) {
    Chevron(0xF00D9, "M9 5 L16 12 L9 19"),
    Add(0xF0035, "M12 5 V19 M5 12 H19"),
    Close(0xF0056, "M6 6 L18 18 M18 6 L6 18"),
    Search(0xF0029, "M16 16 L21 21 M18 10.5 A7.5 7.5 0 1 1 3 10.5 A7.5 7.5 0 1 1 18 10.5"),
    Check(0xF0013, "M4 12 L9 17 L20 6"),
    Back(0xF00CA, "M19 12 H5 M11 6 L5 12 L11 18"),
    Home(0xF0027, "M3 11 L12 3 L21 11 M6 10 V21 H18 V10 M10 21 V15 H14 V21"),
    Favorites(0xF0025, "M12 20 C10 18 3 14 3 8 C3 3 9 2 12 7 C15 2 21 3 21 8 C21 14 14 18 12 20"),
    More(0xF0061, "M8 8 h.01 M16 8 h.01 M8 16 h.01 M16 16 h.01"), // dot_grid_2x2 · solar menu-dots · mingcute more_1
    Bell(0xF01D5, "M6 17 V11 A6 6 0 0 1 18 11 V17 H6 M4 17 H20 M10 20 H14"),
    Settings(0xF0020, "M12 15 A3 3 0 1 1 12 9 A3 3 0 1 1 12 15 M12 3 V5 M12 19 V21 M3 12 H5 M19 12 H21"),
    DropDown(0xF023F, "M7 10 L12 15 L17 10 Z"),
    Profile(0xF05E5, "M16 7 A4 4 0 1 1 8 7 A4 4 0 1 1 16 7 M4 21 C4 13 20 13 20 21"),
    Forward(0xF0231, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // arrow_right · solar arrow-right · mingcute arrow_right
    Edit(0xF0073, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // square_and_pencil · solar pen-new-square · mingcute edit_2
    Delete(0xF0001, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // trash · solar trash-bin-minimalistic · mingcute delete_2
    Share(0xF003D, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // share · solar share · mingcute share_2
    Copy(0xF00C0, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // doc_text_on_doc_text · solar copy · mingcute copy_2
    Download(0xF03EF, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // download · solar download-minimalistic · mingcute download_2
    Upload(0xF0408, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // upload · solar upload-minimalistic · mingcute upload_2
    Refresh(0xF00C7, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // arrow_clockwise · solar refresh · mingcute refresh_2
    Filter(0xF001E, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // funnel · solar filter · mingcute filter_2
    Calendar(0xF03DA, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // calendar · solar calendar · mingcute calendar
    Clock(0xF03DD, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // clock · solar clock-circle · mingcute time
    Camera(0xF045B, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // camera · solar camera · mingcute camera_2
    Image(0xF0003, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // picture · solar gallery · mingcute pic
    Mail(0xF0088, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // envelope · solar letter · mingcute mail
    Phone(0xF009A, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // phone · solar phone · mingcute phone
    Message(0xF008F, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // message · solar chat-round-dots · mingcute message_1
    Location(0xF0032, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // pin · solar map-point · mingcute location
    Star(0xF004E, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // star · solar star · mingcute star
    Lock(0xF0008, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // lock · solar lock-keyhole-minimalistic · mingcute lock
    Unlock(0xF04C4, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // lock_open · solar lock-keyhole-minimalistic-unlocked · mingcute unlock
    Visible(0xF0120, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // eye · solar eye · mingcute eye_2
    Hidden(0xF011F, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // eye_slash · solar eye-closed · mingcute eye_close
    Info(0xF0296, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // info_circle · solar info-circle · mingcute information
    Warning(0xF010A, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // exclamationmark_triangle · solar danger-triangle · mingcute warning
    Help(0xF0100, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // questionmark_circle · solar question-circle · mingcute question
    Link(0xF02A1, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // link · solar link · mingcute link
    Send(0xF0030, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // paperplane · solar send-square · mingcute send_plane
    Mic(0xF0006, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // mic · solar microphone · mingcute mic
    Play(0xF0350, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // play · solar play · mingcute play
    Pause(0xF00B1, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // pause · solar pause · mingcute pause
    Music(0xF00AD, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // music · solar music-note · mingcute music_2
    Video(0xF00A4, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // video · solar videocamera-record · mingcute video
    Folder(0xF00C5, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // folder · solar folder · mingcute folder
    Document(0xF00C1, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // doc_plaintext · solar document-text · mingcute document
    Cloud(0xF03EE, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // cloud · solar cloud · mingcute cloud
    Wifi(0xF0000, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // wifi · solar wi-fi-router-minimalistic · mingcute wifi
    Bluetooth(0xF0254, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // bluetooth · solar bluetooth · mingcute bluetooth
    Sun(0xF0050, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // sun_max · solar sun · mingcute sun
    Moon(0xF002E, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // moon · solar moon · mingcute moon
    Cart(0xF01FC, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // cart · solar cart-large-minimalistic · mingcute shopping_cart_1
    Bookmark(0xF000A, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // bookmark · solar bookmark · mingcute bookmark
    Minus(0xF002C, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // minus · solar minus-circle · mingcute minimize
    ThumbUp(0xF05D8, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // hand_thumbsup · solar like · mingcute thumb_up
    Scan(0xF0028, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // line_viewfinder · solar scanner · mingcute scan
    Grid(0xF00E3, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // square_grid_2x2 · solar widget · mingcute grid
    List(0xF0069, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // list_bullet · solar list · mingcute list_check
    Menu(0xF013F, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // line_3_horizontal · solar hamburger-menu · mingcute menu
    Palette(0xF0125, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // paintpalette · solar palette · mingcute palette
    Window(0xF068D, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // smal_window_playback · solar to-pip · mingcute app_window
    Power(0xF0036, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // power · solar power · mingcute power
    Stop(0xF0075, "M12 4 A8 8 0 1 1 12 20 A8 8 0 1 1 12 4"), // square · solar stop · mingcute stop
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
    val mirror = icon in setOf(HmIcon.Chevron, HmIcon.Back, HmIcon.Forward) && LocalLayoutDirection.current == LayoutDirection.Rtl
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
    // Only the app's language: see HmTypography.localeList.
    return HmTypography(fontFamily = FontFamily(fonts), localeList = LocaleList(Locale.current))
}
