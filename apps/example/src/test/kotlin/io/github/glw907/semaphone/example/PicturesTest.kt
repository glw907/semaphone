package io.github.glw907.semaphone.example

import io.github.glw907.semaphone.design.PictureTest
import org.junit.Test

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
    fun person() = person("person", PersonState(sam.copy(ringsInQuiet = true)))

    @Test
    fun personSaving() =
        person("person-saving", PersonState(sam.copy(texts = 0, calls = 0), Work.Going))

    @Test
    fun personFailed() = person("person-failed", PersonState(sam, Work.Failed))

    @Test
    fun clearHistory() = twoPictures("clear-history") {
        ClearHistoryScreen("Sam", Work.None, onClear = {}, onCancel = {})
    }

    @Test
    fun clearHistoryFailed() = twoPictures("clear-history-failed") {
        ClearHistoryScreen("Sam", Work.Failed, onClear = {}, onCancel = {})
    }

    @Test
    fun deletePerson() = twoPictures("delete-person") {
        DeletePersonScreen("Sam", Work.None, onDelete = {}, onCancel = {})
    }

    @Test
    fun deletePersonGoing() = twoPictures("delete-person-going") {
        DeletePersonScreen("Sam", Work.Going, onDelete = {}, onCancel = {})
    }

    private fun contacts(name: String, state: Reading<List<Person>>) = twoPictures(name) {
        ContactsScreen(state, onOpen = {}, onReadAgain = {})
    }

    private fun person(name: String, state: PersonState) = twoPictures(name) {
        PersonScreen(
            "Sam",
            Reading.Done(state),
            onRingsInQuiet = {},
            onClearHistory = {},
            onDelete = {},
            onReadAgain = {}
        )
    }
}
