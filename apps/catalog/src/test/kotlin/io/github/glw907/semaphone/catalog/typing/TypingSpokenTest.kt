package io.github.glw907.semaphone.catalog.typing

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTextInput
import io.github.glw907.semaphone.catalog.frames.spoken
import io.github.glw907.semaphone.design.Page
import io.github.glw907.semaphone.design.typing.LeaveQuestionPage
import io.github.glw907.semaphone.design.typing.TypedLine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/** What a screen reader says for each item, in order. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TypingSpokenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun said(page: @Composable () -> Unit): List<String> {
        compose.setContent { Page { page() } }
        return compose.onRoot().fetchSemanticsNode().spoken()
    }

    private fun typed() = compose.onNode(hasSetTextAction()).fetchSemanticsNode().config

    /** Every word that the page tells a screen reader, whatever it is for. */
    private fun SemanticsNode.everything(): String =
        config.joinToString { "${it.key.name}=${it.value}" } + children.map { it.everything() }

    @Test
    fun aTypedLineKeepsItsNameOnceWordsAreTyped() {
        val said = said { TypedLine("Ben", onType = {}, ghost = "Find a name", note = "Any name.") }
        assertEquals(listOf("Find a name", "Any name."), said)
        assertEquals("Ben", typed()[SemanticsProperties.EditableText].text)
    }

    @Test
    fun anEmptyLineSaysItsGhostWordOnce() {
        assertEquals(1, said { Finding("") }.count { "Find a name" in it })
        assertEquals("", typed()[SemanticsProperties.EditableText].text)
    }

    @Test
    fun aTypingPageSaysItsTitleItsLineAndItsWord() {
        val said = said { NameTyping("Elizabeth Montgomery") }
        assertEquals(listOf("Name, heading", "Name", "Save, button"), said)
        assertEquals("Elizabeth Montgomery", typed()[SemanticsProperties.EditableText].text)
    }

    @Test
    fun aGhostWordUnlikeTheTitleIsSaidToo() =
        assertEquals(listOf("Another city, heading", "Another city, City"), said { CityTyping() })

    @Test
    fun aMistakeIsSaidAsSoonAsItShows() {
        assertEquals("Couldn't join. Check the password.", said { CafeTyping() }[2])
        val note = compose.onNodeWithText("Couldn't join. Check the password.")
        val region = note.fetchSemanticsNode().config.getOrNull(SemanticsProperties.LiveRegion)
        assertEquals(LiveRegionMode.Polite, region)
    }

    /** Such as "Sent.", which a person who doesn't see the page would miss. */
    @Test
    fun aNoteThatChangesIsSaidAsSoonAsItShows() {
        var note by mutableStateOf("This is public.")
        said { TypedLine("", onType = {}, note = note) }
        assertFalse("LiveRegion=Polite" in compose.onRoot().fetchSemanticsNode().everything())
        note = "Sent."
        compose.waitForIdle()
        val region = compose.onNodeWithText("Sent.").fetchSemanticsNode().config
        assertEquals(LiveRegionMode.Polite, region.getOrNull(SemanticsProperties.LiveRegion))
    }

    @Test
    fun aWaitingWordSaysThatItIsOff() = assertEquals(
        listOf(
            "Report a problem, heading",
            "Report a problem",
            "This is public. Leave out names.",
            "Sending…, button, disabled"
        ),
        said { ReportTyping() }
    )

    @Test
    fun nobodyFoundIsSaidAsSoonAsItShows() {
        assertEquals("Nobody in Contacts has that name.", said { Finding("quent") }.last())
        val regions = compose.onRoot().fetchSemanticsNode().everything()
        assertTrue("LiveRegion=Polite" in regions)
    }

    @Test
    fun aSecretLineSpeaksNoLetter() {
        said { SecretTyping() }
        compose.onNode(hasSetTextAction()).performTextInput("qz")
        compose.waitForIdle()
        val everything = compose.onRoot().fetchSemanticsNode().everything()
        assertFalse(everything, "blueberry" in everything || "qz" in everything)
        assertTrue(SemanticsProperties.Password in typed())
        assertEquals("•".repeat(12), typed()[SemanticsProperties.EditableText].text)
    }

    @Test
    fun theQuestionSaysItsWords() = assertEquals(
        listOf(
            "Leave without\nsaving?, heading",
            "What you changed on this page will be lost.",
            "Cancel, button",
            "Leave, button"
        ),
        said { LeaveQuestionPage(onLeave = {}, onCancel = {}) }
    )
}
