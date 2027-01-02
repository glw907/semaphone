package io.github.glw907.semaphone.catalog.ink

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.design.ListTop
import io.github.glw907.semaphone.design.ink.Picture
import io.github.glw907.semaphone.design.ink.inkBox
import io.github.glw907.semaphone.design.ink.savedPicture
import org.junit.Assert.assertEquals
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

    /** From one clock to the next: its row, then the 44 between two groups. */
    private fun clockStep(isLarger: Boolean) = if (isLarger) 186.dp else 164.dp

    /** The rows of one line on the page of edges. */
    private fun edgeRow(row: Int, isLarger: Boolean): ClosedRange<Dp> {
        val height = if (isLarger) 72.dp else 60.dp
        val top = ListTop + height * row
        return top..top + height
    }

    /** From one baseline of a wrapped name to the next. */
    private fun lineStep(isLarger: Boolean) = if (isLarger) 42.dp else 36.dp

    @Test
    fun theClockStartsOnTheMargin() = atBothSizes("ink-clock") { picture, isLarger ->
        val lefts =
            List(3) { row ->
                val top = ListTop + clockStep(isLarger) * row
                inkBox(picture, top + 15.dp..top + 140.dp).left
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
        val top = ListTop + clockStep(isLarger) * 2
        val rows = top + 15.dp..top + 140.dp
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
        for (row in 3..4) {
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
    fun aChangedDigitMovesNoOther() = atBothSizes("ink-changing-digits") { picture, isLarger ->
        val height = if (isLarger) 102.dp else 86.dp
        val rows = 160.dp..225.dp
        val nextRows = rows.start + height..rows.endInclusive + height
        // The 8, the colon, and the 4 of 8:42 and of 8:41.
        for (columns in listOf(25.dp..62.dp, 63.dp..74.dp, 75.dp..107.dp)) {
            val before = inkBox(picture, rows, columns)
            val after = inkBox(picture, nextRows, columns)
            assertNear("left in $columns", before.left, after.left)
            assertNear("right in $columns", before.right, after.right)
        }
    }
}
