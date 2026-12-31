package io.github.glw907.semaphone.slauncher

import io.github.glw907.semaphone.phone.Charge
import io.github.glw907.semaphone.phone.TestBattery
import io.github.glw907.semaphone.phone.TestClock
import io.github.glw907.semaphone.phone.TestLayoutSetting
import io.github.glw907.semaphone.phone.TestMissedMarks
import java.time.LocalDateTime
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
    private val viewModel by lazy { FirstScreenViewModel(clock, battery, layout, marks) }

    @Test
    fun theStateHoldsEveryPartOfTheScreen() = runTest {
        watch(viewModel.state)

        assertEquals(
            FirstScreenState(
                time = "2:29",
                date = "Wednesday afternoon\nDecember 30",
                battery = Charge(percent = 62, low = false),
                apps = listOf(FirstScreenApp("org.example.music", "Music", missed = false))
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
        assertEquals(Charge(percent = 12, low = true), viewModel.state.value?.battery)

        battery.charge.value = null
        assertEquals("2:29", viewModel.state.value?.time)
        assertNull(viewModel.state.value?.battery)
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

    private fun missed() =
        viewModel.state.value?.apps?.filter(FirstScreenApp::missed)?.map(FirstScreenApp::name)

    private fun names() = viewModel.state.value?.apps?.map(FirstScreenApp::name)
}
