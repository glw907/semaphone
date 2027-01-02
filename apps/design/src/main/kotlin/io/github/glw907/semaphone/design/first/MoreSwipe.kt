package io.github.glw907.semaphone.design.first

import androidx.compose.animation.core.animate
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.ScrollScope
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.gestures.animateTo
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.snapTo
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Velocity
import io.github.glw907.semaphone.design.Times
import io.github.glw907.semaphone.design.movement
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

/**
 * The swipe between the first screen and More. Keep it with [rememberMoreSwipe].
 *
 * A finger can move the word "More" itself, or the list under it. The list keeps every swipe that
 * begins partway down, and hands the word one that begins at its top.
 */
@Stable
class MoreSwipe internal constructor(
    private val word: AnchoredDraggableState<Boolean>,
    internal val list: ScrollState,
    private val scope: CoroutineScope,
    private val flick: Float
) {
    /** How far up "More" is: 0 on the first screen, 1 on More. */
    internal val rise: Float get() = word.progress(from = false, to = true)

    /** Whether More is open and at rest, and not on its way there. */
    val isOnMore by derivedStateOf { rise == 1f }

    internal val isOnFirstScreen by derivedStateOf { rise == 0f }

    /** How many touches aren't over. A screen reader scrolls the list with none. */
    private var touches = 0

    /** A finger on the list is moving it, or moving the word by it. */
    private var listIsHeld by mutableStateOf(false)
    private var heldFromTop = false

    /** Something else moved the page under this touch, so the rest of it isn't the list's. */
    private var touchIsSpent = false

    /** The list leaves the finger to the word while the word is on its way. */
    internal val listScrolls by derivedStateOf { isOnMore || listIsHeld }

    /** A swipe on the title then leaves the word alone, as one on the list does. */
    private val listIsPartwayDown by derivedStateOf { isOnMore && list.value > 0 }

    /** Opens More, or closes it by the same movement in reverse, from wherever it is. */
    fun moveTo(more: Boolean) {
        letGoOfList()
        scope.launch { word.animateTo(more, movement(partLeft(more))) }
    }

    /** Shows the first screen with no movement, for when nobody was looking at More. */
    fun jumpToFirstScreen() {
        letGoOfList()
        scope.launch { word.snapTo(false) }
    }

    /**
     * Ends a finger's hold on the list. Back can close More under a finger, and a list that has
     * gone never learns that the finger lifted. Its drag would go on, and take the next swipe.
     */
    private fun letGoOfList() {
        listIsHeld = false
        touchIsSpent = true
    }

    /** Lets a finger move the word, and the word follow the list. */
    internal val gestures: Modifier
        get() =
            Modifier
                .pointerInput(this) { watchFinger() }
                .nestedScroll(followList)
                .anchoredDraggable(
                    word,
                    Orientation.Vertical,
                    enabled = !listIsPartwayDown,
                    // A word on its way stops under the finger, and no name can be tapped.
                    startDragImmediately = !isOnMore && !isOnFirstScreen,
                    flingBehavior = release
                )

    /** Looks at each touch before the list does, and takes none of them. */
    private suspend fun PointerInputScope.watchFinger() = awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false, PointerEventPass.Initial)
        touches++
        touchIsSpent = false
        try {
            do {
                val touch = awaitPointerEvent(PointerEventPass.Initial)
            } while (touch.changes.any { it.pressed })
        } finally {
            // Compose queues a finger's movements, so the last of a quick flick reach the list
            // after the finger has left. This takes its turn behind them, on the same thread.
            scope.launch { touches-- }
        }
    }

    private fun landing(velocity: Float) =
        landsOnMore(fromMore = word.settledValue, rise, velocity, flick)

    /** How much of the way between the two screens is still to go. */
    private fun partLeft(more: Boolean) = if (more) 1 - rise else rise

    /** Compose's own takes one time for every movement, and ours is shorter for a part. */
    private val release =
        object : FlingBehavior {
            override suspend fun ScrollScope.performFling(initialVelocity: Float): Float {
                val more = landing(initialVelocity)
                val end = word.anchors.positionOf(more)
                animate(word.offset, end, animationSpec = movement(partLeft(more))) { at, _ ->
                    scrollBy(at - word.offset)
                }
                return 0f
            }
        }

    private val followList =
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source != NestedScrollSource.UserInput) return Offset.Zero
                if (!listIsHeld) {
                    if (touches == 0 || touchIsSpent) return Offset.Zero
                    listIsHeld = true
                    heldFromTop = list.value == 0
                }
                // Going back up, the word returns to its place before the list scrolls.
                val movesWord = !isOnMore && available.y < 0
                return if (movesWord) moveWord(available.y) else Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                val byFinger = source == NestedScrollSource.UserInput && listIsHeld
                val movesWord = byFinger && heldFromTop && available.y > 0
                return if (movesWord) moveWord(available.y) else Offset.Zero
            }

            /** Compose calls this at the end of every drag, even one that was cut short. */
            override suspend fun onPreFling(available: Velocity): Velocity {
                if (!listIsHeld) return Velocity.Zero
                listIsHeld = false
                if (isOnMore) return Velocity.Zero
                moveTo(landing(available.y))
                return available
            }
        }

    private fun moveWord(by: Float) = Offset(0f, word.dispatchRawDelta(by))
}

/** The word at one of its two places, [climb] pixels apart. */
private fun wordAt(more: Boolean, climb: Float) = AnchoredDraggableState(
    more,
    DraggableAnchors {
        true at 0f
        false at climb
    }
)

/** A [MoreSwipe] that starts on the first screen, and stays put when the phone turns dark. */
@Composable
fun rememberMoreSwipe(): MoreSwipe {
    val density = LocalDensity.current
    val climb = with(density) { Climb.toPx() }
    val flick = with(density) { Times.Flick.toPx() }
    val list = rememberScrollState()
    val saver =
        Saver<AnchoredDraggableState<Boolean>, Boolean>(
            save = { it.settledValue },
            restore = { wordAt(it, climb) }
        )
    val word = rememberSaveable(climb, saver = saver) { wordAt(more = false, climb) }
    val scope = rememberCoroutineScope()
    val swipe = remember(word, list, scope, flick) { MoreSwipe(word, list, scope, flick) }
    // More opens at the top of its list each time. This waits for it to open, because a finger can
    // still hold the list after Back has closed it. The first value is how the page was restored.
    LaunchedEffect(swipe) {
        snapshotFlow { swipe.isOnFirstScreen }
            .drop(1)
            .collect { if (!it) list.dispatchRawDelta(-list.value.toFloat()) }
    }
    return swipe
}
