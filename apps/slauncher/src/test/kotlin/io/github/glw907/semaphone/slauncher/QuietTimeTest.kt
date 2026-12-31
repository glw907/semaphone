package io.github.glw907.semaphone.slauncher

import io.github.glw907.semaphone.phone.QuietChoice.HOUR
import io.github.glw907.semaphone.phone.QuietChoice.MORNING
import java.time.Instant
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** New York's clocks go forward on March 14, 2027 and back on November 7. */
class QuietTimeTest {
    @Test
    fun anHourIsSixtyMinutesToTheSecond() = assertEquals(
        at("2026-12-31T15:30:20"),
        quietEnd(newYork("2026-12-31T14:30:20.900"), HOUR)
    )

    @Test
    fun morningIsLaterTodayUntilTheClockReadsSeven() {
        assertEquals(at("2026-12-31T07:00"), quietEnd(newYork("2026-12-31T00:00"), MORNING))
        assertEquals(at("2026-12-31T07:00"), quietEnd(newYork("2026-12-31T06:59"), MORNING))
    }

    @Test
    fun morningIsTomorrowFromSevenOn() {
        assertEquals(at("2027-01-01T07:00"), quietEnd(newYork("2026-12-31T07:00"), MORNING))
        assertEquals(at("2027-01-01T07:00"), quietEnd(newYork("2026-12-31T23:59"), MORNING))
    }

    @Test
    fun morningCanStartAtAnotherHour() {
        val half = LocalTime.of(5, 30)

        assertEquals(at("2026-12-31T05:30"), quietEnd(newYork("2026-12-31T05:29"), MORNING, half))
        assertEquals(at("2027-01-01T05:30"), quietEnd(newYork("2026-12-31T06:59"), MORNING, half))
    }

    @Test
    fun morningIsTheHourOnTheClockThoughTheClocksChangeInTheNight() {
        val forward = newYork("2027-03-13T23:00")
        assertEquals(forward.toInstant().plusSeconds(7 * 3600), quietEnd(forward, MORNING))

        val back = newYork("2027-11-06T23:00")
        assertEquals(back.toInstant().plusSeconds(9 * 3600), quietEnd(back, MORNING))
    }

    @Test
    fun anHourIsSixtyMinutesThoughTheClocksChangeInIt() {
        assertEquals(at("2027-03-14T03:30"), quietEnd(newYork("2027-03-14T01:30"), HOUR))

        val back = newYork("2027-11-07T01:30")
        assertEquals(back.toInstant().plusSeconds(3600), quietEnd(back, HOUR))
    }

    @Test
    fun aChangeOfZoneDoesNotMoveTheEnd() {
        val end = quietEnd(newYork("2026-12-31T23:00"), MORNING)
        val inDenver = ZoneId.of("America/Denver")

        assertFalse(quietIsOver(moment("2027-01-01T04:59", inDenver), end))
        assertTrue(quietIsOver(moment("2027-01-01T05:00", inDenver), end))
    }

    @Test
    fun aClockSetForwardPastTheEndIsOverAndOneSetBackIsNot() {
        val end = quietEnd(newYork("2026-12-31T14:00"), HOUR)

        assertTrue(quietIsOver(at("2026-12-31T18:00"), end))
        assertFalse(quietIsOver(at("2026-12-31T13:00"), end))
    }

    @Test
    fun itIsOverAtItsEndAndNotASecondBefore() {
        val end = at("2026-12-31T07:00")

        assertFalse(quietIsOver(end.minusSeconds(1), end))
        assertTrue(quietIsOver(end, end))
    }

    private fun newYork(text: String): ZonedDateTime = ZonedDateTime.of(
        LocalDateTime.parse(text),
        ZoneId.of("America/New_York")
    )

    private fun at(text: String): Instant = newYork(text).toInstant()

    private fun moment(text: String, zone: ZoneId): Instant = LocalDateTime
        .parse(text)
        .atZone(zone)
        .toInstant()
}
