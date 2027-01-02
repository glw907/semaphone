package io.github.glw907.semaphone.design.talk

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animate
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import io.github.glw907.semaphone.design.movement

/**
 * Brings each new turn up from the foot of the conversation in [state]. Someone who has gone back
 * to read older turns stays where they are, unless the new one is their own.
 */
@Composable
internal fun rememberArrivals(turns: List<Turn>, state: LazyListState): Arrivals {
    val arrivals = remember(state) { Arrivals(turns, state) }
    // Before the list is laid out with the new turns, so that they never show out of place.
    SideEffect { arrivals.take(turns) }
    LaunchedEffect(arrivals, arrivals.count) { arrivals.slideUp(movement(part = 1f)) }
    return arrivals
}

@Stable
internal class Arrivals(private var turns: List<Turn>, private val state: LazyListState) {
    /** Goes up each time something is to slide up. */
    var count by mutableIntStateOf(0)
        private set

    /** How many turns at the foot are still coming up. */
    private var coming by mutableIntStateOf(0)

    val isSliding get() = coming > 0

    /**
     * How far down to draw each turn while the newest ones come up, in pixels. A list that can
     * scroll moves them itself, but turns that all fit in their place have nowhere to scroll.
     */
    var drop by mutableFloatStateOf(0f)
        private set

    fun take(now: List<Turn>) {
        if (now == turns) return
        val added = newTurns(old = turns, new = now)
        turns = now
        if (added == 0) return
        val first = state.firstVisibleItemIndex
        val past = state.firstVisibleItemScrollOffset
        val isAtNewest = first == 0 && past == 0
        if (isAtNewest || isSliding || now.last().isMine) {
            coming = (coming + added).coerceAtMost(MOST_COMING)
            count++
            state.requestScrollToItem(coming)
        } else {
            state.requestScrollToItem(first + added, past)
        }
    }

    /** Slides the newest turns up, which moves the rest of the conversation with them. */
    suspend fun slideUp(movement: AnimationSpec<Float>) {
        if (!isSliding) return
        val mine = count
        try {
            state.scroll {
                // The list knows how high the new turns are only once it has been to its foot.
                scrollBy(-ANY_DISTANCE)
                val height = heightOfComing()
                var above = scrollBy(height)
                animate(1f, 0f, animationSpec = movement) { part, _ ->
                    above += scrollBy(height * part - above)
                    drop = height * part - above
                }
            }
        } finally {
            // Another turn that came meanwhile carries on from here.
            if (count == mine) {
                coming = 0
                drop = 0f
            }
        }
    }

    private fun heightOfComing(): Float {
        val turns = state.layoutInfo.visibleItemsInfo.filter { it.index < coming }
        return turns.sumOf { it.size }.coerceAtMost(state.layoutInfo.viewportSize.height).toFloat()
    }
}

private const val ANY_DISTANCE = 1_000_000f

/** More turns than any page shows. Each one that comes up is laid out at once. */
private const val MOST_COMING = 40

private val Turn.isMine
    get() = when (this) {
        is Turn.Mine -> true
        is Turn.Sent -> mine
        is Turn.Theirs, is Turn.Time -> false
    }
