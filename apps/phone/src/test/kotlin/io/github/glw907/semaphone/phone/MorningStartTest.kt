package io.github.glw907.semaphone.phone

import java.time.LocalTime
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class MorningStartTest {
    private val saved = TestPreferences()
    private val morning = PhoneMorningStart(saved)
    private val eight = LocalTime.of(8, 0)

    @Test
    fun thePageListsFiveToHalfPastNineByHalfHours() = assertEquals(
        listOf(
            "05:00", "05:30", "06:00", "06:30", "07:00",
            "07:30", "08:00", "08:30", "09:00", "09:30"
        ),
        MORNING_HOURS.map(LocalTime::toString)
    )

    @Test
    fun morningStartsAtSevenWithNothingSaved() = runTest {
        assertEquals(LocalTime.of(7, 0), morning.hour.first())
    }

    @Test
    fun everyHourIsReadBackByANewInstance() = runTest {
        for (hour in MORNING_HOURS) {
            morning.choose(hour)
            assertEquals(hour, PhoneMorningStart(saved).hour.first())
        }
    }

    @Test
    fun theHourIsSavedAsMinutesAfterMidnight() {
        morning.choose(LocalTime.of(5, 30))

        assertEquals(330, saved.getInt(MINUTES, 0))
    }

    @Test
    fun aValueThePageDoesNotListReadsAsSeven() = runTest {
        for (minutes in listOf(-1, 0, 299, 481, 600, 100_000)) {
            saved.edit().putInt(MINUTES, minutes).apply()
            assertEquals(LocalTime.of(7, 0), morning.hour.first())
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun aChangeReachesAReaderAlreadyListening() = runTest {
        val heard = mutableListOf<LocalTime>()
        val reader =
            launch(UnconfinedTestDispatcher(testScheduler)) { morning.hour.toList(heard) }
        // Quiet's page listens through one instance while the hours' page saves through another.
        PhoneMorningStart(saved).choose(eight)
        assertEquals(listOf(STARTING_MORNING, eight), heard)

        reader.cancel()
        testScheduler.advanceUntilIdle()
        assertEquals(0, saved.listeners.size)
    }
}
