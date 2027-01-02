package io.github.glw907.semaphone.design.typing

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.design.DrawnKeyboard
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.frames.PlainPage
import io.github.glw907.semaphone.design.frames.spaceOverWords
import io.github.glw907.semaphone.design.lists.EmptySentence
import io.github.glw907.semaphone.design.lists.OneLine
import io.github.glw907.semaphone.design.lists.PageList
import io.github.glw907.semaphone.design.lists.PageListScope
import io.github.glw907.semaphone.design.lists.PageListState
import io.github.glw907.semaphone.design.lists.rememberPageListState

/**
 * A long list with a line over it to type on, which finds a name in the list. It opens with the
 * whole list and without the keyboard, so that a name can be picked at once.
 *
 * ```
 * var text by rememberSaveable { mutableStateOf("") }
 * val found = people.filter { it.name.contains(text, ignoreCase = true) }
 * FindPage(
 *     "Write",
 *     text,
 *     onType = { text = it },
 *     ghost = "Find a name",
 *     empty = "Nobody in Contacts has that name.".takeIf { found.isEmpty() }
 * ) {
 *     entries(found, key = { it.id }) { OneLine(it.name, onTap = { onPick(it) }) }
 * }
 * ```
 *
 * The caller keeps the words and finds the names. Each letter starts the list at its top again, so
 * find the names as the page is drawn, as above. Names that come later keep the list where it was.
 *
 * @param ghost gray words that say what to type. They are gone at the first letter.
 * @param empty the sentence to show in place of the list, given only when nothing is found.
 */
@Composable
fun FindPage(
    title: String,
    text: String,
    onType: (String) -> Unit,
    modifier: Modifier = Modifier,
    ghost: String? = null,
    empty: String? = null,
    state: PageListState = rememberPageListState(),
    content: PageListScope.() -> Unit
) {
    StartOver(state, text)
    PlainPage(title, modifier) {
        Column {
            FieldAndNote(note = null, mistake = false) {
                TypedField(ghost ?: title, text, onType, ghost, secret = false)
            }
            if (empty == null) {
                PageList(Modifier.padding(top = SpaceOverList), state, content)
            } else {
                NothingFound(empty)
            }
        }
    }
}

/**
 * Puts the list at its top when [text] changes, in the same frame as the names found. The list
 * would otherwise stay at the name it was at. A page that Back returns to keeps its place.
 */
@Composable
private fun StartOver(state: PageListState, text: String) {
    val last = remember { LastText(text) }
    SideEffect {
        if (last.text == text) return@SideEffect
        last.text = text
        state.entries.requestScrollToItem(0)
    }
}

private class LastText(var text: String)

/**
 * The sentence has its first line at one height at both sizes, a little under the list's top. It is
 * spoken as soon as it shows, because whoever types can't hear that the list is gone.
 */
@Composable
private fun NothingFound(sentence: String) = EmptySentence(
    sentence,
    Modifier
        .padding(top = SpaceOverSentence - spaceOverWords)
        .semantics { liveRegion = LiveRegionMode.Polite }
)

/** From the thin line to the list, whose top is then 208 from the top of the display. */
private val SpaceOverList = 14.dp
private val SpaceOverSentence = 22.dp

@Composable
private fun Found(text: String, vararg names: String) = FindPage(
    "Write",
    text,
    onType = {},
    ghost = "Find a name",
    empty = "Nobody in Contacts has that name.".takeIf { names.isEmpty() }
) {
    entries(names.toList()) { OneLine(it, onTap = {}) }
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun FindPagePreview() = PreviewPage(dark = false) {
    Found("", "Anna", "Ben Whitaker", "Harbor Dental", "Joan", "Marcus")
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun FindPageNightPreview() =
    PreviewPage(dark = true, larger = true, keyboard = DrawnKeyboard) {
        Found("quent")
    }
