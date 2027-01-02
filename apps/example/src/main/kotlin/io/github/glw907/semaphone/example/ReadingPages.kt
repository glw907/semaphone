package io.github.glw907.semaphone.example

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.frames.Corner
import io.github.glw907.semaphone.design.frames.PlainPage
import io.github.glw907.semaphone.design.frames.Words

// The two pages here stand in for a part that `design` lacks. An app that needs one moves it there.

/**
 * A page whose first read is still going on. It says so at once, which suits the slow reads here.
 * After a quick read the word would only flash, so the part in `design` should wait before it.
 */
@Composable
internal fun WaitingPage(title: String) = PlainPage(title, sentence = "Opening…") {}

/** A page whose read failed. */
@Composable
internal fun FailedPage(
    title: String,
    failure: String,
    reading: Reading.Failed,
    onReadAgain: () -> Unit
) {
    val word = if (reading.again) "Trying…" else "Retry"
    PlainPage(title, yes = Corner(word, onReadAgain, waiting = reading.again)) {
        if (!reading.again) Words(emptyList(), warning = failure)
    }
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun WaitingPagePreview() = PreviewPage(dark = false) { WaitingPage("Contacts") }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun FailedPageNightPreview() = PreviewPage(dark = true, larger = true) {
    FailedPage("Contacts", CONTACTS_FAILED, Reading.Failed(), onReadAgain = {})
}
