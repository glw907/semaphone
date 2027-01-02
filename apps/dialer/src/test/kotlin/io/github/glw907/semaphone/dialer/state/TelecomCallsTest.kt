package io.github.glw907.semaphone.dialer.state

import android.net.Uri
import android.os.Bundle
import android.telecom.Call
import android.telecom.TelecomManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class TelecomCallsTest {
    private val number: Uri = Uri.fromParts("tel", "+19075550142", null)
    private val allowed = TelecomManager.PRESENTATION_ALLOWED

    @Test
    fun aSavedNameComesBeforeTheNumber() {
        assertEquals("Anna Beck", who("Anna Beck", allowed, number))
        assertEquals("+19075550142", who(null, allowed, number))
        assertEquals("+19075550142", who(" ", allowed, number))
    }

    @Test
    fun aHiddenNumberIsNeverShown() {
        assertEquals("Hidden number", who(null, TelecomManager.PRESENTATION_RESTRICTED, number))
        assertEquals("Payphone", who(null, TelecomManager.PRESENTATION_PAYPHONE, null))
        assertEquals("Unknown number", who(null, TelecomManager.PRESENTATION_UNKNOWN, null))
    }

    @Test
    fun aCallThatSaysNothingStillHasWords() {
        assertEquals("Unknown number", who(null, allowed, null))
        assertEquals("Unknown number", who("", allowed, Uri.fromParts("tel", "", null)))
    }

    @Test
    fun onlyATrueMarkOfQuietsSilencesACall() {
        val quiet = Call.EXTRA_IS_SUPPRESSED_BY_DO_NOT_DISTURB

        assertTrue(isSilenced(bundleOf(quiet, true)))
        assertFalse(isSilenced(bundleOf(quiet, false)))
        assertFalse(isSilenced(Bundle()))
        assertFalse(isSilenced(null))
    }

    @Test
    fun aCallThatAnotherAppSilencedStillGetsItsPage() {
        assertFalse(isSilenced(bundleOf(Call.EXTRA_SILENT_RINGING_REQUESTED, true)))
    }

    private fun bundleOf(mark: String, value: Boolean) = Bundle().apply { putBoolean(mark, value) }

    @Test
    fun everyStateOfTelecomsHasAStage() {
        assertEquals(Stage.RINGING, stageOf(Call.STATE_RINGING))
        assertEquals(Stage.RINGING, stageOf(Call.STATE_SIMULATED_RINGING))
        assertEquals(Stage.CALLING, stageOf(Call.STATE_DIALING))
        assertEquals(Stage.CALLING, stageOf(Call.STATE_SELECT_PHONE_ACCOUNT))
        assertEquals(Stage.LIVE, stageOf(Call.STATE_ACTIVE))
        assertEquals(Stage.HELD, stageOf(Call.STATE_HOLDING))
        assertEquals(Stage.ENDED, stageOf(Call.STATE_DISCONNECTED))
    }

    @Test
    fun aStateNobodyKnowsCanStillBeEnded() {
        assertEquals(Stage.LIVE, stageOf(99))
    }
}
