package io.github.glw907.semaphone.design.frames

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import org.junit.Assert.assertEquals
import org.junit.Test

class CornersTest {
    private val bar = 48.dp

    /** How far the foot of the words is from the display's foot. A page ends above both. */
    private fun foot(keyboard: Int) = max(keyboard.dp, bar) + spaceBelowCorners(keyboard.dp, bar)

    @Test
    fun theWordsStayUntilTheKeyboardIsNearThem() {
        for (keyboard in listOf(0, 24, 48, 54, 60)) {
            assertEquals("keyboard at $keyboard", 72.dp, foot(keyboard))
        }
    }

    @Test
    fun theWordsThenRideOnTheKeyboard() {
        assertEquals(73.dp, foot(61))
        assertEquals(326.dp, foot(314))
    }
}
