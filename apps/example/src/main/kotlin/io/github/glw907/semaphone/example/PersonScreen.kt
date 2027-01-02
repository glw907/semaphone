package io.github.glw907.semaphone.example

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.choices.ChoicesPage
import io.github.glw907.semaphone.design.choices.DimLine
import io.github.glw907.semaphone.design.choices.Group
import io.github.glw907.semaphone.design.choices.LineStatus
import io.github.glw907.semaphone.design.choices.OnOffLine
import io.github.glw907.semaphone.design.choices.OpenLine
import io.github.glw907.semaphone.design.frames.PlainPage
import io.github.glw907.semaphone.design.lists.EmptySentence

/** What the setting is called, here and under the name of each person in the list who has it on. */
internal const val RINGS_IN_QUIET = "Rings during Quiet"

@Composable
internal fun PersonPage(
    key: OnePerson,
    people: People,
    onClearHistory: (Person) -> Unit,
    onDelete: (Person) -> Unit,
    viewModel: PersonViewModel = viewModel { PersonViewModel(key.id, people) }
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    PersonScreen(
        key.name,
        state,
        onRingsInQuiet = viewModel::setRingsInQuiet,
        onClearHistory = onClearHistory,
        onDelete = onDelete,
        onReadAgain = viewModel::readAgain
    )
}

/**
 * One person, and what can be changed about them.
 *
 * @param name the title until the person is read, which may bring a newer name, and again when
 *   nobody is found.
 */
@Composable
internal fun PersonScreen(
    name: String,
    state: Reading<PersonState?>,
    onRingsInQuiet: (Boolean) -> Unit,
    onClearHistory: (Person) -> Unit,
    onDelete: (Person) -> Unit,
    onReadAgain: () -> Unit
) {
    when (state) {
        Reading.Waiting -> WaitingPage(name)

        is Reading.Failed ->
            FailedPage(
                name,
                "Couldn't open this person. Wait a moment, then try again.",
                state,
                onReadAgain
            )

        is Reading.Done ->
            if (state.value == null) {
                PlainPage(name) { EmptySentence("$name isn't in your contacts.") }
            } else {
                Choices(state.value, onRingsInQuiet, onClearHistory, onDelete)
            }
    }
}

@Composable
private fun Choices(
    state: PersonState,
    onRingsInQuiet: (Boolean) -> Unit,
    onClearHistory: (Person) -> Unit,
    onDelete: (Person) -> Unit
) = ChoicesPage(state.person.name) {
    val person = state.person
    Group {
        OnOffLine(
            RINGS_IN_QUIET,
            on = person.ringsInQuiet,
            onTap = { onRingsInQuiet(!person.ringsInQuiet) },
            status = state.saving.onTheLine()
        )
    }
    Group {
        val history = historyWords(person.texts, person.calls)
        if (history == null) {
            DimLine("Clear history", note = "There are no texts or calls.")
        } else {
            OpenLine("Clear history", onTap = { onClearHistory(person) }, note = history)
        }
    }
    Group { OpenLine("Delete this person", onTap = { onDelete(person) }) }
}

private fun Work.onTheLine(): LineStatus = when (this) {
    Work.None, Work.Done -> LineStatus.None
    Work.Going -> LineStatus.Waiting("Saving…")
    Work.Failed -> LineStatus.Failed("Couldn't save that. Try again.")
}

/** Such as "1 text and 3 calls", or null when there are neither. */
internal fun historyWords(texts: Int, calls: Int): String? =
    listOfNotNull(counted(texts, "text"), counted(calls, "call"))
        .joinToString(" and ")
        .ifEmpty { null }

private fun counted(count: Int, one: String) = when (count) {
    0 -> null
    1 -> "1 $one"
    else -> "$count ${one}s"
}

@Composable
private fun PersonPreviewScreen(saving: Work) = PersonScreen(
    "Sam",
    Reading.Done(PersonState(Person(4, "Sam", texts = 12, calls = 3), saving)),
    onRingsInQuiet = {},
    onClearHistory = {},
    onDelete = {},
    onReadAgain = {}
)

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun PersonPreview() = PreviewPage(dark = false) { PersonPreviewScreen(Work.None) }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun PersonNightPreview() = PreviewPage(dark = true, larger = true) {
    PersonPreviewScreen(Work.Failed)
}
