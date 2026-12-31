package io.github.glw907.semaphone.slauncher

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

private const val FLICK = 100f

class MoreRulesTest {
    @Test
    fun moreTravelsStraightUpBetweenItsTwoPlaces() {
        assertEquals(745f, moreDrop(rise = 0f, travel = 745f))
        assertEquals(372.5f, moreDrop(rise = 0.5f, travel = 745f))
        assertEquals(0f, moreDrop(rise = 1f, travel = 745f))
    }

    @Test
    fun theFirstScreenFadesFromTheStartAndIsGoneBySixTenths() {
        assertEquals(1f, firstScreenAlpha(0f))
        assertEquals(0.5f, firstScreenAlpha(0.3f), 0.001f)
        assertTrue(firstScreenAlpha(0.59f) > 0f)
        assertEquals(0f, firstScreenAlpha(0.6f))
        assertEquals(0f, firstScreenAlpha(1f))
    }

    @Test
    fun theListFadesInFromATwentiethToFortyFiveHundredths() {
        assertEquals(0f, listAlpha(0f))
        assertEquals(0f, listAlpha(0.05f))
        assertTrue(listAlpha(0.06f) > 0f)
        assertEquals(0.5f, listAlpha(0.25f), 0.001f)
        assertTrue(listAlpha(0.44f) < 1f)
        assertEquals(1f, listAlpha(0.45f), 0.001f)
        assertEquals(1f, listAlpha(1f))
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
        assertTrue(lands(fromMore = false, rise = 0.01f, velocity = -FLICK))
        assertFalse(lands(fromMore = false, rise = 0.9f, velocity = FLICK))
        assertFalse(lands(fromMore = true, rise = 0.99f, velocity = FLICK))
        assertTrue(lands(fromMore = true, rise = 0.1f, velocity = -FLICK))
    }

    @Test
    fun aReleaseJustShortOfAFlickIsSlow() {
        assertFalse(lands(fromMore = false, rise = 0.1f, velocity = -FLICK + 1))
        assertTrue(lands(fromMore = false, rise = 0.9f, velocity = FLICK - 1))
    }

    private fun lands(fromMore: Boolean, rise: Float, velocity: Float = 0f) =
        landsOnMore(fromMore, rise, velocity, FLICK)
}
