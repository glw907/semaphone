package io.github.glw907.semaphone.design.choices

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.design.PageMargin
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.colors
import io.github.glw907.semaphone.design.frames.tappable
import io.github.glw907.semaphone.design.pressTint
import io.github.glw907.semaphone.design.sizes

/**
 * A network nearby, with the strength of its signal. It opens the page that joins it.
 *
 * ```
 * BarsLine("Library", bars = 2, onTap = openLibrary)
 * ```
 *
 * @param bars the strength, from 1 to 4.
 */
@Composable
fun BarsLine(name: String, bars: Int, onTap: () -> Unit, modifier: Modifier = Modifier) {
    val shown = bars.coerceIn(1, MOST_BARS)
    Line(
        name,
        modifier
            .semantics { stateDescription = "$shown of $MOST_BARS bars" }
            .tappable(colors.pressTint, onTap, action = "open"),
        opens = true,
        end = { Bars(shown, Modifier.alignByBaseline()) }
    )
}

/** They stand on the line of writing, as the letters of the name do. */
@Composable
private fun Bars(count: Int, modifier: Modifier = Modifier) {
    val color = colors.secondText
    Canvas(
        modifier
            .layout { measurable, constraints ->
                val bars = measurable.measure(constraints)
                layout(bars.width, bars.height, mapOf(FirstBaseline to bars.height)) {
                    bars.place(0, 0)
                }
            }.padding(start = SpaceBeforeRight, end = PageMargin)
            .size(BarStep * (MOST_BARS - 1) + BarWidth, Highest)
    ) {
        repeat(MOST_BARS) { bar ->
            val height = (Rise * (bar + 1)).toPx()
            drawRect(
                color,
                Offset((BarStep * bar).toPx(), size.height - height),
                Size(BarWidth.toPx(), height),
                alpha = if (bar < count) 1f else MISSING
            )
        }
    }
}

private const val MOST_BARS = 4

/** How strongly the bars that the signal doesn't reach are drawn. */
private const val MISSING = 0.28f

private val BarWidth = 4.dp
private val BarStep = 7.dp
private val Rise = 4.dp
private val Highest = Rise * MOST_BARS

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun BarsLinePreview() = PreviewPage(dark = false) {
    BarsLine("Birch Street Cafe", bars = 3, onTap = {})
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun BarsLineNightPreview() = PreviewPage(dark = true, larger = true) {
    BarsLine("Neighbors", bars = 1, onTap = {})
}
