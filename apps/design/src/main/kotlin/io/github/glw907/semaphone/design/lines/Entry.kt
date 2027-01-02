package io.github.glw907.semaphone.design.lines

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import io.github.glw907.semaphone.design.frames.lineDp
import io.github.glw907.semaphone.design.ink.InkText
import io.github.glw907.semaphone.design.sizes
import kotlin.math.roundToInt

/**
 * A name on one line or two, with the lines of [under] close below it. The name's first line is as
 * far from the top as it is in an entry with nothing under it. So a page's first name is at one
 * height whatever the page lists, and there is a little more space at the top than at the foot.
 *
 * @param height how high it is with a name on one line. It is rounded down, as `OneLine` is.
 * @param lines how high each line of [under] is.
 */
@Composable
internal fun NameOver(
    name: String,
    height: Dp,
    lines: List<Dp>,
    modifier: Modifier = Modifier,
    style: TextStyle = sizes.name,
    under: @Composable () -> Unit
) {
    val line = style.lineDp
    val top = (sizes.oneRow - line) / 2
    Layout(
        content = {
            InkText(name, style, maxLines = 2)
            under()
        },
        modifier = modifier.fillMaxWidth()
    ) { measurables, constraints ->
        val rows = measurables.map { it.measure(constraints.copy(minWidth = 0, minHeight = 0)) }
        val nameLines = (rows.first().height / line.toPx()).roundToInt()
        val full = height + line * (nameLines - 1)
        layout(constraints.maxWidth, full.toPx().toInt()) {
            // A text rounds its height up and its letters down the page. So each row is centered
            // where its lines belong, then rounded up the page.
            rows.zip(listOf(line * nameLines) + lines).fold(top) { y, (row, high) ->
                row.place(0, ((y + high / 2).toPx() - row.height / 2f).toInt())
                y + high
            }
        }
    }
}
