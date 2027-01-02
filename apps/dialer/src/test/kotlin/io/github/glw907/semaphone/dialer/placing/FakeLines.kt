package io.github.glw907.semaphone.dialer.placing

import android.content.ComponentName
import android.telecom.PhoneAccountHandle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** Lines that only the test changes. Nothing is in the phone until the test adds it. */
internal class FakeLines : Lines {
    var inPhone = emptyList<Line>()
    var signal = Signal.READY
    var mailbox: String? = null
    val waiting = MutableStateFlow(emptySet<Line?>())
    var signalReads = 0

    override fun all() = inPhone

    override fun signal(line: Line?): Signal {
        signalReads++
        return signal
    }

    override fun mailbox(line: Line?) = mailbox

    override fun voicemailWaiting(line: Line?): Flow<Boolean> =
        MutableStateFlow(line in waiting.value)
}

internal fun line(number: Int) =
    Line(number, PhoneAccountHandle(ComponentName("made.up", "Lines"), "$number"))
