package io.github.glw907.semaphone.design.ink

import android.graphics.Typeface
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.TimeStyle
import io.github.glw907.semaphone.design.colors
import io.github.glw907.semaphone.design.sizes
import kotlin.math.ceil

/** The side of its place that the ink of an [InkText] meets. */
internal enum class InkEdge {
    /** Each line starts at the left. */
    Left,

    /** Each line ends at the right. */
    Right,

    /** The longest line ends at the right, and the others start level with it. */
    LongestRight
}

/**
 * Text placed by the visible edge of its letters. A typeface leaves a different space before a "W"
 * than before a "B", so words set plainly don't line up. Here the ink of each line starts at the
 * left of its place, or ends at the right of it.
 *
 * ```
 * InkText("Kindergarten open house", sizes.name, Modifier.weight(1f), maxLines = 2)
 * InkText("Weekdays", sizes.small, color = colors.secondText, edge = InkEdge.Right)
 * ```
 *
 * A parent places it by its baselines, as it does any other text. In the serif, a colon between two
 * digits is raised to their middle.
 *
 * @param maxLines how many lines it can wrap onto. Anything longer ends in three dots.
 */
@Composable
internal fun InkText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: Color = colors.mainText,
    edge: InkEdge = InkEdge.Left,
    maxLines: Int = 1
) {
    val typeface = typefaceOf(style)
    val isSerif = style.fontFamily == TimeStyle.fontFamily
    val shown =
        remember(text, typeface, isSerif) {
            if (isSerif && ':' in text) raiseColons(text, typeface) else AnnotatedString(text)
        }
    // BasicText sets this while it is measured, which is before the layout and the drawing read it.
    var lines by remember { mutableStateOf(emptyList<LineInk>()) }
    BasicText(
        shown,
        modifier
            .drawWithContent {
                val widest = lines.maxOfOrNull { it.right - it.left } ?: 0f
                lines.forEachIndexed { index, line ->
                    val shift =
                        when (edge) {
                            InkEdge.Left -> -line.left
                            InkEdge.Right -> size.width - line.right
                            InkEdge.LongestRight -> size.width - widest - line.left
                        }
                    // Each line's strip starts where the ink of the line above it ends.
                    clipRect(
                        left = -size.width,
                        top = if (index == 0) -size.height else lines[index - 1].bottom,
                        right = 2 * size.width,
                        bottom = if (index == lines.lastIndex) 2 * size.height else line.bottom
                    ) {
                        translate(left = shift) { this@drawWithContent.drawContent() }
                    }
                }
            }.layout { measurable, constraints ->
                val content = measurable.measure(constraints)
                val widest = lines.maxOfOrNull { ceil(it.right - it.left).toInt() } ?: 0
                layout(constraints.constrainWidth(widest), content.height) { content.place(0, 0) }
            },
        style = style.copy(color = color),
        onTextLayout = { lines = inkOfLines(it, typeface, isSerif) },
        overflow = TextOverflow.Ellipsis,
        maxLines = maxLines
    )
}

/** Where one line's ink starts, ends, and stops below, in pixels from the text's corner. */
private class LineInk(val left: Float, val right: Float, val bottom: Float)

private fun inkOfLines(
    result: TextLayoutResult,
    typeface: Typeface,
    isSerif: Boolean
): List<LineInk> {
    val style = result.layoutInput.style
    val density = result.layoutInput.density
    val size = with(density) { style.fontSize.toPx() }
    return List(result.lineCount) { line ->
        val words =
            result.layoutInput.text.substring(
                result.getLineStart(line),
                result.getLineEnd(line, visibleEnd = true)
            ) + if (result.isLineEllipsized(line)) "…" else ""
        val ink = inkOf(words, typeface)
        // A round letter as large as a title reaches a little past the margin.
        val isRoundTitle = isSerif && style.fontSize > 40.sp && words.firstOrNull() in RoundLetters
        val overhang = if (isRoundTitle) with(density) { RoundOverhang.toPx() } else 0f
        LineInk(
            left = result.getLineLeft(line) + ink.left * size + overhang,
            right = result.getLineRight(line) - ink.right * size,
            // In a large name set close, the foot of a "p" reaches below the line's own height.
            bottom = maxOf(
                result.getLineBottom(line),
                ceil(result.getLineBaseline(line) + ink.foot * size)
            )
        )
    }
}

private val RoundLetters = "CGOQS".toSet()
private val RoundOverhang = 0.4.dp

private val ColonInATime = Regex("(?<=\\d):(?=\\d)")

/** The same words, with each colon between two digits raised to their middle. */
private fun raiseColons(text: String, typeface: Typeface) = buildAnnotatedString {
    append(text)
    // Compose counts the shift in ascents of the typeface, and the rise is a share of the size.
    val raised = SpanStyle(baselineShift = BaselineShift(COLON_RISE / ascentOf(typeface)))
    for (colon in ColonInATime.findAll(text)) {
        addStyle(raised, colon.range.first, colon.range.last + 1)
    }
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun InkTextPreview() = PreviewPage(dark = false) {
    InkText("Kindergarten open house and ice cream social", sizes.name, maxLines = 2)
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun InkTextNightPreview() = PreviewPage(dark = true, larger = true) {
    InkText("Weekdays", sizes.small, color = colors.secondText, edge = InkEdge.Right)
}
