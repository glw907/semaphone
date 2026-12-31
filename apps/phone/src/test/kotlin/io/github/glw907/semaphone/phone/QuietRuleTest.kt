package io.github.glw907.semaphone.phone

import android.app.Activity
import android.content.BroadcastReceiver
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class QuietRuleTest {
    private val parts = QuietParts(Activity::class.java, BroadcastReceiver::class.java)
    private val end = Instant.ofEpochSecond(1_798_718_400)

    @Test
    fun starredCallersRepeatCallersAndAlarmsPassAndTextsDoNot() {
        val passes = quietRule(QuietChoice.HOUR, end, parts).letsThrough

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

    private fun address(choice: QuietChoice) = quietRule(choice, end, parts).address
}
