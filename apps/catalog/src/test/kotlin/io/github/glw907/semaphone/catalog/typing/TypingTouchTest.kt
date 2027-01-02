package io.github.glw907.semaphone.catalog.typing

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
import androidx.compose.runtime.saveable.SaveableStateRegistry
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.catalog.back
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.frames.Corner
import io.github.glw907.semaphone.design.typing.BackAsks
import io.github.glw907.semaphone.design.typing.TypedLine
import io.github.glw907.semaphone.design.typing.TypingPage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/** What a finger, the keyboard, and Back do. Each place is in dp from the top left. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TypingTouchTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun show(keyboard: Dp = 0.dp, page: @Composable BoxScope.() -> Unit) {
        compose.setContent { PreviewPage(dark = false, keyboard = keyboard, content = page) }
        compose.waitForIdle()
    }

    private val field get() = compose.onNode(hasSetTextAction())

    private fun typed() = field.fetchSemanticsNode().config[SemanticsProperties.EditableText].text

    private fun pixels() = field.captureToImage().toPixelMap().buffer.toList()

    private fun type(words: String) {
        field.performTextInput(words)
        compose.waitForIdle()
    }

    private fun tap(words: String) {
        compose.onNodeWithText(words).performClick()
        compose.waitForIdle()
    }

    private fun pressBack(times: Int = 1) {
        compose.back(times)
        compose.waitForIdle()
    }

    @Test
    fun theCornerWordComesWithTheFirstLetterAndGoesWithTheLast() {
        show(keyboard = 314.dp) { NameTyping("") }
        compose.onNodeWithText("Save").assertDoesNotExist()
        type("E")
        compose.onNodeWithText("Save").assertIsDisplayed()
        field.performTextClearance()
        compose.waitForIdle()
        compose.onNodeWithText("Save").assertDoesNotExist()
    }

    @Test
    fun aTypingPageOpensReadyToType() {
        show { NameTyping("Work") }
        field.assertIsFocused()
        type("shop")
        assertEquals("Workshop", typed())
    }

    @Test
    fun aTappedWordWaits() {
        show { ReportTyping(sent = false) }
        tap("Send")
        compose.onNodeWithText("Send").assertDoesNotExist()
        compose.onNodeWithText("Sending…").assertIsDisplayed()
    }

    @Test
    fun aFailureBringsTheWordBackWithItsNote() {
        var failed by mutableStateOf(false)
        show {
            TypingPage(
                "Report a problem",
                "The alarm was quiet",
                onType = {},
                yes = Corner(if (failed) "Send" else "Sending…", onTap = {}, waiting = !failed),
                note = "Couldn't send. Try again.".takeIf { failed },
                mistake = failed
            )
        }
        compose.onNodeWithText("Couldn't send. Try again.").assertDoesNotExist()
        failed = true
        compose.waitForIdle()
        compose.onNodeWithText("Couldn't send. Try again.").assertIsDisplayed()
        compose.onNodeWithText("Send").assertIsDisplayed()
    }

    @Test
    fun typedWordsAreTheSameAfterRecreate() {
        fun show() = compose.activity.setContent { PreviewPage(dark = false) { NameTyping("") } }
        compose.runOnUiThread { show() }
        compose.waitForIdle()
        type("Elizabeth")
        compose.runOnUiThread { compose.activity.recreate() }
        compose.runOnUiThread { show() }
        compose.waitForIdle()
        assertEquals("Elizabeth", typed())
    }

    /** A report that is sent while its page is away must not come back with the page. */
    @Test
    fun wordsTheCallerChangedWhileThePageWasAwayStayChanged() {
        var text by mutableStateOf("")
        var isOpen by mutableStateOf(true)
        show {
            val pages = rememberSaveableStateHolder()
            if (isOpen) pages.SaveableStateProvider("line") { TypedLine(text, { text = it }) }
        }
        type("The alarm was quiet")
        isOpen = false
        compose.waitForIdle()
        text = ""
        isOpen = true
        compose.waitForIdle()
        assertEquals("", typed())
        assertEquals("", text)
    }

    @Test
    fun aSecretIsNotSavedWithThePage() {
        var kept: SaveableStateRegistry? = null
        show {
            kept = LocalSaveableStateRegistry.current
            var text by remember { mutableStateOf("") }
            TypedLine(text, { text = it }, secret = true)
        }
        type("blueberry7")
        val saved = compose.runOnUiThread { kept!!.performSave() }
        assertFalse("blueberry7" in saved.toString())
    }

    @Test
    fun aPastedLineBreakIsNotKept() {
        var text by mutableStateOf("")
        show { TypedLine(text, { text = it }) }
        type("blueberry7\r\n")
        assertEquals("blueberry7", text)
        field.performTextClearance()
        type("Ben\nWhitaker")
        assertEquals("Ben Whitaker", text)
    }

    /** Opens a name that was "Work", counts each time Back asks, and types [more] after it. */
    private fun asksAfter(more: String): Int {
        var asked = 0
        show {
            var text by remember { mutableStateOf("Work") }
            BackAsks(changed = text != "Work", onAsk = { asked++ })
            TypingPage("Name", text, onType = { text = it }, yes = Corner("Save", onTap = {}))
        }
        if (more.isNotEmpty()) type(more)
        pressBack()
        return asked
    }

    @Test
    fun backWithChangedWordsAsks() {
        assertEquals(1, asksAfter("shop"))
        assertFalse(compose.activity.isFinishing)
    }

    @Test
    fun backWithNoChangeDoesNotAsk() {
        assertEquals(0, asksAfter(""))
        assertTrue(compose.activity.isFinishing)
    }

    @Test
    fun cancelReturnsWithTheWordsKept() {
        show { NameOnAStack() }
        type("shop")
        pressBack()
        compose.onNodeWithText("Leave").assertIsDisplayed()
        tap("Cancel")
        assertEquals("Workshop", typed())
    }

    @Test
    fun backOnTheQuestionKeepsTheWordsToo() {
        show { NameOnAStack() }
        type("shop")
        pressBack(times = 2)
        compose.onNodeWithText("Leave").assertIsDisplayed()
        pressBack()
        assertEquals("Workshop", typed())
    }

    @Test
    fun leaveClosesThePageThatWasTypedOn() {
        show { NameOnAStack() }
        type("shop")
        pressBack()
        tap("Leave")
        field.assertDoesNotExist()
        compose.onNodeWithText("Alarm").assertIsDisplayed()
    }

    /** Two secrets with the same number of letters look the same only if no letter shows. */
    @Test
    fun aSecretLineShowsNoLetter() {
        var secret by mutableStateOf("")
        show {
            TypingPage("Mail", secret, { secret = it }, Corner("Next", onTap = {}), secret = true)
        }
        type("blueberry7")
        val first = pixels()
        assertTrue(first.distinct().size > 1)
        field.performTextClearance()
        type("WMWMWMWMWM")
        assertEquals("WMWMWMWMWM", secret)
        assertEquals(first, pixels())
    }

    /** The newest letter of a password field often shows for a moment. */
    @Test
    fun theLetterJustTypedIsADotToo() {
        var secret by mutableStateOf("")
        show {
            TypingPage("Mail", secret, { secret = it }, Corner("Next", onTap = {}), secret = true)
        }
        type("W")
        val wide = pixels()
        field.performTextClearance()
        type("i")
        assertEquals(wide, pixels())
    }

    @Test
    fun theListNarrowsAsLettersAreTyped() {
        show { Finding("") }
        field.assertIsNotFocused()
        compose.onNodeWithText("Anna").assertIsDisplayed()
        type("e")
        compose.onNodeWithText("Anna").assertDoesNotExist()
        compose.onNodeWithText("Ben Whitaker").assertIsDisplayed()
        type("l")
        compose.onNodeWithText("Ben Whitaker").assertDoesNotExist()
        compose.onNodeWithText("Nell Abara").assertIsDisplayed()
    }

    @Test
    fun aSentenceShowsWhenNobodyIsFound() {
        show { Finding("el") }
        val nobody = compose.onNodeWithText("Nobody in Contacts has that name.")
        nobody.assertDoesNotExist()
        type("quent")
        nobody.assertIsDisplayed()
        compose.onNodeWithText("Nell Abara").assertDoesNotExist()
    }

    @Test
    fun aLetterStartsTheListAtItsTop() {
        show(keyboard = 314.dp) { Finding("") }
        compose.onNode(hasScrollToIndexAction()).performScrollToIndex(13)
        type("a")
        compose.onNodeWithText("Anna").assertIsDisplayed()
    }

    @Test
    fun theWholeWidthOfTheLineTakesATap() {
        show { Finding("") }
        field.assertHeightIsAtLeast(48.dp)
        compose.onRoot().performTouchInput { click(Offset(4.dp.toPx(), 190.dp.toPx())) }
        compose.waitForIdle()
        field.assertIsFocused()
    }
}
