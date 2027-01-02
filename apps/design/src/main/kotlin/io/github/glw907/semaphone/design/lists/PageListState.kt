package io.github.glw907.semaphone.design.lists

import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.LazyListItemInfo
import androidx.compose.foundation.lazy.LazyListLayoutInfo
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first

/**
 * Where a [PageList] is. Keep it with [rememberPageListState], so that the list is at the same
 * entry when Back returns to its page.
 */
@Stable
class PageListState internal constructor(internal val entries: LazyListState) {
    internal val isMoving: Boolean get() = entries.isScrollInProgress

    internal val hasMoreAbove: Boolean get() = entries.canScrollBackward

    // The list itself would count the room after the last entry as more.
    internal val hasMoreBelow: Boolean by derivedStateOf {
        val last = lastShown()
        last != null && (!isLastOfAll(last) || last.foot > listHeight())
    }

    private val heights = EntryHeights()

    /** The space to leave after the last entry, in pixels, or null until the list can tell. */
    internal val roomAfterLast: Int? by derivedStateOf {
        heights.learn(entries.layoutInfo.places(), entries.layoutInfo.totalItemsCount)
        heights.roomAfterLast(listHeight())
    }

    private val wholeAtRest by derivedStateOf {
        wholeEntries(entries.layoutInfo.places(), listHeight())
    }

    // Not a state, because whoever reads it has just brought it up to date.
    private var lastWhole = WholeEntries.None

    /** The entries that show whole. While the list moves, it is the ones that did when it began. */
    internal fun wholeEntries(): WholeEntries {
        if (!isMoving) lastWhole = wholeAtRest
        return lastWhole
    }

    /**
     * Fills the space under the last entry when the list opens near its end, and when an entry is
     * taken away there. The list can't know how much fits before it has laid out what is above.
     */
    internal suspend fun keepFilled() =
        snapshotFlow { !isMoving && roomAfterLast == null && isLastShown() }
            .filter { it }
            .collect { fillFoot() }

    private fun lastShown() = entries.layoutInfo.visibleItemsInfo.lastOrNull()?.place()

    private fun isLastShown() = lastShown()?.let(::isLastOfAll) == true

    private suspend fun fillFoot() {
        val last = lastShown() ?: return
        entries.scrollBy((last.foot - listHeight()).toFloat())
        val first = entries.layoutInfo.places().first()
        if (first.top == 0) return
        // The list now ends at its foot, with an entry cut off at its top. That entry can go once
        // the list is laid out with the room after its last one.
        snapshotFlow { entries.layoutInfo.afterContentPadding == roomAfterLast }.first { it }
        entries.scrollToItem(first.index + 1)
    }

    private fun isLastOfAll(place: EntryPlace) =
        place.index == entries.layoutInfo.totalItemsCount - 1

    private fun listHeight() = entries.layoutInfo.viewportSize.height
}

/**
 * A list's place, kept while its page is in the stack.
 *
 * @param firstEntry the entry to start at, counted from 0. A list of choices starts at the chosen
 * one.
 */
@Composable
fun rememberPageListState(firstEntry: Int = 0): PageListState {
    val entries = rememberLazyListState(firstEntry)
    return remember(entries) { PageListState(entries) }
}

/** One entry as it is laid out, in pixels from the top of the list. */
internal data class EntryPlace(val index: Int, val top: Int, val height: Int) {
    val foot get() = top + height
}

/** The entries from [first] to [last], which end at [foot] pixels from the top of the list. */
internal data class WholeEntries(val first: Int, val last: Int, val foot: Int) {
    operator fun contains(index: Int) = index in first..last

    companion object {
        val None = WholeEntries(first = 0, last = -1, foot = 0)
    }
}

/** Which of [places], given from the top down, show whole in a list this [height]. */
internal fun wholeEntries(places: List<EntryPlace>, height: Int): WholeEntries {
    val whole = places.filter { it.top >= 0 && it.foot <= height }
    if (whole.isEmpty()) return WholeEntries.None
    return WholeEntries(whole.first().index, whole.last().index, whole.last().foot)
}

/** The heights of the entries that a list has laid out so far. */
internal class EntryHeights {
    private val known = mutableMapOf<Int, Int>()
    private var total = 0

    /** Takes in the entries laid out now. It forgets the others when they can't be right now. */
    fun learn(places: List<EntryPlace>, total: Int) {
        val isStale =
            total != this.total || places.any { (known[it.index] ?: it.height) != it.height }
        if (isStale) known.clear()
        this.total = total
        for (place in places) known[place.index] = place.height
    }

    /**
     * The space to leave after the last entry, so that a list this [height] can stop at its end
     * with an entry's top at its own top. It is null when too few of the last entries are known.
     */
    fun roomAfterLast(height: Int): Int? {
        // A list that hasn't been laid out yet counts no entries.
        if (total == 0) return null
        var filled = 0
        for (index in total - 1 downTo 0) {
            val next = filled + (known[index] ?: return null)
            // An entry taller than the list fills it alone.
            if (next > height) return if (filled == 0) 0 else height - filled
            filled = next
        }
        return height - filled
    }
}

private fun LazyListLayoutInfo.places() = visibleItemsInfo.map { it.place() }

private fun LazyListItemInfo.place() = EntryPlace(index, offset, size)
