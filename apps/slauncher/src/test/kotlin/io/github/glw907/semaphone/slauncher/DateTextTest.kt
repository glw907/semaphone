package io.github.glw907.semaphone.slauncher

import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

class DateTextTest {
    @Test
    fun theDateHasNoYear() {
        assertEquals("December 30", dateText(LocalDateTime.of(2026, 12, 30, 14, 29)))
    }

    @Test
    fun theDayStartsWithMorningAtMidnight() {
        assertEquals("Wednesday morning", dayAt(0, 0))
    }

    @Test
    fun morningEndsAtNoon() {
        assertEquals("Wednesday morning", dayAt(11, 59))
        assertEquals("Wednesday afternoon", dayAt(12, 0))
    }

    @Test
    fun afternoonEndsAtFive() {
        assertEquals("Wednesday afternoon", dayAt(16, 59))
        assertEquals("Wednesday evening", dayAt(17, 0))
    }

    @Test
    fun eveningEndsAtNine() {
        assertEquals("Wednesday evening", dayAt(20, 59))
        assertEquals("Wednesday night", dayAt(21, 0))
    }

    @Test
    fun nightLastsUntilMidnight() {
        assertEquals("Wednesday night", dayAt(23, 59))
    }

    private fun dayAt(hour: Int, minute: Int) =
        dayText(LocalDateTime.of(2026, 12, 30, hour, minute))
}
