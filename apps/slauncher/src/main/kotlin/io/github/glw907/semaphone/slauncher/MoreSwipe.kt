package io.github.glw907.semaphone.slauncher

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
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import io.github.glw907.semaphone.design.FlickSpeed
import io.github.glw907.semaphone.design.movement
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * The swipe between the first screen and More. A finger can move the page itself, or the list on
 * it. The list keeps every swipe that begins partway down, and hands the page one that begins at
 * its top.
 *
 * @property list how far More's list is scrolled.
 * @property flick the speed that counts as a flick, in pixels a second.
 */
class MoreSwipe(
    private val page: AnchoredDraggableState<Boolean>,
    val list: ScrollState,
    private val scope: CoroutineScope,
    private val flick: Float
) {
    /** How far up "More" is: 0 on the first screen, 1 on More. */
    val rise: Float
        get() {
            // Compose calls the progress 1 on either screen until the page has been measured.
            if (page.offset.isNaN()) return if (page.currentValue) 1f else 0f
            return page.progress(from = false, to = true)
        }

    /** Whether the page rests on More, and not on its way there. */
    val isOnMore by derivedStateOf { rise == 1f }

    /** Whether the page rests on the first screen. */
    val isOnFirstScreen by derivedStateOf { rise == 0f }

    /** A finger is on the page. A screen reader scrolls the list with none. */
    private var fingerIsDown = false
    private var touches = 0

    /** A finger on the list is moving it, or moving the page by it. */
    private var listIsHeld by mutableStateOf(false)
    private var heldFromTop = false

    /** The list leaves the finger to the page while the page is on its way. */
    val listScrolls by derivedStateOf { isOnMore || listIsHeld }

    /** Moves to More or to the first screen, from wherever the page is. */
    fun moveTo(more: Boolean) {
        // With animations off in Android, this goes to its end at once.
        scope.launch { page.animateTo(more, movement(partLeft(more))) }
    }

    /** Shows the first screen with no movement, for a page nobody was looking at. */
    fun jumpToFirstScreen() {
        scope.launch { page.snapTo(false) }
    }

    /** Sets how far "More" goes between its two places, in pixels. */
    fun setTravel(travel: Float) = page.updateAnchors(
        DraggableAnchors {
            true at 0f
            false at travel
        }
    )

    /** A swipe on the title then leaves the page alone, as one on the list does. */
    internal val listIsPartwayDown by derivedStateOf { isOnMore && list.value > 0 }

    /** Lets a finger move the page, and the page follow the list. */
    val gestures: Modifier
        get() =
            Modifier
                .pointerInput(this) { watchFinger() }
                .nestedScroll(followList)
                .anchoredDraggable(
                    page,
                    Orientation.Vertical,
                    enabled = !listIsPartwayDown,
                    // A page on its way stops under the finger, and a name on it can't be tapped.
                    startDragImmediately = !isOnMore && !isOnFirstScreen,
                    flingBehavior = release
                )

    /** Looks at each touch before the list does, and takes none of them. */
    private suspend fun PointerInputScope.watchFinger() = awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false, PointerEventPass.Initial)
        fingerDown()
        try {
            do {
                val touch = awaitPointerEvent(PointerEventPass.Initial)
            } while (touch.changes.any { it.pressed })
        } finally {
            fingerUp()
        }
    }

    internal fun fingerDown() {
        touches++
        fingerIsDown = true
    }

    /**
     * Compose queues a finger's movements, so the last of a quick flick reach the list after the
     * finger has left. This takes its turn behind them, on the same thread, and leaves a newer
     * touch alone.
     */
    internal fun fingerUp() {
        val touch = touches
        scope.launch { if (touch == touches) fingerIsDown = false }
    }

    private fun landing(velocity: Float) =
        landsOnMore(fromMore = page.settledValue, rise, velocity, flick)

    /** How much of the way between the two screens is still to go. */
    private fun partLeft(more: Boolean) = if (more) 1 - rise else rise

    /** Compose's own takes one time for every movement, and ours is shorter for a part. */
    private val release =
        object : FlingBehavior {
            override suspend fun ScrollScope.performFling(initialVelocity: Float): Float {
                val more = landing(initialVelocity)
                val end = page.anchors.positionOf(more)
                animate(page.offset, end, animationSpec = movement(partLeft(more))) { at, _ ->
                    scrollBy(at - page.offset)
                }
                return 0f
            }
        }

    internal val followList =
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source != NestedScrollSource.UserInput) return Offset.Zero
                if (!listIsHeld) {
                    if (!fingerIsDown) return Offset.Zero
                    listIsHeld = true
                    heldFromTop = list.value == 0
                }
                // Going back up, the page returns to its place before the list scrolls.
                val movesPage = !isOnMore && available.y < 0
                return if (movesPage) movePage(available.y) else Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                val byFinger = source == NestedScrollSource.UserInput && listIsHeld
                val movesPage = byFinger && heldFromTop && available.y > 0
                return if (movesPage) movePage(available.y) else Offset.Zero
            }

            /** Compose calls this at the end of every drag, even one that was cut short. */
            override suspend fun onPreFling(available: Velocity): Velocity {
                listIsHeld = false
                if (isOnMore) return Velocity.Zero
                moveTo(landing(available.y))
                return available
            }
        }

    private fun movePage(by: Float) = Offset(0f, page.dispatchRawDelta(by))
}

/** A [MoreSwipe] that starts on the first screen, and stays put when the phone turns dark. */
@Composable
fun rememberMoreSwipe(): MoreSwipe {
    val list = rememberScrollState()
    val page =
        rememberSaveable(saver = AnchoredDraggableState.Saver()) { AnchoredDraggableState(false) }
    val scope = rememberCoroutineScope()
    val flick = with(LocalDensity.current) { FlickSpeed.toPx() }
    val swipe = remember(page, list, scope, flick) { MoreSwipe(page, list, scope, flick) }
    // More opens at the top of its list each time.
    LaunchedEffect(swipe, swipe.isOnFirstScreen) {
        if (swipe.isOnFirstScreen) list.scrollTo(0)
    }
    return swipe
}
