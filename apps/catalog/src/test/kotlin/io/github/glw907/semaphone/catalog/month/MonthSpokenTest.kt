package io.github.glw907.semaphone.catalog.month

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import io.github.glw907.semaphone.catalog.frames.spoken
import io.github.glw907.semaphone.design.PreviewPage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class MonthSpokenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun spoken(page: @Composable BoxScope.() -> Unit): List<String> {
        compose.setContent { PreviewPage(dark = false, content = page) }
        compose.waitForIdle()
        return compose.onRoot().fetchSemanticsNode().spoken()
    }

    @Test
    fun theMonthComesFirstThenItsDaysInOrder() = assertEquals(
        listOf(
            "December, heading",
            "Tuesday, December 1, button, tap to choose",
            "Wednesday, December 2, button, tap to choose"
        ),
        spoken { TodayOnly() }.take(3)
    )

    @Test
    fun todayIsSpoken() {
        val words = spoken { TodayOnly() }
        assertEquals(
            listOf("Wednesday, December 30, today, button, tap to choose"),
            words.filter { "today" in it }
        )
        assertTrue("$words", words.none { "chosen" in it || "busy" in it })
    }

    @Test
    fun theChosenDayAndTheBusyOnesAreSpoken() {
        val words = spoken { ChosenDay() }
        assertEquals(
            listOf("Monday, January 4, busy, chosen, button, tap to choose"),
            words.filter { "chosen" in it }
        )
        assertTrue("$words", "Wednesday, December 30, today, busy, button, tap to choose" in words)
        assertTrue("$words", "Thursday, December 31, busy, button, tap to choose" in words)
    }

    @Test
    fun aMonthFurtherDownIsAHeading() {
        val words = spoken { ChosenDay() }
        val heading = words.indexOf("January, heading")
        assertEquals("Thursday, December 31, busy, button, tap to choose", words[heading - 1])
        assertEquals("Friday, January 1, button, tap to choose", words[heading + 1])
    }
}
