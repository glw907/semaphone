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
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.colors
import io.github.glw907.semaphone.design.sizes

/** What a [SmallArrow] says. [Opens] is beside a title or on a line. The others end a list. */
internal enum class ArrowKind(val size: DpSize) {
    Opens(DpSize(8.dp, 14.dp)),
    MoreAbove(DpSize(14.dp, 8.dp)),
    MoreBelow(DpSize(14.dp, 8.dp))
}

/**
 * A thin arrow for the right margin. With Larger text it is drawn a fifth larger about its middle,
 * and takes the same place. A screen reader passes it by, so the line it is on says what it means.
 *
 * ```
 * SmallArrow(ArrowKind.MoreBelow, Modifier.align(Alignment.BottomEnd))
 * ```
 */
@Composable
internal fun SmallArrow(kind: ArrowKind, modifier: Modifier = Modifier) {
    val color = colors.arrow
    val growth = sizes.small.fontSize.value / NORMAL_SMALL
    Canvas(modifier.size(kind.size)) {
        val inset = Inset.toPx()
        val right = size.width - inset
        val bottom = size.height - inset
        val (start, point, end) =
            when (kind) {
                ArrowKind.Opens ->
                    Triple(Offset(inset, inset), Offset(right, center.y), Offset(inset, bottom))

                ArrowKind.MoreAbove ->
                    Triple(Offset(inset, bottom), Offset(center.x, inset), Offset(right, bottom))

                ArrowKind.MoreBelow ->
                    Triple(Offset(inset, inset), Offset(center.x, bottom), Offset(right, inset))
            }
        val path =
            Path().apply {
                moveTo(start.x, start.y)
                lineTo(point.x, point.y)
                lineTo(end.x, end.y)
            }
        scale(growth) { drawPath(path, color, style = Stroke(Thickness.toPx())) }
    }
}

/** From the arrow's place in to the middle of its stroke. */
private val Inset = 1.dp
private val Thickness: Dp = 1.6.dp

/** The size of small text that the arrow's measures go with. */
private const val NORMAL_SMALL = 20f

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun SmallArrowPreview() = PreviewPage(dark = false) {
    Row { for (kind in ArrowKind.entries) SmallArrow(kind) }
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun SmallArrowNightPreview() = PreviewPage(dark = true, larger = true) {
    Row { for (kind in ArrowKind.entries) SmallArrow(kind) }
}
