package io.github.glw907.semaphone.example

import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The app, with [TestPeople] in place of its own. */
internal class TestApp : ExampleApp() {
    override val people = TestPeople()
}

/** The whole app: what each page says, what opens it, and where Back goes. */
@RunWith(RobolectricTestRunner::class)
@Config(application = TestApp::class)
class ExamplePagesTest {
    @get:Rule val compose = createAndroidComposeRule<ExampleActivity>()

    private lateinit var people: TestPeople

    @Before
    fun findPeople() {
        people = (compose.activity.application as TestApp).people
    }

    @Test
    fun theListWaitsThenSaysWhoThereIs() {
        assertSpoken("Contacts, heading", "Opening…")
        people.finishRead(listOf(anna.copy(ringsInQuiet = true), sam))
        assertSpoken(
            "Contacts, heading",
            "Anna, Always rings, Button, tap to open",
            "Sam, Button, tap to open"
        )
    }

    @Test
    fun theListSaysItFailedAndReadsAgain() {
        people.failRead()
        assertSpoken("Contacts, heading", CONTACTS_FAILED, "Try again, Button")
        tap("Try again")
        assertSpoken("Contacts, heading", "Trying…, Button, disabled")
        people.finishRead(emptyList())
        assertSpoken("Contacts, heading", "Nobody is in your contacts.")
    }

    @Test
    fun aPersonSavesAChoiceAndTheListShowsIt() {
        openSam()
        assertSpoken(*samsPage)
        tap("Always rings")
        assertLine(
            "Always rings, Even during Quiet., state Saving…, Switch, disabled, tap to turn on"
        )
        people.finishSave(Saving.Failed)
        assertLine(
            "Always rings, Couldn't save that. Try again., state Off, Switch, tap to turn on"
        )
        tap("Always rings")
        people.finishSave(Saving.Done)
        assertLine("Always rings, Even during Quiet., state On, Switch, tap to turn off")
        back()
        assertSpoken(
            "Contacts, heading",
            "Anna, Button, tap to open",
            "Sam, Always rings, Button, tap to open"
        )
    }

    @Test
    fun clearingTheHistoryReturnsToThePerson() {
        openSam()
        tap("Clear history")
        assertSpoken(*clearQuestion)
        tap("Clear")
        assertLine("Clearing…, Button, disabled")
        // Back does nothing until the work has ended.
        back()
        assertLine("Clearing…, Button, disabled")
        people.finishSave(Saving.Failed)
        assertLine("Couldn't clear the history. Try again.")
        tap("Clear")
        people.finishSave(Saving.Done)
        assertLine("Clear history, There are no texts or calls., disabled")
    }

    @Test
    fun deletingAPersonReturnsToTheList() {
        openSam()
        tap("Delete this person")
        assertSpoken(*deleteQuestion)
        tap("Delete")
        assertLine("Deleting…, Button, disabled")
        people.finishSave(Saving.Failed)
        assertLine("Couldn't delete Sam. Try again.")
        tap("Delete")
        people.finishSave(Saving.Done)
        assertSpoken("Contacts, heading", "Anna, Button, tap to open")
    }

    @Test
    fun cancelAndBackLeaveAQuestionWithNothingChanged() {
        openSam()
        for (line in listOf("Clear history", "Delete this person")) {
            tap(line)
            tap("Cancel")
            assertSpoken(*samsPage)
            tap(line)
            back()
            assertSpoken(*samsPage)
        }
        assertEquals(0, people.asked)
    }

    @Test
    fun backFromTheListClosesTheApp() {
        back()
        assertTrue(compose.activity.isFinishing)
    }

    @Test
    fun theStackIsTheSameAfterTheActivityIsMadeAgain() {
        openSam()
        tap("Delete this person")
        compose.activityRule.scenario.recreate()
        assertSpoken(*deleteQuestion)
        back()
        assertSpoken(*samsPage)
        back()
        assertSpoken(*contacts)
    }

    private val contacts =
        arrayOf(
            "Contacts, heading",
            "Anna, Button, tap to open",
            "Sam, Button, tap to open"
        )

    private val samsPage =
        arrayOf(
            "Sam, heading",
            "Always rings, Even during Quiet., state Off, Switch, tap to turn on",
            "Clear history, 12 texts and 3 calls, Button, tap to open",
            "Delete this person, Button, tap to open"
        )

    private val clearQuestion =
        arrayOf(
            "Clear history?, heading",
            "All texts and calls with Sam leave this phone.",
            "It can't be undone.",
            "Cancel, Button",
            "Clear, Button"
        )

    private val deleteQuestion =
        arrayOf(
            "Delete Sam?, heading",
            "Their number leaves Contacts. Your texts and calls with them stay.",
            "Cancel, Button",
            "Delete, Button"
        )

    private fun openSam() {
        people.finishRead(listOf(anna, sam))
        tap("Sam")
    }

    private fun back() = compose.runOnUiThread {
        compose.activity.onBackPressedDispatcher.onBackPressed()
    }

    private fun tap(words: String) {
        compose.onNodeWithText(words).performClick()
    }

    private fun assertSpoken(vararg lines: String) =
        assertEquals(lines.joinToString("\n"), spoken().joinToString("\n"))

    private fun assertLine(line: String) {
        val lines = spoken()
        assertTrue(lines.joinToString("\n"), line in lines)
    }

    private fun spoken(): List<String> {
        compose.waitForIdle()
        return compose.onRoot().fetchSemanticsNode().lines()
    }
}
