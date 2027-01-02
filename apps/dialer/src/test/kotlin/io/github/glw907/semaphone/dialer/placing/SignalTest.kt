package io.github.glw907.semaphone.dialer.placing

import android.telephony.ServiceState
import android.telephony.TelephonyManager
import org.junit.Assert.assertEquals
import org.junit.Test

class SignalTest {
    private val out = ServiceState.STATE_OUT_OF_SERVICE
    private val lte = listOf(TelephonyManager.NETWORK_TYPE_LTE)

    @Test
    fun callsOverWiFiWorkInAirplaneMode() {
        val signal = signalOf(ServiceState.STATE_IN_SERVICE, emptyList(), airplaneMode = true)
        assertEquals(Signal.READY, signal)
    }

    @Test
    fun aCallCanGoOverTheDataNetworkAlone() {
        val fifthGeneration = listOf(TelephonyManager.NETWORK_TYPE_NR)
        assertEquals(Signal.READY, signalOf(out, lte, airplaneMode = false))
        assertEquals(Signal.READY, signalOf(out, fifthGeneration, airplaneMode = false))
    }

    @Test
    fun anOlderDataNetworkCarriesNoCalls() {
        val older = listOf(TelephonyManager.NETWORK_TYPE_UMTS)
        assertEquals(Signal.NONE, signalOf(out, older, airplaneMode = false))
    }

    @Test
    fun aRadioThatIsOffSaysWhy() {
        val off = ServiceState.STATE_POWER_OFF
        assertEquals(Signal.AIRPLANE_MODE, signalOf(off, lte, airplaneMode = true))
        assertEquals(Signal.NONE, signalOf(off, emptyList(), airplaneMode = false))
    }
}
