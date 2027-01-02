package io.github.glw907.semaphone.slauncher

import io.github.glw907.semaphone.phone.QuietChoice
import io.github.glw907.semaphone.phone.QuietState
import io.github.glw907.semaphone.phone.TestClock
import io.github.glw907.semaphone.phone.TestMorningStart
import io.github.glw907.semaphone.phone.TestQuiet
import java.time.Instant
import java.time.InstantSource
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class QuietViewModelTest {
    @get:Rule
    val mainThread = MainThread()

    /** 11:00 at night in New York. */
    private var now = Instant.parse("2026-12-31T04:00:00Z")
    private val clock = TestClock(LocalDateTime.of(2026, 12, 30, 23, 0))
    private val morning = TestMorningStart()
    private val quiet = TestQuiet(quietParts)
    private var zone: ZoneId = ZoneId.of("America/New_York")
    private val viewModel by lazy {
        QuietViewModel(clock, morning, quiet, InstantSource { now }, { zone })
    }

    @Test
    fun offIsTheChosenLineWhileQuietIsOff() = runTest {
        watch(viewModel.state)

        assertEquals(QuietScreenState(on = null, morningStarts = "7:00 AM"), viewModel.state.value)
    }

    @Test
    fun forAnHourTurnsQuietOnForSixtyMinutes() = runTest {
        watch(viewModel.state)
        viewModel.choose(QuietChoice.HOUR)

        assertEquals(
            QuietState.On(QuietChoice.HOUR, Instant.parse("2026-12-31T05:00:00Z")),
            quiet.state.value
        )
        assertEquals(ChosenQuiet(QuietChoice.HOUR, "Ends at 12:00 AM"), viewModel.state.value?.on)
    }

    @Test
    fun untilMorningTurnsQuietOnUntilTheNextMorning() = runTest {
        watch(viewModel.state)
        viewModel.choose(QuietChoice.MORNING)

        assertEquals(
            QuietState.On(QuietChoice.MORNING, Instant.parse("2026-12-31T12:00:00Z")),
            quiet.state.value
        )
        assertEquals(
            ChosenQuiet(QuietChoice.MORNING, ends = "Ends at 7:00 AM"),
            viewModel.state.value?.on
        )
    }

    @Test
    fun untilMorningEndsAtTheHourTheOwnerChose() = runTest {
        morning.choose(LocalTime.of(8, 0))
        watch(viewModel.state)
        viewModel.choose(QuietChoice.MORNING)

        assertEquals(
            QuietState.On(QuietChoice.MORNING, Instant.parse("2026-12-31T13:00:00Z")),
            quiet.state.value
        )
        assertEquals(
            QuietScreenState(ChosenQuiet(QuietChoice.MORNING, ends = "Ends at 8:00 AM"), "8:00 AM"),
            viewModel.state.value
        )
    }

    @Test
    fun thePageFollowsAnHourChosenWhileQuietIsOn() = runTest {
        watch(viewModel.state)
        viewModel.choose(QuietChoice.MORNING)
        MorningViewModel(morning, quiet, { now }, { zone }).choose(LocalTime.of(8, 0))

        assertEquals(
            QuietScreenState(ChosenQuiet(QuietChoice.MORNING, ends = "Ends at 8:00 AM"), "8:00 AM"),
            viewModel.state.value
        )
    }

    @Test
    fun offEndsQuietEarly() = runTest {
        watch(viewModel.state)
        viewModel.choose(QuietChoice.MORNING)
        viewModel.choose(null)

        assertEquals(QuietState.Off, quiet.state.value)
        assertNull(viewModel.state.value?.on)
    }

    @Test
    fun oneChoiceReplacesTheOther() = runTest {
        watch(viewModel.state)
        viewModel.choose(QuietChoice.MORNING)
        viewModel.choose(QuietChoice.HOUR)

        assertEquals(ChosenQuiet(QuietChoice.HOUR, "Ends at 12:00 AM"), viewModel.state.value?.on)
    }

    @Test
    fun aTapOnTheChosenLineDoesNotMoveTheEnd() = runTest {
        watch(viewModel.state)
        viewModel.choose(QuietChoice.HOUR)
        now = now.plusSeconds(600)
        viewModel.choose(QuietChoice.HOUR)

        assertEquals(ChosenQuiet(QuietChoice.HOUR, "Ends at 12:00 AM"), viewModel.state.value?.on)
    }

    @Test
    fun aTapCountsBeforeThePageHasCaughtUp() = runTest {
        // Nothing watches the page's state here, so it never learns that Quiet is on.
        viewModel.choose(QuietChoice.HOUR)
        viewModel.choose(null)
        assertEquals(QuietState.Off, quiet.state.value)

        viewModel.choose(QuietChoice.HOUR)
        assertEquals(
            QuietState.On(QuietChoice.HOUR, Instant.parse("2026-12-31T05:00:00Z")),
            quiet.state.value
        )
    }

    @Test
    fun aQuietPastItsEndIsOffOnceThePageShows() = runTest {
        watch(viewModel.state)
        viewModel.choose(QuietChoice.HOUR)
        now = now.plusSeconds(3600)
        viewModel.onShown()

        assertEquals(QuietScreenState(on = null, morningStarts = "7:00 AM"), viewModel.state.value)
    }

    @Test
    fun aLostAlarmIsSetAgainWhenThePageShows() = runTest {
        viewModel.choose(QuietChoice.HOUR)
        quiet.alarm = null
        viewModel.onShown()

        assertEquals(Instant.parse("2026-12-31T05:00:00Z"), quiet.alarm)
    }

    @Test
    fun thePageIsEmptyUntilQuietHasBeenRead() = assertNull(viewModel.state.value)

    @Test
    fun theEndFollowsTheTimeZone() = runTest {
        watch(viewModel.state)
        viewModel.choose(QuietChoice.MORNING)
        zone = ZoneId.of("America/Chicago")
        clock.now.value = clock.now.value.minusHours(1)

        assertEquals("Ends at 6:00 AM", viewModel.state.value?.on?.ends)
    }

    @Test
    fun theSwitchSaysWhenQuietEnds() {
        val on = QuietState.On(QuietChoice.MORNING, Instant.parse("2026-12-31T12:00:00Z"))

        assertEquals("Off", tileWord(QuietState.Off, zone))
        assertEquals("Until 7:00 AM", tileWord(on, zone))
    }
}
