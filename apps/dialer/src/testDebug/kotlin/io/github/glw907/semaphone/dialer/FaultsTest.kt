package io.github.glw907.semaphone.dialer

import android.content.Intent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

/** The faults are what the proof rests on, so each has to come once and then be gone. */
@RunWith(RobolectricTestRunner::class)
class FaultsTest {
    private val app = RuntimeEnvironment.getApplication().also(::theKeeperAnswers)

    private fun ask(fault: String) =
        CallFaultReceiver().onReceive(app, Intent().putExtra("fault", fault))

    @Test
    fun aStartFailsOnceWhenTold() {
        ask("fail-start")

        val told = Robolectric.setupService(FaultyCallService::class.java)
        assertNull(told.onBind(Intent()))
        told.onUnbind(Intent())

        val next = Robolectric.setupService(FaultyCallService::class.java)
        assertNotNull(next.onBind(Intent()))
        next.onUnbind(Intent())
    }

    @Test
    fun theNoticeOpensThePageUntilItIsToldNotTo() {
        ask("by-notice")
        assertEquals(true, Faults(app).isArmed("by-notice"))
        ask("none")
        assertEquals(false, Faults(app).isArmed("by-notice"))
    }

    @Test
    fun aFaultItDoesNotKnowChangesNothing() {
        ask("../elsewhere")
        assertEquals(false, Faults(app).isArmed("../elsewhere"))
    }
}
