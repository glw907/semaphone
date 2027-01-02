package io.github.glw907.semaphone.design.ink

import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.LastBaseline
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import kotlin.math.roundToInt

/** The colon's rise, as a share of the text's size. It brings the colon level with digits. */
internal const val COLON_RISE = 0.131f

/**
 * One line of [text] with each character put in its own place. Its colons are raised. The
 * characters are drawn, because a child of a layout can only be placed on a whole pixel.
 *
 * @param spoken what a screen reader says for it.
 * @param lefts where each character's own space starts, as a share of the text's size.
 * @param width the whole width, as a share of the text's size.
 */
@Composable
internal fun PlacedText(
    text: String,
    spoken: String,
    style: TextStyle,
    lefts: List<Float>,
    width: Float,
    modifier: Modifier = Modifier
) {
    // Room for the ten digits, a colon, and the empty line, so a new second measures nothing again.
    val measurer = rememberTextMeasurer(cacheSize = 12)
    // An empty text keeps the height of its line.
    val line = remember(measurer, style) { measurer.measure("", style) }
    val characters =
        remember(measurer, text, style) { text.map { measurer.measure(it.toString(), style) } }
    Spacer(
        modifier
            .clearAndSetSemantics { contentDescription = spoken }
            .drawBehind {
                val size = style.fontSize.toPx()
                val top = (this.size.height - line.size.height) / 2
                characters.forEachIndexed { index, character ->
                    val rise = if (text[index] == ':') COLON_RISE * size else 0f
                    drawText(character, topLeft = Offset(lefts[index] * size, top - rise))
                }
            }.layout { measurable, constraints ->
                val height = constraints.constrainHeight(line.size.height)
                // In a place shorter than the line, the line spills over evenly, above and below.
                val top = (height - line.size.height) / 2
                val baseline = top + line.firstBaseline.roundToInt()
                layout(
                    constraints.constrainWidth((width * style.fontSize.toPx()).roundToInt()),
                    height,
                    // A parent places the line by its baseline, as it does any other text.
                    mapOf<AlignmentLine, Int>(FirstBaseline to baseline, LastBaseline to baseline)
                ) { measurable.measure(constraints).place(0, 0) }
            }
    )
}
