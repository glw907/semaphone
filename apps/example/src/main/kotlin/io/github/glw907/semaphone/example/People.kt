package io.github.glw907.semaphone.example

import kotlinx.coroutines.flow.Flow

internal data class Person(
    val id: Int,
    val name: String,
    val texts: Int,
    val calls: Int,
    val ringsInQuiet: Boolean = false
)

/**
 * The people in Contacts. Both reading and saving are slow, and either can fail.
 *
 * An app that reads something from the phone keeps its interface and its class in `apps/phone`, not
 * beside its pages as here.
 */
internal interface People {
    /** In the order the list shows them. Watching it starts a read if none has worked yet. */
    val all: Flow<Reading<List<Person>>>

    /** Reads again after a failure. The result arrives in [all]. */
    fun readAgain()

    // Each of these finishes even when the page that asked for it has closed. Nobody then hears of
    // a failure, and the line still shows what is true. Data that a person must not lose needs its
    // failure kept here, for the next page to show.
    //
    // Each also has to end, because a question can't be left until it does. So a save with no time
    // limit gets one, and an error that can be expected is caught and returned as a failure.

    suspend fun setRingsInQuiet(id: Int, rings: Boolean): SaveResult

    suspend fun clearHistory(id: Int): SaveResult

    suspend fun delete(id: Int): SaveResult
}

/** How far a slow read has got. Where there are several ways to fail, [Failed] also says which. */
internal sealed interface Reading<out T> {
    data object Waiting : Reading<Nothing>

    /** @param again true while another read is going on. */
    data class Failed(val again: Boolean = false) : Reading<Nothing>

    data class Done<T>(val value: T) : Reading<T>
}

/** What came of a save. A failed one changed nothing. If it can fail in several ways, name each. */
internal enum class SaveResult { Done, Failed }
