package io.github.glw907.semaphone.catalog.choices

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import io.github.glw907.semaphone.design.Page
import io.github.glw907.semaphone.design.choices.ActLine
import io.github.glw907.semaphone.design.choices.BarsLine
import io.github.glw907.semaphone.design.choices.ChosenLine
import io.github.glw907.semaphone.design.choices.DimLine
import io.github.glw907.semaphone.design.choices.Group
import io.github.glw907.semaphone.design.choices.LineStatus
import io.github.glw907.semaphone.design.choices.OnOffLine
import io.github.glw907.semaphone.design.choices.OpenLine
import io.github.glw907.semaphone.design.choices.SliderLine
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** What a screen reader says for each line, which is one item. */
@RunWith(RobolectricTestRunner::class)
class ChoicesSpokenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun assertSays(vararg items: String, part: @Composable () -> Unit) {
        compose.setContent { Page { part() } }
        assertEquals(items.toList(), compose.onRoot().fetchSemanticsNode().lines())
    }

    @Test
    fun linesThatOpen() = assertSays(
        "Ringtone, state Chime, Button, tap to open",
        "Name, Semaphone, Button, tap to open",
        "Home, state Joining…, Button, disabled, tap to open",
        "Library, Check the password., Button, tap to open"
    ) {
        Group {
            OpenLine("Ringtone", onTap = {}, value = "Chime")
            OpenLine("Name", onTap = {}, note = "Semaphone")
            OpenLine("Home", onTap = {}, status = LineStatus.Waiting("Joining…"))
            OpenLine("Library", onTap = {}, status = LineStatus.Failed("Check the password."))
        }
    }

    @Test
    fun linesThatTurnOnAndOff() = assertSays(
        "Speaker, state On, Switch, tap to turn off",
        "Mute, Couldn't mute., state Off, Switch, tap to turn on"
    ) {
        Group {
            OnOffLine("Speaker", on = true, onTap = {})
            OnOffLine("Mute", on = false, onTap = {}, status = LineStatus.Failed("Couldn't mute."))
        }
    }

    @Test
    fun oneOfSeveral() = assertSays(
        "Until morning, Ends at 7:00 AM., state Chosen, RadioButton, tap to choose",
        "For an hour, state Not chosen, RadioButton, tap to choose"
    ) {
        Group {
            ChosenLine("Until morning", chosen = true, onTap = {}, note = "Ends at 7:00 AM.")
            ChosenLine("For an hour", chosen = false, onTap = {})
        }
    }

    /** The name of such a line is what its tap does. */
    @Test
    fun linesThatAct() = assertSays(
        "Copy all of it, Button",
        "Copy the code, 482 913, state Copied, Button",
        "Save the photo, state Saving…, Button, disabled"
    ) {
        Group {
            ActLine("Copy all of it", onTap = {})
            ActLine("Copy the code", {}, note = "482 913", status = LineStatus.Done("Copied"))
            ActLine("Save the photo", onTap = {}, status = LineStatus.Waiting("Saving…"))
        }
    }

    /** A screen reader says by itself how to move what has a range. */
    @Test
    fun aSlider() = assertSays("Calls, state 70 percent, 0.7") {
        SliderLine("Calls", part = 0.7f, spoken = "70 percent", onChange = {})
    }

    @Test
    fun signalBarsUnderAHeading() = assertSays(
        "Nearby, heading",
        "Library, state 2 of 4 bars, Button, tap to open"
    ) {
        Group(heading = "Nearby") { BarsLine("Library", bars = 2, onTap = {}) }
    }

    @Test
    fun linesThatCantBeUsed() = assertSays(
        "Hold, This carrier can't hold calls., disabled",
        "Vibrate, state Off, disabled"
    ) {
        Group {
            DimLine("Hold", note = "This carrier can't hold calls.")
            DimLine("Vibrate", right = "Off")
        }
    }
}
