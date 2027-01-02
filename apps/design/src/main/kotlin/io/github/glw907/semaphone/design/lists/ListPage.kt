package io.github.glw907.semaphone.design.lists

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.frames.Corner
import io.github.glw907.semaphone.design.frames.PlainPage

/**
 * A page whose lines all do the same kind of thing, as a [PageList] under a title. It goes inside a
 * `Page`.
 *
 * ```
 * ListPage("Wi-Fi", yes = Corner("Add", onTap = onAdd)) {
 *     entries(networks, key = { it.id }) { OneLine(it.name, onTap = { onOpen(it) }) }
 * }
 * ```
 *
 * With nothing to list, use a `PlainPage` that holds an [EmptySentence].
 *
 * @param sentence a short gray one under the title.
 * @param onTitle opens the page that the title names.
 * @param yes the word at the bottom right, for what the page is for.
 * @param no the word at the bottom left. It is only ever "Cancel", "Keep", "Decline", or "Undo".
 */
@Composable
fun ListPage(
    title: String,
    modifier: Modifier = Modifier,
    sentence: String? = null,
    onTitle: (() -> Unit)? = null,
    yes: Corner? = null,
    no: Corner? = null,
    state: PageListState = rememberPageListState(),
    content: PageListScope.() -> Unit
) {
    PlainPage(title, modifier, sentence, onTitle, yes, no) {
        PageList(state = state, content = content)
    }
}

@Composable
private fun Networks() = ListPage("Wi-Fi", yes = Corner("Add", onTap = {})) {
    entry { OneLine("Home", onTap = {}, right = "Connected") }
    entry { OneLine("Library", onTap = {}) }
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun ListPagePreview() = PreviewPage(dark = false) { Networks() }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun ListPageNightPreview() = PreviewPage(dark = true, larger = true) { Networks() }
