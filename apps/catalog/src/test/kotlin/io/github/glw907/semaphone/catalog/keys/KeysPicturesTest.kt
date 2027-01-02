package io.github.glw907.semaphone.catalog.keys

import io.github.glw907.semaphone.design.PictureTest
import java.time.LocalTime
import org.junit.Test

class KeysPicturesTest : PictureTest() {
    @Test
    fun grids() = twoPictures("keys-grids") { Keys() }

    @Test
    fun anEmptyKeypad() = twoPictures("keys-keypad-empty") { Keypad("") }

    @Test
    fun aNumberTyped() = twoPictures("keys-keypad-number") { Keypad("(907) 555-01") }

    @Test
    fun anEmptyPin() = twoPictures("keys-pin-empty") { Pin(0) }

    @Test
    fun threeDigitsOfAPin() = twoPictures("keys-pin-three") { Pin(3) }

    @Test
    fun aWrongPin() = twoPictures("keys-pin-wrong") {
        Pin(3, mistake = "That's not it. Try again.")
    }

    @Test
    fun anEmptyTime() = twoPictures("keys-time-empty") { Time("Time", start = null) }

    @Test
    fun aTimeTyped() = twoPictures("keys-time-typed") { Time("Time", LocalTime.of(7, 30)) }

    @Test
    fun aTimeThatCannotBeRight() = twoPictures("keys-time-mistake") {
        Time("Ends", LocalTime.of(8, 30), earliest = LocalTime.of(9, 30))
    }
}
