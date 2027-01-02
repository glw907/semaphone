package io.github.glw907.semaphone.dialer

import io.github.glw907.semaphone.dialer.state.OneCall
import io.github.glw907.semaphone.dialer.state.Stage
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WatchdogTest {
    private val main = ArrayDeque<() -> Unit>()
    private var mainHangs = false
    private var ended = 0
    private var inCall = false
    private var held = false
    private val watchdog: Watchdog = Watchdog(
        askMain = { main.add(it) },
        mainIsLate = { safety.mainIsLate() },
        act = { ended++ }
    )
    private val safety: CallSafety = CallSafety(
        watchdog,
        hold = { held = true },
        letGo = { held = false },
        openPage = {},
        inCall = { inCall }
    )

    /** Lets that long go by, with the main thread at work unless it hangs. */
    private fun pass(seconds: Double) = repeat((seconds * 1000 / Watchdog.TICK).toInt()) {
        if (ended > 0) return
        watchdog.tick()
        if (!mainHangs) while (main.isNotEmpty()) main.removeFirst()()
    }

    private val ringing = OneCall(1, "Anna Beck", Stage.RINGING)
    private val silenced = ringing.copy(silenced = true)

    @Test
    fun itActsAfterThreeSecondsOfStallWithACall() {
        safety.changed(listOf(ringing))
        watchdog.pageShown()
        pass(1.0)
        mainHangs = true
        pass(3.0)
        assertEquals(0, ended)
        pass(0.25)
        assertEquals(1, ended)
    }

    @Test
    fun aStallThatEndsInTimeStartsTheCountAgain() {
        safety.changed(listOf(ringing))
        watchdog.pageShown()
        repeat(3) {
            mainHangs = true
            pass(2.75)
            mainHangs = false
            pass(0.5)
        }
        assertEquals(0, ended)
    }

    @Test
    fun itActsAfterFourSecondsWithNoPage() {
        safety.changed(listOf(ringing))
        pass(4.0)
        assertEquals(0, ended)
        pass(0.25)
        assertEquals(1, ended)
    }

    @Test
    fun itNeverActsForAPageThatHasShown() {
        safety.changed(listOf(ringing))
        pass(3.5)
        watchdog.pageShown()
        pass(60.0)
        assertEquals(0, ended)
    }

    @Test
    fun aSecondCallNeedsThePageAgain() {
        safety.changed(listOf(ringing))
        watchdog.pageShown()
        safety.changed(listOf(ringing.copy(stage = Stage.LIVE), ringing.copy(id = 2)))
        pass(4.25)
        assertEquals(1, ended)
    }

    @Test
    fun aCallThatOnlyChangesNeedsNoNewPage() {
        safety.changed(listOf(ringing))
        watchdog.pageShown()
        safety.changed(listOf(ringing.copy(stage = Stage.LIVE)))
        pass(60.0)
        assertEquals(0, ended)
    }

    @Test
    fun itActsOnAStartThatHangsBeforeAnyCall() {
        safety.callComing()
        mainHangs = true
        pass(3.25)
        assertEquals(1, ended)
    }

    @Test
    fun itDoesNotActWithNoCall() {
        mainHangs = true
        safety.changed(emptyList())
        pass(60.0)
        assertEquals(0, ended)
    }

    @Test
    fun itStopsOnceTheLastCallHasEnded() {
        safety.changed(listOf(ringing))
        safety.changed(listOf(ringing.copy(stage = Stage.ENDED)))
        mainHangs = true
        pass(60.0)
        assertEquals(0, ended)
    }

    @Test
    fun itActsAfterThreeSecondsOfStallWhenTheOnlyCallIsSilenced() {
        safety.changed(listOf(silenced))
        pass(1.0)
        mainHangs = true
        pass(3.0)
        assertEquals(0, ended)
        pass(0.25)
        assertEquals(1, ended)
        assertFalse("LineageOS's page isn't asked for", held)
    }

    @Test
    fun aSilencedCallNeedsNoPage() {
        safety.callComing()
        safety.changed(listOf(silenced))
        pass(60.0)
        assertEquals(0, ended)
    }

    @Test
    fun aSilencedCallDoesNotInheritTheWaitForAnotherCallsPage() {
        val other = ringing.copy(id = 2)
        safety.changed(listOf(silenced, other))
        pass(3.0)
        safety.changed(listOf(silenced, other.copy(stage = Stage.ENDED)))
        pass(60.0)
        assertEquals(0, ended)
    }

    @Test
    fun aSilencedCallThatIsAnsweredNeedsAPage() {
        safety.changed(listOf(silenced))
        safety.changed(listOf(silenced.copy(stage = Stage.LIVE)))
        pass(4.25)
        assertEquals(1, ended)
    }

    @Test
    fun itActsWhenTheNextCallHangsAsItArrives() {
        safety.changed(listOf(ringing))
        safety.changed(emptyList())
        safety.callComing()
        mainHangs = true
        pass(3.25)
        assertEquals(1, ended)
    }

    @Test
    fun itActsWhenACallComesToAMainThreadThatAlreadyHangs() {
        safety.changed(listOf(ringing))
        safety.changed(listOf(ringing.copy(stage = Stage.ENDED)))
        mainHangs = true
        pass(1.5)
        assertFalse(held)
        // Nothing tells us of it, because Telecom only tells the main thread.
        inCall = true
        pass(0.25)
        assertTrue("the keeper is held before the act", held)
        pass(3.0)
        assertEquals(0, ended)
        pass(0.25)
        assertEquals(1, ended)
    }

    @Test
    fun itDoesNotActBetweenCallsWhileTheMainThreadAnswers() {
        safety.changed(listOf(ringing))
        safety.changed(emptyList())
        inCall = true
        pass(60.0)
        assertFalse(held)
        assertEquals(0, ended)
    }

    @Test
    fun itsThreadTicksWhileThereIsSomethingToWatch() {
        val acted = CountDownLatch(1)
        val running = Watchdog(askMain = {}, act = acted::countDown)
        running.start()
        try {
            assertFalse(acted.await(3500, TimeUnit.MILLISECONDS))
            running.watch(true)
            assertTrue(acted.await(10, TimeUnit.SECONDS))
        } finally {
            running.stop()
        }
    }

    @Test
    fun itDoesNotActOnceStopped() {
        safety.changed(listOf(ringing))
        watchdog.stop()
        mainHangs = true
        pass(60.0)
        assertEquals(0, ended)
    }
}
