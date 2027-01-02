package io.github.glw907.semaphone.design.keys

import org.junit.Assert.assertEquals
import org.junit.Test

class KeysPageTest {
    @Test
    fun theKeysAreInTheOrderOfAPhone() {
        val faces = digitsAndUndo(AllDigits, canErase = true).map { it.face }
        assertEquals(listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "", "0", "Undo"), faces)
    }

    @Test
    fun onlyTheDigitsThatCanComeNextAreOn() {
        val on = digitsAndUndo(setOf('0', '4'), canErase = false).filter { it.isOn }.map { it.face }
        assertEquals(listOf("4", "", "0"), on)
    }

    @Test
    fun aPinSaysHowManyDigitsAreTyped() {
        assertEquals("No digits typed", howManyTyped(0))
        assertEquals("1 digit typed", howManyTyped(1))
        assertEquals("4 digits typed", howManyTyped(4))
    }
}
