package io.github.glw907.semaphone.design.reading

import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.design.frames.MoreArrow
import io.github.glw907.semaphone.design.movement
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filter

/**
 * Moves [scroll] to a place where nothing is cut off each time it stops anywhere else. A screen
 * reader, a cursor, and a change of height all stop it without a fling.
 *
 * @param distance how many pixels it is to the nearest such place, down when it is over 0.
 */
@Composable
internal fun SettleWhenStopped(scroll: ScrollableState, distance: () -> Int) {
    val currentDistance by rememberUpdatedState(distance)
    LaunchedEffect(scroll) {
        // A finger that takes hold cancels the move under way, and collectLatest outlives that.
        snapshotFlow { if (scroll.isScrollInProgress) 0 else currentDistance() }
            .filter { it != 0 }
            .collectLatest { scroll.animateScrollBy(it.toFloat(), movement(part = 1f)) }
    }
}

/**
 * Makes a place as high as it can be and still end with a whole entry, so that its foot cuts
 * nothing off when its top doesn't.
 *
 * @param entry the height of each entry in pixels, and [gap] the space between two of them.
 */
internal fun Modifier.wholeEntriesHigh(entry: Int, gap: Int = 0) = layout { measurable, limits ->
    val count = ((limits.maxHeight + gap) / (entry + gap)).coerceAtLeast(1)
    val height = (count * (entry + gap) - gap).coerceAtMost(limits.maxHeight)
    val content = measurable.measure(limits.copy(minHeight = height, maxHeight = height))
    // A place that is less than the least its parent takes would be put in the middle of it.
    layout(content.width, height.coerceAtLeast(limits.minHeight)) { content.place(0, 0) }
}

/**
 * The small arrows in the right margin, for each end of [scroll] that has more past it.
 *
 * @param under how far the lower one is under the place that scrolls.
 */
@Composable
internal fun BoxScope.MoreArrows(scroll: ScrollableState, under: Dp = 1.dp) {
    if (scroll.canScrollBackward) {
        MoreArrow(up = true, Modifier.align(Alignment.TopEnd).absoluteOffset(ArrowLeft, UpTop))
    }
    if (scroll.canScrollForward) {
        MoreArrow(
            up = false,
            Modifier.align(Alignment.BottomEnd).absoluteOffset(ArrowLeft, under + ArrowHeight)
        )
    }
}

/** From the right edge of the page, for an arrow whose right side is at 401. */
private val ArrowLeft = (-10).dp
private val UpTop = (-12).dp
internal val ArrowHeight = 8.dp
