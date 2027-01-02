package io.github.glw907.semaphone.catalog.frames

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.glw907.semaphone.catalog.CatalogPage
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.frames.Corner
import io.github.glw907.semaphone.design.frames.Gap
import io.github.glw907.semaphone.design.frames.PlainPage
import io.github.glw907.semaphone.design.frames.ProgressLine
import io.github.glw907.semaphone.design.frames.QuestionPage
import io.github.glw907.semaphone.design.frames.Sentence
import io.github.glw907.semaphone.design.frames.Stack
import io.github.glw907.semaphone.design.frames.Words

internal val framesPages =
    listOf(
        CatalogPage("Words to read") { Reading() },
        CatalogPage("Title that opens") { TitleThatOpens() },
        CatalogPage("Progress") { Progress() },
        CatalogPage("Short question") { ShortQuestion() },
        CatalogPage("Question with words") { QuestionWithWords() },
        CatalogPage("Two-line title") { TwoLineTitle() },
        CatalogPage("Title cut short") { TitleCutShort() }
    )

@Composable
internal fun Reading() = PlainPage("Updates") {
    Words(
        listOf(
            "This phone looks for updates on Wi-Fi each night.",
            "It puts them in while it charges, and your alarms still ring."
        )
    )
}

@Composable
internal fun TitleThatOpens() = PlainPage(
    "Anna",
    sentence = "Mobile, 4:12",
    onTitle = {},
    yes = Corner("End", onTap = {})
) {
    Stack {
        Words(listOf("The gap below is the one between two groups."))
        Gap()
        Sentence("That's before it starts.", mistake = true)
    }
}

@Composable
internal fun Progress() = PlainPage(
    "Update",
    yes = Corner("Sending…", onTap = {}, waiting = true),
    no = Corner("Cancel", onTap = {})
) {
    Words(listOf("Downloading, 40 percent. You can keep using the phone."))
    ProgressLine(part = 0.4f, spoken = "40 percent")
    ProgressLine(part = 0f, spoken = "Not started")
    ProgressLine(part = 1f, spoken = "Done")
}

@Composable
internal fun ShortQuestion() = QuestionPage(
    "Forget Home?",
    yes = Corner("Forget", onTap = {}),
    no = Corner("Cancel", onTap = {})
)

@Composable
internal fun QuestionWithWords() = QuestionPage(
    "Erase everything?",
    yes = Corner("Erase", onTap = {}),
    no = Corner("Cancel", onTap = {}),
    words = listOf("The phone goes back to how it was when it was new."),
    warning = "It can't be undone."
)

@Composable
internal fun TwoLineTitle() = QuestionPage(
    "Leave without saving?",
    yes = Corner("Leave", onTap = {}),
    no = Corner("Cancel", onTap = {}),
    words = listOf("What you changed on this page will be lost.")
)

@Composable
internal fun TitleCutShort() = PlainPage(
    "Bring a chair, a dish to share, and a game for the neighbors on the corner",
    sentence = "Saturday at 2:00 PM, in the garden behind the library",
    onTitle = {}
) {
    Words(listOf("A long title and a long sentence move this down."))
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun TitleThatOpensPreview() = PreviewPage(dark = false) { TitleThatOpens() }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun QuestionWithWordsPreview() = PreviewPage(dark = false) { QuestionWithWords() }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun ProgressNightPreview() = PreviewPage(dark = true, larger = true) { Progress() }
