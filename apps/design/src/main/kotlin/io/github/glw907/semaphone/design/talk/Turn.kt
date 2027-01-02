package io.github.glw907.semaphone.design.talk

import androidx.compose.runtime.Immutable
import io.github.glw907.semaphone.design.reading.Picture

/**
 * One thing in a conversation, as [ConversationPage] shows it.
 *
 * ```
 * listOf(
 *     Turn.Time("Today at 2:40 PM"),
 *     Turn.Theirs(who = null, "Did you find the ladder?"),
 *     Turn.Mine("On my way", notSent = true)
 * )
 * ```
 */
@Immutable
sealed interface Turn {
    /**
     * Words from someone else, on a panel.
     *
     * @property who the name over the words, in a group. It is null between two people, where the
     * page's title says who it is.
     * @property said the words. A line break in them is kept.
     */
    data class Theirs(val who: String?, val said: String) : Turn

    /**
     * Words from the phone's owner, at the right.
     *
     * @property notSent puts "Not sent" under the words.
     */
    data class Mine(val said: String, val notSent: Boolean = false) : Turn

    /** When what follows was said, such as "Today at 2:40 PM". */
    data class Time(val text: String) : Turn

    /**
     * A picture, at the right when it is [mine].
     *
     * @property who the name over the picture, as in [Theirs].
     */
    data class Sent(val picture: Picture, val mine: Boolean, val who: String? = null) : Turn
}

/** How many turns at the end of [new] came after those in [old]. */
internal fun newTurns(old: List<Turn>, new: List<Turn>): Int {
    val grown = new.size - old.size
    // With the same oldest turn, what differs is a turn that changed, such as to "Not sent".
    if (grown >= 0 && (old.isEmpty() || new.first() == old.first())) return grown
    // The caller can also have let go of the oldest turns, or read older ones from where it keeps
    // them.
    val added = (0 until new.size).firstOrNull { old.endsAs(new, without = it) }
    return added ?: grown.coerceAtLeast(0)
}

/**
 * Whether this list and [other] are the same from their ends back, for as long as both go on, once
 * [other] is [without] some of its last turns.
 */
private fun List<Turn>.endsAs(other: List<Turn>, without: Int): Boolean {
    val both = minOf(size, other.size - without)
    return both > 0 && (1..both).all { this[size - it] == other[other.size - without - it] }
}
