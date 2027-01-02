package io.github.glw907.semaphone.design.lines

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.first.CutWords
import io.github.glw907.semaphone.design.frames.TapRow
import io.github.glw907.semaphone.design.frames.lineDp
import io.github.glw907.semaphone.design.frames.saidAs
import io.github.glw907.semaphone.design.lists.PageList
import io.github.glw907.semaphone.design.sizes

/**
 * An entry of a `PageList` that opens a conversation or something else to read. It shows who it is
 * from, one line of what it says, and when it came. A long name wraps to a second line and then
 * ends in three dots.
 *
 * ```
 * ThreeLine(from.name, last.words, "Today at 2:31 PM", onTap = { onOpen(from) }, new = !last.read)
 * ```
 *
 * @param words what it says. Words too long for their line end at a whole word with three dots.
 * @param time when it came, with a capital, such as "Yesterday at 3:00 PM".
 * @param new puts "New" in front of the time, for something that nobody has opened.
 */
@Composable
fun ThreeLine(
    name: String,
    words: String,
    time: String,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
    new: Boolean = false
) = TapRow(onTap, modifier, "open") {
    val wordsStyle = sizes.reading.let { it.copy(lineHeight = it.fontSize * CLOSE_LINE) }
    NameOver(name, sizes.threeRows, listOf(wordsStyle.lineDp, sizes.small.lineDp)) {
        // A message can have line breaks in it, and only one line of it shows.
        val onOneLine = words.trim().replace(Breaks, " ")
        CutWords(onOneLine, wordsStyle, Modifier.saidAs(onOneLine))
        if (new) {
            SmallLine("New", time.afterNew(), Tone.Ochre, NEW_SPACE)
        } else {
            SmallLine(null, time, Tone.Plain)
        }
    }
}

/** "Today" and "Yesterday" start a line with a capital, and lose it after "New". */
private fun String.afterNew() = replace(DayAtStart) { it.value.lowercase() }

private val DayAtStart = Regex("^(Today|Yesterday)\\b")

private val Breaks = Regex("\\s+")

/** 23 on 32, and 27.5 on 38 with Larger text. Lines inside one entry sit closer than a text's. */
private const val CLOSE_LINE = 1.39f

/** Nothing but space parts "New" from the time, so it is twice as wide as between words. */
private const val NEW_SPACE = 0.56f

@Composable
private fun NewAndRead() = PageList {
    entry {
        ThreeLine(
            "Anna",
            "That would be great. See you at the harbor.",
            "Today at 2:31 PM",
            onTap = {},
            new = true
        )
    }
    entry { ThreeLine("Ben", "Thanks for the soup!", "Yesterday at 3:00 PM", onTap = {}) }
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun ThreeLinePreview() = PreviewPage(dark = false) { NewAndRead() }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun ThreeLineNightPreview() = PreviewPage(dark = true, larger = true) { NewAndRead() }
