package io.github.glw907.semaphone.design.keys

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.design.PageMargin
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.colors
import io.github.glw907.semaphone.design.frames.Title
import io.github.glw907.semaphone.design.sizes

/**
 * The page for typing a PIN. A line shows where it goes before anyone types, and a dot stands on it
 * for each digit. A screen reader says how many there are. Nothing tells which digits they were.
 *
 * ```
 * PinPage("PIN", pin.length, onKey = { pin += it }, onErase = { pin = pin.dropLast(1) })
 * ```
 *
 * @param typed how many digits are typed.
 * @param onErase takes back the last digit. Undo is lighter when there is none.
 * @param mistake what went wrong, such as "That's not it. Try again."
 */
@Composable
fun PinPage(
    title: String,
    typed: Int,
    onKey: (Char) -> Unit,
    onErase: () -> Unit,
    modifier: Modifier = Modifier,
    mistake: String? = null
) {
    KeysPage(
        keys = { DigitGrid(AllDigits, onKey, onErase.takeIf { typed > 0 }) },
        modifier
    ) {
        Title(title)
        Dots(typed)
        SentenceOverKeys(
            mistake.orEmpty(),
            Modifier.padding(top = SpaceOverSentence),
            mistake = true
        )
    }
}

@Composable
private fun Dots(count: Int, modifier: Modifier = Modifier) {
    val color = colors.mainText
    val lineColor = colors.faintText
    val points = sizes.name.fontSize.value
    val step = DotStep * points
    val dot = Dot * points
    Canvas(
        modifier
            .semantics {
                contentDescription = howManyTyped(count)
                liveRegion = LiveRegionMode.Polite
            }.padding(start = PageMargin, top = SpaceOverDots, end = PageMargin)
            .fillMaxWidth()
            .height(DotsHeight)
    ) {
        drawRect(
            lineColor,
            Offset(0f, LineTop.toPx()),
            Size(size.width, LineThickness.toPx())
        )
        // A PIN too long for the line has smaller dots, so that each digit still adds one.
        val whole = step * (count - 1) + dot
        val scale = (size.width / whole.toPx()).coerceAtMost(1f)
        val radius = dot.toPx() / 2 * scale
        repeat(count) { index ->
            val left = step.toPx() * index * scale
            drawCircle(color, radius, Offset(left + radius, DotsMiddle.toPx()))
        }
    }
}

internal fun howManyTyped(count: Int): String = when (count) {
    0 -> "No digits typed"
    1 -> "1 digit typed"
    else -> "$count digits typed"
}

/** For each point of a name's size. The dots are as large and as far apart as the sans's "●". */
private val Dot = 0.879.dp
private val DotStep = 1.279.dp

private val SpaceOverDots = 4.dp
private val DotsHeight = 88.dp
private val DotsMiddle = 50.5.dp

/** From the top of the dots' space. It is heavier than a typed line, which has a cursor on it. */
private val LineTop = 85.5.dp
private val LineThickness = 2.dp

private val SpaceOverSentence = 10.dp

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun PinPagePreview() = PreviewPage(dark = false) {
    PinPage("PIN", typed = 3, onKey = {}, onErase = {})
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun PinPageNightPreview() = PreviewPage(dark = true, larger = true) {
    PinPage("PIN", typed = 0, onKey = {}, onErase = {}, mistake = "That's not it. Try again.")
}
