package io.github.glw907.semaphone.dialer.state

import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.telecom.Call
import android.telecom.Connection
import android.telecom.InCallService
import android.telecom.TelecomManager
import android.telecom.VideoProfile
import android.view.Surface
import io.github.glw907.semaphone.dialer.placing.Line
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
        assertEquals("+44 20 7555 0142", written("+442075550142", "US"))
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
    fun theLinesComeInTheOrderOfThePhonesList() {
        val (one, two) = line("one") to line("two")
        assertEquals(listOf(one, two), linesIn(offering(one, two)))
        assertTrue(linesIn(Bundle()).isEmpty())
        assertTrue(linesIn(null).isEmpty())
    }

    @Test
    fun theSetupFilesLineIsPickedFromThoseOnOffer() {
        val (one, two, other) = listOf(line("one"), line("two"), line("other"))
        val inPhone = listOf(Line(2, two), Line(1, one))
        assertEquals(two, pickOffered(listOf(one, two), inPhone, chosen = 2))
        assertEquals(one, pickOffered(listOf(two, one), inPhone, chosen = 1))
        // The file names none, or one that isn't there, or one that isn't on offer.
        assertEquals(one, pickOffered(listOf(two, one), inPhone, chosen = null))
        assertEquals(one, pickOffered(listOf(two, one), inPhone, chosen = 3))
        assertEquals(one, pickOffered(listOf(one, other), inPhone, chosen = 2))
        // The phone's lines can't be read.
        assertEquals(two, pickOffered(listOf(two, one), emptyList(), chosen = 1))
        assertNull(pickOffered(emptyList(), inPhone, chosen = 1))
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

    @Test
    fun aWishForPicturesIsAnsweredWithTheSoundAlone() {
        val answers = mutableListOf<Int>()
        val video = FakeVideo { answers += it.videoState }
        SoundOnly(video).onSessionModifyRequestReceived(
            VideoProfile(VideoProfile.STATE_BIDIRECTIONAL)
        )
        assertEquals(listOf(VideoProfile.STATE_AUDIO_ONLY), answers)
    }

    /** Telecom passes these on as the carrier sent them, and a null among them ended the call. */
    @Test
    fun anEmptyReportAboutPicturesIsPassedOver() {
        val answers = mutableListOf<Int>()
        val reports: InCallService.VideoCall.Callback = SoundOnly(
            FakeVideo { answers += it.videoState }
        )
        reports.onSessionModifyResponseReceived(0, null, null)
        reports.onCameraCapabilitiesChanged(null)
        assertEquals(emptyList<Int>(), answers)
    }
}

/** The pictures of a call. It passes on what the phone answers, and does nothing else. */
private class FakeVideo(private val answered: (VideoProfile) -> Unit) : InCallService.VideoCall() {
    override fun sendSessionModifyResponse(responseProfile: VideoProfile) =
        answered(responseProfile)

    override fun registerCallback(callback: Callback) = Unit

    override fun registerCallback(callback: Callback, handler: Handler?) = Unit

    override fun unregisterCallback(callback: Callback) = Unit

    override fun setCamera(cameraId: String?) = Unit

    override fun setPreviewSurface(surface: Surface?) = Unit

    override fun setDisplaySurface(surface: Surface?) = Unit

    override fun setDeviceOrientation(rotation: Int) = Unit

    override fun setZoom(value: Float) = Unit

    override fun sendSessionModifyRequest(requestProfile: VideoProfile) = Unit

    override fun requestCameraCapabilities() = Unit

    override fun requestCallDataUsage() = Unit

    override fun setPauseImage(uri: Uri?) = Unit
}
