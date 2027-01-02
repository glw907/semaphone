package io.github.glw907.semaphone.dialer.state

import android.telecom.DisconnectCause
import android.telecom.PhoneAccountHandle

/**
 * One call of Telecom's. A request returns at once and says nothing. Whatever came of it is in a
 * later [report], and a refused one leaves the report as it was.
 */
internal interface PhoneCall {
    val report: Report

    /** Picks up with the sound only, whatever the caller asked for. */
    fun answer()

    /** Telecom listens only while the call rings. */
    fun decline()

    /** Telecom sends the text. */
    fun declineWithText(text: String)

    /** Works at every stage, and may be asked again. */
    fun disconnect()

    fun hold()

    fun unhold()

    fun startTone(key: Char)

    fun stopTone()

    /** Sends the rest of a number that waits before its extension. */
    fun sendRest()

    fun chooseLine(line: PhoneAccountHandle)

    /** @param request the number Telecom gave the caller's wish to type. */
    fun refuseTyping(request: Int)

    /** Answers a wish for pictures in the middle of a call with the sound alone. */
    fun refuseVideo()
}

/**
 * What Telecom says of a call.
 *
 * @param state one of `Call.STATE_*`.
 * @param who what the page calls them, and [known] whether that is a name or a number.
 * @param number what to dial to reach them, unless they withheld it.
 * @param since 0 until the two are connected.
 * @param lines the lines Telecom offers while it waits to be told which one to call from.
 * @param cause why the call ended, once it has.
 */
internal data class Report(
    val state: Int,
    val who: String,
    val known: Boolean = true,
    val number: String? = null,
    val hidden: Boolean = false,
    val incoming: Boolean = true,
    val since: Long = 0,
    val canText: Boolean = false,
    val canHold: Boolean = false,
    val silenced: Boolean = false,
    val endsLive: Boolean = false,
    val lines: List<PhoneAccountHandle> = emptyList(),
    val cause: DisconnectCause? = null
)
