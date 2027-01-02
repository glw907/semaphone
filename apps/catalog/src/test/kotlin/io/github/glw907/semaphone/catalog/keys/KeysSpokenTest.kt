package io.github.glw907.semaphone.catalog.keys

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import io.github.glw907.semaphone.catalog.frames.spoken
import io.github.glw907.semaphone.design.Page
import io.github.glw907.semaphone.design.keys.Key
import io.github.glw907.semaphone.design.keys.KeyGrid
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** What a screen reader says for each item, in order. */
@RunWith(RobolectricTestRunner::class)
class KeysSpokenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun assertSays(vararg items: String, part: @Composable () -> Unit) {
        compose.setContent { Page { part() } }
        val said = compose.onRoot().fetchSemanticsNode().spoken()
        assertEquals(items.toList(), said)
    }

    private val digits = "1234567890".map { "$it, button" }.toTypedArray()

    @Test
    fun aBlankPlaceSaysNothing() = assertSays("star, button", "Undo, button, disabled") {
        KeyGrid(listOf(Key("*", "star"), Key.Blank, Key("Undo", isOn = false)), 3, onKey = {})
    }

    @Test
    fun aKeyThatActsAtTheTouchSaysTheSame() = assertSays("star, button", "Undo, button, disabled") {
        KeyGrid(
            listOf(Key("*", "star"), Key.Blank, Key("Undo", isOn = false)),
            3,
            onKey = {},
            onLift = {}
        )
    }

    private val phoneKeys =
        "123456789".map { "$it, button" } + "star, button" + "0, button" + "pound, button"

    @Test
    fun anEmptyKeypad() = assertSays("Keypad, heading", *phoneKeys.toTypedArray()) { Keypad("") }

    @Test
    fun aNumberTyped() = assertSays(
        "(907) 555-01, heading",
        *phoneKeys.toTypedArray(),
        "Undo, button",
        "Call, button"
    ) { Keypad("(907) 555-01") }

    @Test
    fun anEmptyPin() =
        assertSays("PIN, heading", "No digits typed", *digits, "Undo, button, disabled") { Pin(0) }

    @Test
    fun aPinSaysHowManyDigitsAndNeverWhich() =
        assertSays("PIN, heading", "3 digits typed", *digits, "Undo, button") { Pin(3) }

    @Test
    fun aWrongPin() = assertSays(
        "PIN, heading",
        "3 digits typed",
        "That's not it. Try again.",
        *digits,
        "Undo, button"
    ) { Pin(3, mistake = "That's not it. Try again.") }

    @Test
    fun anEmptyTime() = assertSays(
        "Time, heading",
        "No time",
        "AM, button, tap to change",
        *digits.dropLast(1).toTypedArray(),
        "0, button, disabled",
        "Undo, button, disabled"
    ) { Time("Time", start = null) }

    @Test
    fun aWholeTime() = assertSays(
        "Time, heading",
        "7:30",
        "AM, button, tap to change",
        "In the morning",
        *digits.dropLast(1).toTypedArray(),
        "0, button, disabled",
        "Undo, button, disabled",
        "Save, button"
    ) { Time("Time", LocalTime.of(7, 30)) }

    @Test
    fun aTimeThatCannotBeRight() = assertSays(
        "Ends, heading",
        "8:30",
        "AM, button, tap to change",
        "That's before it starts.",
        *digits.dropLast(1).toTypedArray(),
        "0, button, disabled",
        "Undo, button, disabled"
    ) { Time("Ends", LocalTime.of(8, 30), earliest = LocalTime.of(9, 30)) }
}
