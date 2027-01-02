package io.github.glw907.semaphone.dialer.state

import android.os.ParcelUuid
import android.telecom.CallEndpoint
import java.util.UUID
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class CallSoundTest {
    private val ear = endpoint("Earpiece", CallEndpoint.TYPE_EARPIECE)
    private val speaker = endpoint("Speakerphone", CallEndpoint.TYPE_SPEAKER)
    private val headset = endpoint("Wired headset", CallEndpoint.TYPE_WIRED_HEADSET)
    private val car = endpoint("Car", CallEndpoint.TYPE_BLUETOOTH)

    private fun endpoint(name: String, type: Int) =
        CallEndpoint(name, type, ParcelUuid(UUID.randomUUID()))

    private val moves = mutableListOf<CallEndpoint>()
    private val mutes = mutableListOf<Boolean>()
    private val sound = ReportedSound(
        object : SoundRequests {
            override fun mute(on: Boolean) {
                mutes += on
            }

            override fun moveTo(endpoint: CallEndpoint) {
                moves += endpoint
            }
        }
    )

    private fun now() = sound.now.value

    @Test
    fun beforeTelecomSaysAnythingTheSoundIsAtTheEar() {
        assertTrue(now().atEar)
        assertFalse(now().onSpeaker)
        assertFalse(now().hasChoice)
        assertNull(now().chosen)
        // There is no speaker to ask for yet.
        sound.speaker(true)
        assertTrue(moves.isEmpty())
    }

    @Test
    fun theSpeakerGoesOnAndOffToTheEar() {
        sound.available(listOf(speaker, ear))
        sound.chosen(ear)
        sound.speaker(true)
        assertFalse("only Telecom turns it on", now().onSpeaker)
        sound.chosen(speaker)
        assertTrue(now().onSpeaker)
        sound.speaker(false)
        assertEquals(listOf(speaker, ear), moves)
    }

    @Test
    fun aHeadsetOrBluetoothGivesAChoiceOfPlaces() {
        sound.available(listOf(ear, speaker))
        assertFalse(now().hasChoice)

        sound.available(listOf(ear, speaker, car, headset))
        sound.chosen(car)
        assertTrue(now().hasChoice)
        assertEquals(
            listOf("Car", "Headphones", "At your ear", "Speaker"),
            now().places.map(Place::name)
        )
        assertEquals("Car", now().chosen?.name)
        assertFalse(now().atEar)
    }

    @Test
    fun aPlaceWithoutANameStillHasWords() {
        sound.available(
            listOf(
                endpoint(" ", CallEndpoint.TYPE_BLUETOOTH),
                endpoint("", CallEndpoint.TYPE_STREAMING),
                endpoint("", CallEndpoint.TYPE_UNKNOWN)
            )
        )
        assertEquals(
            listOf("Bluetooth", "Another device", "Another device"),
            now().places.map(Place::name)
        )
    }

    @Test
    fun aPlaceThatWasUnpluggedIsNotAskedFor() {
        sound.available(listOf(ear, headset))
        val headphones = now().places.first()
        sound.moveTo(headphones)
        sound.available(listOf(ear))
        sound.moveTo(headphones)
        assertEquals(listOf(headset), moves)
    }

    @Test
    fun aRefusedMoveOrMuteLeavesThePageAsTelecomReportsIt() {
        sound.available(listOf(ear, speaker))
        sound.chosen(ear)
        val before = now()
        sound.speaker(true)
        sound.mute(true)
        assertEquals(before, now())
        assertEquals(listOf(true), mutes)

        sound.muted(true)
        assertTrue(now().muted)
    }

    @Test
    fun theEarSensorWorksFromDialingToTheEnd() {
        val atEar = Sound()
        val call = OneCall(1, "Anna Beck", Stage.CALLING)
        for (stage in Stage.entries) {
            val on = stage != Stage.RINGING && stage != Stage.ENDED
            assertEquals("$stage", on, earDarkens(listOf(call.copy(stage = stage)), atEar))
        }
        assertFalse(earDarkens(emptyList(), atEar))
    }

    @Test
    fun theEarSensorWorksWhileASecondCallRings() {
        val live = OneCall(1, "Anna Beck", Stage.LIVE)
        val ringing = OneCall(2, "Ben Holt", Stage.RINGING)
        assertTrue(earDarkens(listOf(live, ringing), Sound()))
    }

    @Test
    fun theEarSensorRestsOnTheSpeakerAndOnAHeadset() {
        val live = listOf(OneCall(1, "Anna Beck", Stage.LIVE))
        for (place in listOf(speaker, headset, car)) {
            sound.chosen(place)
            assertFalse(earDarkens(live, now()))
        }
        sound.chosen(ear)
        assertTrue(earDarkens(live, now()))
    }
}
