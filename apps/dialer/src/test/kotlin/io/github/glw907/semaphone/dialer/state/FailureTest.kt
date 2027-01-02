package io.github.glw907.semaphone.dialer.state

import android.telecom.DisconnectCause
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class FailureTest {
    private fun cause(code: Int, description: String? = null, reason: String? = null) =
        DisconnectCause(code, "Error code 41", description, reason)

    private fun dialed(cause: DisconnectCause?) = failureOf(cause, dialed = true, connected = false)

    @Test
    fun lineageOSsSentenceIsUsed() {
        assertEquals(
            "Mobile network not available.",
            dialed(cause(DisconnectCause.ERROR, "Mobile network not available."))
        )
        assertEquals(
            "Network is busy. Please try your call again later.",
            dialed(
                cause(
                    DisconnectCause.ERROR,
                    "Network is busy.  Please try your call again later."
                )
            )
        )
    }

    @Test
    fun aTitleAndLaterParagraphsAreLeftOut() {
        val text = "Phone too hot\n\nCan't complete this call. Try again later.\n\nMore here."
        assertEquals(
            "Can't complete this call. Try again later.",
            dialed(cause(DisconnectCause.ERROR, text))
        )
    }

    @Test
    fun aCauseThatSaysNothingStillGetsASentence() {
        assertEquals(NO_REASON, dialed(null))
        assertEquals(NO_REASON, dialed(cause(DisconnectCause.UNKNOWN)))
        assertEquals(NO_REASON, dialed(cause(DisconnectCause.ERROR, "")))
        assertEquals(NO_REASON, dialed(cause(DisconnectCause.ERROR, "CALL_FAILED")))
        assertEquals(NO_REASON, dialed(cause(DisconnectCause.RESTRICTED)))
        assertEquals(NO_REASON, dialed(cause(DisconnectCause.REMOTE)))
        assertEquals(NO_REASON, dialed(cause(99)))
    }

    @Test
    fun aBusyLineSaysSo() {
        assertEquals("The line is busy.", dialed(cause(DisconnectCause.BUSY, "")))
    }

    @Test
    fun aCallEndedFromThisPhoneIsNoFailure() {
        assertNull(dialed(cause(DisconnectCause.LOCAL)))
    }

    @Test
    fun aCodeForTheCarrierIsNoFailure() {
        assertNull(dialed(cause(DisconnectCause.OTHER, reason = "DIALED_MMI")))
    }

    @Test
    fun aCallThatWasAnsweredFailsOnlyWhenTheLineDrops() {
        val dropped = cause(DisconnectCause.ERROR, "Call failed.")
        for (dialed in listOf(true, false)) {
            assertEquals("The call was cut off.", failureOf(dropped, dialed, connected = true))
            assertNull(failureOf(cause(DisconnectCause.REMOTE), dialed, connected = true))
            assertNull(failureOf(null, dialed, connected = true))
        }
    }

    @Test
    fun aCallerWeNeverSpokeToIsNoFailure() {
        assertNull(failureOf(cause(DisconnectCause.ERROR), dialed = false, connected = false))
        assertNull(failureOf(cause(DisconnectCause.MISSED), dialed = false, connected = false))
    }
}
