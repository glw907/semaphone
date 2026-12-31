package io.github.glw907.semaphone.design

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp

/**
 * A list that scrolls below a page's title, from [top] down to the end of the space it is
 * given. It fades over [ListFade] at an end only when more lies past it.
 *
 * It draws every line at once, for lists of a few dozen names. That is what lets it know how much
 * lies past each end.
 *
 * @param scrolls false while something else has the finger.
 */
@Composable
fun FadingList(
    scroll: ScrollState,
    modifier: Modifier = Modifier,
    scrolls: Boolean = true,
    top: Dp = ListTop,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier
            .padding(top = ListCutTop)
            .fillMaxSize()
            .fadeEnds(scroll)
            .verticalScroll(scroll, enabled = scrolls)
            .padding(top = top - ListCutTop),
        content = content
    )
}

/** How much of a list fades at each end, in the unit it was measured in. */
data class EndFades(val top: Float, val bottom: Float)

/**
 * The fades of a list that is [scrolled] down by so much of the [furthest] it can go. An end with
 * nothing past it has none. A fade grows with what lies past its end, up to [longest], so that it
 * never appears all at once.
 */
fun endFades(scrolled: Int, furthest: Int, longest: Float) = EndFades(
    top = minOf(scrolled.toFloat(), longest),
    bottom = minOf((furthest - scrolled).toFloat(), longest)
)

private fun Modifier.fadeEnds(scroll: ScrollState) =
    // In a layer of its own, so that the fade removes the list and not the page behind it.
    graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        .drawWithContent {
            drawContent()
            val fades = endFades(scroll.value, scroll.maxValue, ListFade.toPx())
            fade(from = 0f, to = fades.top)
            fade(from = size.height, to = size.height - fades.bottom)
        }

/** Thins out what is drawn, from nothing at the height [from] to all of it at [to] and past it. */
private fun DrawScope.fade(from: Float, to: Float) {
    if (from == to) return
    drawRect(
        Brush.verticalGradient(listOf(Color.Transparent, Color.Black), from, to),
        blendMode = BlendMode.DstIn
    )
}
