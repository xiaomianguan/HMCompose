package hmcompose

import androidx.compose.foundation.LocalOverscrollFactory
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.foundation.LocalIndication
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp

data class HmColors(
    val brand: Color,
    val link: Color,
    val background: Color,
    val surface: Color,
    val text: Color,
    val secondaryText: Color,
    val subtle: Color,
    val track: Color,
    val outline: Color,
    val danger: Color,
    val onBrand: Color,
    val thumb: Color,
    val checkbox: Color,
    /** `comp_divider` */
    val divider: Color = Color(0x33000000),
    /** `icon_fourth`, used by list arrows (`right_arrow_color`). */
    val arrow: Color = Color(0x33000000),
    /** `comp_background_list_card`: opaque white in light, white at 10% over black in dark. */
    val listCard: Color = Color.White,
)

fun hmLightColors() = HmColors(
    Color(0xFF0A59F7), Color(0xFF0A59F7), Color(0xFFF1F3F5), Color.White,
    Color(0xE5000000), Color(0x99000000), Color(0x0C000000), Color(0x19000000),
    Color(0x66000000), Color(0xFFE84026), Color.White, Color.White, Color(0xFF0A59F7),
)

fun hmDarkColors() = HmColors(
    Color(0xFF317AF7), Color(0xFF5291FF), Color(0xFF000000), Color(0xFF202224),
    Color(0xDBFFFFFF), Color(0x99FFFFFF), Color(0x19FFFFFF), Color(0x19FFFFFF),
    Color(0x66FFFFFF), Color(0xFFD94838), Color.White, Color(0xFFE5E5E5), Color(0xFF5291FF),
    divider = Color(0x33FFFFFF), arrow = Color(0x33FFFFFF), listCard = Color(0x19FFFFFF),
)

/**
 * HarmonyOS type scale (`Title_*`, `Subtitle_*`, `Body_*`, `Caption_*` system floats). Line heights
 * are left unspecified so text uses the font's natural metrics, as ArkUI `Text` does by default.
 */
data class HmTypography(
    val title: TextStyle = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Medium),
    val body: TextStyle = TextStyle(fontSize = 16.sp),
    val bodyM: TextStyle = TextStyle(fontSize = 14.sp),
    val caption: TextStyle = TextStyle(fontSize = 12.sp),
    val fontFamily: FontFamily = FontFamily.Default,
    /**
     * The text locale for [fontFamily]. HarmonyOS Sans has no curly quotes (U+2018/2019/201C/201D).
     * Android's fallback picks them by the text's locales, and a phone whose language list
     * includes Chinese hands them to the CJK font: full-width quotes in English text
     * ("can’ t"). Only the app's own language leaves them to the Latin system face, while
     * Chinese text keeps its full-width punctuation. null: the platform's list.
     */
    val localeList: LocaleList? = null,
) {
    /** [style] in this typography's family and locale, where it sets neither. */
    fun applyTo(style: TextStyle): TextStyle =
        style.copy(fontFamily = style.fontFamily ?: fontFamily, localeList = style.localeList ?: localeList)
}

private val LocalColors = staticCompositionLocalOf { hmLightColors() }
private val LocalDark = staticCompositionLocalOf { false }
private val LocalTypography = staticCompositionLocalOf { HmTypography() }

object HmTheme {
    val colors: HmColors @Composable get() = LocalColors.current
    val dark: Boolean @Composable get() = LocalDark.current
    val typography: HmTypography @Composable get() = LocalTypography.current
}

@Composable
fun HmTheme(
    dark: Boolean = isSystemInDarkTheme(),
    colors: HmColors = if (dark) hmDarkColors() else hmLightColors(),
    typography: HmTypography = defaultHmTypography(),
    icons: HmIconSet = LocalHmIcons.current,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalColors provides colors,
        LocalDark provides dark,
        LocalTypography provides typography,
        LocalHmIcons provides icons,
        LocalOverscrollFactory provides HmOverscroll.Factory,
        LocalIndication provides HmIndication(dark),
    ) {
        HmOverlayRoot(content)
    }
}

@Composable
fun HmText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = HmTheme.typography.body,
    color: Color = HmTheme.colors.text,
    maxLines: Int = Int.MAX_VALUE,
) {
    BasicText(
        text = text,
        modifier = modifier,
        style = HmTheme.typography.applyTo(style.copy(color = color)),
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
    )
}
