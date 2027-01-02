package io.github.glw907.semaphone.design

import org.junit.Assert.assertEquals
import org.junit.Test

class MovementTest {
    @Test
    fun aMovementTakesLessForAPartAndNeverTooLittle() {
        assertEquals(300, moveTime(1f))
        assertEquals(150, moveTime(0.5f))
        assertEquals(120, moveTime(0.4f))
        assertEquals(120, moveTime(0.01f))
    }
}
