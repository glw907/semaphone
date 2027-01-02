package io.github.glw907.semaphone.design.first

import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import io.github.glw907.semaphone.design.colors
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
    color: Color = colors.mainText,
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
                    withEnd(cutAtWord(words, words.length) { fits(withEnd(it)) })
                }
            }
        InkText(shown, style, color = color, edge = edge)
    }
}

internal fun withEnd(words: String, end: String) = if (end.isEmpty()) words else "$words $end"

/** How high [character] stands above its baseline in [typeface], as a share of the text's size. */
internal fun heightOf(character: Char, typeface: Typeface): Float {
    val outline = Path()
    val paint =
        Paint().apply {
            this.typeface = typeface
            textSize = MEASURED_SIZE
        }
    paint.getTextPath(character.toString(), 0, 1, 0f, 0f, outline)
    return -RectF().also { outline.computeBounds(it, true) }.top / MEASURED_SIZE
}

private const val MEASURED_SIZE = 1000f
