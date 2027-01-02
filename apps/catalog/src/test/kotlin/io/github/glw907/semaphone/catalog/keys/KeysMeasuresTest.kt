package io.github.glw907.semaphone.catalog.keys

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.catalog.frames.assertNear
import io.github.glw907.semaphone.catalog.frames.atBothSizes
import io.github.glw907.semaphone.design.ink.Picture
import io.github.glw907.semaphone.design.ink.inkBox
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/**
 * Measures the pictures that `KeysPicturesTest` saved against the grid of the drawings: from 20 to
 * 391 across, in rows of 104, with each digit's whole width, blank edges included, in the middle of
 * its place.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class KeysMeasuresTest {
    /** A digit's space at its left and right, and its whole width, in thousandths of its size. */
    private val digits =
        mapOf(
            '0' to Triple(47, 47, 520),
            '1' to Triple(83, 61, 487),
            '2' to Triple(49, 45, 511),
            '3' to Triple(50, 49, 523),
            '4' to Triple(29, 16, 503),
            '5' to Triple(41, 49, 502),
            '6' to Triple(47, 45, 532),
            '7' to Triple(53, 49, 545),
            '8' to Triple(50, 50, 539),
            '9' to Triple(37, 55, 532)
        )

    private fun assertDigit(
        page: Picture,
        digit: Char,
        row: Int,
        column: Int,
        top: Dp,
        columns: Int = 3
    ) {
        val cell = 371.dp / columns
        val left = 20.dp + cell * column
        val rowTop = top + 104.dp * row
        val ink = inkBox(page, rowTop..rowTop + 104.dp, left..left + cell)
        val (blankLeft, blankRight, width) = digits.getValue(digit)
        val start = left + cell / 2 - 44.dp * (width / 2000f)
        assertNear("left of $digit", start + 44.dp * (blankLeft / 1000f), ink.left)
        assertNear("right of $digit", start + 44.dp * ((width - blankRight) / 1000f), ink.right)
        // Of the digits, these three are flat at the foot and stand on the line.
        if (digit in "124") assertNear("foot of $digit", rowTop + 71.2.dp, ink.bottom)
    }

    private fun assertDigits(page: Picture, top: Dp) {
        "123456789".forEachIndexed { index, digit ->
            assertDigit(page, digit, index / 3, index % 3, top)
        }
        assertDigit(page, '0', row = 3, column = 1, top)
    }

    @Test
    fun everyKeypadStartsAt292() {
        val pages =
            listOf("keypad-empty", "keypad-number", "pin-empty", "pin-three", "pin-wrong") +
                listOf("time-typed", "time-mistake")
        for (name in pages) {
            atBothSizes("keys-$name") { page, _ -> assertDigits(page, top = KeysTop) }
        }
    }

    /**
     * The reach is for a right thumb on a phone this size, in millimeters up from the phone's foot.
     * "Where a thumb reaches" in `docs/design-rules.md` says where it comes from.
     */
    @Test
    fun aThumbReachesEveryKey() {
        val reach = listOf(27.0..105.0, 23.0..123.0, 36.0..125.0)
        for (row in 0..3) {
            val middle = KeysTop + 104.dp * row + 52.dp
            val up = (914.dp - middle).value * MM_A_DP + FRAME_UNDER_DISPLAY_MM
            // Nobody's thumb is the average one, so no key may be at the edge of its reach.
            for ((column, range) in reach.withIndex()) {
                val spare = minOf(up - range.start, range.endInclusive - up)
                assertTrue("row $row, column $column has $spare mm to spare", spare >= 9)
            }
        }
    }

    @Test
    fun fourColumnsShareTheSameWidth() = atBothSizes("keys-grids") { page, isLarger ->
        // `PlainPage` centers a first row at 170, in a line of 60, or of 72 at Larger.
        val top = (if (isLarger) 134.dp else 140.dp) + 104.dp * 2 + 30.dp
        "789".forEachIndexed { column, digit ->
            assertDigit(page, digit, row = 0, column, top, columns = 4)
        }
    }

    @Test
    fun aNumberStandsWhereALongTitleDoes() = atBothSizes("keys-keypad-number") { page, _ ->
        // The line's middle is 86, the serif stands 0.436 of its size below it, and a 9 dips 0.6.
        val digits = inkBox(page, 61.dp..111.dp, 46.dp..105.dp)
        assertNear("foot", 86.dp + 18.dp, digits.bottom)
        assertNear("left edge", 32.dp, inkBox(page, 61.dp..111.dp, 20.dp..60.dp).left)
    }

    @Test
    fun aDotForEachDigit() = atBothSizes("keys-pin-three") { page, isLarger ->
        val dot = if (isLarger) 29.9.dp else 24.6.dp
        val step = if (isLarger) 43.5.dp else 35.8.dp
        val dots = inkBox(page, 140.dp..198.dp)
        assertNear("left edge", 32.dp, dots.left)
        assertNear("right edge", 32.dp + step * 2 + dot, dots.right)
        assertNear("top", 169.dp - dot / 2, dots.top)
        assertNear("foot", 169.dp + dot / 2, dots.bottom)
    }

    @Test
    fun aLineShowsWhereThePinGoes() {
        for (state in listOf("empty", "three", "wrong")) {
            atBothSizes("keys-pin-$state") { page, _ ->
                val line = inkBox(page, 200.dp..210.dp)
                assertNear("left end", 32.dp, line.left)
                assertNear("right end", page.width - 32.dp, line.right)
                assertNear("top", 204.dp, line.top)
                assertNear("foot", 206.dp, line.bottom)
            }
        }
    }

    @Test
    fun theTimeAndItsWordAreOnOneLine() = atBothSizes("keys-time-typed") { page, isLarger ->
        val time = inkBox(page, 142.dp..218.dp, 20.dp..62.dp)
        assertNear("left edge", 32.dp, time.left)
        // The serif stands 0.436 of its size below the middle, and a 7 dips 0.8.
        assertNear("foot of the time", 180.dp + 27.dp, time.bottom)
        val word = inkBox(page, 142.dp..218.dp, 301.dp..411.dp)
        assertNear("right edge", page.width - 32.dp, word.right)
        assertNear("foot of AM", 180.dp + (if (isLarger) 11.6.dp else 9.6.dp), word.bottom)
    }

    @Test
    fun theSentenceIsUnderTheTime() = atBothSizes("keys-time-typed") { page, isLarger ->
        val capital = inkBox(page, 228.dp..262.dp, 20.dp..38.dp)
        assertNear("left edge", 32.dp, capital.left)
        val foot = if (isLarger) 245.dp + 8.2.dp else 243.dp + 6.8.dp
        assertNear("foot", foot, capital.bottom)
    }

    private companion object {
        val KeysTop = 292.dp

        /** The display is 431 pixels to the inch, and a dp is 2.625 of them. */
        const val MM_A_DP = 2.625 / 431 * 25.4

        /** The phone is 152.1 mm tall, with as much of it under the display as over it. */
        const val FRAME_UNDER_DISPLAY_MM = (152.1 - 914 * MM_A_DP) / 2
    }
}
