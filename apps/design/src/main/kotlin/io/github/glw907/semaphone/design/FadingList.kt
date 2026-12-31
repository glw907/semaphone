package io.github.glw907.semaphone.design

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp

/**
 * A list that scrolls, and fades over [ListFade] at an end only when more lies past it.
 *
 * It draws every line at once, for lists of a few dozen names. That is what lets it know how much
 * lies past each end.
 *
 * @param spaceAbove the room over the first line, which the others fade out in as they pass.
 * @param scrolls false while something else has the finger.
 */
@Composable
fun FadingList(
    scroll: ScrollState,
    spaceAbove: Dp,
    modifier: Modifier = Modifier,
    scrolls: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier
            .fillMaxWidth()
            .fadeEnds(scroll)
            .verticalScroll(scroll, enabled = scrolls)
            .padding(top = spaceAbove),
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
            if (fades.top > 0f) {
                drawRect(
                    Brush.verticalGradient(listOf(Color.Transparent, Color.Black), 0f, fades.top),
                    size = Size(size.width, fades.top),
                    blendMode = BlendMode.DstIn
                )
            }
            if (fades.bottom > 0f) {
                val start = size.height - fades.bottom
                drawRect(
                    Brush.verticalGradient(
                        listOf(Color.Black, Color.Transparent),
                        start,
                        size.height
                    ),
                    Offset(0f, start),
                    Size(size.width, fades.bottom),
                    blendMode = BlendMode.DstIn
                )
            }
        }
