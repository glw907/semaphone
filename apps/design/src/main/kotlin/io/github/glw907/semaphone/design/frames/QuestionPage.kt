package io.github.glw907.semaphone.design.frames

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import io.github.glw907.semaphone.design.PreviewPage

/**
 * A page that asks one question and waits for an answer. Back is its [no].
 *
 * ```
 * QuestionPage(
 *     "Clear history?",
 *     yes = Corner("Clear", onTap = ::clear),
 *     no = Corner("Cancel", onTap = { stack.remove(ClearHistory) }),
 *     words = listOf("All calls leave Phone's history."),
 *     warning = "It can't be undone."
 * )
 * ```
 *
 * @param yes the word at the bottom right, which says what it does: "Delete", not "Yes".
 * @param no the word at the bottom left, such as "Cancel". While it waits, Back does nothing.
 * A second Back can come before the page is gone, so its tap is safe to run twice.
 * @param words what answering will do, a paragraph each.
 * @param warning a last paragraph, in ochre, for a loss that can't be undone.
 * @param content anything else the page needs, under the words.
 */
@Composable
fun QuestionPage(
    title: String,
    yes: Corner,
    no: Corner,
    modifier: Modifier = Modifier,
    words: List<String> = emptyList(),
    warning: String? = null,
    content: @Composable () -> Unit = {}
) {
    BackHandler { if (!no.waiting) no.onTap() }
    PlainPage(title, modifier, yes = yes, no = no) {
        if (words.isNotEmpty() || warning != null) Words(words, warning = warning)
        content()
    }
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun QuestionPagePreview() = PreviewPage(dark = false) {
    QuestionPage(
        "Forget Home?",
        yes = Corner("Forget", onTap = {}),
        no = Corner("Cancel", onTap = {})
    )
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun QuestionPageNightPreview() = PreviewPage(dark = true, larger = true) {
    QuestionPage(
        "Clear history?",
        yes = Corner("Clear", onTap = {}),
        no = Corner("Cancel", onTap = {}),
        words = listOf("All calls leave Phone's history."),
        warning = "It can't be undone."
    )
}
