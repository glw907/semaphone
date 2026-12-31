package io.github.glw907.semaphone.slauncher

import androidx.compose.animation.core.animate
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.ScrollScope
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.gestures.snapTo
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.design.movement
import kotlin.math.abs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/** Compose's own speed for a flick, per second. */
private val FlickSpeed = 125.dp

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
            val travel = page.anchors.positionOf(false)
            // Neither is known until the page has been measured.
            if (page.offset.isNaN() || travel.isNaN()) return if (page.currentValue) 1f else 0f
            return 1 - page.offset / travel
        }

    /** Whether the page rests on More, and not on its way there. */
    val isOnMore by derivedStateOf { rise == 1f }

    /** Whether the page rests on the first screen. */
    val isOnFirstScreen by derivedStateOf { rise == 0f }

    /** A finger on the list is moving it, or moving the page by it. */
    private var listIsHeld by mutableStateOf(false)
    private var heldFromTop = false

    /** The list leaves the finger to the page while the page is on its way. */
    val listScrolls by derivedStateOf { isOnMore || listIsHeld }

    /** Moves to More or to the first screen, from wherever the page is. */
    fun moveTo(more: Boolean) {
        scope.launch {
            page.anchoredDrag(more) { places, target ->
                slide(page.offset, places.positionOf(target)) { dragTo(it) }
            }
        }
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

    /** Lets a finger move the page, and the page follow the list. */
    val gestures: Modifier
        get() =
            Modifier.nestedScroll(followList).anchoredDraggable(
                page,
                Orientation.Vertical,
                // A page on its way stops under the finger, and a name on it can't be tapped.
                startDragImmediately = !isOnMore && !isOnFirstScreen,
                flingBehavior = release
            )

    private fun landing(velocity: Float) =
        landsOnMore(fromMore = page.settledValue, rise, velocity, flick)

    private suspend fun slide(from: Float, to: Float, onMove: (Float) -> Unit) {
        val part = abs(to - from) / page.anchors.positionOf(false)
        // With animations off in Android, this goes to its end at once.
        animate(from, to, animationSpec = movement(part)) { value, _ -> onMove(value) }
    }

    private val release =
        object : FlingBehavior {
            override suspend fun ScrollScope.performFling(initialVelocity: Float): Float {
                val end = page.anchors.positionOf(landing(initialVelocity))
                slide(page.offset, end) { scrollBy(it - page.offset) }
                return 0f
            }
        }

    internal val followList =
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source != NestedScrollSource.UserInput) return Offset.Zero
                if (!listIsHeld) {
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
                val movesPage =
                    source == NestedScrollSource.UserInput && heldFromTop && available.y > 0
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
fun rememberMoreSwipe(list: ScrollState): MoreSwipe {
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
