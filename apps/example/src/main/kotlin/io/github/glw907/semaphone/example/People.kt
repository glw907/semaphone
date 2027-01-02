package io.github.glw907.semaphone.example

import kotlinx.coroutines.flow.StateFlow

/**
 * A phone keeps names, texts, and calls in separate places, and each can fail alone. An app for
 * real contacts reads only the names for its list. It reads one person's counts for that person's
 * page, where a failure to read them doesn't hide the name.
 *
 * @property id never changes while the person is there, never comes to mean somebody else, and is
 *   never shared by two people. Page keys save it, and the pages and the list go by it.
 */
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
 * The pages call this on the main thread, and nothing here may hold that thread up. So a class that
 * reads the phone makes each call that waits for an answer on `Dispatchers.IO`.
 *
 * An app that reads something from the phone keeps everything in this file, and its class, in
 * `apps/phone`, not beside its pages as here.
 */
internal interface People {
    /**
     * The people in the order the list shows them, then again after each change, including one that
     * another app made. Every page shares one value, kept while the app's process lives, so a
     * page opens with it in place. The first read begins by itself. Until one has worked, a read
     * that can't be done is a [Reading.Failed]. None throws. A class that watches the phone stops
     * watching when nobody reads this, and reads the phone again when somebody does.
     *
     * A later read that fails leaves the people already read in place, and nothing here says that
     * they may be old. So a class that reads the phone tries that read again by itself. Where old
     * data could mislead somebody, as an unread text would, [Reading.Done] also has to say that it
     * may be old, and the page shows it.
     */
    val all: StateFlow<Reading<List<Person>>>

    /** Reads again after a failure. The result arrives in [all]. */
    fun readAgain()

    // Each of these goes on after the page that asked for it has closed, while the app's process
    // lives. Nobody then hears of a failure, and the line still shows what is true. Data that a
    // person must not lose needs its failure kept here, for the next page to show.
    //
    // Each puts its change in the value that [all] shares before it returns Done. Where no read has
    // worked yet, the first one that does includes the change. A page that read the phone again
    // instead would show the old value until that read ended. A read that began before the save
    // must not put the old value back. Saves take effect in the order they were asked for. A save
    // about somebody who is already gone is Done, and it changes nobody else.
    //
    // Each also has to return, even when the phone never answers, because a question can't be left
    // until it does. An error that can be expected is returned as a failure. A save that was given
    // up on may still have happened, so that needs a result of its own in [SaveResult].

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

/**
 * What came of a save. [Failed] means that nothing changed, so it is safe to try again. Where a
 * save can fail in several ways, name each. One that changes two places, as texts and calls are on
 * the phone, can half happen. That needs a name too, and [People.all] then shows the half that did.
 */
internal enum class SaveResult { Done, Failed }
