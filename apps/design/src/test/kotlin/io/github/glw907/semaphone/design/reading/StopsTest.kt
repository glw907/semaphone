package io.github.glw907.semaphone.design.reading

import org.junit.Assert.assertEquals
import org.junit.Test

class StopsTest {
    private fun lines(vararg heights: Int) = buildList<LinePlace> {
        for (height in heights) {
            val top = lastOrNull()?.foot ?: 0
            add(LinePlace(top, top + height))
        }
    }

    @Test
    fun textThatFitsStaysWhereItIs() {
        assertEquals(listOf(0), stops(emptyList(), height = 30))
        assertEquals(listOf(0), stops(lines(10, 10, 10), height = 30))
    }

    @Test
    fun longTextStopsAtEachLineUntilItsEndShows() {
        assertEquals(listOf(0, 10), stops(lines(10, 10, 10), height = 29))
        assertEquals(listOf(0, 10, 20), stops(lines(10, 10, 10, 10, 10), height = 30))
    }

    @Test
    fun anEndTallerThanThePlaceCanStillBeReached() {
        assertEquals(listOf(0, 10, 40), stops(lines(10, 60), height = 30))
    }

    @Test
    fun aGridGoesToTheNearestRow() {
        assertEquals(0, toNearestRow(past = 0, pitch = 138))
        assertEquals(-68, toNearestRow(past = 68, pitch = 138))
        assertEquals(69, toNearestRow(past = 69, pitch = 138))
        assertEquals(1, toNearestRow(past = 137, pitch = 138))
    }
}
