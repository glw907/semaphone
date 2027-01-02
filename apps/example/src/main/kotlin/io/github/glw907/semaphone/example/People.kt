package io.github.glw907.semaphone.example

import kotlinx.coroutines.flow.Flow

internal data class Person(
    val id: Int,
    val name: String,
    val texts: Int,
    val calls: Int,
    val ringsInQuiet: Boolean = false
)

/** The people in Contacts. Both reading and saving are slow, and either can fail. */
internal interface People {
    /** In the order the list shows them. Watching it starts a read if none has worked yet. */
    val all: Flow<Reading<List<Person>>>

    /** Reads again after a failure. The result arrives in [all]. */
    fun readAgain()

    // Each of these finishes even when the page that asked for it has closed.

    suspend fun setRingsInQuiet(id: Int, rings: Boolean): Saving

    suspend fun clearHistory(id: Int): Saving

    suspend fun delete(id: Int): Saving
}

/** How far a slow read has got. */
internal sealed interface Reading<out T> {
    data object Waiting : Reading<Nothing>

    /** @param again true while another read is going on. */
    data class Failed(val again: Boolean = false) : Reading<Nothing>

    data class Done<T>(val value: T) : Reading<T>
}

/** What came of a save. A failed one changed nothing. */
internal enum class Saving { Done, Failed }
