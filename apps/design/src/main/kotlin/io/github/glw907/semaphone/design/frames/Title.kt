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
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.glw907.semaphone.design.PageMargin
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.ink.InkText
import io.github.glw907.semaphone.design.serif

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
                OpensArrow(
                    Modifier.align(Alignment.CenterEnd).offset(ArrowPastMargin, ArrowBelowMiddle)
                )
            }
        }
    }
}

@Composable
private fun TitleWords(title: String) =
    FittedWords(title, LargeTitle, SmallTitle, MOST_LINES, smallDrop = SmallTitleDrop)

/**
 * Words at the head of a page, in the [large] style when they fit on one line of it. Longer ones
 * are in the [small] style, on as many as [mostLines], and end in three dots when they are longer
 * still.
 *
 * @param smallDrop how much lower the small style's first line starts.
 */
@Composable
internal fun FittedWords(
    words: String,
    large: TextStyle,
    small: TextStyle,
    mostLines: Int,
    modifier: Modifier = Modifier,
    smallDrop: Dp = 0.dp
) {
    val text = words.trim().withLowDots()
    // A screen reader says all the words, even when the page can't show them.
    val said = Modifier.saidAs(words.trim())
    val measurer = rememberTextMeasurer(cacheSize = 0)
    BoxWithConstraints(modifier) {
        val width = constraints.maxWidth
        val isOneLine =
            remember(measurer, text, large, width) {
                measurer.lay(text, large, width).lineCount == 1
            }
        if (isOneLine) {
            InkText(text, large, said)
        } else {
            val shown =
                remember(measurer, text, small, mostLines, width) {
                    measurer.cutToFit(text, small, mostLines, width)
                }
            InkText(shown, small, said.padding(top = smallDrop), maxLines = mostLines)
        }
    }
}

private fun TextMeasurer.lay(text: String, style: TextStyle, width: Int) =
    measure(text, style, constraints = Constraints(maxWidth = width))

/** The [text], or as much of it as fits on [mostLines]. */
private fun TextMeasurer.cutToFit(
    text: String,
    style: TextStyle,
    mostLines: Int,
    width: Int
): String {
    val whole = lay(text, style, width)
    if (whole.lineCount <= mostLines) return text
    // Nothing past the last line can fit, and a title can be as long as an email's subject.
    return cutAtWord(text, last = whole.getLineEnd(mostLines - 1)) {
        lay(it, style, width).lineCount <= mostLines
    }
}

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
