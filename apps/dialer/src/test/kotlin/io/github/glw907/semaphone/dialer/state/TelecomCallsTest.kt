package io.github.glw907.semaphone.dialer.state

import android.content.ComponentName
import android.net.Uri
import android.os.Bundle
import android.telecom.Call
import android.telecom.Connection
import android.telecom.PhoneAccountHandle
import android.telecom.PhoneAccountSuggestion
import android.telecom.TelecomManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** What one report of Telecom's says, read piece by piece. */
@RunWith(RobolectricTestRunner::class)
class TelecomCallsTest {
    private val number: Uri = Uri.fromParts("tel", "+19075550142", null)
    private val allowed = TelecomManager.PRESENTATION_ALLOWED

    @Test
    fun aNumberIsReadOnlyWhenItMayBeShown() {
        assertEquals("+19075550142", numberOf(allowed, number))
        assertNull(numberOf(allowed, null))
        assertNull(numberOf(allowed, Uri.fromParts("tel", "", null)))
        for (kept in listOf(
            TelecomManager.PRESENTATION_RESTRICTED,
            TelecomManager.PRESENTATION_UNKNOWN,
            TelecomManager.PRESENTATION_PAYPHONE,
            TelecomManager.PRESENTATION_UNAVAILABLE
        )) {
            assertNull("presentation $kept", numberOf(kept, number))
        }
    }

    @Test
    fun aNumberIsWrittenAsPeopleWriteIt() {
        assertEquals("(907) 555-0142", written("+19075550142", "US"))
        assertEquals("(907) 555-0142", written("9075550142", "US"))
        assertEquals("+44 20 7946 0000", written("+442079460000", "US"))
        assertEquals("+1 907-555-0142", written("+19075550142", "GB"))
        assertEquals("911", written("911", "US"))
        assertEquals("*86", written("*86", "US"))
        assertEquals("anna@example.com", written("anna@example.com", ""))
    }

    @Test
    fun aCallThatSaysNothingStillHasWords() {
        assertEquals("Hidden number", wordFor(TelecomManager.PRESENTATION_RESTRICTED, null))
        assertEquals("Payphone", wordFor(TelecomManager.PRESENTATION_PAYPHONE, null))
        assertEquals("Unknown number", wordFor(TelecomManager.PRESENTATION_UNKNOWN, null))
        assertEquals("Unknown number", wordFor(TelecomManager.PRESENTATION_UNAVAILABLE, null))
        assertEquals("Unknown number", wordFor(allowed, null))
        assertEquals("Voicemail", wordFor(allowed, Uri.fromParts("voicemail", "", null)))
    }

    @Test
    fun onlyATrueWarningSaysThatTheLiveCallEnds() {
        val warning = Connection.EXTRA_ANSWERING_DROPS_FG_CALL
        assertTrue(endsLive(Bundle().apply { putBoolean(warning, true) }))
        assertFalse(endsLive(Bundle().apply { putBoolean(warning, false) }))
        assertFalse(endsLive(Bundle()))
        assertFalse(endsLive(null))
    }

    @Test
    fun theLinesComeInTelecomsOrder() {
        val lines = listOf("one", "two").map {
            PhoneAccountHandle(ComponentName("phone", "Lines"), it)
        }
        val offered = lines.map {
            PhoneAccountSuggestion(it, PhoneAccountSuggestion.REASON_NONE, false)
        }
        val extras = Bundle().apply {
            putParcelableArrayList(Call.EXTRA_SUGGESTED_PHONE_ACCOUNTS, ArrayList(offered))
        }
        assertEquals(lines, linesIn(extras))
        assertTrue(linesIn(Bundle()).isEmpty())
        assertTrue(linesIn(null).isEmpty())
    }

    @Test
    fun everyStateOfTelecomsHasAStage() {
        assertEquals(Stage.RINGING, stageOf(Call.STATE_RINGING))
        assertEquals(Stage.RINGING, stageOf(Call.STATE_SIMULATED_RINGING))
        assertEquals(Stage.CALLING, stageOf(Call.STATE_DIALING))
        assertEquals(Stage.CALLING, stageOf(Call.STATE_SELECT_PHONE_ACCOUNT))
        assertEquals(Stage.LIVE, stageOf(Call.STATE_ACTIVE))
        assertEquals(Stage.HELD, stageOf(Call.STATE_HOLDING))
        assertEquals(Stage.ENDING, stageOf(Call.STATE_DISCONNECTING))
        assertEquals(Stage.ENDED, stageOf(Call.STATE_DISCONNECTED))
    }

    @Test
    fun aStateNobodyKnowsCanStillBeEnded() {
        assertEquals(Stage.LIVE, stageOf(99))
    }
}
