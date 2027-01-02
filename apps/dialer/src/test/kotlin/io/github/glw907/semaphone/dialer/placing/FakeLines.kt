package io.github.glw907.semaphone.dialer.placing

import android.content.ComponentName
import android.telecom.PhoneAccountHandle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** Lines that only the test changes. Nothing is in the phone until the test adds it. */
internal class FakeLines : Lines {
    var inPhone = emptyList<Line>()
    var signal = Signal.READY
    var hasMailbox = false
    val waiting = MutableStateFlow(emptySet<Line?>())
    var signalReads = 0

    override fun all() = inPhone

    override fun signal(line: Line?): Signal {
        signalReads++
        return signal
    }

    override fun hasMailbox(line: Line?) = hasMailbox

    override fun voicemailWaiting(line: Line?): Flow<Boolean> = waiting.map { line in it }
}

internal fun line(number: Int) =
    Line(number, PhoneAccountHandle(ComponentName("made.up", "Lines"), "$number"))
