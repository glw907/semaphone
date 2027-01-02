package io.github.glw907.semaphone.design.talk

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Stable
import io.github.glw907.semaphone.design.reading.Stops
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * A piece of a conversation that shows whole or not at all, in pixels up from the foot of the place
 * the turns are in. It is a turn, or one line of a turn that is taller than the place.
 */
internal data class Piece(val foot: Int, val top: Int)

/** How many pixels of a turn are over its lines of words and under them, and how high a line is. */
internal data class Lines(val over: Int, val under: Int, val line: Int)

/**
 * The pieces of a turn whose foot is at [foot], in a place this [place] high. The first line takes
 * what is over the words with it, and the last line what is under them.
 */
internal fun piecesOf(foot: Int, height: Int, place: Int, lines: Lines?): List<Piece> {
    if (height <= place || lines == null) return listOf(Piece(foot, foot + height))
    val words = height - lines.over - lines.under
    val count = (words.toFloat() / lines.line).roundToInt().coerceAtLeast(1)
    val between = (1 until count).map { foot + lines.under + words * it / count }
    return (listOf(foot) + between + (foot + height)).zipWithNext(::Piece)
}

/**
 * Where the turns of a conversation are, and where they can stop: with the foot of a piece at the
 * foot of their place. The list is laid out from its foot, so it scrolls forward to older turns.
 *
 * @param linesOf gives the lines of a turn by its place in the list, where 0 is the newest.
 */
@Stable
internal class TurnPlaces(private val state: LazyListState, private val linesOf: (Int) -> Lines?) :
    Stops {
    // Not a state, because whoever reads it has just brought it up to date.
    private var shownAtRest = Piece(0, 0)

    private val place get() = state.layoutInfo.viewportSize.height

    /** From the lowest to the highest, as the list gives its turns. */
    private val pieces: List<Piece>
        get() = state.layoutInfo.visibleItemsInfo.flatMap {
            piecesOf(it.offset, it.size, place, linesOf(it.index))
        }

    override fun toNearest(): Int {
        // Either end of the conversation is a place to stop, wherever the other side of it is.
        if (!state.canScrollForward || !state.canScrollBackward) return 0
        return pieces.map { it.foot }.minByOrNull(::abs) ?: 0
    }

    override fun toNext() = pieces.firstOrNull { it.foot >= 0 }?.foot ?: 0

    override fun toLast() = pieces.lastOrNull { it.foot <= 0 }?.foot ?: 0

    /** Whether all of a turn shows, or enough of one that is taller than the place. */
    fun isShown(index: Int): Boolean {
        val turn = state.layoutInfo.visibleItemsInfo.firstOrNull { it.index == index }
            ?: return false
        return turn.size > place || (turn.offset >= 0 && turn.offset + turn.size <= place)
    }

    /**
     * From the foot of the lowest whole piece to the top of the highest. While the turns move, it
     * is what that was when the move began.
     */
    fun shown(isMoving: Boolean): Piece {
        if (!isMoving) {
            val whole = pieces.filter { it.foot >= 0 && it.top <= place }
            val foot = whole.firstOrNull()?.foot ?: 0
            shownAtRest = Piece(foot, whole.lastOrNull()?.top ?: place)
        }
        return shownAtRest
    }
}
