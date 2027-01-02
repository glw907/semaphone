package io.github.glw907.semaphone.dialer.state

import android.net.Uri
import android.os.Bundle
import android.telecom.Call
import android.telecom.InCallService
import android.telecom.TelecomManager
import android.telecom.VideoProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * The calls that Telecom gives an [InCallService]. All of it runs on the main thread.
 *
 * @param onChange runs after each change, with what [all] now holds.
 */
internal class TelecomCalls(service: InCallService, private val onChange: (List<OneCall>) -> Unit) :
    Calls {
    val sound = TelecomSound(service)

    private class Held(val id: Int, val silenced: Boolean)

    private val held = LinkedHashMap<Call, Held>()
    private var lastId = 0
    private val state = MutableStateFlow(emptyList<OneCall>())
    override val all: StateFlow<List<OneCall>> = state

    private val changes = object : Call.Callback() {
        override fun onStateChanged(call: Call, state: Int) = read()

        override fun onDetailsChanged(call: Call, details: Call.Details) = read()
    }

    fun add(call: Call) {
        lastId++
        held[call] = Held(lastId, isSilenced(call.details.extras))
        call.registerCallback(changes)
        read()
    }

    fun remove(call: Call) {
        call.unregisterCallback(changes)
        held.remove(call)
        read()
    }

    override fun answer(id: Int) {
        find(id)?.answer(VideoProfile.STATE_AUDIO_ONLY)
    }

    override fun end(id: Int) {
        val call = find(id) ?: return
        if (stageOf(call.details.state) == Stage.RINGING) {
            call.reject(Call.REJECT_REASON_DECLINED)
        } else {
            call.disconnect()
        }
    }

    private fun find(id: Int) = held.entries.find { it.value.id == id }?.key

    private fun read() {
        val now = held.map { (call, its) -> call.details.toOneCall(its.id, its.silenced) }
        if (now == state.value) return
        state.value = now
        onChange(now)
    }
}

/** Only a true mark is Quiet's. Telecom sends it with the first report of a call. */
internal fun isSilenced(extras: Bundle?) =
    extras?.getBoolean(Call.EXTRA_IS_SUPPRESSED_BY_DO_NOT_DISTURB, false) == true

private fun Call.Details.toOneCall(id: Int, silenced: Boolean) = OneCall(
    id,
    who(contactDisplayName, handlePresentation, handle),
    stageOf(state),
    silenced,
    hidden = handlePresentation == TelecomManager.PRESENTATION_RESTRICTED
)

/** The saved name, or the number when the network lets it be shown, or a word for neither. */
internal fun who(contact: String?, presentation: Int, handle: Uri?): String {
    val number = handle?.schemeSpecificPart
        ?.takeIf { presentation == TelecomManager.PRESENTATION_ALLOWED }
    return listOf(contact, number).firstOrNull { !it.isNullOrBlank() } ?: when (presentation) {
        TelecomManager.PRESENTATION_RESTRICTED -> "Hidden number"
        TelecomManager.PRESENTATION_PAYPHONE -> "Payphone"
        else -> "Unknown number"
    }
}

/** A state that Telecom adds later counts as a live call, so that the page can still end it. */
internal fun stageOf(state: Int): Stage = when (state) {
    Call.STATE_RINGING, Call.STATE_SIMULATED_RINGING -> Stage.RINGING

    Call.STATE_NEW,
    Call.STATE_CONNECTING,
    Call.STATE_SELECT_PHONE_ACCOUNT,
    Call.STATE_DIALING,
    Call.STATE_PULLING_CALL -> Stage.CALLING

    Call.STATE_HOLDING -> Stage.HELD

    Call.STATE_DISCONNECTING, Call.STATE_DISCONNECTED -> Stage.ENDED

    else -> Stage.LIVE
}
