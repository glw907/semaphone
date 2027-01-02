package io.github.glw907.semaphone.dialer.state

import android.telecom.Call
import android.telecom.PhoneAccountHandle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Decides what the pages show for each call, and what a tap asks for. It changes only by what the
 * calls report, so a request that Telecom refuses leaves the page as it was. All of it runs on the
 * main thread.
 *
 * @param arrival how the phone is now, read once for each call.
 * @param pickLine picks one of the lines that Telecom offers, or null when it offers none.
 * @param onChange runs after each change, with what [all] now holds.
 */
internal class Switchboard(
    override val sound: CallSound,
    private val arrival: () -> Arrival,
    private val kinds: NumberKinds,
    private val pickLine: (List<PhoneAccountHandle>) -> PhoneAccountHandle?,
    private val onChange: (List<OneCall>) -> Unit
) : Calls {
    private val lines = mutableListOf<Line>()

    /** Calls that failed. Telecom forgets a call at once, and a person needs time to read why. */
    private val failed = mutableListOf<OneCall>()
    private val state = MutableStateFlow(emptyList<OneCall>())
    override val all: StateFlow<List<OneCall>> = state
    private var released = false

    /** What is known of a call beyond its last report. */
    private class Line(
        val call: PhoneCall,
        val id: Int,
        val silenced: Boolean,
        val locked: Boolean,
        var mayBeBlack: Boolean
    ) {
        /** The whole number that was dialed. Telephony soon reports it without its extension. */
        var dialed: String? = null
        var kind: String? = null
        var kindOf: String? = null
        var stage = stageOf(call.report.state)
        var weEndedIt = false
        var lineChosen = false
    }

    fun add(call: PhoneCall) {
        val report = call.report
        val found = arrival()
        val inUse = state.value.any(OneCall::needsPage)
        lines += Line(
            call,
            id = nextId(),
            silenced = report.silenced,
            locked = found.screenOff || found.lockShown,
            // A phone with a call on its page is in use, and not in a pocket.
            mayBeBlack = found.screenOff && !inUse
        )
        read()
    }

    /** [call] has something new to report. */
    fun changed(call: PhoneCall) {
        val line = lineOf(call) ?: return
        val before = line.stage
        line.stage = stageOf(call.report.state)
        // Telecom couldn't end the call and took it back, so whatever ends it later is news.
        if (before == Stage.ENDING && line.stage !in OVER) line.weEndedIt = false
        read()
    }

    fun remove(call: PhoneCall) {
        val line = lineOf(call) ?: return
        val last = oneCall(line)
        lines -= line
        if (last.failure != null) failed += last
        read()
    }

    /** Telecom let the service go. Only what a person still has to read stays. */
    fun release() {
        released = true
        lines.toList().forEach { remove(it.call) }
    }

    /** [call] waits in the middle of its number, as before an extension. */
    fun waitsToDial(call: PhoneCall) = call.sendRest()

    fun wantsToType(call: PhoneCall, request: Int) = call.refuseTyping(request)

    override fun answer(id: Int) = ask(id, PhoneCall::answer)

    override fun end(id: Int) {
        val line = find(id)
        when {
            line == null -> {
                failed.removeAll { it.id == id }
                read()
            }

            stageOf(line.call.report.state) == Stage.RINGING -> line.call.decline()

            else -> {
                line.weEndedIt = true
                line.call.disconnect()
                // One that failed has nothing left to end, and this lets go of it.
                read()
            }
        }
    }

    override fun declineWithText(id: Int, text: String) = ask(id) {
        if (stageOf(report.state) == Stage.RINGING && report.canText) declineWithText(text)
    }

    override fun hold(id: Int) = ask(id, PhoneCall::hold)

    override fun unhold(id: Int) = ask(id, PhoneCall::unhold)

    override fun startTone(id: Int, key: Char) = ask(id) { if (key in KEYS) startTone(key) }

    override fun stopTone(id: Int) = ask(id, PhoneCall::stopTone)

    override fun uncovered(id: Int) {
        find(id)?.mayBeBlack = false
        read()
    }

    private fun ask(id: Int, request: PhoneCall.() -> Unit) {
        find(id)?.call?.request()
    }

    private fun find(id: Int) = lines.find { it.id == id }

    private fun lineOf(call: PhoneCall) = lines.find { it.call === call }

    private fun read() {
        lines.forEach(::chooseLine)
        val there = lines.map(::oneCall)
        // Someone who went on to another call is done with the one that failed before it.
        failed.removeAll { old -> there.any { it.id > old.id && it.stage in TALKING } }
        val now = (failed + there).sortedBy(OneCall::id)
        if (now == state.value) return
        state.value = now
        if (!released) onChange(now)
    }

    /**
     * Telecom asks when it finds more than one line for a call. With none to pick, the call
     * could only hang there, so it ends now.
     */
    private fun chooseLine(line: Line) {
        val report = line.call.report
        if (report.state != Call.STATE_SELECT_PHONE_ACCOUNT || line.lineChosen) return
        line.lineChosen = true
        val picked = pickLine(report.lines)
        if (picked != null) line.call.chooseLine(picked) else line.call.disconnect()
    }

    private fun oneCall(line: Line): OneCall {
        val report = line.call.report
        val stage = stageOf(report.state)
        if (!report.incoming && line.dialed == null) line.dialed = report.number
        findKind(line, report)
        return OneCall(
            id = line.id,
            who = report.who,
            stage = stage,
            known = report.known,
            silenced = line.silenced,
            hidden = report.hidden,
            number = line.dialed ?: report.number,
            kind = line.kind,
            since = report.since.takeIf { it > 0 },
            locked = line.locked,
            mayBeBlack = line.mayBeBlack,
            canText = report.canText,
            canHold = report.canHold,
            endsLive = report.endsLive,
            failure = if (stage == Stage.ENDED && !line.weEndedIt) {
                failureOf(report.cause, dialed = !report.incoming, connected = report.since > 0)
            } else {
                null
            }
        )
    }

    private fun findKind(line: Line, report: Report) {
        val number = report.number ?: return
        if (number == line.kindOf) return
        line.kindOf = number
        line.kind = null
        kinds.find(number) { kind ->
            // The number of a call can change while the contacts are read.
            if (line.kindOf == number) {
                line.kind = kind
                read()
            }
        }
    }

    private companion object {
        val TALKING = setOf(Stage.CALLING, Stage.LIVE)
        val OVER = setOf(Stage.ENDING, Stage.ENDED)
        const val KEYS = "0123456789*#"

        /**
         * Ids count on through the process. A failed call outlives the service it came to, and the
         * notice of an old call may still hold its id.
         */
        private var lastId = 0

        fun nextId() = ++lastId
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

    Call.STATE_DISCONNECTING -> Stage.ENDING

    Call.STATE_DISCONNECTED -> Stage.ENDED

    else -> Stage.LIVE
}
