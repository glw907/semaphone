package io.github.glw907.semaphone.slauncher

import io.github.glw907.semaphone.design.first.AppName
import io.github.glw907.semaphone.design.first.Battery
import io.github.glw907.semaphone.design.first.FirstLook
import io.github.glw907.semaphone.design.first.SmallLine
import io.github.glw907.semaphone.phone.Charge
import io.github.glw907.semaphone.phone.QuietChoice
import io.github.glw907.semaphone.phone.QuietState
import io.github.glw907.semaphone.phone.TestBattery
import io.github.glw907.semaphone.phone.TestClock
import io.github.glw907.semaphone.phone.TestLayoutSetting
import io.github.glw907.semaphone.phone.TestMissedMarks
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

class FirstScreenViewModelTest {
    @get:Rule
    val mainThread = MainThread()

    private val clock = TestClock(LocalDateTime.of(2026, 12, 30, 14, 29))
    private val battery = TestBattery(Charge(percent = 62, low = false))
    private val layoutSetting = TestLayoutSetting("home org.example.music Music")
    private val layout = CurrentLayout(layoutSetting)
    private val marks = TestMissedMarks()
    private val quiet = TestQuiet(quietParts)
    private val instants = InstantSource { now }
    private val viewModel by lazy {
        FirstScreenViewModel(clock, battery, layout, marks, quiet, instants, { zone })
    }
    private var now = Instant.parse("2026-12-31T04:00:00Z")
    private var zone: ZoneId = ZoneId.of("America/New_York")

    @Test
    fun theStateHoldsEveryPartOfTheScreen() = runTest {
        watch(viewModel.state)

        assertEquals(
            FirstLook(
                time = "2:29",
                day = "Wednesday afternoon",
                date = "December 30",
                apps = listOf(AppName("org.example.music", "Music", dot = false)),
                small = null,
                battery = Battery(percent = 62, low = false)
            ),
            viewModel.state.value
        )
    }

    @Test
    fun theStateIsEmptyUntilSomeoneWatches() = assertNull(viewModel.state.value)

    @Test
    fun theBatteryFollowsThePhoneAndMayBeUnknown() = runTest {
        watch(viewModel.state)
        battery.charge.value = Charge(percent = 12, low = true)
        assertEquals(Battery(percent = 12, low = true), viewModel.state.value?.battery)

        battery.charge.value = null
        assertEquals("2:29", viewModel.state.value?.time)
        assertNull(viewModel.state.value?.battery)
    }

    @Test
    fun theSmallLineSaysWhenQuietEndsAndGoesWithIt() = runTest {
        watch(viewModel.state)
        quiet.turnOn(QuietChoice.MORNING, until = Instant.parse("2026-12-31T12:00:00Z"))
        assertEquals(SmallLine("Quiet until", "7:00 AM"), viewModel.state.value?.small)

        quiet.turnOff()
        assertNull(viewModel.state.value?.small)
    }

    @Test
    fun theSmallLineFollowsANewHourForMorning() = runTest {
        watch(viewModel.state)
        quiet.turnOn(QuietChoice.MORNING, until = Instant.parse("2026-12-31T12:00:00Z"))
        MorningViewModel(TestMorningStart(), quiet, instants, { zone }).choose(LocalTime.of(8, 0))

        assertEquals(SmallLine("Quiet until", "8:00 AM"), viewModel.state.value?.small)
    }

    @Test
    fun theSmallLineFollowsTheTimeZone() = runTest {
        quiet.turnOn(QuietChoice.MORNING, until = Instant.parse("2026-12-31T12:00:00Z"))
        watch(viewModel.state)
        zone = ZoneId.of("America/Chicago")
        clock.now.value = clock.now.value.minusHours(1)

        assertEquals(SmallLine("Quiet until", "6:00 AM"), viewModel.state.value?.small)
    }

    @Test
    fun aQuietPastItsEndIsTurnedOffWhenSlauncherStarts() {
        quiet.turnOn(QuietChoice.HOUR, until = now.minusSeconds(1))
        viewModel.onShown()

        assertEquals(QuietState.Off, quiet.state.value)
    }

    @Test
    fun aQuietPastItsEndIsTurnedOffWhenTheFirstScreenReturns() {
        quiet.turnOn(QuietChoice.HOUR, until = now.plusSeconds(60))
        viewModel.onShown()
        assertEquals(QuietState.On(QuietChoice.HOUR, now.plusSeconds(60)), quiet.state.value)

        now = now.plusSeconds(60)
        viewModel.onShown()
        assertEquals(QuietState.Off, quiet.state.value)
    }

    @Test
    fun aQuietWithTimeLeftGetsItsLostAlarmBackWhenTheFirstScreenReturns() {
        val end = now.plusSeconds(60)
        quiet.turnOn(QuietChoice.HOUR, end)
        quiet.alarm = null
        viewModel.onShown()

        assertEquals(end, quiet.alarm)
    }

    @Test
    fun theTimeFollowsTheClock() = runTest {
        watch(viewModel.state)
        clock.now.value = LocalDateTime.of(2026, 12, 30, 14, 30)

        assertEquals("2:30", viewModel.state.value?.time)
    }

    @Test
    fun aNewLayoutReplacesTheLastOne() = runTest {
        watch(viewModel.state)
        layoutSetting.text.value = "home org.example.maps Maps"

        assertEquals(listOf("Maps"), names())
    }

    @Test
    fun aDamagedOrMissingLayoutChangesNothing() = runTest {
        watch(viewModel.state)
        layoutSetting.text.value = "home"
        assertEquals(listOf("Music"), names())

        layoutSetting.text.value = null
        assertEquals(listOf("Music"), names())
    }

    @Test
    fun theStartingLayoutShowsBeforeAnyIsSent() = runTest {
        layoutSetting.text.value = null
        watch(viewModel.state)

        assertEquals(STARTING_LAYOUT.firstScreen.map(NamedApp::name), names())
    }

    @Test
    fun theDotFollowsTheAppWithAMissedCallOrText() = runTest {
        layoutSetting.text.value =
            "home org.example.phone Phone\nhome org.example.texts Messages"
        watch(viewModel.state)
        marks.packages.value = setOf("org.example.texts", "org.example.mail")
        assertEquals(listOf("Messages"), missed())

        marks.packages.value = emptySet()
        assertEquals(emptyList<String>(), missed())
    }

    private fun missed() = viewModel.state.value?.apps?.filter(AppName::dot)?.map(AppName::name)

    private fun names() = viewModel.state.value?.apps?.map(AppName::name)
}
