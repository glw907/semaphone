package io.github.glw907.semaphone.example

import io.github.glw907.semaphone.design.PictureTest
import org.junit.Test

/**
 * Every state of every page. [Work.Done] has no picture, because a question then looks as it does
 * while it is [Work.Going], and a person's page as it does at [Work.None].
 */
class PicturesTest : PictureTest() {
    @Test
    fun contacts() = contacts(
        "contacts",
        Reading.Done(
            listOf(
                anna.copy(ringsInQuiet = true),
                Person(2, "Ben Whitaker", texts = 1, calls = 0),
                Person(3, "Elizabeth Montgomery-Hale", texts = 0, calls = 1, ringsInQuiet = true),
                sam
            )
        )
    )

    @Test
    fun contactsWaiting() = contacts("contacts-waiting", Reading.Waiting)

    @Test
    fun contactsFailed() = contacts("contacts-failed", Reading.Failed())

    @Test
    fun contactsTryingAgain() = contacts("contacts-trying-again", Reading.Failed(again = true))

    @Test
    fun contactsEmpty() = contacts("contacts-empty", Reading.Done(emptyList()))

    @Test
    fun person() = person("person", PersonState(sam.copy(ringsInQuiet = true)))

    @Test
    fun personNoHistory() =
        person("person-no-history", PersonState(sam.copy(texts = 0, calls = 0)))

    @Test
    fun personSaving() = person("person-saving", PersonState(sam, Work.Going))

    @Test
    fun personSaveFailed() = person("person-save-failed", PersonState(sam, Work.Failed))

    @Test
    fun personWaiting() = person("person-waiting", Reading.Waiting)

    @Test
    fun personFailed() = person("person-failed", Reading.Failed())

    @Test
    fun personTryingAgain() = person("person-trying-again", Reading.Failed(again = true))

    @Test
    fun personGone() = person("person-gone", Reading.Done(null))

    @Test
    fun clearHistory() = clearHistory("clear-history", Work.None)

    @Test
    fun clearHistoryGoing() = clearHistory("clear-history-going", Work.Going)

    @Test
    fun clearHistoryFailed() = clearHistory("clear-history-failed", Work.Failed)

    @Test
    fun deletePerson() = deletePerson("delete-person", Work.None)

    @Test
    fun deletePersonGoing() = deletePerson("delete-person-going", Work.Going)

    @Test
    fun deletePersonFailed() = deletePerson("delete-person-failed", Work.Failed)

    private fun contacts(name: String, state: Reading<List<Person>>) = twoPictures(name) {
        ContactsScreen(state, onOpen = {}, onReadAgain = {})
    }

    private fun person(name: String, state: PersonState) = person(name, Reading.Done(state))

    private fun person(name: String, state: Reading<PersonState?>) = twoPictures(name) {
        PersonScreen(
            "Sam",
            state,
            onRingsInQuiet = {},
            onClearHistory = {},
            onDelete = {},
            onReadAgain = {}
        )
    }

    private fun clearHistory(name: String, work: Work) = twoPictures(name) {
        ClearHistoryScreen("Sam", work, onClear = {}, onCancel = {})
    }

    private fun deletePerson(name: String, work: Work) = twoPictures(name) {
        DeletePersonScreen("Sam", work, onDelete = {}, onCancel = {})
    }
}
