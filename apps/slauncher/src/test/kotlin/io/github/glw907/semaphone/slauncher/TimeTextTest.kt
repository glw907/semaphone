package io.github.glw907.semaphone.slauncher

import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Test

class TimeTextTest {
    @Test fun `an afternoon hour is on the 12-hour clock, with no PM`() =
        assertText("2:29", LocalTime.of(14, 29))

    @Test fun `a morning hour has no AM and no leading zero`() = assertText(
        "9:40",
        LocalTime.of(9, 40)
    )

    @Test fun `minutes keep their leading zero`() = assertText("9:05", LocalTime.of(21, 5))

    @Test fun `midnight is 12, not 0`() = assertText("12:00", LocalTime.MIDNIGHT)

    @Test fun `noon is 12`() = assertText("12:00", LocalTime.NOON)

    @Test fun `seconds are dropped, not rounded`() = assertText("11:59", LocalTime.of(23, 59, 59))

    private fun assertText(expected: String, time: LocalTime) =
        assertEquals(expected, timeText(time))
}
