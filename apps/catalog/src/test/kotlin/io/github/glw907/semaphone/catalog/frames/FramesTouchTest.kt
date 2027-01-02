package io.github.glw907.semaphone.catalog.frames

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.TouchInjectionScope
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.catalog.back
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.frames.Corner
import io.github.glw907.semaphone.design.frames.PlainPage
import io.github.glw907.semaphone.design.frames.QuestionPage
import io.github.glw907.semaphone.design.frames.guarded
import io.github.glw907.semaphone.design.stack.PageStack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/** What a finger and Back do. Each place is in dp from the top left of the display. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class FramesTouchTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private var taps = 0
    private var noTaps = 0
    private val yes = Corner("Delete", onTap = { taps++ })
    private val no = Corner("Cancel", onTap = { noTaps++ })

    private fun show(page: @Composable BoxScope.() -> Unit) {
        compose.setContent { PreviewPage(dark = false, content = page) }
        compose.waitForIdle()
    }

    private fun touch(gesture: TouchInjectionScope.() -> Unit) =
        compose.onRoot().performTouchInput(gesture)

    private fun TouchInjectionScope.at(x: Int, y: Int) = Offset(x.dp.toPx(), y.dp.toPx())

    private fun assertActsOnLift(x: Int, y: Int) {
        touch { down(at(x, y)) }
        compose.waitForIdle()
        assertEquals(0, taps)
        touch { up() }
        compose.waitForIdle()
        assertEquals(1, taps)
    }

    private fun assertNothingAfterSlidingOff(x: Int, y: Int, toY: Int) {
        touch {
            down(at(x, y))
            moveTo(at(x, toY))
            up()
        }
        compose.waitForIdle()
        assertEquals(0, taps)
    }

    @Test
    fun aCornerWordActsWhenTheFingerLifts() {
        show { PlainPage("Sam", yes = yes) {} }
        assertActsOnLift(340, 812)
    }

    @Test
    fun aCornerWordDoesNothingWhenTheFingerSlidesOff() {
        show { PlainPage("Sam", yes = yes) {} }
        assertNothingAfterSlidingOff(340, 812, toY = 600)
    }

    @Test
    fun aTitleOpensWhenTheFingerLifts() {
        show { PlainPage("Sam", onTitle = { taps++ }) {} }
        // The arrow's end of the line, which is far from the words.
        assertActsOnLift(400, 89)
    }

    @Test
    fun aTitleStaysWhenTheFingerSlidesOff() {
        show { PlainPage("Sam", onTitle = { taps++ }) {} }
        assertNothingAfterSlidingOff(60, 89, toY = 300)
    }

    @Test
    fun aCornerWordAloneTakesItsHalfOfThePage() {
        show { PlainPage("Sam", yes = yes) {} }
        touch { click(at(195, 812)) }
        compose.waitForIdle()
        assertEquals(0, taps)
        touch { click(at(215, 812)) }
        compose.waitForIdle()
        assertEquals(1, taps)
    }

    @Test
    fun aWaitingCornerWordTakesNoTap() {
        show { PlainPage("Sam", yes = yes.copy(word = "Sending…", waiting = true), no = no) {} }
        touch { click(at(340, 812)) }
        compose.waitForIdle()
        assertEquals(0, taps)
        touch { click(at(60, 812)) }
        compose.waitForIdle()
        assertEquals(1, noTaps)
    }

    @Test
    fun backOnAQuestionIsItsNo() {
        show { QuestionPage("Delete Sam?", yes, no) }
        compose.back()
        compose.waitForIdle()
        assertEquals(1, noTaps)
        assertEquals(0, taps)
        assertEquals(false, compose.activity.isFinishing)
    }

    @Test
    fun aSecondBackBeforeTheQuestionLeavesKeepsThePageUnderIt() {
        val stack = mutableStateListOf("Calls", "Sam", "Delete Sam?")
        show {
            PageStack(stack) { page ->
                val leave = Corner("Cancel", onTap = { stack.remove("Delete Sam?") })
                if (page == "Delete Sam?") QuestionPage(page, yes, leave) else PlainPage(page) {}
            }
        }
        compose.back(times = 2)
        compose.waitForIdle()
        assertEquals(listOf("Calls", "Sam"), stack)
    }

    @Test
    fun backDoesNothingWhileTheNoWaits() {
        show { QuestionPage("Delete Sam?", yes, no.copy(waiting = true)) }
        compose.back()
        compose.waitForIdle()
        assertEquals(0, noTaps)
        assertEquals(false, compose.activity.isFinishing)
    }

    @Test
    fun theTintOfAQuickTapStaysATenthOfASecond() {
        show { PlainPage("Sam", yes = yes) {} }
        assertTintStaysAfterAQuickTap()
    }

    @Test
    fun theTintStaysWhenTheTapMakesTheWordWait() {
        var isSending by mutableStateOf(false)
        show {
            val word = if (isSending) "Sending…" else "Send"
            PlainPage("Sam", yes = Corner(word, onTap = { isSending = true }, isSending)) {}
        }
        assertTintStaysAfterAQuickTap()
        assertEquals(true, isSending)
    }

    /**
     * Taps the word at the right for 16 ms, and reads a place beside it. The test's clock moves in
     * whole frames of 16 ms, and rounds any other time up unless it is told not to.
     */
    private fun assertTintStaysAfterAQuickTap() {
        val plain = colorAt(x = 220, y = 790)
        compose.mainClock.autoAdvance = false
        touch { down(at(340, 812)) }
        compose.mainClock.advanceTimeBy(16)
        val tinted = colorAt(x = 220, y = 790)
        assertNotEquals("tinted at once", plain, tinted)
        touch { up() }
        compose.mainClock.advanceTimeBy(83, ignoreFrameDuration = true)
        assertEquals("after 99 ms", tinted, colorAt(x = 220, y = 790))
        compose.mainClock.advanceTimeBy(48)
        assertEquals("once it is over", plain, colorAt(x = 220, y = 790))
    }

    @Test
    fun theTintStaysAsLongAsTheFinger() {
        show { PlainPage("Sam", yes = yes) {} }
        val plain = colorAt(x = 220, y = 790)
        compose.mainClock.autoAdvance = false
        touch { down(at(340, 812)) }
        compose.mainClock.advanceTimeBy(400)
        assertNotEquals(plain, colorAt(x = 220, y = 790))
        touch { up() }
        compose.mainClock.advanceTimeBy(40)
        assertEquals(plain, colorAt(x = 220, y = 790))
    }

    private fun colorAt(x: Int, y: Int): Int = compose.runOnUiThread {
        val view = compose.activity.window.decorView
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        val density = view.resources.displayMetrics.density
        bitmap.getPixel((x * density).toInt(), (y * density).toInt())
    }

    @Test
    fun aGuardedPageTakesNoTapInItsFirstSecond() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            PreviewPage(dark = false) { PlainPage("Sam", Modifier.guarded(), yes = yes) {} }
        }
        compose.mainClock.advanceTimeBy(900)
        touch { click(at(340, 812)) }
        compose.mainClock.advanceTimeBy(50)
        assertEquals("a tap in the first second", 0, taps)

        touch { down(at(340, 812)) }
        compose.mainClock.advanceTimeBy(300)
        touch { up() }
        compose.mainClock.advanceTimeBy(50)
        assertEquals("a finger down since the first second", 0, taps)

        touch { click(at(340, 812)) }
        compose.mainClock.advanceTimeBy(50)
        assertEquals("a tap after it", 1, taps)
    }
}
