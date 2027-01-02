package io.github.glw907.semaphone.catalog.lines

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.catalog.frames.assertNear
import io.github.glw907.semaphone.catalog.frames.atBothSizes
import io.github.glw907.semaphone.design.ink.Picture
import io.github.glw907.semaphone.design.ink.inkBox
import kotlin.math.floor
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/**
 * Measures the pictures that `LinesPicturesTest` saved against "Measures" in the design rules. As
 * in `ListsMeasuresTest`, a height here is where the typeface puts a flat capital in its line.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class LinesMeasuresTest {
    /** The sizes from the rules. */
    private class Rules(isLarger: Boolean) {
        val nameSize = if (isLarger) 34f else 28f
        val nameLine = if (isLarger) 42.dp else 36.dp
        val wordsSize = if (isLarger) 27.5f else 23f
        val wordsLine = if (isLarger) 38.dp else 32.dp
        val smallSize = if (isLarger) 24f else 20f
        val smallLine = if (isLarger) 34.dp else 30.dp
        val twoRows = drawn(if (isLarger) 102.dp else 86.dp)
        val twoRowsWrapped = drawn(if (isLarger) 144.dp else 122.dp)
        val threeRows = drawn(if (isLarger) 142.dp else 120.dp)
        val threeRowsWrapped = drawn(if (isLarger) 184.dp else 156.dp)

        /** An entry's height is rounded down to whole pixels, so a page of them always fits. */
        private fun drawn(height: Dp) = (floor(height.value * DENSITY) / DENSITY).dp
    }

    /** Checks the first letter at the margin of the line whose middle is at [middle]. */
    private fun assertLine(page: Picture, what: String, middle: Dp, size: Float) {
        val half = (size * 0.45f).dp
        val letter = inkBox(page, middle - half..middle + half, 20.dp..(32 + size * 0.5f).dp)
        assertNear("left edge of $what", 32.dp, letter.left)
        assertNear("foot of $what", middle + (size * 0.342f).dp, letter.bottom)
    }

    @Test
    fun aNameAndItsSecondLine() = atBothSizes("lines-facts") { page, isLarger ->
        val rules = Rules(isLarger)
        // "Phone number", "Model", "LineageOS", and "Missed".
        for (entry in 0..3) {
            val name = 170.dp + rules.twoRows * entry
            assertLine(page, "name $entry", name, rules.nameSize)
        }
        // "Pixel 8a", under "Model".
        val second = 170.dp + rules.twoRows + (rules.nameLine + rules.smallLine) / 2
        assertLine(page, "second line", second, rules.smallSize)
    }

    @Test
    fun aNameThatIsAWholeLineWide() = atBothSizes("lines-calls") { page, isLarger ->
        val rules = Rules(isLarger)
        val name = 170.dp + rules.twoRows
        assertLine(page, "name", name, rules.nameSize)
        val extra = if (isLarger) rules.nameLine else 0.dp
        val second = name + extra + (rules.nameLine + rules.smallLine) / 2
        assertLine(page, "Missed twice", second, rules.smallSize)
    }

    @Test
    fun aTimeBesideOtherWordsIsOnTheirLine() = atBothSizes("lines-facts") { page, isLarger ->
        val rules = Rules(isLarger)
        val middle = 170.dp + rules.twoRows * 2 + (rules.nameLine + rules.smallLine) / 2
        // The "D" of "December 23", which comes after "24.0,".
        val columns = if (isLarger) 83.dp..95.dp else 75.dp..86.dp
        val letter = inkBox(page, middle - 9.dp..middle + 10.dp, columns)
        assertNear("foot", middle + (rules.smallSize * 0.342f).dp, letter.bottom)
        val before = inkBox(page, middle - 9.dp..middle + 10.dp, 20.dp..columns.start)
        assertNear("space", (rules.smallSize * 0.4f).dp, letter.left - before.right)
    }

    @Test
    fun aNameItsWordsAndItsTime() = atBothSizes("lines-messages") { page, isLarger ->
        val rules = Rules(isLarger)
        // "Elizabeth Montgomery-Hale", "Thanks for the soup!", and "Yesterday at 3:00 PM". With
        // Larger text the name takes two lines, and so does the one before it.
        val extra = if (isLarger) rules.nameLine else 0.dp
        val before = if (isLarger) rules.threeRowsWrapped else rules.threeRows
        val name = 170.dp + rules.threeRows + before
        assertLine(page, "name", name, rules.nameSize)
        val words = name + extra + (rules.nameLine + rules.wordsLine) / 2
        assertLine(page, "words", words, rules.wordsSize)
        val time = words + (rules.wordsLine + rules.smallLine) / 2
        assertLine(page, "time", time, rules.smallSize)
    }

    @Test
    fun theFirstNameOfThreeLinesHasItsMiddleAt170() =
        atBothSizes("lines-messages") { page, isLarger ->
            val rules = Rules(isLarger)
            assertLine(page, "Anna", 170.dp, rules.nameSize)
            val last = 170.dp + rules.nameLine / 2 + rules.wordsLine + rules.smallLine / 2
            assertLine(page, "New", last, rules.smallSize)
        }

    @Test
    fun aNameOnTwoLinesMakesItsEntryOneLineHigher() =
        atBothSizes("lines-long-names") { page, isLarger ->
            val rules = Rules(isLarger)
            val next = 170.dp + rules.twoRowsWrapped
            assertLine(page, "the name after it", next, rules.nameSize)
            val second = 170.dp + rules.nameLine * 1.5f + rules.smallLine / 2
            assertLine(page, "Monday", second, rules.smallSize)
            // Three entries of two rows and one of three stand above the last one. With Larger text
            // it doesn't fit on the page, and `aNameItsWordsAndItsTime` measures the same height.
            if (!isLarger) {
                val last = 170.dp + rules.twoRowsWrapped * 3 + rules.threeRowsWrapped
                assertLine(page, "the name after three rows", last, rules.nameSize)
            }
        }
}

/** How many pixels of a picture there are to one dp. */
private const val DENSITY = 2.625f
