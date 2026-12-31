package io.github.glw907.semaphone.phone

import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QuietRuleTest {
    private val end = Instant.ofEpochSecond(1_798_718_400)

    @Test
    fun starredCallersRepeatCallersAlarmsAndMediaPassAndTextsDoNot() {
        val passes = quietRule(QuietChoice.HOUR, end, "QuietPage").letsThrough

        assertEquals(
            setOf(Sound.STARRED_CALLERS, Sound.REPEAT_CALLERS, Sound.ALARMS, Sound.MEDIA),
            passes
        )
        assertFalse(Sound.TEXTS in passes)
    }

    @Test
    fun theAddressHoldsTheChoiceAndTheEnd() {
        assertEquals("semaphone://quiet/hour/1798718400", address(QuietChoice.HOUR))
        assertEquals("semaphone://quiet/morning/1798718400", address(QuietChoice.MORNING))
    }

    @Test
    fun theAddressReadsBackAsWhatWasChosen() = QuietChoice.entries.forEach {
        assertEquals(QuietState.On(it, end), quietIn(address(it)))
    }

    @Test
    fun anyOtherAddressIsNotQuiets() = listOf(
        "",
        "condition://android/schedule",
        "semaphone://quiet/",
        "semaphone://quiet/hour",
        "semaphone://quiet/hour/",
        "semaphone://quiet/hour/soon",
        "semaphone://quiet/hour/1798718400/1",
        "semaphone://quiet/week/1798718400"
    ).forEach { assertNull(it, quietIn(it)) }

    @Test
    fun onlyTheSameChoiceAndEndAreAlreadyOn() {
        val rule = quietRule(QuietChoice.HOUR, end, "QuietPage")

        assertTrue(isAlreadyOn(rule, QuietState.On(QuietChoice.HOUR, end)))
        assertFalse(isAlreadyOn(rule, QuietState.Off))
        assertFalse(isAlreadyOn(rule, QuietState.On(QuietChoice.MORNING, end)))
        assertFalse(isAlreadyOn(rule, QuietState.On(QuietChoice.HOUR, end.plusSeconds(1))))
    }

    @Test
    fun aPartOfASecondInTheEndIsNotADifference() {
        val rule = quietRule(QuietChoice.HOUR, end.plusMillis(900), "QuietPage")

        assertTrue(isAlreadyOn(rule, QuietState.On(QuietChoice.HOUR, end)))
    }

    private fun address(choice: QuietChoice) = quietRule(choice, end, "QuietPage").address
}
