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
import androidx.compose.runtime.mutableStateOf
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

    private var newestNumber = 0

    /** The turn that stays where it is until the slide begins, or 0 when nothing slides. */
    private var held by mutableIntStateOf(0)

    /** How far the foot of the [held] turn was under the foot of the list, as it scrolled. */
    private var heldPast = 0

    /** How far down the [held] turn was already drawn. */
    private var heldDrop = 0f
    private var isWaiting by mutableStateOf(false)
    private var slidingDrop by mutableFloatStateOf(0f)

    val isSliding get() = held > 0

    /**
     * How far down to draw the turns while the newest ones come up, in pixels. A list that can
     * scroll moves them itself, but turns that all fit in their place have nowhere to scroll.
     */
    val drop get() = if (isWaiting) dropOfHeld() else slidingDrop

    /** A number for the newest of the turns in [now] that stays its own when others come or go. */
    fun numberOfNewest(now: List<Turn>) = newestNumber + newTurns(old = turns, new = now)

    fun take(now: List<Turn>) {
        if (now == turns) return
        val added = newTurns(old = turns, new = now)
        turns = now
        newestNumber += added
        if (added == 0) return
        val first = state.firstVisibleItemIndex
        val past = state.firstVisibleItemScrollOffset
        val isAtNewest = first == 0 && past == 0
        when {
            isWaiting -> held += added

            isSliding -> hold(first + added, past, slidingDrop)

            isAtNewest || now.last().isMine -> hold(added.coerceAtMost(MOST_COMING), 0, 0f)

            else -> {
                state.requestScrollToItem(first + added, past)
                return
            }
        }
        count++
        state.requestScrollToItem(held, heldPast)
    }

    private fun hold(turn: Int, past: Int, drop: Float) {
        held = turn
        heldPast = past
        heldDrop = drop
        isWaiting = true
    }

    /** What the list couldn't scroll to keep the [held] turn where it was. */
    private fun dropOfHeld(): Float {
        val shown = state.layoutInfo.visibleItemsInfo
        val turn = shown.firstOrNull { it.index == held }
        // With no turn from before, all of them come up from under the foot.
        val foot = turn?.offset ?: shown.lastOrNull()?.let { it.offset + it.size } ?: 0
        return (foot + heldPast + heldDrop).coerceAtLeast(0f)
    }

    /** Slides the newest turns up, which moves the rest of the conversation with them. */
    suspend fun slideUp(movement: AnimationSpec<Float>) {
        if (!isSliding) return
        val mine = count
        try {
            state.scroll {
                val dropped = drop
                // The list knows how far its foot is only once it has been there.
                val past = -scrollBy(-ANY_DISTANCE)
                val height =
                    (past + dropped).coerceAtMost(state.layoutInfo.viewportSize.height * 1f)
                var above = scrollBy(height)
                slidingDrop = height - above
                isWaiting = false
                animate(1f, 0f, animationSpec = movement) { part, _ ->
                    above += scrollBy(height * part - above)
                    slidingDrop = height * part - above
                }
            }
        } finally {
            // Another turn that came meanwhile carries on from here.
            if (count == mine) {
                held = 0
                isWaiting = false
                slidingDrop = 0f
            }
        }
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
