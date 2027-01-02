package io.github.glw907.semaphone.catalog.lists

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.catalog.frames.assertNear
import io.github.glw907.semaphone.catalog.frames.atBothSizes
import io.github.glw907.semaphone.design.ink.Picture
import io.github.glw907.semaphone.design.ink.inkBox
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/**
 * Measures the pictures that `ListsPicturesTest` saved against "Measures" in the design rules. The
 * rules place a line by its box, so a height here is where Zen Kaku Gothic New puts a flat capital
 * in that box: its ascent is 0.928 of its size, and its descent 0.244.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ListsMeasuresTest {
    private fun nameSize(isLarger: Boolean) = if (isLarger) 34f else 28f

    /** A line of 60 is 157.5 pixels, and the phone draws it on 158. */
    private fun row(isLarger: Boolean) = if (isLarger) 72.dp else 60.19.dp

    /**
     * The middle of the first line under a gray sentence, where the rules start the list at 186.
     * They give no place for it with Larger text, and the head then ends a pixel or two lower.
     */
    private fun underSentence(isLarger: Boolean) = if (isLarger) 216.5.dp else 216.dp

    private fun secondRow(isLarger: Boolean) = if (isLarger) 42.dp else 36.dp

    private fun nameBaseline(middle: Dp, isLarger: Boolean) =
        middle + (nameSize(isLarger) * 0.342f).dp

    private fun hasInk(page: Picture, rows: ClosedRange<Dp>, columns: ClosedRange<Dp>) = try {
        inkBox(page, rows, columns)
        true
    } catch (_: IllegalStateException) {
        false
    }

    /** Reads the first capital of a name alone. */
    private fun assertName(page: Picture, middle: Dp, isLarger: Boolean) {
        val capital = inkBox(page, middle - 15.dp..middle + 15.dp, 20.dp..46.dp)
        assertNear("left edge at $middle", 32.dp, capital.left)
        assertNear("foot at $middle", nameBaseline(middle, isLarger), capital.bottom)
    }

    @Test
    fun namesStandAtTheMarginOneLineApart() = atBothSizes("lists-short") { page, isLarger ->
        val first = underSentence(isLarger)
        assertName(page, first, isLarger)
        assertName(page, first + row(isLarger), isLarger)
        assertName(page, first + row(isLarger) * 2, isLarger)
        assertName(page, first + row(isLarger) * 3 + secondRow(isLarger), isLarger)
    }

    @Test
    fun theFirstNameHasItsMiddleAt170() = atBothSizes("lists-long") { page, isLarger ->
        assertName(page, 170.dp, isLarger)
    }

    @Test
    fun theWordAtTheRightEndsAtTheMarginOnTheNamesBaseline() =
        atBothSizes("lists-short") { page, isLarger ->
            // The last letters of "Open" and "Closed" have flat feet.
            for (line in 1..2) {
                val middle = underSentence(isLarger) + row(isLarger) * line
                val letter = inkBox(page, middle - 15.dp..middle + 15.dp, 371.dp..385.dp)
                assertNear("right edge of line $line", 379.dp, letter.right)
                assertNear("foot of line $line", nameBaseline(middle, isLarger), letter.bottom)
            }
        }

    @Test
    fun aStateEndsAtTheMargin() = atBothSizes("lists-corner-word") { page, isLarger ->
        val middle = 170.dp + row(isLarger) * 4
        val word = inkBox(page, middle - 15.dp..middle + 15.dp, 300.dp..385.dp)
        assertNear("right edge", 379.dp, word.right)
    }

    @Test
    fun theThinLineRunsFromMarginToMargin() = atBothSizes("lists-short") { page, isLarger ->
        val top = underSentence(isLarger) + row(isLarger) / 2
        val line = inkBox(page, top - 4.dp..top + 4.dp)
        assertNear("left", 32.dp, line.left)
        assertNear("right", 379.dp, line.right)
        assertNear("top", top, line.top)
        assertNear("thickness", 1.dp, line.bottom - line.top)
    }

    @Test
    fun theEmptySentenceStandsWhereTheFirstNameWould() =
        atBothSizes("lists-empty") { page, isLarger ->
            val capital = inkBox(page, 152.dp..188.dp, 20.dp..46.dp)
            assertNear("left edge", 32.dp, capital.left)
            val size = if (isLarger) 27.5f else 23f
            assertNear("foot", 170.dp + (size * 0.342f).dp, capital.bottom)
        }

    /** @param entries how high the whole entries are together, by counting them in the picture. */
    private fun assertNothingUnder(name: String, entries: (isLarger: Boolean) -> Dp) =
        atBothSizes(name) { page, isLarger ->
            val foot = 170.dp - row(isLarger) / 2 + entries(isLarger)
            val lastName = inkBox(page, foot - row(isLarger) + 4.dp..foot, 20.dp..380.dp)
            assertEquals("a name in the last line", true, lastName.top > foot - row(isLarger))
            assertEquals(
                "ink under the last whole entry of $name",
                false,
                hasInk(page, foot + 1.dp..861.dp, 0.dp..380.dp)
            )
        }

    @Test
    fun nothingShowsUnderTheLastWholeEntryAtTheTop() = assertNothingUnder("lists-long") {
        if (it) 72.dp * 9 + 42.dp else 60.dp * 11 + 36.dp
    }

    @Test
    fun nothingShowsUnderTheLastWholeEntryInTheMiddle() = assertNothingUnder("lists-long-middle") {
        if (it) 72.dp * 9 + 42.dp else 60.dp * 11 + 36.dp
    }

    @Test
    fun nothingShowsUnderTheLastEntryAtTheEnd() = assertNothingUnder("lists-long-end") {
        if (it) 72.dp * 9 + 42.dp else 60.dp * 11 + 36.dp
    }

    /** @param up says whether there is an arrow at the top, and [down] one at the foot. */
    private fun assertArrows(name: String, up: Boolean, down: Boolean) =
        atBothSizes(name) { page, _ ->
            val margin = 381.dp..411.dp
            val top = 122.dp..140.dp
            val rest = 142.dp..900.dp
            assertEquals("an arrow up on $name", up, hasInk(page, top, margin))
            assertEquals("an arrow down on $name", down, hasInk(page, rest, margin))
            for (rows in listOfNotNull(top.takeIf { up }, rest.takeIf { down })) {
                val arrow = inkBox(page, rows, margin)
                assertNear("middle of the arrow", 394.dp, (arrow.left + arrow.right) / 2)
            }
        }

    @Test
    fun aListAtItsTopSaysThereIsMoreBelow() = assertArrows("lists-long", up = false, down = true)

    @Test
    fun aListInItsMiddleSaysThereIsMoreBothWays() =
        assertArrows("lists-long-middle", up = true, down = true)

    @Test
    fun aListAtItsEndSaysThereIsMoreAbove() =
        assertArrows("lists-long-end", up = true, down = false)

    @Test
    fun aListThatFitsHasNoArrow() = assertArrows("lists-short", up = false, down = false)

    @Test
    fun theArrowIs14By8() = atBothSizes("lists-long-middle") { page, isLarger ->
        if (isLarger) return@atBothSizes
        val arrow = inkBox(page, 122.dp..140.dp, 381.dp..411.dp)
        // The line is rounded off inside its place, so its tips are too faint to count.
        assertTrue("$arrow", arrow.left >= 387.dp && arrow.right <= 401.dp)
        assertTrue("$arrow", arrow.right - arrow.left >= 12.dp)
        assertNear("height", 7.5.dp, arrow.bottom - arrow.top)
    }
}
