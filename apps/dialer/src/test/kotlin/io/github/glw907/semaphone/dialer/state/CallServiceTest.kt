package io.github.glw907.semaphone.dialer.state

import android.os.Bundle
import android.provider.Settings
import android.telecom.Call
import android.telecom.CallEndpoint
import android.telecom.DisconnectCause
import android.telecom.PhoneAccount
import android.telecom.PhoneAccountHandle
import android.telecom.PhoneAccountSuggestion
import android.telecom.TelecomManager
import android.telecom.VideoProfile
import android.telephony.SubscriptionManager
import android.telephony.TelephonyManager
import io.github.glw907.semaphone.dialer.CallActivity
import io.github.glw907.semaphone.dialer.CallService
import io.github.glw907.semaphone.dialer.theKeeperAnswers
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowSubscriptionManager.SubscriptionInfoBuilder

/** The real service and LineageOS's real [Call], from the binder to what a page asks for. */
@RunWith(RobolectricTestRunner::class)
class CallServiceTest {
    private val app = RuntimeEnvironment.getApplication().also(::theKeeperAnswers)
    private val service = Robolectric.buildService(CallService::class.java).create().get()
    private val telecom = FakeTelecom(service)
    private val ringing = Wire("TC@1", Call.STATE_RINGING, name = "Anna Beck")

    private val calls get() = checkNotNull(CurrentCalls.calls.value)

    private fun newest() = calls.all.value.last()

    private fun page() = shown(calls.all.value)

    /** What was asked since the last time. */
    private fun asked() = telecom.asked.toList().also { telecom.asked.clear() }

    private fun isInTheStates() =
        shadowOf(app.getSystemService(TelephonyManager::class.java)).setNetworkCountryIso("us")

    private fun opened() = shadowOf(app).nextStartedActivity

    @After
    fun forget() {
        telecom.unbinds()
        CurrentCalls.calls.value?.let { left -> left.all.value.forEach { left.end(it.id) } }
        CurrentCalls.release()
    }

    @Test
    fun aCallOpensThePageAndEachTapReachesTelecom() {
        telecom.adds(ringing.copy(capabilities = Call.Details.CAPABILITY_RESPOND_VIA_TEXT))
        val id = newest().id
        assertEquals("Anna Beck", newest().who)
        assertEquals(CallActivity::class.java.name, opened().component?.className)

        calls.answer(id)
        calls.declineWithText(id, "Can't talk now.")
        calls.end(id)
        assertEquals(
            listOf("answerCall TC@1 0", "rejectCall TC@1 true Can't talk now."),
            asked().take(2)
        )
    }

    @Test
    fun decliningReachesTelecom() {
        telecom.adds(ringing)
        calls.end(newest().id)
        assertEquals(
            listOf("rejectCallWithReason TC@1 ${Call.REJECT_REASON_DECLINED}"),
            asked()
        )
    }

    @Test
    fun aLiveCallIsHeldTypedInAndEnded() {
        telecom.adds(
            ringing.copy(
                state = Call.STATE_ACTIVE,
                capabilities = Call.Details.CAPABILITY_HOLD or
                    Call.Details.CAPABILITY_SUPPORT_HOLD
            )
        )
        val id = newest().id
        assertTrue(newest().canHold)

        calls.hold(id)
        calls.unhold(id)
        calls.startTone(id, '5')
        calls.stopTone(id)
        calls.end(id)

        assertEquals(
            listOf(
                "holdCall TC@1",
                "unholdCall TC@1",
                "playDtmfTone TC@1 5",
                "stopDtmfTone TC@1",
                "disconnectCall TC@1"
            ),
            asked()
        )
        // Nothing came of any of it, and the page still says what Telecom does.
        assertEquals(Shown.During(newest(), emptyList()), page())
    }

