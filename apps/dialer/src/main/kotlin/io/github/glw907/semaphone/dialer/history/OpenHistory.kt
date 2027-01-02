package io.github.glw907.semaphone.dialer.history

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update

/**
 * The calls while Phone is open. LineageOS forgets which calls were new as soon as its notice goes,
 * so this remembers them until Phone is left. All the pages of Phone share one.
 */
internal class OpenHistory(private val history: History, io: CoroutineDispatcher = Dispatchers.IO) {
    /** The new calls seen since Phone was opened. */
    private val seen = MutableStateFlow(emptySet<Long>())

    /**
     * What [History.entries] sends, with each missed call new until [left]. Listening takes the
     * missed-call notice away, so listen only while Phone is on the screen. Each listener looks
     * every number up again, so the pages share one.
     */
    val entries: Flow<List<Entry>?> =
        combine(history.entries.onEach(::see), seen) { entries, seen ->
            entries?.map { entry -> entry.withNew(seen) }
        }.distinctUntilChanged().flowOn(io)

    /** Phone was left, so what was new has been seen. */
    fun left() {
        seen.value = emptySet()
    }

    private fun see(entries: List<Entry>?) {
        val new = entries.orEmpty().flatMap(Entry::calls).filter(LoggedCall::isNew)
            .map(LoggedCall::id)
        if (seen.value.containsAll(new)) return
        // Remembered first, because clearing the notice takes the marks out of LineageOS's record.
        seen.update { it + new }
        history.clearMissedNotice()
    }
}

private fun Entry.withNew(ids: Set<Long>) =
    copy(calls = calls.map { if (it.id in ids) it.copy(isNew = true) else it })
