package io.github.glw907.semaphone.design.frames

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.colors
import io.github.glw907.semaphone.design.sizes

/**
 * The thin arrow beside a title or on a line, for something a tap opens. With Larger text it is
 * drawn a fifth larger about its middle, and takes the same place. A screen reader passes it by, so
 * the line it is on says what it means.
 *
 * ```
 * OpensArrow(Modifier.align(Alignment.CenterEnd))
 * ```
 */
@Composable
internal fun OpensArrow(modifier: Modifier = Modifier) {
    ThinArrow(8.dp, 14.dp, Offset(0f, 0f), Offset(1f, 0.5f), Offset(0f, 1f), modifier)
}

/**
 * The thin arrow at an end of a list that has more past it, above when [up] and below when not. It
 * grows as [OpensArrow] does, and a screen reader passes it by.
 *
 * ```
 * MoreArrow(up = false, Modifier.align(Alignment.BottomEnd))
 * ```
 */
@Composable
internal fun MoreArrow(up: Boolean, modifier: Modifier = Modifier) {
    val point = if (up) 0f else 1f
    val ends = 1f - point
    ThinArrow(14.dp, 8.dp, Offset(0f, ends), Offset(0.5f, point), Offset(1f, ends), modifier)
}

/** A line through three places, each given as parts of the width and height. */
@Composable
private fun ThinArrow(
    width: Dp,
    height: Dp,
    start: Offset,
    point: Offset,
    end: Offset,
    modifier: Modifier = Modifier
) {
    val color = colors.arrow
    val growth = sizes.small.fontSize.value / NORMAL_SMALL
    Canvas(modifier.size(width, height)) {
        val inset = Inset.toPx()

        fun place(part: Offset) = Offset(
            inset + part.x * (size.width - 2 * inset),
            inset + part.y * (size.height - 2 * inset)
        )
        val path =
            Path().apply {
                moveTo(place(start).x, place(start).y)
                lineTo(place(point).x, place(point).y)
                lineTo(place(end).x, place(end).y)
            }
        scale(growth) { drawPath(path, color, style = Stroke(Thickness.toPx())) }
    }
}

/** From the arrow's place in to the middle of its stroke. */
private val Inset = 1.dp
private val Thickness = 1.6.dp

/** The size of small text that the arrow's measures go with. */
private const val NORMAL_SMALL = 20f

@Composable
private fun EachArrow() = Row {
    OpensArrow()
    MoreArrow(up = true)
    MoreArrow(up = false)
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun SmallArrowPreview() = PreviewPage(dark = false) { EachArrow() }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun SmallArrowNightPreview() = PreviewPage(dark = true, larger = true) { EachArrow() }