    @Test
    fun aSecondCallIsSwitchedToByItsOwnRequest() {
        telecom.adds(ringing.copy(state = Call.STATE_HOLDING))
        telecom.adds(ringing.copy(id = "TC@2", state = Call.STATE_ACTIVE, name = "Ben Cole"))
        val during = page() as Shown.During
        assertEquals("Ben Cole", during.call.who)

        calls.unhold(checkNotNull(during.held).id)
        calls.end(during.call.id)
        assertEquals(listOf("unholdCall TC@1", "disconnectCall TC@2"), asked())
    }

    @Test
    fun withTwoLinesTheOneInTheSetupFileDials() {
        val lines = listOf(line("one"), line("two"))
        putIn(lines)
        Settings.Secure.putString(app.contentResolver, "semaphone_call_line", "2")
        telecom.adds(
            ringing.copy(
                state = Call.STATE_SELECT_PHONE_ACCOUNT,
                incoming = false,
                intentExtras = offering(*lines.toTypedArray())
            )
        )
        assertEquals(listOf("phoneAccountSelected TC@1 ${line("two")} false"), asked())
    }

    /** Puts a made-up SIM in the phone for each of [lines]. */
    private fun putIn(lines: List<PhoneAccountHandle>) {
        val phone = shadowOf(app.getSystemService(TelephonyManager::class.java))
        val telecom = app.getSystemService(TelecomManager::class.java)
        val sims = lines.mapIndexed { slot, line ->
            phone.setPhoneAccountHandleSubscriptionId(line, 10 + slot)
            telecom.registerPhoneAccount(
                PhoneAccount.builder(line, "made up")
                    .setCapabilities(PhoneAccount.CAPABILITY_CALL_PROVIDER)
                    .build()
            )
            shadowOf(telecom).enablePhoneAccount(line, true)
            SubscriptionInfoBuilder.newBuilder()
                .setId(10 + slot)
                .setSimSlotIndex(slot)
                .buildSubscriptionInfo()
        }
        shadowOf(app.getSystemService(SubscriptionManager::class.java))
            .setActiveSubscriptionInfoList(sims)
    }

    @Test
    fun withTwoLinesTheFirstDials() {
        telecom.adds(
            ringing.copy(
                state = Call.STATE_SELECT_PHONE_ACCOUNT,
                incoming = false,
                intentExtras = offering(line("one"), line("two"))
            )
        )
        assertEquals(listOf("phoneAccountSelected TC@1 ${line("one")} false"), asked())
    }

    /** An app that places a call can send any extras with it, under Telecom's own names too. */
    @Test
    fun linesThatAnotherAppMadeUpAreNotRead() {
        val madeUp = Bundle().apply {
            val broken = arrayListOf<PhoneAccountSuggestion?>(null)
            putParcelableArrayList(Call.EXTRA_SUGGESTED_PHONE_ACCOUNTS, broken)
        }
        telecom.adds(
            ringing.copy(state = Call.STATE_DIALING, incoming = false, intentExtras = madeUp)
        )
        assertEquals(Shown.During(newest(), emptyList()), page())
    }

    @Test
    fun aDialedPauseGoesOnByItself() {
        telecom.adds(ringing.copy(state = Call.STATE_ACTIVE, incoming = false))
        telecom.tell("setPostDialWait", "TC@1", "42")
        assertEquals(listOf("postDialContinue TC@1 true"), asked())
    }

    @Test
    fun typingIsRefused() {
        telecom.adds(ringing.copy(state = Call.STATE_ACTIVE))
        telecom.tell("onRttUpgradeRequest", "TC@1", 7)
        assertEquals(listOf("respondToRttRequest TC@1 7 false"), asked())
    }

    @Test
    fun aWishForPicturesIsAnsweredWithTheSoundAlone() {
        val video = CarrierVideo()
        telecom.adds(ringing.copy(state = Call.STATE_ACTIVE, video = video))
        video.asks()
        assertEquals(listOf(VideoProfile.STATE_AUDIO_ONLY), video.answers)
    }

