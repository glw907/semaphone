package io.github.glw907.semaphone.dialer.history

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/** Calls that only the test changes. Clearing the notice takes the marks off, as Telecom does. */
internal class FakeHistory(vararg calls: Entry) : History {
    override val entries = MutableStateFlow<List<Entry>?>(calls.asList())
    var cleared = 0

    override fun clearMissedNotice() {
        cleared++
        entries.update { all ->
            all?.map { entry -> entry.copy(calls = entry.calls.map { it.copy(isNew = false) }) }
        }
    }
}
