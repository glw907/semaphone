package io.github.glw907.semaphone.slauncher

import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Test

class TimeTextTest {
    @Test
    fun anAfternoonHourIsOnTheTwelveHourClockWithNoPm() = assertText("2:29", LocalTime.of(14, 29))

    @Test
    fun aMorningHourHasNoAmAndNoLeadingZero() = assertText("9:40", LocalTime.of(9, 40))

    @Test
    fun minutesKeepTheirLeadingZero() = assertText("9:05", LocalTime.of(21, 5))

    @Test
    fun midnightIsTwelveAndNotZero() = assertText("12:00", LocalTime.MIDNIGHT)

    @Test
    fun noonIsTwelve() = assertText("12:00", LocalTime.NOON)

    @Test
    fun secondsAreDroppedAndNotRounded() = assertText("11:59", LocalTime.of(23, 59, 59))

    @Test
    fun aTimeWrittenOutSaysWhichHalfOfTheDayItIs() {
        assertEquals("7:00 AM", fullTimeText(LocalTime.of(7, 0)))
        assertEquals("2:29 PM", fullTimeText(LocalTime.of(14, 29)))
        assertEquals("12:00 AM", fullTimeText(LocalTime.MIDNIGHT))
        assertEquals("12:00 PM", fullTimeText(LocalTime.NOON))
    }

    private fun assertText(expected: String, time: LocalTime) =
        assertEquals(expected, timeText(time))
}
