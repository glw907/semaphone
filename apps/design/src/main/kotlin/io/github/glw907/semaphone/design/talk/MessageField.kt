package io.github.glw907.semaphone.design.talk

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.design.PageMargin
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.colors
import io.github.glw907.semaphone.design.frames.Corner
import io.github.glw907.semaphone.design.frames.Corners
import io.github.glw907.semaphone.design.frames.cornersHeight
import io.github.glw907.semaphone.design.frames.lineDp
import io.github.glw907.semaphone.design.keyboardHeight
import io.github.glw907.semaphone.design.reading.TypedWords
import io.github.glw907.semaphone.design.sizes

/**
 * The field to write a message in, for the foot of a page, and "Send" beside it once there is
 * something to send. It grows up to four lines, then scrolls inside itself.
 *
 * ```
 * MessageField(text, onType = { text = it }, onSend = ::send, ghost = "Write")
 * ```
 */
@Composable
internal fun MessageField(
    text: String,
    onType: (String) -> Unit,
    onSend: () -> Unit,
    modifier: Modifier = Modifier,
    ghost: String? = null
) {
    val hasWords = text.isNotBlank()
    val isBesideSend = hasWords || keyboardHeight > 0.dp
    val lineUnder = colors.arrow
    val line = sizes.reading.lineDp
    val lowest = (OneLine - line).coerceAtLeast(UnderLine)
    Box(modifier.fillMaxWidth()) {
        Corners(
            yes = if (hasWords) Corner("Send", onSend) else null,
            no = null,
            Modifier.align(Alignment.BottomCenter)
        )
        // It is over the corner words, so that a tap on the field is never one on "Send".
        TypedWords(
            text,
            onType,
            PaddingValues(start = PageMargin, top = SpaceOverWords, bottom = lowest),
            Modifier
                .padding(
                    end = if (isBesideSend) SendWidth else PageMargin,
                    bottom = cornersHeight - SpaceOverWords - line - lowest
                ).fillMaxWidth()
                .drawBehind {
                    val thickness = UnderLine.toPx()
                    val y = size.height - thickness / 2
                    val start = Offset(PageMargin.toPx(), y)
                    drawLine(lineUnder, start, Offset(size.width, y), thickness)
                },
            TextFieldLineLimits.MultiLine(maxHeightInLines = MOST_LINES),
            ghost
        )
    }
}

private const val MOST_LINES = 4

/** It can be tapped, and it keeps the words of the last turn off the field's. */
private val SpaceOverWords = 10.dp

/** From the top of one line of words to the foot of the line under them. */
private val OneLine = 40.dp
private val UnderLine = 1.dp

/** What "Send" takes of the page, with the space beside it. */
private val SendWidth = 129.dp

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun MessageFieldPreview() = PreviewPage(dark = false) {
    MessageField("", onType = {}, onSend = {}, ghost = "Write")
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun MessageFieldNightPreview() = PreviewPage(dark = true, larger = true) {
    MessageField("The long one is at the cabin, and", onType = {}, onSend = {})
}
