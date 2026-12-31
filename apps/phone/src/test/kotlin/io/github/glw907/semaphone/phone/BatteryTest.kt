package io.github.glw907.semaphone.phone

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BatteryTest {
    @Test
    fun aLevelOutOfAHundredIsThePercent() =
        assertEquals(Charge(percent = 62, low = false), chargeOf(62, scale = 100, low = false))

    @Test
    fun anotherScaleIsTurnedIntoAPercentAndRoundedDown() =
        assertEquals(Charge(percent = 66, low = false), chargeOf(2, scale = 3, low = false))

    @Test
    fun anEmptyBatteryIsZeroAndNotUnknown() =
        assertEquals(Charge(percent = 0, low = true), chargeOf(0, scale = 100, low = true))

    @Test
    fun aMissingLevelIsUnknown() = assertNull(chargeOf(-1, scale = 100, low = false))

    @Test
    fun aMissingOrZeroScaleIsUnknown() {
        assertNull(chargeOf(62, scale = -1, low = false))
        assertNull(chargeOf(62, scale = 0, low = false))
    }
}
