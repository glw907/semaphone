package io.github.glw907.semaphone.slauncher

import io.github.glw907.semaphone.phone.QuietChoice
import io.github.glw907.semaphone.phone.QuietState
import io.github.glw907.semaphone.phone.TestQuiet
import java.time.Instant
import java.time.InstantSource
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** The check that both receivers run, with nothing but Quiet and a clock. */
class QuietCheckTest {
    private val quiet = TestQuiet(quietParts)
    private val end = Instant.parse("2027-01-01T12:00:00Z")

    @Test
    fun theAlarmTurnsQuietOffAtItsEnd() = runTest {
        quiet.turnOn(QuietChoice.MORNING, end)
        checkQuiet(quiet, InstantSource.fixed(end))

        assertEquals(QuietState.Off, quiet.state.value)
        assertNull(quiet.alarm)
    }

    @Test
    fun aPhoneThatStartsAfterTheEndTurnsQuietOff() = runTest {
        restartWithQuietOn()
        checkQuiet(quiet, InstantSource.fixed(end.plusSeconds(3600)))

        assertEquals(QuietState.Off, quiet.state.value)
    }

    @Test
    fun aPhoneThatStartsBeforeTheEndSetsTheAlarmAgain() = runTest {
        restartWithQuietOn()
        checkQuiet(quiet, InstantSource.fixed(end.minusSeconds(1)))

        assertEquals(QuietState.On(QuietChoice.MORNING, end), quiet.state.value)
        assertEquals(end, quiet.alarm)
    }

    @Test
    fun aQuietThatIsOffStaysOff() = runTest {
        checkQuiet(quiet, InstantSource.fixed(end))

        assertEquals(QuietState.Off, quiet.state.value)
        assertNull(quiet.alarm)
        assertNull(quiet.rule)
    }

    /** A restart keeps the rule and clears every alarm. */
    private fun restartWithQuietOn() {
        quiet.turnOn(QuietChoice.MORNING, end)
        quiet.alarm = null
    }
}
