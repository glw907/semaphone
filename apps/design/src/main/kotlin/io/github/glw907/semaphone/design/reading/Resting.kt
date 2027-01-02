package io.github.glw907.semaphone.design.reading

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.rememberSplineBasedDecay
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.snapping.SnapLayoutInfoProvider
import androidx.compose.foundation.gestures.snapping.snapFlingBehavior
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.design.Times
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
 * Where something that scrolls can stop with nothing cut off. Each answer is how many pixels it is
 * to such a place, as [ScrollableState] counts them.
 */
internal interface Stops {
    /** The nearest place, either way. */
    fun toNearest(): Int

    /** The nearest place on from here, or 0. */
    fun toNext(): Int

    /** The nearest place back from here, 0 or less. */
    fun toLast(): Int
}

/** A fling that runs as far as any other, then goes on to the next of the [stops]. */
@Composable
internal fun settling(stops: Stops) = with(LocalDensity.current) {
    val decay = rememberSplineBasedDecay<Float>()
    val flick = Times.Flick.toPx()
    remember(stops, decay, flick) {
        snapFlingBehavior(
            object : SnapLayoutInfoProvider {
                override fun calculateSnapOffset(velocity: Float) = when {
                    velocity > flick -> stops.toNext()
                    velocity < -flick -> stops.toLast()
                    else -> stops.toNearest()
                }.toFloat()
            },
            decay,
            movement(part = 1f)
        )
    }
}

/**
 * How far what isn't whole is faded out, from 0 while the page moves to 1 once it is at rest.
 */
@Composable
internal fun hidingAtRest(isMoving: Boolean): State<Float> =
    animateFloatAsState(if (isMoving) 0f else 1f, tween(Times.FADE))

/** Keeps a finger off something that is faded out. */
internal fun Modifier.untappableWhen(isHidden: () -> Boolean) = graphicsLayer {
    clip = isHidden()
    shape = NoShape
}

/** Clips a layer to nothing. Nothing outside a layer's shape can be tapped. */
internal object NoShape : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density) =
        Outline.Rectangle(Rect.Zero)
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
internal fun BoxScope.MoreArrows(scroll: ScrollableState, under: Dp = 1.dp) =
    MoreArrows(up = scroll.canScrollBackward, down = scroll.canScrollForward, under = under)

/**
 * The small arrows for a place that is asked itself whether it has more, [up] or [down]. A list
 * that is laid out from its foot scrolls forward to go up.
 *
 * @param over how far the top of the upper one is over the place that scrolls.
 */
@Composable
internal fun BoxScope.MoreArrows(up: Boolean, down: Boolean, over: Dp = 12.dp, under: Dp = 1.dp) {
    if (up) MoreArrow(up = true, Modifier.align(Alignment.TopEnd).absoluteOffset(ArrowLeft, -over))
    if (down) {
        MoreArrow(
            up = false,
            Modifier.align(Alignment.BottomEnd).absoluteOffset(ArrowLeft, under + ArrowHeight)
        )
    }
}

/** From the right edge of the page, for an arrow whose right side is at 401. */
private val ArrowLeft = (-10).dp
internal val ArrowHeight = 8.dp
