package io.github.glw907.semaphone.dialer.placing

import kotlinx.coroutines.flow.Flow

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
    /** Calls what a person typed on the keypad, or runs it when it is a code. */
    fun callTyped(text: String): Placed {
        val number = numberIn(text) ?: return NotPlaced.NOT_A_NUMBER
        // When telephony can't say, the number may be an emergency number, so nothing stops it.
        if (dialing.isEmergency(number) != false) return placeNow(number)
        return codeIn(number)?.let(::run) ?: placeChecked(number)
    }

    /**
     * Calls a number that nobody typed here, such as a saved one or a caller's. Whoever wrote it
     * could have put a code in it, so it never runs one.
     */
    fun callNumber(text: String): Placed {
        val number = numberIn(text) ?: return NotPlaced.NOT_A_NUMBER
        val emergency = dialing.isEmergency(number)
        return when {
            emergency == true -> placeNow(number)
            holdsCode(number) -> NotPlaced.SAVED_CODE
            emergency == null -> placeNow(number)
            else -> placeChecked(number)
        }
    }

    fun callMailbox(): Placed {
        val line = line()
        if (lines.mailbox(line).isNullOrEmpty()) return NotPlaced.NO_MAILBOX
        return stopped(line) ?: outcome(dialing.placeToMailbox(line))
    }

    /** Whether a voicemail waits on the line that calls go out on. Collect it again on return. */
    fun voicemailWaiting(): Flow<Boolean> = lines.voicemailWaiting(line())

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

    private fun run(code: KeypadCode): Placed {
        val ran = when (code) {
            KeypadCode.Identifier -> return Placed.NothingToDo
            KeypadCode.Regulatory -> dialing.showRegulatory()
            is KeypadCode.Secret -> dialing.runSecret(code.digits)
            is KeypadCode.SimPin -> dialing.runSimPin(code.text, line())
        }
        return if (ran) Placed.CodeRan else NotPlaced.CODE_FAILED
    }
}
