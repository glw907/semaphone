package io.github.glw907.semaphone.dialer.placing

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow

private val simPin = Regex("""\*\*0[45].*#""")
private val secret = Regex("""\*#\*#(.+)#\*#\*""")

/**
 * Places every call that the Phone app makes.
 *
 * @param chosenLine the line that the setup file names, or null when it names none. It is read at
 *   each call.
 */
internal class Placing(
    private val lines: Lines,
    private val dialing: Dialing,
    private val chosenLine: () -> Int?
) {
    /**
     * Calls what a person typed on the keypad, or runs it when it is a code. Text that a link put
     * there goes to [callNumber] until the keypad is emptied, because a link could hold a code.
     */
    fun callTyped(text: String): Placed {
        val number = numberIn(text) ?: return NotPlaced.NOT_A_NUMBER
        return when (dialing.isEmergency(number)) {
            true -> placeNow(number)

            false -> runCode(number) ?: placeChecked(number)

            // It may be an emergency number, so nothing stops it. A SIM's PIN is never dialed.
            null -> if (simPin.matches(number)) runSimPin(number) else placeNow(number)
        }
    }

    /**
     * Calls a number that nobody typed here, such as a saved one or a caller's. Whoever wrote it
     * could have put a code in it, so it never runs one.
     */
    fun callNumber(text: String): Placed {
        val number = numberIn(text) ?: return NotPlaced.NOT_A_NUMBER
        val code = holdsCode(number)
        return when (dialing.isEmergency(number)) {
            true -> placeNow(number)

            false ->
                if (code || isShortCode(number)) NotPlaced.SAVED_CODE else placeChecked(number)

            // A short one may be an emergency number.
            null -> if (code) NotPlaced.SAVED_CODE else placeNow(number)
        }
    }

    /** Whether there is a mailbox to call. Without one, a page shows [NotPlaced.NO_MAILBOX]. */
    fun hasMailbox(): Boolean = lines.hasMailbox(line())

    fun callMailbox(): Placed {
        val line = line()
        if (!lines.hasMailbox(line)) return NotPlaced.NO_MAILBOX
        return stopped(line) ?: outcome(dialing.placeToMailbox(line))
    }

    /** Whether a voicemail waits on the line that calls go out on, picked at each collection. */
    fun voicemailWaiting(): Flow<Boolean> = flow { emitAll(lines.voicemailWaiting(line())) }

    private fun line() = pickLine(lines.all(), chosenLine())

    /** Names no line, because LineageOS picks the one that can reach help. */
    private fun placeNow(number: String) = outcome(dialing.place(number, line = null))

    private fun placeChecked(number: String): Placed {
        val line = line()
        return stopped(line) ?: outcome(dialing.place(number, line))
    }

    private fun stopped(line: Line?): NotPlaced? = when (lines.signal(line)) {
        Signal.READY -> null
        Signal.AIRPLANE_MODE -> NotPlaced.AIRPLANE_MODE
        Signal.NONE -> NotPlaced.NO_SIGNAL
    }

    private fun outcome(taken: Boolean) = if (taken) Placed.Calling else NotPlaced.NOT_ALLOWED

    /**
     * Runs a code that LineageOS runs inside its Phone app, and so leaves to us. It is null for any
     * other number. The carrier's codes, call forwarding included, are placed like numbers.
     */
    private fun runCode(number: String): Placed? = when {
        // It asks for the phone's own identifier, which the dialer role may not read.
        number == "*#06#" -> Placed.NothingToDo

        number == "*#07#" -> ran(dialing.showRegulatory())

        simPin.matches(number) -> runSimPin(number)

        else -> secret.matchEntire(number)?.let { ran(dialing.runSecret(it.groupValues[1])) }
    }

    private fun runSimPin(code: String) = ran(dialing.runSimPin(code, line()))

    private fun ran(taken: Boolean) = if (taken) Placed.CodeRan else NotPlaced.CODE_FAILED

    companion object {
        fun of(context: Context) =
            Placing(PhoneLines(context), PhoneDialing(context)) { chosenLine(context) }
    }
}
