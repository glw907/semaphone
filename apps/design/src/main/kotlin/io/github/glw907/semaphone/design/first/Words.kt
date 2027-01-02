package io.github.glw907.semaphone.design.first

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import io.github.glw907.semaphone.design.frames.cutAtWord
import io.github.glw907.semaphone.design.ink.InkEdge
import io.github.glw907.semaphone.design.ink.InkText

/**
 * One line of words by their ink, with [end] after them. When both are too long for the place,
 * [words] is cut at a whole word, and [end] still shows.
 */
@Composable
internal fun CutWords(
    words: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    end: String = "",
    edge: InkEdge = InkEdge.Left
) {
    val measurer = rememberTextMeasurer()
    BoxWithConstraints(modifier) {
        val widest = constraints.maxWidth
        val shown =
            remember(words, end, style, widest, measurer) {
                fun fits(line: String) =
                    measurer.measure(line, style, softWrap = false).size.width <= widest

                fun withEnd(name: String) = withEnd(name, end)
                val whole = withEnd(words)
                if (fits(whole)) {
                    whole
                } else {
                    // Nothing past the first line can fit, and a message can be hundreds of words.
                    val wrapped =
                        measurer.measure(whole, style, constraints = Constraints(maxWidth = widest))
                    withEnd(cutAtWord(words, last = wrapped.getLineEnd(0)) { fits(withEnd(it)) })
                }
            }
        InkText(shown, style, edge = edge)
    }
}

internal fun withEnd(words: String, end: String) = if (end.isEmpty()) words else "$words $end"
