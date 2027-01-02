package io.github.glw907.semaphone.design.first

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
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
                fun lay(line: String) = measurer.measure(line, style, softWrap = false)

                fun fits(line: String) = lay(line).size.width <= widest

                fun withEnd(name: String) = withEnd(name, end)
                val whole = lay(withEnd(words))
                if (whole.size.width <= widest) {
                    withEnd(words)
                } else {
                    // Nothing past the edge can fit, and a message can be hundreds of words long.
                    val edgeAt = whole.getOffsetForPosition(Offset(widest.toFloat(), 0f))
                    withEnd(cutAtWord(words, last = edgeAt) { fits(withEnd(it)) })
                }
            }
        InkText(shown, style, edge = edge)
    }
}

internal fun withEnd(words: String, end: String) = if (end.isEmpty()) words else "$words $end"
