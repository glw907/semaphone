package io.github.glw907.semaphone.dialer.state

import android.net.Uri
import android.os.Bundle
import android.telecom.Call
import android.telecom.InCallService
import android.telecom.PhoneAccount
import android.telecom.PhoneAccountHandle
import android.telecom.TelecomManager
import android.telephony.PhoneNumberUtils
import android.telephony.TelephonyManager
import io.github.glw907.semaphone.dialer.placing.Line
import io.github.glw907.semaphone.dialer.placing.PhoneLines
import io.github.glw907.semaphone.dialer.placing.chosenLine
import io.github.glw907.semaphone.dialer.placing.pickLine
import java.util.Locale

/**
 * Hands what Telecom tells an [InCallService] to a [Switchboard]. All of it runs on the main
 * thread.
 *
 * @param onChange runs after each change, with the calls there are now.
 */
internal class TelecomCalls(private val service: InCallService, onChange: (List<OneCall>) -> Unit) {
    /** The service leaves here what Telecom says of the sound. */
    val sound = ReportedSound(TelecomSound(service))
    private val board = Switchboard(
        sound,
        { arrival(service) },
        ContactKinds(service.applicationContext),
        { offered -> pickOffered(offered, PhoneLines(service).all(), chosenLine(service)) },
        onChange
    )
    val calls: Calls = board
    private val known = LinkedHashMap<Call, TelecomCall>()

    private val changes = object : Call.Callback() {
        override fun onStateChanged(call: Call, state: Int) = tell(call, board::changed)

        override fun onDetailsChanged(call: Call, details: Call.Details) =
            tell(call, board::changed)

        override fun onPostDialWait(call: Call, remainingPostDialSequence: String?) =
            tell(call, board::waitsToDial)

        override fun onRttRequest(call: Call, id: Int) = tell(call) { board.wantsToType(it, id) }

        override fun onVideoCallChanged(call: Call, videoCall: InCallService.VideoCall?) =
            tell(call, TelecomCall::refuseVideo)
    }

    fun add(call: Call) {
        val ours = TelecomCall(call) { countryNow(service) }
        known[call] = ours
        call.registerCallback(changes)
        ours.refuseVideo()
        board.add(ours)
    }

    fun remove(call: Call) {
        call.unregisterCallback(changes)
        known.remove(call)?.let(board::remove)
    }

    /** Telecom let the service go, and may not have taken back its calls first. */
    fun release() {
        known.keys.forEach { it.unregisterCallback(changes) }
        known.clear()
        board.release()
    }

    private fun tell(call: Call, what: (TelecomCall) -> Unit) {
        known[call]?.let(what)
    }
}

/**
 * The one of [offered] that a call from our own keypad would take, or the first when none of them
 * is among the phone's [lines].
 */
internal fun pickOffered(
    offered: List<PhoneAccountHandle>,
    lines: List<Line>,
    chosen: Int?
): PhoneAccountHandle? =
    pickLine(lines.filter { it.handle in offered }, chosen)?.handle ?: offered.firstOrNull()

/** The country that a number without a country code belongs to. */
private fun countryNow(service: InCallService): String {
    val phone = service.getSystemService(TelephonyManager::class.java)
    return phone.networkCountryIso.ifBlank { phone.simCountryIso }.uppercase(Locale.ROOT)
}

/** Only a true mark is Quiet's. Telecom sends it with the first report of a call. */
internal fun isSilenced(extras: Bundle?) =
    extras?.getBoolean(Call.EXTRA_IS_SUPPRESSED_BY_DO_NOT_DISTURB, false) == true

/** The number that [handle] holds, when the network lets it be shown. */
internal fun numberOf(presentation: Int, handle: Uri?): String? = handle
    ?.takeIf { presentation == TelecomManager.PRESENTATION_ALLOWED }
    ?.schemeSpecificPart
    ?.ifBlank { null }

/** The number as people write it, or as it came when it is no ordinary number. */
internal fun written(number: String, country: String): String {
    // LineageOS leaves the +1 on a number from here, and nobody writes it. +1 is many countries.
    val short = number.removePrefix("+1")
    val isNear = PhoneNumberUtils.formatNumberToE164(short, country) == number
    return PhoneNumberUtils.formatNumber(if (isNear) short else number, country) ?: number
}

/** What stands in for a name when there is neither a name nor a number. */
internal fun wordFor(presentation: Int, handle: Uri?) = when {
    handle?.scheme == PhoneAccount.SCHEME_VOICEMAIL -> "Voicemail"
    presentation == TelecomManager.PRESENTATION_RESTRICTED -> "Hidden number"
    presentation == TelecomManager.PRESENTATION_PAYPHONE -> "Payphone"
    else -> "Unknown number"
}
