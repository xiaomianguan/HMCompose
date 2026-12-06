package hmcompose

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * ArkUI `Rating` with whole-star steps, drawn with the system star (`ohos_rate_star_big_*`): 28vp stars,
 * `rating_icon_active_color` #F7CE00 (dark #D1A738) and an inactive #19000000 (dark #19FFFFFF).
 * [indicator] gives the read-only mini rating (`ohos_rate_star_small_*`, 12vp stars). Leave
 * [onRatingChange] null to display a read-only rating.
 */
@Composable
fun HmRating(
    rating: Int,
    starDescription: (Int) -> String,
    modifier: Modifier = Modifier,
    stars: Int = 5,
    indicator: Boolean = false,
    onRatingChange: ((Int) -> Unit)? = null,
) {
    require(stars > 0) { "A rating needs at least one star" }
    val selected = rating.coerceIn(0, stars)
    val dark = HmTheme.dark
    val active = if (dark) Color(0xFFD1A738) else Color(0xFFF7CE00)
    val inactive = if (dark) Color(0x19FFFFFF) else Color(0x19000000)
    val starSize = if (indicator) 12.dp else 28.dp
    val path = remember(indicator) { if (indicator) SmallStar else BigStar }
    val viewport = if (indicator) 24f else 28f
    Row(modifier.selectableGroup()) {
        for (star in 1..stars) {
            val interaction = remember { MutableInteractionSource() }
            val pressed by interaction.collectIsPressedAsState()
            // Measured on HarmonyOS 7: the pressed star gets a 4vp-rounded highlight (`rating_container_press_color`,
            // reaching ≈3–5% here) that eases in and out over ≈250ms.
            val highlight by animateFloatAsState(if (pressed) 1f else 0f, tween(250))
            val pressColor = if (dark) Color(0x26FFFFFF) else Color(0x19000000)
            val action = if (onRatingChange == null || indicator) Modifier else Modifier.selectable(
                selected = star == selected,
                interactionSource = interaction,
                indication = null,
                role = Role.RadioButton,
                onClick = { onRatingChange(star) },
            ).drawBehind {
                if (highlight > 0f) drawRoundRect(pressColor.copy(alpha = pressColor.alpha * highlight * 0.35f), cornerRadius = CornerRadius(4.dp.toPx()))
            }
            Canvas(
                Modifier.size(starSize).then(action).semantics { contentDescription = starDescription(star) },
            ) {
                // HarmonyOS 7 draws the big star 2.6% larger and the mini star 9% smaller than their
                // viewports (measured by ink area); both stay centered in the cell.
                val k = if (indicator) 0.91f else 1.026f
                scale(size.width / viewport * k, size.height / viewport * k, pivot = center) {
                    translate((size.width - viewport) / 2, (size.height - viewport) / 2) {
                        drawPath(path, if (star <= selected) active else inactive)
                    }
                }
            }
        }
    }
}

private val BigStar = PathParser().parsePathString(
    "M14.9381029,4.14569719 L17.2550423,10.4357403 L23.5431449,10.4357403 C24.0954297,10.4357403 24.5431449,10.8834556 24.5431449,11.4357403 " +
        "C24.5431449,11.7496567 24.3957374,12.0453546 24.1450551,12.2343041 L19.02815,16.0911247 L20.9542146,22.1918855 " +
        "C21.1204863,22.7185468 20.8283328,23.28028 20.3016714,23.4465517 C20.0056866,23.5399968 19.6830902,23.4907046 19.4285159,23.3131351 " +
        "L14.0203177,19.5408321 L8.85135237,23.3898732 C8.40838845,23.7197238 7.78189851,23.6280273 7.45204791,23.1850634 " +
        "C7.26445802,22.9331446 7.20612765,22.607727 7.29453801,22.3063358 L9.11276587,16.1079912 L3.86393395,12.240825 " +
        "C3.41929795,11.9132319 3.32441595,11.2872165 3.65200909,10.8425805 C3.84049047,10.5867582 4.13933564,10.4357403 4.4570938,10.4357403 " +
        "L10.7474867,10.4357403 L13.061226,4.14609828 C13.2519,3.62777225 13.8266581,3.36215781 14.3449841,3.55283182 " +
        "C14.6200076,3.65400335 14.8368138,3.87071694 14.9381029,4.14569719 Z",
).toPath()

/** The small star is the same outline in a 24-unit viewport (shifted by 2). */
private val SmallStar = Path().apply { addPath(BigStar, Offset(-2f, -2f)) }

@Composable
fun HmSwiper(
    state: PagerState,
    pageDescription: (Int) -> String,
    modifier: Modifier = Modifier,
    page: @Composable BoxScope.(Int) -> Unit,
) {
    val colors = HmTheme.colors
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Box(modifier.clipToBounds()) {
        HorizontalPager(state = state) { index ->
            Box(Modifier.fillMaxWidth().semantics { contentDescription = pageDescription(index) }) {
                page(index)
            }
        }
        if (state.pageCount > 1) {
            Canvas(Modifier.align(Alignment.BottomCenter).size(width = (state.pageCount * 15).dp, height = 24.dp)) {
                val spacing = 15.dp.toPx()
                for (index in 0 until state.pageCount) {
                    val offset = (index + 0.5f) * spacing
                    val x = if (rtl) size.width - offset else offset
                    if (index == state.currentPage) {
                        drawRoundRect(colors.brand, Offset(x - 6.dp.toPx(), center.y - 3.dp.toPx()),
                            Size(12.dp.toPx(), 6.dp.toPx()), CornerRadius(3.dp.toPx()),
                        )
                    } else {
                        drawCircle(colors.track, 3.dp.toPx(), center.copy(x = x))
                    }
                }
            }
        }
    }
}

@Composable
fun HmStepper(
    step: Int,
    steps: Int,
    backLabel: String,
    nextLabel: String,
    onStepChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (Int) -> Unit,
) {
    require(steps > 0 && step in 0 until steps) { "Step must be within the step count" }
    Column(modifier.fillMaxWidth()) {
        content(step)
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HmButton(backLabel, { onStepChange(step - 1) }, enabled = step > 0, style = HmButtonStyle.Text)
            HmButton(nextLabel, { onStepChange(step + 1) }, enabled = step < steps - 1, style = HmButtonStyle.Text)
        }
    }
}
