package io.github.glw907.semaphone.design.lines

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.design.colors
import io.github.glw907.semaphone.design.frames.saidAs
import io.github.glw907.semaphone.design.ink.InkText
import io.github.glw907.semaphone.design.sizes

/**
 * The last line of an entry: its [first] words in the color of their [tone], then its [last] ones
 * in lighter gray. Either can be missing. When the two are too long for the line, [shortened] says
 * what leaves, and a screen reader still says all of it.
 *
 * @param space the space between the two, as part of the size of the words.
 */
@Composable
internal fun SmallLine(first: String?, last: String?, tone: Tone, space: Float = WORD_SPACE) {
    val style = sizes.small
    val firstStyle = if (tone == Tone.Plain) style else style.copy(fontWeight = FontWeight.Medium)
    val gap = with(LocalDensity.current) { (style.fontSize * space).toDp() }
    val gapPx = with(LocalDensity.current) { gap.roundToPx() }
    val measurer = rememberTextMeasurer()
    BoxWithConstraints {
        val widest = constraints.maxWidth
        val shown =
            remember(first, last, style, firstStyle, gapPx, widest, measurer) {
                fun width(words: String, style: TextStyle) =
                    measurer.measure(words, style, softWrap = false).size.width
                shortened(SmallWords(first, last)) { words ->
                    val widths =
                        listOfNotNull(
                            words.first?.let { width(it, firstStyle) },
                            words.last?.let { width(it, style) }
                        )
                    widths.sum() + gapPx * (widths.size - 1) <= widest
                }
            }
        Row {
            if (first != null) {
                InkText(shown.first.orEmpty(), firstStyle, Modifier.saidAs(first), tone.color())
            }
            if (last != null) {
                val start = if (first == null) 0.dp else gap
                InkText(
                    shown.last.orEmpty(),
                    style,
                    Modifier.padding(start = start).saidAs(last),
                    colors.faintText
                )
            }
        }
    }
}

/** From letter to letter across a space, which the typeface makes 0.34 to 0.44 wide. */
private const val WORD_SPACE = 0.4f
