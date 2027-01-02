package io.github.glw907.semaphone.dialer.state

import java.util.Locale

/** Which page the calls need. */
internal sealed interface Shown {
    data object Nothing : Shown

    /** @param ends whose call ends when this one is answered. */
    data class Ringing(val call: OneCall, val ends: OneCall?) : Shown

    /**
     * @param call the call you're on, which "End" ends. It is someone on hold when nobody else is
     * there.
     * @param others every other call with a page. None of them rings.
     */
    data class During(val call: OneCall, val others: List<OneCall>) : Shown {
        /** The person "Switch to" leads to. */
        val held = others.find { it.stage == Stage.HELD }
    }

    /** The call didn't go through, or it was cut off. [OneCall.failure] says why. */
    data class Failed(val call: OneCall) : Shown
}

/**
 * A ringing call goes before all else, then the call you're on. A call that failed waits for both,
 * because their pages can end a call and its page can't. It goes before people who are only on
 * hold, who are one tap behind it.
 */
internal fun shown(calls: List<OneCall>): Shown {
    val there = calls.filter(OneCall::needsPage)
    // The oldest stays, so that a second caller never takes the place of the first under a finger.
    there.find(OneCall::isRinging)?.let { return Shown.Ringing(it, endedByAnswering(it, calls)) }
    val on = talkingIn(calls)
    val failed = calls.lastOrNull { it.failure != null }
    return when {
        on != null -> Shown.During(on, there - on)
        failed != null -> Shown.Failed(failed)
        there.isNotEmpty() -> Shown.During(there.first(), there.drop(1))
        else -> Shown.Nothing
    }
}

/** The call you're on, which neither rings nor waits on hold. */
internal fun talkingIn(calls: List<OneCall>): OneCall? =
    calls.filter { it.needsPage && it.stage in ORDER }.minByOrNull { ORDER.indexOf(it.stage) }

/** While a number is dialed, the call before it may not be on hold yet. */
private val ORDER = listOf(Stage.CALLING, Stage.LIVE, Stage.ENDING)

/**
 * Whose call ends when [ringing] is answered. With someone on hold already, most lines can't
 * hold the live call too, and Telecom then ends the held one. Its mark speaks of the live one.
 */
private fun endedByAnswering(ringing: OneCall, calls: List<OneCall>): OneCall? {
    val live = calls.find { it.stage == Stage.LIVE || it.stage == Stage.CALLING }
    val held = calls.find { it.stage == Stage.HELD }
    return when {
        ringing.endsLive -> live ?: held
        live != null && !live.canHold -> held
        else -> null
    }
}

/** The line under a caller's name or number. */
internal fun callingLine(call: OneCall) = call.kind?.let { "Calling from $it" } ?: "Calling you"

/** What answering costs, or null when it costs nothing. */
internal fun endsNote(ends: OneCall?) = when {
    ends == null -> null
    ends.known -> "Answering ends your call with ${ends.who}."
    else -> "Answering ends your other call."
}

/**
 * The line under a name during a call, such as "Mobile, 4:12".
 *
 * @param now the phone's clock, in milliseconds.
 */
internal fun duringLine(call: OneCall, now: Long): String = when (call.stage) {
    Stage.RINGING -> callingLine(call)
    Stage.CALLING -> call.kind?.let { "Calling, $it" } ?: "Calling"
    Stage.LIVE -> listOfNotNull(call.kind, length(now - (call.since ?: now))).joinToString()
    Stage.HELD -> "On hold"
    Stage.ENDING -> "Ending the call"
    Stage.ENDED -> call.failure ?: "Call ended"
}

/** A clock that was set back during a call gives 0:00, never a minus. */
private fun length(milliseconds: Long): String {
    val seconds = (milliseconds / 1000).coerceAtLeast(0)
    val (hours, minutes) = seconds / 3600 to seconds / 60 % 60
    return if (hours > 0) {
        String.format(Locale.ROOT, "%d:%02d:%02d", hours, minutes, seconds % 60)
    } else {
        String.format(Locale.ROOT, "%d:%02d", minutes, seconds % 60)
    }
}

internal fun switchTo(held: OneCall) = if (held.known) "Switch to ${held.who}" else "Switch calls"

/** The note of Hold while it is on. */
internal fun holdNote(held: OneCall) = if (held.known) {
    "Turn this off to talk to ${held.who}."
} else {
    "Turn this off to talk again."
}
