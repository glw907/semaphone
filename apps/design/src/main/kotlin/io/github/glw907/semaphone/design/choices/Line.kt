package io.github.glw907.semaphone.design.choices

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.design.PageMargin
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.colors
import io.github.glw907.semaphone.design.frames.OchreText
import io.github.glw907.semaphone.design.frames.OpensArrow
import io.github.glw907.semaphone.design.frames.lineDp
import io.github.glw907.semaphone.design.ink.InkEdge
import io.github.glw907.semaphone.design.ink.InkText
import io.github.glw907.semaphone.design.sizes
import kotlin.math.floor
import kotlin.math.roundToInt

/**
 * What every line of a page of choices shares: its name, what is at its right, its arrow, and the
 * note under it. The [modifier] takes the tap, so that the note can be tapped too, and it joins the
 * line into one item for a screen reader.
 *
 * ```
 * Line("Hearing", modifier.tappable(colors.pressTint, onTap, action = "open"), opens = true)
 * ```
 *
 * @param word the word at the right. A screen reader says it as the line's state.
 * @param isOn the [word] says that this is on, in use, or the one chosen, so it is wisteria.
 * @param status its word or note takes the place of the line's own.
 * @param end what is at the right when there is no word. It brings its own space up to the page's
 * edge.
 */
@Composable
internal fun Line(
    name: String,
    modifier: Modifier = Modifier,
    word: String? = null,
    isOn: Boolean = false,
    note: String? = null,
    status: LineStatus = LineStatus.None,
    opens: Boolean = false,
    isDim: Boolean = false,
    end: @Composable () -> Unit = { Spacer(Modifier.width(PageMargin)) }
) {
    val resultWord =
        when (status) {
            is LineStatus.Waiting -> status.word
            is LineStatus.Done -> status.word
            else -> null
        }
    val shownWord = resultWord ?: word
    val failure = (status as? LineStatus.Failed)?.note
    val hasNote = failure != null || note != null
    Box(
        modifier
            .semantics { if (shownWord != null) stateDescription = shownWord }
            .shownOnFailure(status)
            .fillMaxWidth()
    ) {
        Column {
            Row {
                val around = (sizes.oneRow - sizes.name.lineDp) / 2
                InkText(
                    name,
                    if (isDim) sizes.name.copy(fontWeight = FontWeight.Normal) else sizes.name,
                    Modifier
                        .weight(1f)
                        .alignByBaseline()
                        .padding(start = PageMargin)
                        .textLines(
                            sizes.name.lineDp,
                            above = around,
                            below = if (hasNote) around - NoteRise else around
                        ),
                    if (isDim) colors.faintText else colors.mainText,
                    maxLines = 2
                )
                if (shownWord != null) {
                    RightWord(shownWord, isOn && resultWord == null, Modifier.alignByBaseline())
                } else {
                    end()
                }
            }
            val noteAt =
                Modifier
                    .padding(horizontal = PageMargin)
                    .textLines(sizes.note.lineDp, below = NoteRise)
            if (failure != null) {
                OchreText(failure, sizes.note, noteAt)
            } else if (note != null) {
                InkText(note, sizes.note, noteAt, colors.secondText, maxLines = Int.MAX_VALUE)
            }
        }
        if (opens && resultWord == null) {
            val top = middleOfRight - ArrowHeight / 2
            OpensArrow(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = ArrowEnd)
                    // The arrow's own height rounds up, so its place rounds down.
                    .offset { IntOffset(0, floor(top.toPx()).toInt()) }
            )
        }
    }
}

/**
 * Gives text the height that its lines add up to, and the space around it. Text rounds each of its
 * lines up to a whole pixel, and on a long page that would push the last lines out of place.
 */
private fun Modifier.textLines(line: Dp, above: Dp = 0.dp, below: Dp) =
    layout { measurable, constraints ->
        val text = measurable.measure(constraints)
        val count = (text.height / line.toPx()).roundToInt()
        val tooTall = text.height.toFloat() / count - line.toPx()
        layout(text.width, (above + line * count + below).roundToPx()) {
            text.place(0, floor(above.toPx() - tooTall).toInt())
        }
    }

/** The modifier of the line's box has already said the word. */
@Composable
private fun RightWord(word: String, isOn: Boolean, modifier: Modifier = Modifier) {
    InkText(
        word,
        if (isOn) sizes.small.copy(fontWeight = FontWeight.Medium) else sizes.small,
        modifier
            .clearAndSetSemantics {}
            .padding(start = SpaceBeforeRight, end = PageMargin),
        if (isOn) colors.wisteria else colors.secondText,
        InkEdge.Right
    )
}

/** Scrolls the page to the line when it fails, and not when Back returns to one that had failed. */
@Composable
private fun Modifier.shownOnFailure(status: LineStatus): Modifier {
    val requester = remember { BringIntoViewRequester() }
    var last by remember { mutableStateOf(status) }
    LaunchedEffect(status) {
        if (status == last) return@LaunchedEffect
        last = status
        if (status is LineStatus.Failed) {
            // The note has its place only once this frame is laid out.
            withFrameNanos {}
            requester.bringIntoView()
        }
    }
    return bringIntoViewRequester(requester)
}

/**
 * From the top of a line to the middle of what is at its right, 34 on a line of 60. That is
 * a little under the line's own middle, and level with the middle of the word beside it.
 */
internal val middleOfRight: Dp
    @Composable get() = downTheLine(34f)

/** How far down a line something is, from where it is on a line of 60. Larger text moves it. */
@Composable
internal fun downTheLine(on60: Float): Dp = sizes.oneRow * (on60 / 60)

/** The least space between a name and what is at its right. */
internal val SpaceBeforeRight = 16.dp

/** How far a note reaches up into the line, and the space that leaves under it. */
private val NoteRise = 11.dp

private val ArrowHeight = 14.dp
private val ArrowEnd = 13.dp

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun LinePreview() = PreviewPage(dark = false) {
    Line("Ringtone", word = "Chime", note = "Rings for calls", opens = true)
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun LineNightPreview() = PreviewPage(dark = true, larger = true) {
    Line("Hold", word = "Off", isDim = true)
}
