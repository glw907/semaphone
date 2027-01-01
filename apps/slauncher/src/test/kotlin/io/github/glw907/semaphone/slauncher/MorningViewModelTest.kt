package io.github.glw907.semaphone.slauncher

import io.github.glw907.semaphone.phone.QuietChoice
import io.github.glw907.semaphone.phone.QuietState
import io.github.glw907.semaphone.phone.TestMorningStart
import io.github.glw907.semaphone.phone.TestQuiet
import java.time.Instant
import java.time.InstantSource
import java.time.LocalTime
import java.time.ZoneId
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/** New York is five hours behind the times that end in Z. */
class MorningViewModelTest {
    @get:Rule
    val mainThread = MainThread()

    /** 6:15 in the morning in New York. */
    private var now = Instant.parse("2026-12-31T11:15:00Z")
    private var zone = ZoneId.of("America/New_York")
    private val seven = Instant.parse("2026-12-31T12:00:00Z")
    private val morning = TestMorningStart()
    private val quiet = TestQuiet(quietParts)
    private val viewModel by lazy { MorningViewModel(morning, quiet, { now }, { zone }) }

    @Before
    fun quietIsOnUntilMorning() = quiet.turnOn(QuietChoice.MORNING, seven)

    @Test
    fun thePageIsEmptyUntilTheHourHasBeenRead() = assertNull(viewModel.chosen.value)

    @Test
    fun theChosenLineFollowsATap() = runTest {
        watch(viewModel.chosen)
        assertEquals(LocalTime.of(7, 0), viewModel.chosen.value)

        viewModel.choose(LocalTime.of(8, 0))
        assertEquals(LocalTime.of(8, 0), viewModel.chosen.value)
    }

    @Test
    fun aLaterHourMovesTheEndAndItsAlarm() {
        viewModel.choose(LocalTime.of(8, 0))

        assertQuietUntil(Instant.parse("2026-12-31T13:00:00Z"))
    }

    @Test
    fun anEarlierHourStillAheadMovesTheEndAndItsAlarm() {
        viewModel.choose(LocalTime.of(6, 30))

        assertQuietUntil(Instant.parse("2026-12-31T11:30:00Z"))
    }

    @Test
    fun anHourAlreadyPastEndsQuietAndDoesNotWaitForTomorrow() {
        viewModel.choose(LocalTime.of(6, 0))

        assertOff()
        assertEquals(LocalTime.of(6, 0), morning.hour.value)
    }

    @Test
    fun anHourThatIsNowEndsQuiet() {
        now = Instant.parse("2026-12-31T11:30:00Z")
        viewModel.choose(LocalTime.of(6, 30))

        assertOff()
    }

    @Test
    fun theEndStaysOnTomorrowsDateTheEveningBefore() {
        // 11:00 at night on December 30.
        now = Instant.parse("2026-12-31T04:00:00Z")
        viewModel.choose(LocalTime.of(5, 0))

        assertQuietUntil(Instant.parse("2026-12-31T10:00:00Z"))
    }

    @Test
    fun aQuietPastItsEndIsNotBroughtBackByALaterHour() {
        now = seven.plusSeconds(30)
        viewModel.choose(LocalTime.of(8, 0))

        assertOff()
    }

    @Test
    fun aTapOnTheChosenHourDoesNotMoveTheEndInAnotherTimeZone() {
        // It is 11:15 there, so 7:00 on this date has passed.
        zone = ZoneId.of("Europe/London")
        viewModel.choose(LocalTime.of(7, 0))

        assertQuietUntil(seven)
    }

    @Test
    fun forAnHourKeepsItsEnd() {
        val end = now.plusSeconds(3600)
        quiet.turnOn(QuietChoice.HOUR, end)
        viewModel.choose(LocalTime.of(5, 0))

        assertEquals(QuietState.On(QuietChoice.HOUR, end), quiet.state.value)
        assertEquals(end, quiet.alarm)
        assertEquals(LocalTime.of(5, 0), morning.hour.value)
    }

    @Test
    fun withQuietOffOnlyTheHourIsSaved() {
        quiet.turnOff()
        viewModel.choose(LocalTime.of(8, 0))

        assertOff()
        assertEquals(LocalTime.of(8, 0), morning.hour.value)
    }

    private fun assertQuietUntil(end: Instant) {
        assertEquals(QuietState.On(QuietChoice.MORNING, end), quiet.state.value)
        assertEquals(end, quiet.alarm)
    }

    private fun assertOff() {
        assertEquals(QuietState.Off, quiet.state.value)
        assertNull(quiet.alarm)
    }
}
