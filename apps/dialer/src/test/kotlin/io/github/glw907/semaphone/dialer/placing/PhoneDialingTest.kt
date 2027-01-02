package io.github.glw907.semaphone.dialer.placing

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.telecom.PhoneAccountHandle
import android.telecom.TelecomManager
import android.telephony.TelephonyManager
import io.github.glw907.semaphone.dialer.PhoneActivity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import org.robolectric.shadows.ShadowTelephonyManager

@RunWith(RobolectricTestRunner::class)
class PhoneDialingTest {
    private val context: Application = RuntimeEnvironment.getApplication()
    private val telecom = shadowOf(context.getSystemService(TelecomManager::class.java))
    private val dialing = PhoneDialing(context)

    private fun onlyCall() = telecom.allOutgoingCalls.single()

    private fun lineAsked() = onlyCall().extras.getParcelable(
        TelecomManager.EXTRA_PHONE_ACCOUNT_HANDLE,
        PhoneAccountHandle::class.java
    )

    @Test
    fun aNumberGoesToTelecomWithItsLine() {
        assertTrue(dialing.place("*100#", line(2)))
        assertEquals("tel:*100%23", onlyCall().address.toString())
        assertEquals("*100#", onlyCall().address.schemeSpecificPart)
        assertEquals(line(2).handle, lineAsked())
    }

    @Test
    fun noLineLeavesTheChoiceToLineage() {
        dialing.place("555", null)
        assertEquals(null, lineAsked())
    }

    @Test
    fun theMailboxIsCalledByItsOwnAddress() {
        dialing.placeToMailbox(line(1))
        assertEquals("voicemail", onlyCall().address.scheme)
        assertEquals(line(1).handle, lineAsked())
    }

    @Test
    fun aSimPinCodeGoesToTelecomWithALineAndWithout() {
        for (taken in listOf(true, false)) {
            telecom.setHandleMmiValue(taken)
            assertEquals(taken, dialing.runSimPin("**04*0000*5555*5555#", line(1)))
            assertEquals(taken, dialing.runSimPin("**04*0000*5555*5555#", null))
        }
        assertTrue(telecom.allOutgoingCalls.isEmpty())
    }

    @Test
    fun aSecretCodeGoesToTelephony() {
        assertTrue(dialing.runSecret("555"))
        val telephony = shadowOf(context.getSystemService(TelephonyManager::class.java))
        assertEquals(listOf("555"), telephony.sentDialerSpecialCodes)
    }

    @Test
    @Config(shadows = [StoppingTelephony::class])
    fun telephonyThatStopsWhileAnsweringCannotStopAnEmergencyCall() {
        assertEquals(null, dialing.isEmergency("555"))
        val placing = Placing(FakeLines(), dialing) { null }
        assertEquals(Placed.Calling, placing.callTyped("555"))
        assertEquals("555", onlyCall().address.schemeSpecificPart)
    }

    @Test
    fun theRegulatoryCodeOpensItsPage() {
        assertTrue(dialing.showRegulatory())
        val opened = shadowOf(context).nextStartedActivity
        assertEquals(Settings.ACTION_SHOW_REGULATORY_INFO, opened.action)
    }

    @Test
    fun aPhoneWithNoRegulatoryPageSaysSo() {
        shadowOf(context).checkActivities(true)
        assertFalse(dialing.showRegulatory())
    }

    @Test
    fun aLinkOnlyFillsTheKeypad() {
        val link = Intent(Intent.ACTION_VIEW, Uri.parse("tel:907-555-0142"))
        Robolectric.buildActivity(PhoneActivity::class.java, link).setup().use {
            assertTrue(telecom.allOutgoingCalls.isEmpty())
            assertEquals(null, shadowOf(context).nextStartedActivity)
        }
    }
}

/** Telephony whose process ends while it is asked, as LineageOS reports it. */
@Implements(TelephonyManager::class)
class StoppingTelephony : ShadowTelephonyManager() {
    @Implementation
    override fun isEmergencyNumber(number: String): Boolean = throw RuntimeException("made up")
}
