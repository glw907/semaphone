package io.github.glw907.semaphone.catalog.ink

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import io.github.glw907.semaphone.design.ink.Picture
import io.github.glw907.semaphone.design.ink.inkBox
import io.github.glw907.semaphone.design.ink.savedPicture
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/**
 * Measures the pictures that `InkPicturesTest` saved against the design rules. The rows and columns
 * each measure reads are only wide enough to hold the one thing it measures.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class InkMeasuresTest {
    /** Reads the page [name] at normal size, then at Larger. */
    private fun atBothSizes(name: String, measure: (Picture, isLarger: Boolean) -> Unit) {
        measure(savedPicture("$name-light"), false)
        measure(savedPicture("$name-dark-larger"), true)
    }

    private fun assertNear(what: String, rule: Dp, measured: Dp) =
        assertEquals(what, rule.value, measured.value, 0.5f)

    /** Where the parts of a plain page start: half a line over the first line's middle, at 170. */
    private fun partsTop(isLarger: Boolean) = if (isLarger) 134.dp else 140.dp

    /** The rows that hold one clock's digits. The next clock is a clock and a gap of 46 down. */
    private fun clockRows(row: Int, isLarger: Boolean): ClosedRange<Dp> {
        val top = partsTop(isLarger) + CLOCK_STEP * row
        return top + 20.dp..top + 145.dp
    }

    /** The rows that hold one line of the page of changing digits. */
    private fun digitRows(row: Int, isLarger: Boolean): ClosedRange<Dp> {
        val top = partsTop(isLarger) + 76.dp * row
        return top + 5.dp..top + 70.dp
    }

    /** The rows of one short entry on the page of edges, without the lines between the entries. */
    private fun edgeRow(row: Int, isLarger: Boolean): ClosedRange<Dp> {
        val height = if (isLarger) 72.dp else 60.dp
        val top = partsTop(isLarger) + height * row
        return top + 10.dp..top + height - 10.dp
    }

    /** From one baseline of a wrapped name to the next. */
    private fun lineStep(isLarger: Boolean) = if (isLarger) 42.dp else 36.dp

    @Test
    fun theClockStartsOnTheMargin() = atBothSizes("ink-clock") { picture, isLarger ->
        val lefts =
            List(3) { row ->
                inkBox(picture, clockRows(row, isLarger)).left
            }
        assertNear("2:29", 32.dp, lefts[0])
        assertNear("10:45", 32.dp, lefts[1])
        // A round digit reaches past the margin.
        assertNear("8:41", 31.25.dp, lefts[2])
    }

    @Test
    fun theClockStandsWhereItWasPlaced() = atBothSizes("ink-placed") { picture, _ ->
        // Only the 2, because a 9 reaches below the line that the digits stand on.
        val two = inkBox(picture, 90.dp..240.dp, 20.dp..98.dp)
        assertNear("foot", 211.dp, two.bottom)
        assertNear("left edge", 32.dp, two.left)
    }

    /**
     * Read from 8:41. The approved drawing moves a 2 after the colon 0.9 closer than the other
     * digits, so 2:29 doesn't show the rule.
     */
    @Test
    fun theColonSitsAtTheMiddleOfTheDigits() = atBothSizes("ink-clock") { picture, isLarger ->
        val rows = clockRows(2, isLarger)
        val hour = inkBox(picture, rows, 20.dp..100.dp)
        val colon = inkBox(picture, rows, 102.dp..130.dp)
        val minutes = inkBox(picture, rows, 132.dp..208.dp)
        // The 4, because a round 8 reaches below the line that the digits stand on.
        assertNear("middle", (minutes.top + minutes.bottom) / 2, (colon.top + colon.bottom) / 2)
        assertNear("space before", 13.5.dp, colon.left - hour.right)
        assertNear("space after", 13.5.dp, minutes.left - colon.right)
    }

    @Test
    fun wordsAtTheLeftStartOnTheMargin() = atBothSizes("ink-edges") { picture, isLarger ->
        for (row in 0..2) {
            val name = inkBox(picture, edgeRow(row, isLarger))
            assertNear("line $row", 32.dp, name.left)
        }
    }

    @Test
    fun wordsAtTheRightEndOnTheMargin() = atBothSizes("ink-edges") { picture, isLarger ->
        for (row in 0..1) {
            val word = inkBox(picture, edgeRow(row, isLarger))
            assertNear("line $row", 32.dp, picture.width - word.right)
        }
    }

    @Test
    fun eachLineOfWrappedWordsMeetsItsMargin() = atBothSizes("ink-placed") { picture, isLarger ->
        val step = lineStep(isLarger)
        for (line in 0..1) {
            val name = inkBox(picture, 375.dp + step * line..402.dp + step * line)
            assertNear("left of line $line", 32.dp, name.left)
            val word = inkBox(picture, 527.dp + step * line..554.dp + step * line)
            assertNear("right of line $line", 32.dp, picture.width - word.right)
        }
    }

    @Test
    fun theLinesOfANameStandOnTheirBaselines() = atBothSizes("ink-placed") { picture, isLarger ->
        // Each measure holds one letter that is flat where it stands: the K, then the h of "chairs"
        // or, at Larger text, the m of "small". A round letter reaches below the baseline.
        val first = inkBox(picture, 370.dp..410.dp, 30.dp..46.dp)
        assertNear("first line", 401.dp, first.bottom)
        val step = lineStep(isLarger)
        val flat = if (isLarger) 47.dp..73.dp else 45.dp..59.dp
        val second = inkBox(picture, 370.dp + step..410.dp + step, flat)
        assertNear("second line", step, second.bottom - first.bottom)
    }

    @Test
    fun aRoundLetterAsLargeAsATitleReachesPastTheMargin() = atBothSizes("ink-placed") { page, _ ->
        assertNear("Calendar", 31.6.dp, inkBox(page, 635.dp..690.dp).left)
    }

    @Test
    fun aColonInTheSerifIsRaised() = atBothSizes("ink-placed") { page, _ ->
        val rows = 705.dp..760.dp
        val colon = inkBox(page, rows, 56.dp..66.dp)
        val zero = inkBox(page, rows, 67.dp..90.dp)
        assertNear("middle", (zero.top + zero.bottom) / 2, (colon.top + colon.bottom) / 2)
    }

    /** An emoji's picture has a little blank inside its own space, so its edge is not exact. */
    @Test
    fun anEmojiIsDrawnWholeInsideItsMargins() = atBothSizes("ink-placed") { page, isLarger ->
        val rows = 780.dp..835.dp
        val alone = inkBox(page, rows, 0.dp..100.dp)
        val last = inkBox(page, rows, 337.dp..page.width)
        val size = if (isLarger) 34.dp else 28.dp
        for (emoji in listOf(alone, last)) assertTrue("$emoji", emoji.width > size)
        assertTrue("left ${alone.left}", alone.left in 31.5.dp..37.dp)
        assertTrue("right ${last.right}", page.width - last.right in 31.5.dp..37.dp)
    }

    /** Each other line differs from 8:42 in one digit, and a 1 is the narrowest there is. */
    @Test
    fun aChangedDigitMovesNoOther() = atBothSizes("ink-changing-digits") { picture, isLarger ->
        val eight = 25.dp..62.dp
        val colon = 63.dp..74.dp
        val four = 75.dp..107.dp
        val two = 108.dp..140.dp
        val unchanged =
            mapOf(
                1 to listOf(eight, colon, four),
                2 to listOf(eight, colon, two),
                3 to listOf(colon, four, two)
            )
        for ((line, places) in unchanged) {
            for (columns in places) {
                val before = inkBox(picture, digitRows(0, isLarger), columns)
                val after = inkBox(picture, digitRows(line, isLarger), columns)
                assertNear("left in $columns of line $line", before.left, after.left)
                assertNear("right in $columns of line $line", before.right, after.right)
            }
        }
    }

    private companion object {
        val CLOCK_STEP = 190.dp
    }
}
