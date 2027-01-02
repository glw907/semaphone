package io.github.glw907.semaphone.catalog.calls

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import io.github.glw907.semaphone.catalog.choices.lines
import io.github.glw907.semaphone.catalog.frames.spoken
import io.github.glw907.semaphone.design.Page
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** What a screen reader says for each item, in order. */
@RunWith(RobolectricTestRunner::class)
class CallsSpokenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun assertSays(
        vararg items: String,
        read: SemanticsNode.() -> List<String> = { spoken() },
        page: @Composable () -> Unit
    ) {
        compose.setContent { Page { page() } }
        assertEquals(items.toList(), compose.onRoot().fetchSemanticsNode().read())
    }

    /** Reads the state of a line too, such as "On". */
    private fun assertSaysLines(vararg items: String, page: @Composable () -> Unit) =
        assertSays(*items, read = { lines() }, page = page)

    @Test
    fun ringing() = assertSays(
        "Anna, heading",
        "Calling from Mobile",
        "Decline and text, button",
        "Decline, button",
        "Answer, button"
    ) { Ringing() }

    @Test
    fun aLongNameIsSaidWhole() {
        val name = "Bartholomew Featherstonehaugh Vandenberg of the Anchorage Ski Club"
        assertSays(
            "$name, heading",
            "Calling from Mobile",
            "Decline, button",
            "Answer, button"
        ) { Ringing(name, canText = false) }
    }

    @Test
    fun aNumberAloneIsTheName() = assertSays(
        "(907) 555-0199, heading",
        "Not in Contacts. Anchorage, Alaska",
        "Decline and text, button",
        "Decline, button",
        "Answer, button"
    ) { RingingNumber() }

    @Test
    fun aSecondCall() = assertSays(
        "Sam Ortiz, heading",
        "Calling from Mobile",
        "Answering ends your call with Anna.",
        "Decline and text, button",
        "Decline, button",
        "Answer, button"
    ) { RingingSecond() }

    @Test
    fun slider() = assertSays("Decline, button", "Answer, button") { Slider() }

    @Test
    fun aBlackPageSaysNothing() = assertSays { Ringing(black = true) }

    @Test
    fun alarm() = assertSays(
        "7:00",
        "Wednesday morning",
        "December 30",
        "Snooze for 10 minutes, button",
        "Stop, button"
    ) { Alarm() }

    @Test
    fun anAlarmThatCannotSnooze() =
        assertSays("7:00", "Wednesday morning", "December 30", "Stop, button") {
            Alarm(canSnooze = false)
        }

    @Test
    fun talking() = assertSaysLines(
        "Anna, heading",
        "Mobile, 4:12",
        "Speaker, state Off, Switch, tap to turn on",
        "Mute, state Off, Switch, tap to turn on",
        "Keypad, Button, tap to open",
        "Hold, state Off, Switch, tap to turn on",
        "Add a call, Button, tap to open",
        "End, Button"
    ) { Talking() }

    @Test
    fun talkingInHeadphones() = assertSaysLines(
        "Anna, heading",
        "Mobile, 4:12",
        "Sound, Headphones, Button, tap to open",
        "Mute, state Off, Switch, tap to turn on",
        "Keypad, Button, tap to open",
        "Hold, state Off, Switch, tap to turn on",
        "Add a call, Button, tap to open",
        "End, Button"
    ) { Talking(hasHeadphones = true) }

    @Test
    fun leftOnHold() = assertSaysLines(
        "Anna, heading",
        "On hold",
        "Speaker, state Off, Switch, tap to turn on",
        "Mute, state Off, Switch, tap to turn on",
        "Keypad, Button, tap to open",
        "Hold, Turn this off to talk to Anna., state On, Switch, tap to turn off",
        "Add a call, Button, tap to open",
        "End, Button"
    ) { LeftOnHold() }

    private val keys =
        ("123456789".map { "$it, button" } + "star, button" + "0, button" + "pound, button")
            .toTypedArray()

    @Test
    fun noTones() = assertSays("Keypad, heading", *keys, "End, button") { Tones("") }

    @Test
    fun tones() = assertSays("1#, heading", *keys, "End, button") { Tones("1#") }
}
