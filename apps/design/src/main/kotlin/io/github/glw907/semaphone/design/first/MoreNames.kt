package io.github.glw907.semaphone.design.first

import androidx.compose.animation.rememberSplineBasedDecay
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.gestures.snapping.SnapLayoutInfoProvider
import androidx.compose.foundation.gestures.snapping.snapFlingBehavior
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.glw907.semaphone.design.PageMargin
import io.github.glw907.semaphone.design.Times
import io.github.glw907.semaphone.design.colors
import io.github.glw907.semaphone.design.frames.MoreArrow
import io.github.glw907.semaphone.design.frames.serif
import io.github.glw907.semaphone.design.frames.tappable
import io.github.glw907.semaphone.design.movement
import io.github.glw907.semaphone.design.pressTint
import io.github.glw907.semaphone.design.reading.SettleWhenStopped
import kotlin.math.abs

/**
 * The names on More, up from the foot of the page. They close up so that twelve fit, and more than
 * that scroll by whole names.
 */
@Composable
internal fun MoreNames(
    apps: List<AppName>,
    swipe: MoreSwipe,
    onOpen: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val step = stepFor(apps.size)
    val shown = apps.size.coerceAtMost(MOST_NAMES)
    val highest = LowBaseline - step * (shown - 1)
    val baseline = baselineIn(step)
    val density = LocalDensity.current
    val tops = remember(apps.size, step, density) {
        entryTops(apps.size, with(density) { step.toPx() })
    }
    // A name is at the top at each stop, down to the one that shows the last name.
    val stops = remember(tops, shown) { tops.take(apps.size - shown + 1) }
    val list = swipe.list

    fun nearest() = nearestStop(stops, list.value) - list.value
    SettleWhenStopped(list, ::nearest)
    val scrolls = apps.size > MOST_NAMES
    Box(modifier.fillMaxSize()) {
        Entries(
            tops,
            Modifier
                .offset(y = highest - baseline)
                .fillMaxWidth()
                .height(with(density) { tops[shown].toDp() })
                .verticalScroll(list, swipe.listScrolls, settling(list, stops))
        ) {
            apps.forEachIndexed { index, app ->
                MoreName(
                    app,
                    baseline,
                    roomForArrow = scrolls,
                    onTap = { onOpen(app.id) },
                    Modifier.fading {
                        // At rest nothing here reads the scroll, so a moving list draws no name.
                        if (swipe.rise == 1f) {
                            1f
                        } else {
                            val down = with(density) { (tops[index] - list.value).toDp() }
                            moreAlpha(swipe.rise, highest + down)
                        }
                    }
                )
            }
        }
        EndArrows(list, highest, swipe)
    }
}

/** Lays each entry out at its place in [tops], so that the rounding of a step never adds up. */
@Composable
private fun Entries(
    tops: List<Int>,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Layout(content, modifier) { measurables, limits ->
        val entries =
            measurables.mapIndexed { index, entry ->
                entry.measure(Constraints.fixed(limits.maxWidth, tops[index + 1] - tops[index]))
            }
        layout(limits.maxWidth, tops.last()) {
            entries.forEachIndexed { index, entry -> entry.place(0, tops[index]) }
        }
    }
}

@Composable
private fun MoreName(
    app: AppName,
    baseline: Dp,
    roomForArrow: Boolean,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val room = if (roomForArrow) ArrowWidth + ArrowGap else 0.dp
    Box(
        modifier
            .tappable(colors.pressTint, onTap, action = "open")
            .padding(start = PageMargin, end = PageMargin + room)
    ) {
        CutWords(app.name, MoreNameStyle, Modifier.standingOn(baseline))
    }
}

/** The small arrows at the right margin, beside the first and last names that show. */
@Composable
private fun BoxScope.EndArrows(list: ScrollState, highest: Dp, swipe: MoreSwipe) {
    @Composable
    fun EndArrow(up: Boolean, baseline: Dp) = MoreArrow(
        up,
        Modifier
            .align(Alignment.TopEnd)
            .offset(-PageMargin, baseline - ArrowRise)
            .fading { moreAlpha(swipe.rise, baseline) }
    )
    if (list.canScrollBackward) EndArrow(up = true, highest)
    if (list.canScrollForward) EndArrow(up = false, LowBaseline)
}

/** A fling that runs as far as any other, then goes on to where a name is at the top. */
@Composable
private fun settling(list: ScrollState, stops: List<Int>): FlingBehavior {
    val decay = rememberSplineBasedDecay<Float>()
    val flick = with(LocalDensity.current) { Times.Flick.toPx() }
    return remember(list, stops, decay, flick) {
        val places =
            object : SnapLayoutInfoProvider {
                override fun calculateSnapOffset(velocity: Float): Float {
                    val at = list.value
                    val stop =
                        when {
                            velocity > flick -> stops.firstOrNull { it >= at } ?: stops.last()
                            velocity < -flick -> stops.last { it <= at }
                            else -> nearestStop(stops, at)
                        }
                    return (stop - at).toFloat()
                }
            }
        snapFlingBehavior(places, decay, movement(part = 1f))
    }
}

internal fun nearestStop(stops: List<Int>, at: Int) = stops.minBy { abs(it - at) }

/** From the top of a line this high to the baseline of a name in the middle of it. */
private fun baselineIn(step: Dp) = step / 2 + 14.7.dp

private val MoreNameStyle = serif(34.sp, 51.sp)
private val ArrowWidth = 14.dp
private val ArrowGap = 16.dp

/** How far the top of an arrow is above the baseline of the name beside it. */
private val ArrowRise = 13.dp
