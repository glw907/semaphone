package io.github.glw907.semaphone.design.reading

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.frames.Corner
import io.github.glw907.semaphone.design.frames.Gap
import io.github.glw907.semaphone.design.frames.PlainPage
import io.github.glw907.semaphone.design.frames.Sentence

/**
 * A page of text to read, such as a note. Text longer than the page scrolls, and stops with no line
 * cut off. A small arrow in the right margin marks each end that has more past it.
 *
 * ```
 * TextPage(note.title, note.paragraphs, yes = Corner("Edit", onTap = onEdit)) {
 *     Gap()
 *     Sentence("Changed Sunday")
 * }
 * ```
 *
 * For a few words with something else under them that stays put, use `PlainPage` with `Words`.
 *
 * @param yes the word at the bottom right, such as "Edit".
 * @param content what comes after the text and scrolls with it. It shows only when all of it fits.
 */
@Composable
fun TextPage(
    title: String,
    paragraphs: List<String>,
    modifier: Modifier = Modifier,
    yes: Corner? = null,
    content: @Composable () -> Unit = {}
) {
    PlainPage(title, modifier, yes = yes) { LongWords(paragraphs, content) }
}

private val Note =
    listOf(
        "Two gallons, satin. The color is 4417.",
        "Scrape the north rail first. It peeled last year because it was damp."
    )

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun TextPagePreview() = PreviewPage(dark = false) {
    TextPage("Porch paint", Note, yes = Corner("Edit", onTap = {})) {
        Gap()
        Sentence("Changed Sunday")
    }
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun TextPageNightPreview() = PreviewPage(dark = true, larger = true) {
    TextPage("Porch paint", List(5) { Note }.flatten())
}
