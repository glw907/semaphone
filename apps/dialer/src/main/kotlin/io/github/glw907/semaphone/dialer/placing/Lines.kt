package io.github.glw907.semaphone.dialer.placing

import android.telecom.PhoneAccountHandle
import kotlinx.coroutines.flow.Flow

/** One of the phone's SIMs. [number] is 1 or 2, as the setup file counts them. */
internal data class Line(val number: Int, val handle: PhoneAccountHandle)

internal enum class Signal { READY, AIRPLANE_MODE, NONE }

/** The phone's lines. A null line means that none was found, and LineageOS's default is read. */
internal interface Lines {
    /** The lines that can call now. It is empty when the phone may not be read. */
    fun all(): List<Line>

    fun signal(line: Line?): Signal

    /** The number that reaches the mailbox, or null when the SIM and the carrier gave none. */
    fun mailbox(line: Line?): String?

    /** Sends at once whether the carrier says that a voicemail waits, then each change. */
    fun voicemailWaiting(line: Line?): Flow<Boolean>
}

/** The line that the setup file names, or the first one when that line isn't in the phone. */
internal fun pickLine(lines: List<Line>, chosen: Int?): Line? =
    lines.find { it.number == chosen } ?: lines.minByOrNull { it.number }
