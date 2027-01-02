package io.github.glw907.semaphone.example

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.frames.PlainPage
import io.github.glw907.semaphone.design.lines.Tone
import io.github.glw907.semaphone.design.lines.TwoLine
import io.github.glw907.semaphone.design.lists.EmptySentence
import io.github.glw907.semaphone.design.lists.ListPage
import io.github.glw907.semaphone.design.lists.OneLine

internal const val CONTACTS_FAILED = "Couldn't open your contacts. Wait a moment, then try again."

private const val TITLE = "Contacts"

@Composable
internal fun ContactsPage(
    people: People,
    onOpen: (Person) -> Unit,
    viewModel: ContactsViewModel = viewModel { ContactsViewModel(people) }
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ContactsScreen(state, onOpen, viewModel::readAgain)
}

/** Everyone, with the ones who ring during Quiet marked. */
@Composable
internal fun ContactsScreen(
    state: Reading<List<Person>>,
    onOpen: (Person) -> Unit,
    onReadAgain: () -> Unit
) {
    when (state) {
        Reading.Waiting -> WaitingPage(TITLE)
        is Reading.Failed -> FailedPage(TITLE, CONTACTS_FAILED, state, onReadAgain)
        is Reading.Done -> PeopleList(state.value, onOpen)
    }
}

@Composable
private fun PeopleList(people: List<Person>, onOpen: (Person) -> Unit) {
    if (people.isEmpty()) {
        PlainPage(TITLE) { EmptySentence("Nobody is in your contacts.") }
        return
    }
    ListPage(TITLE) {
        entries(people, key = { it.id }) { person ->
            if (person.ringsInQuiet) {
                TwoLine(
                    person.name,
                    RINGS_IN_QUIET,
                    onTap = { onOpen(person) },
                    tone = Tone.Wisteria
                )
            } else {
                OneLine(person.name, onTap = { onOpen(person) })
            }
        }
    }
}

private val previewPeople =
    listOf(
        Person(1, "Anna", texts = 40, calls = 6, ringsInQuiet = true),
        Person(2, "Ben Whitaker", texts = 1, calls = 0)
    )

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun ContactsPreview() = PreviewPage(dark = false) {
    ContactsScreen(Reading.Done(previewPeople), onOpen = {}, onReadAgain = {})
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun ContactsNightPreview() = PreviewPage(dark = true, larger = true) {
    ContactsScreen(Reading.Done(previewPeople), onOpen = {}, onReadAgain = {})
}
