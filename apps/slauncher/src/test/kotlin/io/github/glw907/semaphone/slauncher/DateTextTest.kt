package io.github.glw907.semaphone.slauncher

import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

class DateTextTest {
    @Test
    fun theDateIsTwoLines() {
        assertEquals("Wednesday afternoon\nDecember 30", dateAt(14, 29))
    }

    @Test
    fun theDayStartsWithMorningAtMidnight() {
        assertEquals("Wednesday morning\nDecember 30", dateAt(0, 0))
    }

    @Test
    fun morningEndsAtNoon() {
        assertEquals("Wednesday morning\nDecember 30", dateAt(11, 59))
        assertEquals("Wednesday afternoon\nDecember 30", dateAt(12, 0))
    }

    @Test
    fun afternoonEndsAtFive() {
        assertEquals("Wednesday afternoon\nDecember 30", dateAt(16, 59))
        assertEquals("Wednesday evening\nDecember 30", dateAt(17, 0))
    }

    @Test
    fun eveningEndsAtNine() {
        assertEquals("Wednesday evening\nDecember 30", dateAt(20, 59))
        assertEquals("Wednesday night\nDecember 30", dateAt(21, 0))
    }

    @Test
    fun nightLastsUntilMidnight() {
        assertEquals("Wednesday night\nDecember 30", dateAt(23, 59))
    }

    private fun dateAt(hour: Int, minute: Int) =
        dateText(LocalDateTime.of(2026, 12, 30, hour, minute))
}
