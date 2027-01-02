package io.github.glw907.semaphone.design.lists

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.colors
import io.github.glw907.semaphone.design.frames.TapRow
import io.github.glw907.semaphone.design.frames.lineDp
import io.github.glw907.semaphone.design.ink.InkEdge
import io.github.glw907.semaphone.design.ink.InkText
import io.github.glw907.semaphone.design.sizes
import kotlin.math.roundToInt

/**
 * An entry of a [PageList] that opens a page, with an optional gray word at its right. A long name
 * wraps to a second line and then ends in three dots. The word at the right always shows whole.
 *
 * ```
 * OneLine(network.name, onTap = { onOpen(network) }, right = "Connected")
 * ```
 */
@Composable
fun OneLine(name: String, onTap: () -> Unit, modifier: Modifier = Modifier, right: String? = null) =
    NameLine(name, onTap, "open", right, modifier)

/**
 * An entry of a [PageList] that is one of several to pick from. The chosen one says "Chosen" at its
 * right, and the others say nothing.
 *
 * ```
 * PickLine(tone.name, chosen = tone == current, onTap = { onPick(tone) })
 * ```
 */
@Composable
fun PickLine(name: String, chosen: Boolean, onTap: () -> Unit, modifier: Modifier = Modifier) =
    NameLine(
        name,
        onTap,
        "choose",
        if (chosen) "Chosen" else null,
        modifier,
        isOn = chosen,
        state = if (chosen) "Chosen" else "Not chosen"
    )

/**
 * An entry of a [PageList] that a tap turns on or off, with "On" or "Off" at its right.
 *
 * ```
 * OnOffListLine(alarm.name, on = alarm.on, onTap = { onTurn(alarm) })
 * ```
 */
@Composable
fun OnOffListLine(name: String, on: Boolean, onTap: () -> Unit, modifier: Modifier = Modifier) {
    val word = if (on) "On" else "Off"
    NameLine(
        name,
        onTap,
        if (on) "turn off" else "turn on",
        word,
        modifier,
        isOn = on,
        state = word
    )
}

/**
 * @param right the word at the right, which is in wisteria when [isOn].
 * @param state what a screen reader says in place of that word.
 */
@Composable
private fun NameLine(
    name: String,
    onTap: () -> Unit,
    action: String,
    right: String?,
    modifier: Modifier = Modifier,
    isOn: Boolean = false,
    state: String? = null
) {
    val spoken =
        if (state == null) modifier else modifier.semantics { stateDescription = state }
    TapRow(onTap, spoken, action) {
        InkText(
            name,
            sizes.name,
            // Each further line of the name makes the whole line that much taller.
            Modifier
                .weight(1f)
                .alignByBaseline()
                .inRow(sizes.oneRow, sizes.name.lineDp),
            maxLines = 2
        )
        if (right == null) return@TapRow
        InkText(
            right,
            if (isOn) sizes.small.copy(fontWeight = FontWeight.Medium) else sizes.small,
            Modifier
                .alignByBaseline()
                .padding(start = SpaceBeforeRight)
                .then(if (state == null) Modifier else Modifier.clearAndSetSemantics {}),
            if (isOn) colors.wisteria else colors.secondText,
            InkEdge.Right
        )
    }
}

/**
 * Centers text of this [line] height in a line of [row], with [line] more for each line it wraps
 * onto. The height is rounded once, and down. Rounding up leaves a page of lines no room for the
 * last one, and padding would round its two sides and the text up.
 */
private fun Modifier.inRow(row: Dp, line: Dp) = layout { measurable, constraints ->
    val text = measurable.measure(constraints)
    val extraLines = (text.height / line.toPx()).roundToInt() - 1
    val height = (row + line * extraLines).toPx().toInt()
    layout(text.width, height) { text.place(0, (height - text.height) / 2) }
}

private val SpaceBeforeRight = 16.dp

@Composable
private fun EachLine() = PageList {
    entry { OneLine("Home", onTap = {}) }
    entry { OneLine("Library", onTap = {}, right = "Connected") }
    entry { OneLine("The house at the end of the long road", onTap = {}, right = "Saved") }
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun OneLinePreview() = PreviewPage(dark = false) { EachLine() }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun OneLineNightPreview() = PreviewPage(dark = true, larger = true) { EachLine() }

@Composable
private fun EachPick() = PageList {
    entry { PickLine("Bell", chosen = false, onTap = {}) }
    entry { PickLine("Chime", chosen = true, onTap = {}) }
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun PickLinePreview() = PreviewPage(dark = false) { EachPick() }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun PickLineNightPreview() = PreviewPage(dark = true, larger = true) { EachPick() }

@Composable
private fun EachState() = PageList {
    entry { OnOffListLine("7:00 AM", on = true, onTap = {}) }
    entry { OnOffListLine("9:30 AM", on = false, onTap = {}) }
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun OnOffListLinePreview() = PreviewPage(dark = false) { EachState() }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun OnOffListLineNightPreview() = PreviewPage(dark = true, larger = true) { EachState() }
