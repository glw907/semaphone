package io.github.glw907.semaphone.design.lines

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import io.github.glw907.semaphone.design.PageMargin
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.frames.TapRow
import io.github.glw907.semaphone.design.frames.lineDp
import io.github.glw907.semaphone.design.lists.PageList
import io.github.glw907.semaphone.design.sizes

/**
 * An entry of a `PageList` that opens a page, with a line of smaller words under its name. A long
 * name wraps to a second line and then ends in three dots.
 *
 * ```
 * TwoLine(call.name, "Missed", { onOpen(call) }, time = "today at 2:10 PM", tone = Tone.Ochre)
 * ```
 *
 * @param second what state the entry is in. It ends in a comma when [time] goes on from it.
 * @param time when it happens or happened, in lighter gray. It can lose "last" or the day of the
 *   week. What is left has to fit on the line beside [second] with Larger text, or it is cut.
 */
@Composable
fun TwoLine(
    name: String,
    second: String,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
    time: String? = null,
    tone: Tone = Tone.Plain
) = TapRow(onTap, modifier, "open") {
    NameOver(name, sizes.twoRows, listOf(sizes.small.lineDp)) { SmallLine(second, time, tone) }
}

/**
 * An entry of a `PageList` that only tells a fact, and does nothing when it is tapped. Its name is
 * lighter than the name of an entry that opens.
 *
 * ```
 * FactLine("Model", phone.model)
 * ```
 *
 * @param fact it has to fit on one line with Larger text, with [more] after it. What doesn't fit is
 *   cut, and nobody can tap the line to read the rest.
 * @param more a second fact, in lighter gray after the first.
 */
@Composable
fun FactLine(name: String, fact: String, modifier: Modifier = Modifier, more: String? = null) =
    NameOver(
        name,
        sizes.twoRows,
        listOf(sizes.small.lineDp),
        modifier
            .semantics(mergeDescendants = true) {}
            .padding(horizontal = PageMargin),
        sizes.name.copy(fontWeight = FontWeight.Normal)
    ) { SmallLine(fact, more, Tone.Plain) }

@Composable
private fun EachTone() = PageList {
    entry { TwoLine("Anna", "You called", onTap = {}, time = "today at 1:15 PM") }
    entry { TwoLine("Ben", "Missed", onTap = {}, time = "today at 9:40 AM", tone = Tone.Ochre) }
    entry { TwoLine("7:00 AM", "On,", onTap = {}, time = "weekdays", tone = Tone.Wisteria) }
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun TwoLinePreview() = PreviewPage(dark = false) { EachTone() }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun TwoLineNightPreview() = PreviewPage(dark = true, larger = true) { EachTone() }

@Composable
private fun EachFact() = PageList {
    entry { FactLine("Model", "Pixel 8a") }
    entry { FactLine("Missed", "Work,", more = "today at 2:10 PM") }
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun FactLinePreview() = PreviewPage(dark = false) { EachFact() }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun FactLineNightPreview() = PreviewPage(dark = true, larger = true) { EachFact() }
