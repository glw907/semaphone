package io.github.glw907.semaphone.design.choices

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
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
 * @param end what is at the right in place of a word. It brings its own space up to the page's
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
    end: (@Composable RowScope.() -> Unit)? = null
) {
    val resultWord =
        when (status) {
            is LineStatus.Waiting -> status.word
            is LineStatus.Done -> status.word
            else -> null
        }
    val shownWord = resultWord ?: word
    val failure = (status as? LineStatus.Failed)?.note
    val shownNote = (failure ?: note)?.let { Note(it, hasFailed = failure != null) }
    Box(
        modifier
            .semantics { if (shownWord != null) stateDescription = shownWord }
            .foundOnFailure(status)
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
                            below = around
                        ),
                    if (isDim) colors.faintText else colors.mainText,
                    maxLines = 2
                )
                if (end != null) {
                    end()
                } else {
                    Fading(
                        shownWord?.let { RightWord(it, isOn && resultWord == null) },
                        Modifier.alignByBaseline(),
                        Alignment.TopEnd
                    ) { right ->
                        if (right == null) Spacer(Modifier.width(PageMargin)) else RightWord(right)
                    }
                }
            }
            Fading(shownNote, Modifier.raised(NoteRise)) { if (it != null) Note(it) }
        }
        if (opens) {
            val top = middleOfWord - ArrowHeight / 2
            Fading(
                resultWord == null,
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = ArrowEnd)
                    // The arrow's own height rounds up, so its place rounds down.
                    .offset { IntOffset(0, floor(top.toPx()).toInt()) },
                Alignment.TopEnd
            ) { isShown -> if (isShown) OpensArrow() }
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

/** Moves what is under a line up into it by [rise], and closes up the space that leaves. */
private fun Modifier.raised(rise: Dp) = layout { measurable, constraints ->
    val content = measurable.measure(constraints)
    val up = rise.roundToPx().coerceAtMost(content.height)
    layout(content.width, content.height - up) { content.place(0, -up) }
}

/** The word at the right, as it is drawn. */
private data class RightWord(val word: String, val isOn: Boolean)

/** The modifier of the line's box has already said the word. */
@Composable
private fun RightWord(right: RightWord) {
    InkText(
        right.word,
        if (right.isOn) sizes.small.copy(fontWeight = FontWeight.Medium) else sizes.small,
        Modifier
            .clearAndSetSemantics {}
            .padding(start = SpaceBeforeRight, end = PageMargin),
        if (right.isOn) colors.wisteria else colors.secondText,
        InkEdge.Right
    )
}

/** The note under a name, as it is drawn. */
private data class Note(val text: String, val hasFailed: Boolean)

@Composable
private fun Note(note: Note) {
    val modifier =
        Modifier
            .padding(horizontal = PageMargin)
            .textLines(sizes.note.lineDp, below = NoteRise)
    if (note.hasFailed) {
        OchreText(note.text, sizes.note, modifier)
    } else {
        InkText(note.text, sizes.note, modifier, colors.secondText, maxLines = Int.MAX_VALUE)
    }
}

/**
 * From the top of a line to the middle of the capitals and figures at its right, which stand on the
 * name's baseline. It follows the sizes of both, so that the arrow stays level at either text size.
 */
private val middleOfWord: Dp
    @Composable get() {
        val nameFoot = sizes.name.fontSize * BASELINE
        val halfCapital = sizes.small.fontSize * (CAPITAL / 2)
        return with(LocalDensity.current) {
            sizes.oneRow / 2 + nameFoot.toDp() - halfCapital.toDp()
        }
    }

/** How far the baseline is under the middle of a line of text, as a share of the text's size. */
private const val BASELINE = 0.342f

/** The height of a capital, as a share of the text's size. */
private const val CAPITAL = 0.7f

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
