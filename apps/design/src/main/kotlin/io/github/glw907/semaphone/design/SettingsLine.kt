package io.github.glw907.semaphone.design

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** How far the note rises into the empty space under the name. */
private val NoteRise = 11.dp

/** How much taller a note makes its line. */
private val NoteHeight = 23.dp

private val ArrowWidth = 8.dp
private val ArrowHeight = 14.dp
private val ArrowStroke = 1.5.dp

/** From the end of the words to the arrow, which stands out in the margin. */
private val ArrowGap = 10.dp

/** From the middle of the line down to the middle of the arrow, which sits beside the word. */
private val ArrowDrop = 10.dp

/** The [lines] of a set in which one is always chosen. A screen reader hears them as one set. */
@Composable
fun ChoiceGroup(modifier: Modifier = Modifier, lines: @Composable ColumnScope.() -> Unit) {
    Column(modifier.selectableGroup(), content = lines)
}

/**
 * One line of a [ChoiceGroup], such as "Off".
 *
 * @param detail what the line says at its right while it is chosen, in place of "Chosen".
 * @param note one short line under the name that explains it.
 */
@Composable
fun ChoiceLine(
    name: String,
    chosen: Boolean,
    onChoose: () -> Unit,
    modifier: Modifier = Modifier,
    detail: String? = null,
    note: String? = null
) {
    SettingsLine(
        name,
        (detail ?: CHOSEN).takeIf { chosen },
        LineWordStyle.copy(colors.wisteria, fontWeight = FontWeight.Medium),
        modifier
            .selectable(
                selected = chosen,
                interactionSource = null,
                indication = PressTint(colors.pressTint),
                role = Role.RadioButton,
                onClick = onChoose
            ).clearAndSetSemantics { speakChoice(name, chosen, detail, note) },
        note
    )
}

/** A line that opens a page of its own, with its present value at the right and an arrow. */
@Composable
fun OpeningLine(name: String, value: String, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    SettingsLine(
        name,
        value,
        LineWordStyle.copy(colors.secondText),
        modifier
            .tappable("open", colors.pressTint, onOpen)
            .clearAndSetSemantics { speakValue(name, value) },
        opens = true
    )
}

/**
 * A line that does something at once, such as "Send".
 *
 * @param action what a tap does, for a screen reader to say.
 * @param word what the line is doing now, at its right.
 * @param note how it went, under the name. A screen reader says a new one without being asked.
 */
@Composable
fun ActionLine(
    name: String,
    action: String,
    onAct: () -> Unit,
    modifier: Modifier = Modifier,
    word: String? = null,
    note: String? = null
) {
    SettingsLine(
        name,
        word,
        LineWordStyle.copy(colors.secondText),
        modifier
            .tappable(action, colors.pressTint, onAct)
            .clearAndSetSemantics { speakAction(name, word, note) },
        note
    )
}

/** The shape of every line on a settings page. [modifier] covers the whole width, note included. */
@Composable
private fun SettingsLine(
    name: String,
    word: String?,
    wordStyle: TextStyle,
    modifier: Modifier = Modifier,
    note: String? = null,
    opens: Boolean = false
) {
    Column(modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().height(ListRowHeight)) {
            Row(Modifier.align(Alignment.Center).padding(horizontal = PageMargin)) {
                EdgeText(
                    name,
                    LineNameStyle,
                    colors.mainText,
                    Modifier.alignByBaseline().weight(1f)
                )
                FadingWord(word, Alignment.TopEnd, Modifier.alignByBaseline()) {
                    BasicText(it, style = wordStyle)
                }
            }
            if (opens) {
                Arrow(
                    colors.thinLine,
                    Modifier
                        .align(Alignment.CenterEnd)
                        .offset(x = ArrowGap + ArrowWidth - PageMargin, y = ArrowDrop)
                )
            }
        }
        if (note != null) {
            Box(Modifier.padding(horizontal = PageMargin).height(NoteHeight)) {
                EdgeText(
                    note,
                    NoteStyle,
                    colors.secondText,
                    // The text is taller than its place, which would cut off its descenders.
                    Modifier
                        .offset(y = -NoteRise)
                        .wrapContentHeight(Alignment.Top, unbounded = true)
                )
            }
        }
    }
}

@Composable
private fun Arrow(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.size(ArrowWidth, ArrowHeight)) {
        val inset = ArrowStroke.toPx() / 2
        val path =
            Path().apply {
                moveTo(inset, inset)
                lineTo(size.width - inset, size.height / 2)
                lineTo(inset, size.height - inset)
            }
        drawPath(
            path,
            color,
            style = Stroke(ArrowStroke.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

/** What a chosen line says when it has no detail to give. */
private const val CHOSEN = "Chosen"

/**
 * What a screen reader says for a line of a set. It leaves the action out for the chosen line,
 * because Compose offers no tap on a round button that is already chosen.
 */
internal fun SemanticsPropertyReceiver.speakChoice(
    name: String,
    chosen: Boolean,
    detail: String?,
    note: String?
) {
    text = named(name, note)
    stateDescription =
        if (chosen) listOfNotNull(CHOSEN, detail).joinToString() else "Not chosen"
    if (!chosen) onClick(label = "choose", action = null)
}

/** What a screen reader says for a line with a value. A tap's action comes from the line itself. */
internal fun SemanticsPropertyReceiver.speakValue(name: String, value: String) {
    text = AnnotatedString(name)
    stateDescription = value
}

/** What a screen reader says for a line that acts. Its tap's action comes from the line itself. */
internal fun SemanticsPropertyReceiver.speakAction(name: String, word: String?, note: String?) {
    text = named(name, note)
    if (word != null) stateDescription = word
    liveRegion = LiveRegionMode.Polite
}

/** A name and the note under it, with the pause between them that a screen reader needs. */
private fun named(name: String, note: String?) =
    AnnotatedString(listOfNotNull(name, note).joinToString(". "))
