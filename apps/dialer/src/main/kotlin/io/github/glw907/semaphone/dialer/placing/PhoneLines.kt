package io.github.glw907.semaphone.dialer.placing

import android.annotation.SuppressLint
import android.content.Context
import android.provider.Settings
import android.telecom.TelecomManager
import android.telephony.NetworkRegistrationInfo
import android.telephony.ServiceState
import android.telephony.SubscriptionManager
import android.telephony.TelephonyCallback
import android.telephony.TelephonyManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged

/** Reads the lines from Telecom and telephony, which need `READ_PHONE_STATE` for all of it. */
// Each read catches the refusal, which lint doesn't see through `readOrNull`.
@SuppressLint("MissingPermission")
internal class PhoneLines(private val context: Context) : Lines {
    private val telecom = context.getSystemService(TelecomManager::class.java)
    private val telephony = context.getSystemService(TelephonyManager::class.java)

    override fun all(): List<Line> = readOrNull {
        telecom.callCapablePhoneAccounts.mapNotNull { handle ->
            // An account that is no SIM has no subscription, and so no slot.
            val slot = SubscriptionManager.getSlotIndex(telephony.getSubscriptionId(handle))
            if (slot < 0) null else Line(slot + 1, handle)
        }
    }.orEmpty()

    /** Ready when telephony can't be read, because Telecom then says why a call failed. */
    override fun signal(line: Line?): Signal {
        // Leaving out the location means that no location permission is asked for.
        val state = readOrNull {
            telephonyOf(line).getServiceState(TelephonyManager.INCLUDE_LOCATION_DATA_NONE)
        } ?: return Signal.READY
        return signalOf(
            voice = state.state,
            dataNetworks = state.networkRegistrationInfoList
                .filter { it.isNetworkRegistered && it.carriesData() }
                .map { it.accessNetworkTechnology },
            airplaneMode = Settings.Global.getInt(
                context.contentResolver,
                Settings.Global.AIRPLANE_MODE_ON,
                0
            ) != 0
        )
    }

    private fun NetworkRegistrationInfo.carriesData() =
        domain and NetworkRegistrationInfo.DOMAIN_PS != 0

    override fun hasMailbox(line: Line?): Boolean =
        !readOrNull { telecom.getVoiceMailNumber(line?.handle) }.isNullOrEmpty()

    override fun voicemailWaiting(line: Line?): Flow<Boolean> = callbackFlow {
        val from = telephonyOf(line)
        val callback =
            object : TelephonyCallback(), TelephonyCallback.MessageWaitingIndicatorListener {
                override fun onMessageWaitingIndicatorChanged(mwi: Boolean) {
                    trySend(mwi)
                }
            }
        // LineageOS sends the value it holds as soon as it has the callback.
        val asked = readOrNull { from.registerTelephonyCallback(context.mainExecutor, callback) }
        if (asked == null) trySend(false)
        awaitClose { from.unregisterTelephonyCallback(callback) }
    }.conflate().distinctUntilChanged()

    private fun telephonyOf(line: Line?) =
        line?.let { telephony.createForPhoneAccountHandle(it.handle) } ?: telephony

    /** Null when the permission was refused, or when telephony has stopped. */
    private fun <T> readOrNull(read: () -> T): T? = try {
        read()
    } catch (_: SecurityException) {
        null
    } catch (_: IllegalStateException) {
        null
    } catch (_: UnsupportedOperationException) {
        null
    }
}

/**
 * Whether telephony would place an ordinary call, by the test that it makes itself. Calls over
 * Wi-Fi count as being in service, even in airplane mode, so that setting only names the cause.
 *
 * Telephony makes two exceptions that can't be read from here. A code that ends in `#` can go over
 * the data network, and the radio can be off because the phone calls over Bluetooth.
 *
 * @param dataNetworks the kinds of network that data is registered on.
 */
internal fun signalOf(voice: Int, dataNetworks: List<Int>, airplaneMode: Boolean): Signal = when {
    voice == ServiceState.STATE_IN_SERVICE -> Signal.READY

    // Telephony places it, and the carrier decides.
    voice == ServiceState.STATE_EMERGENCY_ONLY -> Signal.READY

    // The voice network can be out of reach while calls still go over the data network.
    voice == ServiceState.STATE_OUT_OF_SERVICE && dataNetworks.any { it in callsOverData } ->
        Signal.READY

    airplaneMode -> Signal.AIRPLANE_MODE

    else -> Signal.NONE
}

private val callsOverData = setOf(
    TelephonyManager.NETWORK_TYPE_LTE,
    TelephonyManager.NETWORK_TYPE_NR
)
