package io.github.glw907.semaphone.design.frames

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.glw907.semaphone.design.PageMargin
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.TitleStyle
import io.github.glw907.semaphone.design.ink.InkText

/**
 * A page's title, with its first letter's ink on the margin. One too long for its line is set
 * smaller, then wraps onto as many as three lines, then ends in three dots. It keeps its size with
 * Larger text.
 *
 * ```
 * Title("Anna", onOpen = { stack.add(Person("Anna")) })
 * ```
 *
 * A [PlainPage] places its own title, so a screen seldom calls this.
 *
 * @param text the title. A line break in it is kept, as in `"Unblock\n(907) 555-0187?"`.
 * @param onOpen opens the page that the title names. The title then has an arrow in the margin, and
 * its whole line can be tapped.
 */
@Composable
fun Title(text: String, modifier: Modifier = Modifier, onOpen: (() -> Unit)? = null) {
    val heading = modifier.semantics(mergeDescendants = true) { heading() }
    // The same for both, so that the words don't move when a title gets an arrow.
    val line = Modifier.padding(top = SpaceOverTitle, bottom = SpaceUnderTitle)
    if (onOpen == null) {
        Box(heading.fillMaxWidth().padding(horizontal = PageMargin).then(line)) { TitleWords(text) }
    } else {
        TapRow(onOpen, heading, action = "open") {
            Box(Modifier.weight(1f).then(line)) {
                TitleWords(text)
                SmallArrow(
                    ArrowKind.Opens,
                    Modifier.align(Alignment.CenterEnd).offset(ArrowPastMargin, ArrowBelowMiddle)
                )
            }
        }
    }
}

@Composable
private fun TitleWords(text: String) {
    val measurer = rememberTextMeasurer(cacheSize = 0)
    BoxWithConstraints {
        val width = constraints.maxWidth
        val isOneLine =
            remember(measurer, text, width) { measurer.lay(text, LargeTitle, width).lineCount == 1 }
        if (isOneLine) {
            InkText(text, LargeTitle)
        } else {
            val shown = remember(measurer, text, width) { cutToFit(text, measurer, width) }
            InkText(
                shown,
                SmallTitle,
                // A screen reader says the whole title, even when the page can't show it.
                Modifier
                    .clearAndSetSemantics { this.text = AnnotatedString(text) }
                    .padding(top = SmallTitleDrop),
                maxLines = MOST_LINES
            )
        }
    }
}

private fun TextMeasurer.lay(text: String, style: TextStyle, width: Int) =
    measure(text, style, constraints = Constraints(maxWidth = width))

/**
 * The [text], or as many of its whole words as fit with three dots after them. The serif has a "…",
 * but draws it at the middle of the line, as Japanese does.
 */
private fun cutToFit(text: String, measurer: TextMeasurer, width: Int): String {
    val whole = measurer.lay(text, SmallTitle, width)
    if (whole.lineCount <= MOST_LINES) return text
    // Nothing past the last line can fit, and a title can be as long as an email's subject.
    val ends = (0..whole.getLineEnd(MOST_LINES - 1)).reversed()
    return (ends.filter { text[it].isWhitespace() } + ends)
        .asSequence()
        .map { end -> text.take(end).trimEnd { !it.isLetterOrDigit() } + "..." }
        .first { measurer.lay(it, SmallTitle, width).lineCount <= MOST_LINES }
}

/**
 * Words in the serif on lines of [line], which can be lower than the typeface is tall. Compose then
 * makes the first and last lines too tall, unless it trims them. On a higher line, trimming would
 * take away the space above and below.
 */
internal fun serif(size: TextUnit, line: TextUnit): TextStyle {
    val isLow = line.value < size.value * SERIF_HEIGHT
    return TitleStyle.copy(
        fontSize = size,
        lineHeight = line,
        lineHeightStyle =
            LineHeightStyle(
                LineHeightStyle.Alignment.Center,
                if (isLow) LineHeightStyle.Trim.Both else LineHeightStyle.Trim.None,
                LineHeightStyle.Mode.Tight
            )
    )
}

/** From the top of the serif's tallest letters to the foot of its lowest, as part of its size. */
private const val SERIF_HEIGHT = 1.448f

private const val MOST_LINES = 3

private val LargeTitle = serif(48.sp, 57.sp)
private val SmallTitle = serif(40.sp, 50.sp)

/** Puts the two sizes of title on one baseline. */
private val SmallTitleDrop = 7.dp

// These make a title of one line 64 high, which is how much of the page opens when it is tapped.
internal val SpaceOverTitle = 4.dp
internal val SpaceUnderTitle = 3.dp

/** From the page's margin out to the far side of the arrow. */
private val ArrowPastMargin = 19.dp

/** Small letters reach lower than the middle of their line, and the arrow is level with them. */
private val ArrowBelowMiddle = 6.5.dp

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun TitlePreview() = PreviewPage(dark = false) { Title("Anna", onOpen = {}) }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun TitleNightPreview() = PreviewPage(dark = true, larger = true) {
    Title("Unblock\n(907) 555-0187?")
}
