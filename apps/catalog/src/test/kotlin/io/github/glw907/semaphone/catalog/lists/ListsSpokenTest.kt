package io.github.glw907.semaphone.catalog.lists

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import io.github.glw907.semaphone.design.PreviewPage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ListsSpokenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun spoken(page: @Composable BoxScope.() -> Unit): List<String> {
        compose.setContent { PreviewPage(dark = false, content = page) }
        compose.waitForIdle()
        return compose.onRoot().fetchSemanticsNode().spokenLines()
    }

    @Test
    fun aLineThatOpensSaysItsNameItsWordAndOpen() = assertEquals(
        listOf(
            "Home, tap to open",
            "Library, Open, tap to open",
            "The house at the end of the long road, Closed, tap to open",
            "The old boathouse past the second bridge and the mill, tap to open"
        ),
        spoken { ShortList() }
    )

    @Test
    fun aLineToPickSaysWhetherItIsChosen() {
        val lines = spoken { LongList(firstEntry = 9) }
        assertTrue("$lines", "Kettle, Not chosen, tap to choose" in lines)
        assertTrue("$lines", "Lantern, Chosen, tap to choose" in lines)
    }

    @Test
    fun aLineThatTurnsOnAndOffSaysItsStateOnce() {
        val lines = spoken { WithCornerWord() }
        assertTrue("$lines", "6:30 AM, Off, tap to turn on" in lines)
        assertTrue("$lines", "7:00 AM, On, tap to turn off" in lines)
    }
}