    @Test
    fun picturesThatComeLaterAreRefusedToo() {
        val live = ringing.copy(state = Call.STATE_ACTIVE)
        val video = CarrierVideo()
        telecom.adds(live)
        telecom.updates(live.copy(video = video))
        video.asks()
        assertEquals(listOf(VideoProfile.STATE_AUDIO_ONLY), video.answers)
    }

    @Test
    fun aCallerWithNoSavedNameIsShownByNumber() {
        isInTheStates()
        telecom.adds(ringing.copy(name = null))
        assertEquals("(907) 555-0142", newest().who)
    }

    @Test
    fun aCallerWhoseSavedNameIsBlankIsShownByNumber() {
        isInTheStates()
        telecom.adds(ringing.copy(name = " "))
        assertEquals("(907) 555-0142", newest().who)
    }

    @Test
    fun aHiddenCallerHasNoNumberEvenIfOneCameAlong() {
        telecom.adds(
            ringing.copy(name = null, presentation = TelecomManager.PRESENTATION_RESTRICTED)
        )
        assertEquals("Hidden number", newest().who)
        assertTrue(newest().hidden)
        assertFalse(newest().known)
        assertNull(newest().number)
    }

    @Test
    fun aSilencedCallOpensNoPageWhileThePhoneIsInUse() {
        val mark = Bundle().apply {
            putBoolean(Call.EXTRA_IS_SUPPRESSED_BY_DO_NOT_DISTURB, true)
        }
        telecom.adds(ringing.copy(extras = mark))
        telecom.tell("bringToForeground", false)
        assertNull(opened())
        assertEquals(Shown.Nothing, page())
    }

    @Test
    fun silencingTheRingerKeepsThePage() {
        telecom.adds(ringing)
        telecom.tell("silenceRinger")
        assertEquals(Shown.Ringing(newest(), null), page())
    }

    @Test
    fun aFailedCallStaysToBeReadAfterTelecomLetsGo() {
        val dialing = ringing.copy(state = Call.STATE_DIALING, incoming = false)
        telecom.adds(dialing)
        telecom.updates(
            dialing.copy(
                state = Call.STATE_DISCONNECTED,
                cause = DisconnectCause(DisconnectCause.ERROR, null, "Call failed.", null)
            )
        )
        telecom.unbinds()

        assertEquals("Call failed.", newest().failure)
        assertEquals(Shown.Failed(newest()), page())
        calls.end(newest().id)
        assertEquals(Shown.Nothing, page())
    }

    @Test
    fun aCallThatIsOverLeavesNoCallsBehind() {
        telecom.adds(ringing)
        telecom.updates(
            ringing.copy(
                state = Call.STATE_DISCONNECTED,
                cause = DisconnectCause(DisconnectCause.MISSED)
            )
        )
        assertEquals(Shown.Nothing, page())
        telecom.unbinds()
        assertNull(CurrentCalls.calls.value)
    }

    @Test
    fun theSoundGoesWhereTelecomPutsIt() {
        val ear = endpoint("Earpiece", CallEndpoint.TYPE_EARPIECE)
        val speaker = endpoint("Speakerphone", CallEndpoint.TYPE_SPEAKER)
        telecom.adds(ringing.copy(state = Call.STATE_ACTIVE))
        telecom.offers(ear, speaker)
        telecom.tell("onCallEndpointChanged", ear)
        assertTrue(earDarkens(calls.all.value, calls.sound.now.value))

        calls.sound.mute(true)
        calls.sound.speaker(true)
        assertEquals("mute true", asked().first())
        assertFalse(calls.sound.now.value.onSpeaker)
        assertFalse(calls.sound.now.value.muted)

        telecom.tell("onCallEndpointChanged", speaker)
        telecom.tell("onMuteStateChanged", true)
        assertTrue(calls.sound.now.value.onSpeaker)
        assertTrue(calls.sound.now.value.muted)
        assertFalse(earDarkens(calls.all.value, calls.sound.now.value))
    }
}
