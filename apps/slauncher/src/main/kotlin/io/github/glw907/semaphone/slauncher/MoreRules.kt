package io.github.glw907.semaphone.slauncher

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.design.ListCutTop
import io.github.glw907.semaphone.design.ListRowHeight
import io.github.glw907.semaphone.design.ListTop

// The two screens change places by one number: how far up "More" has gone, from 0 on the first
// screen to 1 on More. Everything here follows from it. Each part of the way below was chosen in
// "Swiping up to More", in the first milestones' research.

private const val FIRST_SCREEN_GONE = 0.6f

/** The list starts to show here, and is solid by the second number. */
private const val LIST_STARTS = 0.05f
private const val LIST_SOLID = 0.45f

/** How much of the way "More" goes before letting go changes the screen. */
private const val FAR_ENOUGH = 0.25f

/** How far below its place on More the word is, of the [travel] between its two places. */
fun moreDrop(rise: Float, travel: Float): Float = travel * (1 - rise)

/** How solid the first screen is, without "More", which never fades. */
fun firstScreenAlpha(rise: Float): Float = (1 - rise / FIRST_SCREEN_GONE).coerceIn(0f, 1f)

fun listAlpha(rise: Float): Float =
    ((rise - LIST_STARTS) / (LIST_SOLID - LIST_STARTS)).coerceIn(0f, 1f)

/**
 * Whether the page rests on More when the finger lets go. A flick finishes in its direction.
 * Without one, the screen changes once "More" has gone a quarter of the way from where it began.
 *
 * @param fromMore whether the swipe began on More.
 * @param velocity how fast the finger was going, negative when it was going up.
 * @param flick the speed that counts as a flick, in the same unit.
 */
fun landsOnMore(fromMore: Boolean, rise: Float, velocity: Float, flick: Float): Boolean = when {
    velocity <= -flick -> true
    velocity >= flick -> false
    fromMore -> rise > 1 - FAR_ENOUGH
    else -> rise >= FAR_ENOUGH
}

/** A line of More's list is never lower than this, so that it can still be tapped. */
private val LeastRow = 48.dp

/** Where More's list starts, and how high each of its lines is. */
data class ListFit(val top: Dp, val row: Dp)

/**
 * Keeps a usual number of apps on one page, in a space [height] high. A short list looks as drawn.
 * A longer one closes up its lines, then starts higher too, and past that it scrolls.
 */
fun listFit(height: Dp, apps: Int): ListFit {
    val top = if ((height - ListTop) / apps < LeastRow) ListCutTop else ListTop
    // A whole number, so that rounding each line to pixels can't push the last one off the page.
    val row = ((height - top) / apps).value.toInt().dp
    return ListFit(top, row.coerceIn(LeastRow, ListRowHeight))
}
