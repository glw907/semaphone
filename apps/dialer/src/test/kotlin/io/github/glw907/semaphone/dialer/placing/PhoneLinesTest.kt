package io.github.glw907.semaphone.dialer.placing

import android.app.Application
import android.telecom.PhoneAccount
import android.telecom.PhoneAccountHandle
import android.telecom.TelecomManager
import android.telephony.ServiceState
import android.telephony.SubscriptionInfo
import android.telephony.SubscriptionManager
import android.telephony.TelephonyCallback
import android.telephony.TelephonyManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowSubscriptionManager.SubscriptionInfoBuilder

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class PhoneLinesTest {
    private val context: Application = RuntimeEnvironment.getApplication()
    private val telephony = shadowOf(context.getSystemService(TelephonyManager::class.java))
    private val telecom = context.getSystemService(TelecomManager::class.java)
    private val sims = mutableListOf<SubscriptionInfo>()
    private val lines = PhoneLines(context)

    @Test
    fun theSignalIsReadFromTelephony() {
        val service = ServiceState().apply { state = ServiceState.STATE_OUT_OF_SERVICE }
        telephony.setServiceState(service)
        assertEquals(Signal.NONE, lines.signal(null))
        service.state = ServiceState.STATE_IN_SERVICE
        telephony.setServiceState(service)
        assertEquals(Signal.READY, lines.signal(null))
    }

    @Test
    fun aWaitingVoicemailIsHeardAndSoIsItsEnd() = runTest(UnconfinedTestDispatcher()) {
        val heard = mutableListOf<Boolean>()
        val listening = launch { lines.voicemailWaiting(null).toList(heard) }
        val callback = telephony.lastTelephonyCallback
            as TelephonyCallback.MessageWaitingIndicatorListener
        callback.onMessageWaitingIndicatorChanged(true)
        callback.onMessageWaitingIndicatorChanged(false)
        assertEquals(listOf(true, false), heard.takeLast(2))
        listening.cancel()
    }

    @Test
    fun eachSimIsALineCountedFromOne() {
        putIn(slot = 1)
        putIn(slot = 0)
        val noSim = line(9).handle
        telephony.setPhoneAccountHandleSubscriptionId(
            noSim,
            SubscriptionManager.INVALID_SUBSCRIPTION_ID
        )
        register(noSim)
        assertEquals(setOf(line(1), line(2)), lines.all().toSet())
    }

    @Test
    fun theMailboxNumberIsReadForItsLine() {
        putIn(slot = 0)
        putIn(slot = 1)
        shadowOf(telecom).setVoicemailNumber(line(2).handle, "+19075550100")
        assertTrue(lines.hasMailbox(line(2)))
        assertFalse(lines.hasMailbox(line(1)))
        shadowOf(telecom).setVoicemailNumber(line(1).handle, "")
        assertFalse(lines.hasMailbox(line(1)))
    }

    @Test
    fun aPhoneThatMayNotBeReadStopsNoCall() = runTest {
        shadowOf(telecom).setReadPhoneStatePermission(false)
        telephony.setReadPhoneStatePermission(false)
        assertEquals(emptyList<Line>(), lines.all())
        assertEquals(Signal.READY, lines.signal(null))
        assertFalse(lines.hasMailbox(null))
    }

    /** Puts a made-up SIM in the phone. Its account is the one that [line] names. */
    private fun putIn(slot: Int) {
        val handle = line(slot + 1).handle
        val subscription = 10 + slot
        sims += SubscriptionInfoBuilder.newBuilder()
            .setId(subscription)
            .setSimSlotIndex(slot)
            .buildSubscriptionInfo()
        shadowOf(context.getSystemService(SubscriptionManager::class.java))
            .setActiveSubscriptionInfoList(sims)
        telephony.setPhoneAccountHandleSubscriptionId(handle, subscription)
        register(handle)
    }

    private fun register(handle: PhoneAccountHandle) {
        telecom.registerPhoneAccount(
            PhoneAccount.builder(handle, "made up")
                .setCapabilities(PhoneAccount.CAPABILITY_CALL_PROVIDER)
                .build()
        )
        shadowOf(telecom).enablePhoneAccount(handle, true)
    }
}
