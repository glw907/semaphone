package io.github.glw907.semaphone.catalog.month

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.catalog.frames.assertNear
import io.github.glw907.semaphone.catalog.frames.atBothSizes
import io.github.glw907.semaphone.design.ink.Picture
import io.github.glw907.semaphone.design.ink.inkBox
import kotlin.math.hypot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/**
 * Measures the pictures that `MonthPicturesTest` saved against the drawing of the month page: seven
 * equal columns from 20 to 391, and weeks 62 high from 184.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MonthMeasuresTest {
    /** A digit's blank space at each side, in thousandths of its size: Regular, then Medium. */
    private val blanks =
        mapOf(
            '0' to (56 to 50),
            '1' to (72 to 62),
            '2' to (67 to 60),
            '3' to (53 to 48),
            '4' to (24 to 19),
            '5' to (51 to 45),
            '6' to (57 to 51),
            '7' to (65 to 59),
            '8' to (53 to 47),
            '9' to (57 to 51)
        )

    private fun digitSize(isLarger: Boolean) = if (isLarger) 27.5.dp else 23.dp

    private fun middleOf(column: Int) = ColumnWidth * column + 46.5.dp

    private fun assertDay(
        page: Picture,
        day: Int,
        column: Int,
        weekTop: Dp,
        isLarger: Boolean,
        isHeavy: Boolean
    ) {
        val size = digitSize(isLarger)
        val digits = "$day"
        val middle = middleOf(column)
        // This leaves out the circle and the line under today, which have tests of their own.
        val rows = weekTop + 18.dp..weekTop + 43.dp
        val ink = inkBox(page, rows, middle - 17.dp..middle + 17.dp)
        val half = size * (DIGIT_WIDTH * digits.length / 2000f)

        fun blank(digit: Char): Dp {
            val (regular, medium) = blanks.getValue(digit)
            return size * ((if (isHeavy) medium else regular) / 1000f)
        }
        val left = middle - half + blank(digits.first())
        val right = middle + half - blank(digits.last())
        assertNear("middle of $day", (left + right) / 2, (ink.left + ink.right) / 2)
        // Each side of a thin digit can fade by a pixel.
        val width = (ink.right - ink.left).value
        assertEquals("width of $day", (right - left).value, width, 0.8f)
        // These are flat at the foot and stand on the line.
        if (digits.all { it in "1247" }) {
            assertNear("foot of $day", weekTop + Week / 2 + size * 0.342f, ink.bottom)
        }
    }

    /** Checks a month of [length] days whose first is in the column [blank], from [top]. */
    private fun assertDays(
        page: Picture,
        blank: Int,
        length: Int,
        top: Dp,
        isLarger: Boolean,
        heavy: Set<Int>
    ) {
        for (day in 1..length) {
            val place = blank + day - 1
            assertDay(page, day, place % 7, top + Week * (place / 7), isLarger, day in heavy)
        }
    }

    @Test
    fun everyDayIsInItsColumnOfTheDrawing() = atBothSizes("month-chosen") { page, isLarger ->
        assertDays(page, blank = 2, length = 31, WeeksTop, isLarger, heavy = setOf(30, 31))
        // The fifth week, which would end at 902, is hidden.
        assertDays(page, 5, length = 23, JanuaryTop, isLarger, heavy = BusyInJanuary)
    }

    @Test
    fun aPageOpenedAtAMonthStartsWithIt() = atBothSizes("month-next") { page, isLarger ->
        assertDays(page, blank = 5, length = 31, WeeksTop, isLarger, heavy = BusyInJanuary)
    }

    @Test
    fun theLettersAreOverTheirColumns() = atBothSizes("month-chosen") { page, isLarger ->
        val size = if (isLarger) 24.dp else 20.dp
        val inkWidths = listOf(495, 603, 523, 786, 523, 438, 495)
        for ((column, width) in inkWidths.withIndex()) {
            val middle = middleOf(column)
            val ink = inkBox(page, 130.dp..178.dp, middle - 24.dp..middle + 24.dp)
            // An F has more space before it than after it.
            val shift = if (column == 5) size * 0.0275f else 0.dp
            assertNear("middle of letter $column", middle + shift, (ink.left + ink.right) / 2)
            assertNear("width of letter $column", size * (width / 1000f), ink.right - ink.left)
            if (column in 1..5) {
                assertNear("foot of letter $column", 154.dp + size * 0.342f, ink.bottom)
            }
        }
    }

    @Test
    fun theChosenDayHasACircle46Wide() = atBothSizes("month-chosen") { page, _ ->
        val top = JanuaryTop + Week
        val week = top..top + Week
        // The digit is darker than the circle, so each side is read without it.
        assertNear("left", 76.5.dp, inkBox(page, week, 74.dp..86.dp).left)
        assertNear("right", 122.5.dp, inkBox(page, week, 113.dp..125.dp).right)
        assertNear("top", top + 6.8.dp, inkBox(page, top..top + 15.dp, 74.dp..125.dp).top)
        val foot = inkBox(page, top + 45.dp..top + 60.dp, 74.dp..125.dp).bottom
        assertNear("foot", top + 52.8.dp, foot)
    }

    @Test
    fun todayHasALineUnderIt() = atBothSizes("month-today") { page, isLarger ->
        val size = digitSize(isLarger)
        val top = WeeksTop + Week * 4.5f + size * 0.342f + 6.dp
        val line = inkBox(page, top - 3.dp..top + 5.dp, 179.dp..232.dp)
        assertNear("top", top, line.top)
        assertNear("foot", top + 1.5.dp, line.bottom)
        assertNear("left", middleOf(3) - size * (DIGIT_WIDTH / 1000f), line.left)
        assertNear("right", middleOf(3) + size * (DIGIT_WIDTH / 1000f), line.right)
    }

    @Test
    fun theLineUnderAChosenTodayIsClearOfItsCircle() =
        atBothSizes("month-today-chosen") { page, isLarger ->
            val size = digitSize(isLarger)
            val week = WeeksTop + Week * 4
            val top = week + Week / 2 + size * 0.342f + 2.dp
            // Between the digits and the circle's foot, and inside its sides.
            val line = inkBox(page, top - 0.8.dp..top + 2.5.dp, 190.5.dp..220.5.dp)
            assertNear("foot", top + 1.5.dp, line.bottom)
            assertNear("left", middleOf(3) - size * (DIGIT_WIDTH / 1000f), line.left)
            assertNear("right", middleOf(3) + size * (DIGIT_WIDTH / 1000f), line.right)
            val across = (line.right - middleOf(3)).value
            val down = (line.bottom - week - 29.8.dp).value
            assertTrue("a corner of the line is near the circle", hypot(across, down) < 20.5f)
        }

    @Test
    fun theNextMonthsHeadingStandsUnderTheLastWeek() = atBothSizes("month-next") { page, _ ->
        // January has six weeks. The heading's line starts 22.1 below them, 57 high.
        val heading = inkBox(page, 582.dp..632.dp, 20.dp..52.dp)
        assertNear("left of the heading", 32.dp, heading.left)
        val middle = WeeksTop + Week * 6 + 50.6.dp
        assertNear("foot of its F", middle + 48.dp * SERIF_FOOT, heading.bottom)
    }

    private companion object {
        val ColumnWidth = 53.dp
        val WeeksTop = 184.dp

        /** A week of 62 is 162.75 pixels, and the phone draws it on 163. */
        val Week = 62.1.dp

        /** A heading and the space around it: 98 is 257.25 pixels, drawn on 258. */
        val Heading = 98.3.dp

        /** January under December's five weeks: 592 in the drawing. */
        val JanuaryTop = WeeksTop + Week * 5 + Heading
        const val DIGIT_WIDTH = 503

        /** From the middle of a serif line to its letters' feet, as a part of the text's size. */
        const val SERIF_FOOT = 0.436f
        val BusyInJanuary = setOf(4, 5, 7, 15, 20)
    }
}
