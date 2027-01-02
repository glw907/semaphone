package io.github.glw907.semaphone.catalog.calls

import android.os.Looper
import android.view.accessibility.AccessibilityManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.TouchInjectionScope
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.catalog.back
import io.github.glw907.semaphone.catalog.frames.spoken
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.calls.AlarmPage
import io.github.glw907.semaphone.design.calls.CallingPage
import io.github.glw907.semaphone.design.calls.InCallPage
import io.github.glw907.semaphone.design.calls.TonesPage
import io.github.glw907.semaphone.design.frames.Corner
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.GraphicsMode

/** What a finger does. Each place is in dp from the top left of the display. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CallsTouchTest {
    /**
     * Runs what Compose leaves waiting when a page closes with the clock held. Robolectric throws
     * it away after each test, and Compose goes on waiting for it, so no page that a later class
     * opens would ever change. It goes outside [compose], which closes the page.
     */
    @get:Rule(order = 0)
    val nothingLeftWaiting = object : ExternalResource() {
        override fun after() = shadowOf(Looper.getMainLooper()).idle()
    }

    @get:Rule(order = 1)
    val compose = createAndroidComposeRule<ComponentActivity>()

    /** What the page was told to do, in order. */
    private val log = mutableListOf<String>()

    private var isShown by mutableStateOf(true)
    private var isBlack by mutableStateOf(false)

    @Before
    fun holdTheClock() {
        compose.mainClock.autoAdvance = false
    }

    private fun show(page: @Composable BoxScope.() -> Unit) {
        compose.setContent { PreviewPage(dark = false) { if (isShown) page() } }
        pass(50)
    }

    private fun pass(milliseconds: Long) = compose.mainClock.advanceTimeBy(milliseconds)

    /** With the clock held, nothing else tells the page that a value has changed. */
    private fun change(values: () -> Unit) {
        values()
        Snapshot.sendApplyNotifications()
        pass(50)
    }

    private fun passFirstSecond() = pass(1000)

    private fun touch(gesture: TouchInjectionScope.() -> Unit) {
        compose.onRoot().performTouchInput(gesture)
        pass(50)
    }

    private fun TouchInjectionScope.at(x: Int, y: Int) = Offset(x.dp.toPx(), y.dp.toPx())

    private fun tap(x: Int, y: Int) = touch { click(at(x, y)) }

    private fun slide(from: Int, to: Int) = touch {
        down(at(from, LINE))
        moveTo(at((from + to) / 2, LINE))
        moveTo(at(to, LINE))
        up()
    }

    private fun assertLog(vararg calls: String) = assertEquals(calls.toList(), log)

    private fun assertShown(words: String, isThere: Boolean) =
        assertEquals(words, isThere, compose.onAllNodesWithText(words).fetchSemanticsNodes().any())

    @Composable
    private fun Calling(locked: Boolean = false, text: Boolean = true) = CallingPage(
        "Anna",
        "Calling from Mobile",
        onAnswer = { log += "answer" },
        onDecline = { log += "decline" },
        onDeclineAndText = { log += "text" }.takeIf { text },
        locked = locked,
        black = isBlack
    )

    @Composable
    private fun InCall() =
        InCallPage("Anna", "Mobile, 0:00", Corner("End", onTap = { log += "end" })) {}

    @Composable
    private fun Alarm() =
        AlarmPage("7:00", "Wednesday morning", "December 30", { log += "stop" }, onSnooze = {
            log += "snooze"
        })

    @Composable
    private fun Tones() = TonesPage(
        "",
        onKey = { log += "$it" },
        onLift = { log += "lift" },
        Corner("End", onTap = { log += "end" })
    )

    /** Presses Back on [page], over a page that would hear it. */
    private fun assertBackDoesNothing(page: @Composable () -> Unit) {
        show {
            BackHandler { log += "back" }
            page()
        }
        compose.back()
        pass(50)
        assertLog()
        compose.runOnUiThread { assertFalse(compose.activity.isFinishing) }
    }

    @Test
    fun backDoesNothingWhileACallRings() = assertBackDoesNothing { Calling() }

    @Test
    fun backDoesNothingOnALockedPhone() = assertBackDoesNothing { Calling(locked = true) }

    @Test
    fun backDoesNothingOnABlackPage() {
        isBlack = true
        assertBackDoesNothing { Calling(locked = true) }
    }

    @Test
    fun backDoesNothingWhileAnAlarmRings() = assertBackDoesNothing { Alarm() }

    @Test
    fun backLeavesACall() {
        show {
            BackHandler { log += "back" }
            InCall()
        }
        compose.back()
        pass(50)
        assertLog("back")
    }

    /** Taps at 340, 812 before the first second is over, across its end, and after it. */
    private fun assertFirstSecond(acts: String) {
        pass(800)
        tap(340, 812)
        assertLog()
        touch { down(at(340, 812)) }
        pass(300)
        touch { up() }
        assertLog()
        tap(340, 812)
        assertLog(acts)
    }

    @Test
    fun aRingingCallTakesNoTapInItsFirstSecond() {
        show { Calling() }
        assertFirstSecond("answer")
    }

    @Test
    fun anAlarmTakesNoTapInItsFirstSecond() {
        show { Alarm() }
        assertFirstSecond("stop")
    }

    @Test
    fun aLockedPhoneTakesNoSlideInItsFirstSecond() {
        show { Calling(locked = true) }
        slide(MIDDLE, 379)
        assertLog()
        passFirstSecond()
        slide(MIDDLE, 379)
        assertLog("answer")
    }

    @Test
    fun thePageAfterAnswerTakesNoTapInItsFirstSecond() {
        var hasAnswered by mutableStateOf(false)
        show {
            if (hasAnswered) {
                InCall()
            } else {
                CallingPage("Anna", "Calling from Mobile", { hasAnswered = true }, onDecline = {})
            }
        }
        passFirstSecond()
        tap(340, 812)
        assertTrue(hasAnswered)
        assertFirstSecond("end")
    }

    @Test
    fun eachWordActsAtOneTapWhenUnlocked() {
        show { Calling() }
        passFirstSecond()
        tap(60, 812)
        tap(200, 690)
        tap(340, 812)
        assertLog("decline", "text", "answer")
    }

    @Test
    fun theAlarmsLinesAct() {
        show { Alarm() }
        passFirstSecond()
        tap(60, 812)
        assertLog()
        tap(200, 690)
        assertLog("snooze")
    }

    @Test
    fun declineAndTextActsAtOneTapOnALockedPhone() {
        showLocked()
        tap(160, 648)
        assertLog("text")
    }

    @Test
    fun withNothingToTextThereIsNoSuchLine() {
        show { Calling(text = false) }
        passFirstSecond()
        assertShown("Decline and text", false)
        tap(200, 690)
        assertLog()
    }

    /** Every rule of the slider, which holds on the locked page and on a page of its own. */
    private fun assertSlides() {
        // Of the 162 it can go, 93 percent is 150.7.
        slide(MIDDLE, MIDDLE + 150)
        assertLog()
        pass(400)
        slide(MIDDLE, MIDDLE - 150)
        assertLog()
        pass(400)
        // Each of these goes far enough to act, had it started on the diamond.
        slide(MIDDLE - 60, 400)
        slide(MIDDLE + 60, 10)
        tap(MIDDLE, LINE)
        assertLog()
        // It is back in the middle, or this one would start off it.
        slide(MIDDLE, MIDDLE + 152)
        assertLog("answer")
    }

    private fun showLocked() {
        show { Calling(locked = true) }
        passFirstSecond()
    }

    private fun showSlider() = show {
        Slider(onDecline = { log += "decline" }, onAnswer = { log += "answer" })
    }

    @Test
    fun aSlideOnALockedPhone() {
        showLocked()
        assertSlides()
    }

    @Test
    fun aSlideOnAPageOfItsOwn() {
        showSlider()
        assertSlides()
    }

    @Test
    fun aSlideToTheLeftDeclines() {
        showLocked()
        slide(MIDDLE, MIDDLE - 152)
        assertLog("decline")
    }

    @Test
    fun aTouchOnADiamondThatHasChosenDoesNotChooseAgain() {
        showSlider()
        slide(MIDDLE, 379)
        pass(400)
        tap(MIDDLE + 162, LINE)
        assertLog("answer")
        pass(400)
        slide(MIDDLE, MIDDLE - 152)
        assertLog("answer", "decline")
    }

    @Test
    fun aSlideThatComesBackDoesNothing() {
        showSlider()
        touch {
            down(at(MIDDLE, LINE))
            moveTo(at(379, LINE))
            moveTo(at(MIDDLE + 20, LINE))
            up()
        }
        assertLog()
    }

    @Test
    fun aSlideThatIsCancelledDoesNothing() {
        showSlider()
        touch {
            down(at(MIDDLE, LINE))
            moveTo(at(379, LINE))
            cancel()
        }
        assertLog()
        pass(400)
        slide(MIDDLE, 379)
        assertLog("answer")
    }

    private fun assertTwoTaps(x: Int, again: String, other: String, acts: String) {
        tap(x, WORDS)
        pass(200)
        assertShown(again, true)
        assertShown(other, false)
        pass(3500)
        assertShown(again, true)
        pass(600)
        assertShown(again, false)
        tap(x, WORDS)
        assertLog()
        tap(x, WORDS)
        assertLog(acts)
    }

    @Test
    fun twoTapsAnswer() {
        showLocked()
        assertTwoTaps(340, TO_ANSWER, TO_DECLINE, "answer")
    }

    @Test
    fun twoTapsDecline() {
        showLocked()
        assertTwoTaps(60, TO_DECLINE, TO_ANSWER, "decline")
    }

    @Test
    fun twoTapsOnAPageOfItsOwn() {
        showSlider()
        assertTwoTaps(340, TO_ANSWER, TO_DECLINE, "answer")
    }

    @Test
    fun aTapOnEachWordDoesNothing() {
        showLocked()
        tap(340, WORDS)
        tap(60, WORDS)
        pass(200)
        assertLog()
        assertShown(TO_ANSWER, false)
        assertShown(TO_DECLINE, true)
    }

    @Test
    fun aTouchOnTheDiamondForgetsATap() {
        showLocked()
        tap(340, WORDS)
        tap(MIDDLE, LINE)
        tap(340, WORDS)
        assertLog()
    }

    /** The same calls that Android makes when a person turns a screen reader on or off. */
    private fun turnScreenReader(isOn: Boolean) = compose.runOnUiThread {
        val manager = compose.activity.getSystemService(AccessibilityManager::class.java)
        shadowOf(manager).setTouchExplorationEnabled(isOn)
    }

    @Test
    fun aScreenReaderGetsTheUnlockedPage() {
        turnScreenReader(true)
        showLocked()
        tap(340, WORDS)
        assertShown(TO_ANSWER, false)
        tap(340, 812)
        assertLog("answer")
    }

    @Test
    fun aScreenReaderTurnedOnLaterGetsTheUnlockedPage() {
        showLocked()
        tap(340, 812)
        assertLog()
        change { turnScreenReader(true) }
        passFirstSecond()
        tap(340, 812)
        assertLog("answer")
    }

    @Test
    fun aScreenReaderGetsPlainWordsOnAPageOfTheirOwn() {
        turnScreenReader(true)
        showSlider()
        tap(340, 812)
        tap(60, 812)
        assertLog("answer", "decline")
    }

    @Test
    fun blackTakesNoTouchAndStartsTheFirstSecondAgain() {
        show { Calling() }
        passFirstSecond()
        change { isBlack = true }
        pass(1500)
        assertEquals(emptyList<String>(), compose.onRoot().fetchSemanticsNode().spoken())
        tap(340, 812)
        tap(60, 812)
        tap(200, 690)
        assertLog()
        change { isBlack = false }
        assertFirstSecond("answer")
    }

    @Test
    fun aSlideEndsWhenThePageTurnsBlack() {
        showLocked()
        touch {
            down(at(MIDDLE, LINE))
            moveTo(at(379, LINE))
        }
        change { isBlack = true }
        touch { up() }
        assertLog()
    }

    @Test
    fun aToneLastsFromTheTouchToTheLift() {
        show { Tones() }
        touch { down(at(80, 340)) }
        assertLog("1")
        pass(700)
        assertLog("1")
        touch { up() }
        pass(700)
        assertLog("1", "lift")
    }

    @Test
    fun aToneEndsWhenTheTouchIsCancelled() {
        show { Tones() }
        touch {
            down(at(80, 340))
            cancel()
        }
        pass(700)
        assertLog("1", "lift")
    }

    @Test
    fun aToneEndsWhenThePageGoes() {
        show { Tones() }
        touch { down(at(80, 340)) }
        change { isShown = false }
        assertLog("1", "lift")
    }

    @Test
    fun theKeypadsCornerWordEndsTheCall() {
        show { Tones() }
        tap(340, 812)
        assertLog("end")
    }

    private companion object {
        const val MIDDLE = 206
        const val LINE = 812
        const val WORDS = 750
        const val TO_ANSWER = "Tap again to answer"
        const val TO_DECLINE = "Tap again to decline"
    }
}
