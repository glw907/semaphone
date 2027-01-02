package io.github.glw907.semaphone.design.first

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

private const val FLICK = 100f

class MoreRulesTest {
    @Test
    fun aShortListIsNotSpreadOut() {
        for (count in 0..10) assertEquals("$count names", 72f, stepFor(count).value, 0.001f)
    }

    @Test
    fun elevenAndTwelveNamesCloseUpAndMoreKeepThatStep() {
        assertEquals(64.8f, stepFor(11).value, 0.01f)
        for (count in listOf(12, 13, 30)) assertEquals(58.91f, stepFor(count).value, 0.01f)
    }

    @Test
    fun aNameIsNeverTooLowToTap() = assertTrue((0..60).all { stepFor(it) >= 48.dp })

    @Test
    fun theWordGoesStraightUpBetweenItsTwoPlaces() {
        assertEquals(841.dp, wordBaseline(0f))
        assertEquals(463.dp, wordBaseline(0.5f))
        assertEquals(85.dp, wordBaseline(1f))
    }

    @Test
    fun eachPartOfTheFirstScreenGoesAsTheWordComesNear() {
        // Camera starts to fade with the word 68 under it, and is gone with the word at 32.
        assertEquals(1f, firstScreenAlpha(riseTo(837f), 769.dp), 0.01f)
        assertEquals(0.5f, firstScreenAlpha(riseTo(819f), 769.dp), 0.01f)
        assertEquals(0f, firstScreenAlpha(riseTo(801f), 769.dp), 0.01f)
        assertEquals(1f, firstScreenAlpha(riseTo(801f), 211.dp))
        assertEquals(0f, firstScreenAlpha(1f, 211.dp))
    }

    @Test
    fun theSmallLineGoesFirst() {
        assertEquals(1f, smallLineAlpha(0f))
        assertEquals(0.5f, smallLineAlpha(riseTo(823f)), 0.01f)
        assertEquals(0f, smallLineAlpha(riseTo(804f)))
    }

    @Test
    fun eachNameOnMoreComesOnceTheWordIsAboveIt() {
        assertEquals(0f, moreAlpha(0f, 841.dp))
        assertEquals(0f, moreAlpha(riseTo(804f), 841.dp), 0.01f)
        assertEquals(0.5f, moreAlpha(riseTo(786f), 841.dp), 0.01f)
        assertEquals(1f, moreAlpha(riseTo(768f), 841.dp), 0.01f)
        assertEquals(0f, moreAlpha(riseTo(768f), 193.dp))
        assertEquals(1f, moreAlpha(1f, 193.dp))
    }

    @Test
    fun theLineIsDrawnOverTheLast70() {
        assertEquals(0f, underlinePart(0f))
        assertEquals(0f, underlinePart(riseTo(155f)), 0.01f)
        assertEquals(0.5f, underlinePart(riseTo(120f)), 0.01f)
        assertEquals(1f, underlinePart(1f))
    }

    @Test
    fun aSlowReleaseOpensMoreFromAQuarterOfTheWay() {
        assertFalse(lands(fromMore = false, rise = 0.24f))
        assertTrue(lands(fromMore = false, rise = 0.25f))
    }

    @Test
    fun aSlowReleaseLeavesMoreFromAQuarterOfTheWayDown() {
        assertTrue(lands(fromMore = true, rise = 0.76f))
        assertFalse(lands(fromMore = true, rise = 0.75f))
    }

    @Test
    fun aFlickFinishesInItsDirectionFromAnywhere() {
        assertTrue(lands(fromMore = false, rise = 0.01f, velocity = -FLICK - 1))
        assertFalse(lands(fromMore = false, rise = 0.9f, velocity = FLICK + 1))
        assertFalse(lands(fromMore = true, rise = 0.99f, velocity = FLICK + 1))
        assertTrue(lands(fromMore = true, rise = 0.1f, velocity = -FLICK - 1))
    }

    @Test
    fun aReleaseAtTheSpeedOfAFlickIsStillSlow() {
        assertFalse(lands(fromMore = false, rise = 0.1f, velocity = -FLICK))
        assertTrue(lands(fromMore = false, rise = 0.9f, velocity = FLICK))
    }

    @Test
    fun entriesStartWhereTheirStepSaysHoweverManyComeBefore() {
        // Rounding each step of 154.636 pixels alone would put the last entry 5 pixels lower.
        val tops = entryTops(count = 15, step = 154.636f)
        assertEquals(16, tops.size)
        assertEquals(listOf(0, 155, 309), tops.take(3))
        assertEquals(2165, tops[14])
    }

    @Test
    fun aLongListsLastStopIsWhereItEnds() {
        // At 13 names the second top is 155, and the list ends at 2010 - 1856.
        val thirteen = entryTops(count = 13, step = 154.636f)
        assertEquals(listOf(0, 154), stopsFor(thirteen, shown = 12))
        for (count in 13..40) {
            val tops = entryTops(count, step = 154.636f)
            val stops = stopsFor(tops, shown = 12)
            assertEquals(count - 11, stops.size)
            assertEquals(tops.last() - tops[12], stops.last())
            assertEquals(stops.sorted(), stops)
        }
    }

    @Test
    fun aListThatFitsHasOneStop() {
        assertEquals(listOf(0), stopsFor(entryTops(count = 12, step = 154.636f), shown = 12))
        assertEquals(listOf(0), stopsFor(entryTops(count = 0, step = 154.636f), shown = 0))
    }

    @Test
    fun theNearestStopIsTheOneARestingListGoesTo() {
        val stops = listOf(0, 155, 309)
        assertEquals(0, nearestStop(stops, 70))
        assertEquals(155, nearestStop(stops, 90))
        assertEquals(309, nearestStop(stops, 400))
    }

    private fun lands(fromMore: Boolean, rise: Float, velocity: Float = 0f) =
        landsOnMore(fromMore, rise, velocity, FLICK)

    /** How far up the word is when it stands on [baseline]. */
    private fun riseTo(baseline: Float) = (841 - baseline) / 756
}
