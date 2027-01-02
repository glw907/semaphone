package io.github.glw907.semaphone.design.reading

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.design.PageMargin
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.frames.Corner
import io.github.glw907.semaphone.design.frames.PlainPage
import io.github.glw907.semaphone.design.frames.spaceOverWords
import io.github.glw907.semaphone.design.sizes

/**
 * A page to write something long on, such as a note. It opens ready to type, with the cursor after
 * the last word. The first line is where [TextPage] has it, and the words end above the corner word
 * and the keyboard. When there are more, they scroll.
 *
 * Two paragraphs are a whole blank line apart, where [TextPage] has them 20 apart. Both ways tried
 * for a smaller gap were worse: more empty lines, or a tiny cursor at the end of a paragraph.
 *
 * ```
 * var text by rememberSaveable { mutableStateOf(note.text) }
 * WritingPage("Porch paint", text, onType = { text = it }, yes = Corner("Save", onTap = onSave))
 * ```
 *
 * The caller keeps the words. Keep them with `rememberSaveable` or somewhere safer, so that Back or
 * a restart doesn't lose them.
 *
 * @param yes the word at the bottom right, such as "Save".
 */
@Composable
fun WritingPage(
    title: String,
    text: String,
    onType: (String) -> Unit,
    yes: Corner,
    modifier: Modifier = Modifier
) {
    PlainPage(title, modifier, yes = yes) { WritingPlace(text, onType) }
}

@Composable
private fun WritingPlace(text: String, onType: (String) -> Unit) {
    val scroll = rememberScrollState()
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    Box(
        Modifier
            .fillMaxSize()
            .padding(top = spaceOverWords)
            .wholeEntriesHigh(heightOfLine(sizes.reading))
    ) {
        TypedWords(
            text,
            onType,
            PaddingValues(horizontal = PageMargin),
            Modifier.fillMaxSize().focusRequester(focus),
            scroll = scroll
        )
        MoreArrows(scroll)
    }
}

private const val NOTE =
    "Two gallons, satin. The color is 4417.\n\nScrape the north rail first. It peeled last year"

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun WritingPagePreview() = PreviewPage(dark = false, keyboard = 314.dp) {
    WritingPage("Porch paint", NOTE, onType = {}, yes = Corner("Save", onTap = {}))
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun WritingPageNightPreview() = PreviewPage(dark = true, larger = true, keyboard = 314.dp) {
    WritingPage("Porch paint", NOTE, onType = {}, yes = Corner("Save", onTap = {}))
}
