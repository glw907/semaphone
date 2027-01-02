package io.github.glw907.semaphone.dialer.state

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class CurrentCallsTest {
    private val live = OneCall(1, "Anna Beck", Stage.LIVE)
    private val failed = live.copy(stage = Stage.ENDED, failure = "The line is busy.")

    @After
    fun forget() {
        CurrentCalls.connect(FakeCalls()) {}
        CurrentCalls.release()
    }

    @Test
    fun theCallsGoWithTheService() {
        for (stage in Stage.entries) {
            CurrentCalls.connect(FakeCalls(live.copy(stage = stage))) {}
            CurrentCalls.release()
            assertNull("$stage", CurrentCalls.calls.value)
        }
    }

    @Test
    fun aFailureStaysToBeRead() {
        val calls = FakeCalls(failed)
        CurrentCalls.connect(calls) {}
        CurrentCalls.release()
        assertSame(calls, CurrentCalls.calls.value)
    }

    @Test
    fun aServiceThatIsGoneHearsOfNoPage() {
        var shown = 0
        CurrentCalls.connect(FakeCalls(failed)) { shown++ }
        CurrentCalls.pageShown()
        CurrentCalls.release()
        CurrentCalls.pageShown()
        assertEquals(1, shown)
    }
}
