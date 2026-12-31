package io.github.glw907.semaphone.slauncher

import io.github.glw907.semaphone.design.EndFades
import io.github.glw907.semaphone.design.endFades
import io.github.glw907.semaphone.design.moveTime
import org.junit.Assert.assertEquals
import org.junit.Test

/** How the list fades and how long the page takes, which `design` decides for every page. */
class MoreLookTest {
    @Test
    fun aListThatFitsHasNoFade() =
        assertEquals(EndFades(top = 0f, bottom = 0f), fades(0, furthest = 0))

    @Test
    fun anEndFadesOnlyWhenNamesLiePastIt() {
        assertEquals(EndFades(top = 0f, bottom = 56f), fades(0, furthest = 200))
        assertEquals(EndFades(top = 56f, bottom = 56f), fades(100, furthest = 200))
        assertEquals(EndFades(top = 56f, bottom = 0f), fades(200, furthest = 200))
    }

    @Test
    fun aFadeGrowsWithWhatLiesPastItsEnd() =
        assertEquals(EndFades(top = 10f, bottom = 56f), fades(10, furthest = 200))

    @Test
    fun aMovementTakesLessForAPartAndNeverTooLittle() {
        assertEquals(300, moveTime(1f))
        assertEquals(150, moveTime(0.5f))
        assertEquals(120, moveTime(0.4f))
        assertEquals(120, moveTime(0.01f))
    }

    private fun fades(scrolled: Int, furthest: Int) = endFades(scrolled, furthest, longest = 56f)
}
