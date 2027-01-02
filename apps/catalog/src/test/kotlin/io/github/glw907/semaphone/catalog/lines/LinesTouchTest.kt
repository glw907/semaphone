package io.github.glw907.semaphone.catalog.lines

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.TouchInjectionScope
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.catalog.lists.spokenLines
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.lines.FactLine
import io.github.glw907.semaphone.design.lines.ThreeLine
import io.github.glw907.semaphone.design.lines.TwoLine
import io.github.glw907.semaphone.design.lists.ListPage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/** What a finger and a screen reader do with a line, and how a long one is shortened. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class LinesTouchTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val tapped = mutableListOf<String>()

    private fun show(larger: Boolean = false, page: @Composable BoxScope.() -> Unit) {
        compose.setContent { PreviewPage(dark = false, larger = larger, content = page) }
        compose.waitForIdle()
    }

    private fun touch(gesture: TouchInjectionScope.() -> Unit) {
        compose.onRoot().performTouchInput(gesture)
        compose.waitForIdle()
    }

    private fun TouchInjectionScope.at(x: Int, y: Int) = Offset(x.dp.toPx(), y.dp.toPx())

    private fun spoken() = compose.onRoot().fetchSemanticsNode().spokenLines()

    private fun assertActsOnLift(name: String, y: Int) {
        touch { down(at(5, y)) }
        assertEquals("while the finger is down", emptyList<String>(), tapped)
        touch { up() }
        assertEquals(listOf(name), tapped)
        touch { click(at(405, y)) }
        assertEquals("at the other edge", listOf(name, name), tapped)
        touch {
            down(at(200, y))
            moveBy(Offset(0f, -130.dp.toPx()))
            up()
        }
        assertEquals("after the finger slid off", listOf(name, name), tapped)
    }

    @Test
    fun aTwoLineActsWhenTheFingerLifts() {
        show { Calls(onTap = { tapped += it }) }
        assertActsOnLift("Anna", y = 350)
    }

    @Test
    fun aThreeLineActsWhenTheFingerLifts() {
        show { Messages(onTap = { tapped += it }) }
        assertActsOnLift("Elizabeth Montgomery-Hale", y = 440)
    }

    @Test
    fun aCallIsOneItemWithItsWholeTime() {
        // With Larger text the line drops "last", and a screen reader still says it.
        show(larger = true) { Calls() }
        val lines = spoken()
        val long = "Elizabeth Montgomery-Hale, Missed twice,, last today at 2:10 PM, tap to open"
        assertTrue("$lines", long in lines)
        assertTrue("$lines", "Anna, You called, today at 1:15 PM, tap to open" in lines)
    }

    @Test
    fun aNewMessageSaysNew() {
        show { Messages() }
        val lines = spoken()
        val words = "That would be great. See you at the harbor on Friday."
        assertTrue("$lines", "Anna, $words, New, today at 2:31 PM, tap to open" in lines)
        val read = "Elizabeth Montgomery-Hale, Thanks for the soup!, Yesterday at 3:00 PM"
        assertTrue("$lines", "$read, tap to open" in lines)
    }

    @Test
    fun aFactIsOneItemThatTakesNoTap() {
        show { Facts() }
        val fact = compose.onNodeWithText("LineageOS").assertHasNoClickAction()
        val said = fact.fetchSemanticsNode().config[SemanticsProperties.Text].map { it.text }
        assertEquals(listOf("LineageOS", "24.0,", "December 23"), said)
    }

    private fun layoutOf(name: String): TextLayoutResult {
        val results = mutableListOf<TextLayoutResult>()
        compose
            .onNodeWithText(name, useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(results) }
        return results.single()
    }

    private fun assertWrapsThenBreaks(line: @Composable (String) -> Unit) {
        show {
            ListPage("Names") {
                entry { line(WRAPPED_NAME) }
                entry { line(BROKEN_NAME) }
            }
        }
        val wrapped = layoutOf(WRAPPED_NAME)
        assertEquals(2, wrapped.lineCount)
        assertFalse("the shorter name ends in dots", wrapped.isLineEllipsized(1))
        val broken = layoutOf(BROKEN_NAME)
        assertEquals(2, broken.lineCount)
        assertTrue("the longer name ends in dots", broken.isLineEllipsized(1))
    }

    @Test
    fun aLongNameOfATwoLineWrapsThenBreaks() =
        assertWrapsThenBreaks { TwoLine(it, "Monday", onTap = {}) }

    @Test
    fun aLongNameOfAFactWrapsThenBreaks() = assertWrapsThenBreaks { FactLine(it, "Monday") }

    @Test
    fun aLongNameOfAThreeLineWrapsThenBreaks() =
        assertWrapsThenBreaks { ThreeLine(it, "Bring a dish.", "Today at 9:05 AM", onTap = {}) }

    private fun picture(): Bitmap = compose.runOnUiThread {
        val view = compose.activity.window.decorView
        Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            .also { view.draw(Canvas(it)) }
    }

    /** Whether [long] and [short] are drawn as the same picture, when each is given to [line]. */
    private fun areDrawnAlike(
        long: String,
        short: String,
        larger: Boolean,
        line: @Composable (String) -> Unit
    ): Boolean {
        val words = mutableStateOf(long)
        show(larger) { ListPage("Words") { entry { line(words.value) } } }
        val before = picture()
        compose.runOnIdle { words.value = short }
        compose.waitForIdle()
        return before.sameAs(picture())
    }

    @Composable
    private fun MissedCall(time: String) = TwoLine("Anna", "Missed twice,", onTap = {}, time = time)

    @Test
    fun aTimeThatFitsIsWhole() =
        assertFalse(areDrawnAlike(LAST_TODAY, TODAY, larger = false) { MissedCall(it) })

    @Test
    fun aTimeWithNoRoomDropsLast() =
        assertTrue(areDrawnAlike(LAST_TODAY, TODAY, larger = true) { MissedCall(it) })

    @Test
    fun aDateWithNoRoomDropsTheDayOfTheWeek() = assertTrue(
        areDrawnAlike("Wednesday, January 20", "January 20", larger = true) {
            TwoLine("Open house", it, onTap = {}, time = "at 6:30 PM")
        }
    )

    @Test
    fun wordsTooLongEndAtAWholeWord() = assertTrue(
        areDrawnAlike(
            "That would be great. See you at the harbor on Friday.",
            "That would be great. See you at...",
            larger = false
        ) { ThreeLine("Anna", it, "Today at 2:31 PM", onTap = {}) }
    )
}

private const val LAST_TODAY = "last today at 2:10 PM"
private const val TODAY = "today at 2:10 PM"
