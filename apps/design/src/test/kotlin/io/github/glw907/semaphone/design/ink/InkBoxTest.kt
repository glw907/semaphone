package io.github.glw907.semaphone.design.ink

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

/** At 2.625 pixels to a dp, 21 pixels are 8 dp. The made picture is 210 wide and 105 high. */
class InkBoxTest {
    private val background = 0xFFFAF7F2.toInt()
    private val main = 0xFF1F1B19.toInt()
    private val faint = 0xFFE0DDD8.toInt()

    private val pixels = IntArray(210 * 105) { background }

    private fun fill(across: IntRange, down: IntRange, color: Int) {
        for (y in down) for (x in across) pixels[y * 210 + x] = color
    }

    private fun box(rows: ClosedRange<Dp>, columns: ClosedRange<Dp> = 0.dp..80.dp) =
        inkBox(Picture(pixels, columns = 210), rows, columns)

    @Test
    fun theEdgesAreThoseOfTheInk() {
        fill(21 until 42, 63 until 84, main)
        assertEquals(DpRect(8.dp, 24.dp, 16.dp, 32.dp), box(0.dp..40.dp))
    }

    @Test
    fun aFadedEdgeIsNotInk() {
        fill(20 until 43, 62 until 85, faint)
        fill(21 until 42, 63 until 84, main)
        assertEquals(DpRect(8.dp, 24.dp, 16.dp, 32.dp), box(0.dp..40.dp))
    }

    @Test
    fun grayWordsAreInkWhereNothingIsStronger() {
        fill(21 until 42, 0 until 21, faint)
        fill(0 until 210, 84 until 105, main)
        assertEquals(DpRect(8.dp, 0.dp, 16.dp, 8.dp), box(0.dp..16.dp))
    }

    @Test
    fun onlyTheGivenRowsAndColumnsAreRead() {
        fill(0 until 210, 0 until 105, main)
        pixels[0] = background
        assertEquals(DpRect(16.dp, 8.dp, 24.dp, 32.dp), box(8.dp..32.dp, 16.dp..24.dp))
    }

    @Test
    fun rowsWithNoInkAreRefused() {
        assertThrows(IllegalStateException::class.java) { box(0.dp..40.dp) }
    }
}
