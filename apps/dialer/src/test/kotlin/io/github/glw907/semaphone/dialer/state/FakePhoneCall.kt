package io.github.glw907.semaphone.dialer.state

import android.telecom.Call
import android.telecom.DisconnectCause
import android.telecom.PhoneAccountHandle

/** A call that only the test moves on. It notes what is asked of it, and does nothing about it. */
internal class FakePhoneCall(override var report: Report) : PhoneCall {
    val asked = mutableListOf<String>()

    override fun answer() = note("answer")

    override fun decline() = note("decline")

    override fun declineWithText(text: String) = note("decline: $text")

    override fun disconnect() = note("disconnect")

    override fun hold() = note("hold")

    override fun unhold() = note("unhold")

    override fun startTone(key: Char) = note("tone $key")

    override fun stopTone() = note("no tone")

    override fun sendRest() = note("send the rest")

    override fun chooseLine(line: PhoneAccountHandle) = note("line ${line.id}")

    override fun refuseTyping(request: Int) = note("no typing $request")

    private fun note(request: String) {
        asked += request
    }
}

internal fun incoming(who: String = "Anna Beck") = Report(Call.STATE_RINGING, who)

internal fun dialed(who: String = "Anna Beck") =
    Report(Call.STATE_DIALING, who, number = "+19075550142", incoming = false)

/** A [Switchboard] with a stand-in for all that it asks. */
internal class Exchange {
    var arrival = Arrival(screenOff = false, lockShown = false)
    val kinds = mutableMapOf<String, String>()

    /** Which of the lines on offer is picked, counted from 0. */
    var picks = 0
    val told = mutableListOf<List<OneCall>>()
    val board = Switchboard(
        FakeSound(),
        { arrival },
        { number, found -> kinds[number]?.let(found) },
        { offered -> offered.getOrNull(picks) },
        told::add
    )

    fun add(report: Report) = FakePhoneCall(report).also(board::add)

    /** Telecom reports [report] of [call]. */
    fun now(call: FakePhoneCall, report: Report) {
        call.report = report
        board.changed(call)
    }

    /** Telecom notes when two people are connected, and keeps that to the end of the call. */
    fun now(call: FakePhoneCall, state: Int) {
        val report = call.report
        val since = if (state == Call.STATE_ACTIVE && report.since == 0L) 1 else report.since
        now(call, report.copy(state = state, since = since))
    }

    /** [call] ends as Telecom ends one, with its removal at once after the report. */
    fun ends(call: FakePhoneCall, cause: DisconnectCause?) {
        now(call, call.report.copy(state = Call.STATE_DISCONNECTED, cause = cause))
        board.remove(call)
    }

    /** What the board says of the newest call. */
    fun newest() = board.all.value.last()

    fun page() = shown(board.all.value)
}
