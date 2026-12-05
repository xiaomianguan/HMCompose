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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** A whole-star rating. Leave [onRatingChange] null to display a read-only rating. */
@Composable
fun HmRating(
    rating: Int,
    starDescription: (Int) -> String,
    modifier: Modifier = Modifier,
    stars: Int = 5,
    onRatingChange: ((Int) -> Unit)? = null,
) {
    require(stars > 0) { "A rating needs at least one star" }
    val selected = rating.coerceIn(0, stars)
    val colors = HmTheme.colors
    val active = if (HmTheme.dark) Color(0xFFD1A738) else Color(0xFFF7CE00)
    Row(modifier.selectableGroup()) {
        for (star in 1..stars) {
            val action = if (onRatingChange == null) Modifier else Modifier.selectable(
                selected = star == selected,
                role = Role.RadioButton,
                onClick = { onRatingChange(star) },
            )
            Box(
                Modifier.size(width = 28.dp, height = 48.dp).then(action)
                    .semantics { contentDescription = starDescription(star) },
                contentAlignment = Alignment.Center,
            ) {
                Canvas(Modifier.size(28.dp)) {
                    val shape = Path()
                    val radius = size.minDimension / 2f
                    for (point in 0 until 10) {
                        val angle = (point * PI / 5 - PI / 2)
                        val length = radius * if (point % 2 == 0) 1f else 0.46f
                        val x = center.x + cos(angle).toFloat() * length
                        val y = center.y + sin(angle).toFloat() * length
                        if (point == 0) shape.moveTo(x, y) else shape.lineTo(x, y)
                    }
                    shape.close()
                    drawPath(shape, if (star <= selected) active else colors.track)
                }
            }
        }
    }
}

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
