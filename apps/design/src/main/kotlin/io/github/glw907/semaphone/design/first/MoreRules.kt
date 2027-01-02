package io.github.glw907.semaphone.design.first

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtMost
import androidx.compose.ui.unit.dp

// The places of both screens, from the design rules' "The first screen and More". Each is a
// baseline, from the top of the display.

/** "More" on the first screen, and the last name on More. */
internal val LowBaseline = 841.dp

/** "More" as the title of its page. */
internal val TitleBaseline = 85.dp

/** From one name to the next. */
internal val NameStep = 72.dp

/** How far the word "More" goes between the two screens. */
internal val Climb = LowBaseline - TitleBaseline

/** As many names as More shows at once. */
internal const val MOST_NAMES = 12

/** The highest that the first of More's names can stand, which is where eleven and twelve do. */
private val HighestName = 193.dp

/** From one name to the next on More, when it has [count] of them. */
internal fun stepFor(count: Int): Dp {
    val gaps = count.coerceAtMost(MOST_NAMES) - 1
    return if (gaps < 1) NameStep else ((LowBaseline - HighestName) / gaps).coerceAtMost(NameStep)
}

/** The baseline of the word "More" when it is [rise] of its way up. */
internal fun wordBaseline(rise: Float) = LowBaseline - Climb * rise

/** How much shows of a part of the first screen on [baseline]. It goes as the word passes it. */
internal fun firstScreenAlpha(rise: Float, baseline: Dp): Float =
    ((wordBaseline(rise) - 32.dp - baseline) / FadeWay).coerceIn(0f, 1f)

/** How much shows of the small line, which starts beside the word and goes first. */
internal fun smallLineAlpha(rise: Float): Float = (1f - Climb * rise / FadeWay).coerceIn(0f, 1f)

/** How much shows of a name on More at [baseline]. It comes once the word is above it. */
internal fun moreAlpha(rise: Float, baseline: Dp): Float =
    ((baseline - 37.dp - wordBaseline(rise)) / FadeWay).coerceIn(0f, 1f)

/** How much is drawn of the line under "More", from its left end. */
internal fun underlinePart(rise: Float): Float =
    ((TitleBaseline + 70.dp - wordBaseline(rise)) / 70.dp).coerceIn(0f, 1f)

/** How far the word goes while one part fades. */
private val FadeWay = 36.dp

/**
 * Whether a page let go of at [rise] goes to More. A flick goes the finger's way from anywhere. A
 * slower finger has to have gone a quarter of the way.
 *
 * @param velocity in pixels a second, below zero when the finger goes up.
 * @param flick the speed that counts as a flick.
 */
internal fun landsOnMore(fromMore: Boolean, rise: Float, velocity: Float, flick: Float) = when {
    velocity < -flick -> true
    velocity > flick -> false
    fromMore -> rise > 0.75f
    else -> rise >= 0.25f
}

/** Where each of [count] entries starts, and where the last ends, for a [step] in pixels. */
internal fun entryTops(count: Int, step: Float) = List(count + 1) { Math.round(it * step) }

/**
 * Where a list of entries at [tops] comes to rest when [shown] of them fit: with an entry at the
 * top, down to where the last one shows.
 */
internal fun stopsFor(tops: List<Int>, shown: Int): List<Int> {
    // Each top is rounded alone, so the last entry to reach the top can be a pixel away from where
    // the list ends. A list can't go past its end, and would never come to rest there.
    val end = tops.last() - tops[shown]
    return tops.take(tops.size - shown - 1) + end
}
