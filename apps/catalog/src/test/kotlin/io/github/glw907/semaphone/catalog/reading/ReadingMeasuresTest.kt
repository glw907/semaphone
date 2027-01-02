package io.github.glw907.semaphone.catalog.reading

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.catalog.frames.assertNear
import io.github.glw907.semaphone.catalog.frames.atBothSizes
import io.github.glw907.semaphone.design.ink.inkBox
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/**
 * Measures the pictures `ReadingPicturesTest` saved against "Measures" in the design rules, and
 * against the drawings where the rules give no number. `FramesMeasuresTest` says how a line's
 * middle gives its letters' foot.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ReadingMeasuresTest {
    /** Reads the "P" of a title alone. */
    private fun assertTitle(name: String) = atBothSizes(name) { page, _ ->
        val capital = inkBox(page, 54.dp..111.dp, 20.dp..56.dp)
        val baseline = 82.5.dp + (48 * 0.436f).dp
        assertNear("left edge", 32.dp, capital.left)
        assertNear("foot", baseline, capital.bottom)
        assertNear("top", baseline - (48 * 0.726f).dp, capital.top)
    }

    /** Reads the "T" that starts the text, whose line has its middle at 170. */
    private fun assertFirstLine(name: String) = atBothSizes(name) { page, isLarger ->
        val size = if (isLarger) 27.5f else 23f
        val capital = inkBox(page, 152.dp..188.dp, 20.dp..46.dp)
        val baseline = 170.dp + (size * 0.342f).dp
        assertNear("left edge", 32.dp, capital.left)
        assertNear("foot", baseline, capital.bottom)
    }

    @Test
    fun theTitleOfATextIsOnItsLine() = assertTitle("reading-text-short")

    @Test
    fun theTitleOverWritingIsOnItsLine() = assertTitle("reading-writing")

    @Test
    fun theTitleOfPicturesIsOnItsLine() = assertTitle("reading-pictures-many")

    @Test
    fun theFirstLineOfATextHasItsMiddleAt170() = assertFirstLine("reading-text-short")

    @Test
    fun theFirstLineOfALongTextHasItsMiddleAt170() = assertFirstLine("reading-text-long")

    @Test
    fun theFirstLineOfWritingHasItsMiddleAt170() = assertFirstLine("reading-writing")

    @Test
    fun aParagraphIs20UnderTheLast() = atBothSizes("reading-text-short") { page, isLarger ->
        val line = if (isLarger) 42.dp else 36.dp
        val lines = if (isLarger) 4 else 3
        val middle = 170.dp + line * lines + 20.dp
        val foot = inkBox(page, middle - line / 2..middle + line / 2, 20.dp..45.dp).bottom
        val size = if (isLarger) 27.5f else 23f
        // Each line above is rounded up to a pixel, and the round "S" goes a little past its line.
        assertEquals("foot", (middle + (size * 0.342f).dp).value, foot.value, 2.5f)
    }

    @Test
    fun theGridIsInItsPlace() = atBothSizes("reading-pictures-many") { page, _ ->
        // The first picture of the fifth row, and the one to its right, alone.
        fun cell(columns: ClosedRange<Dp>, rows: ClosedRange<Dp>) = inkBox(page, rows, columns)
        val first = cell(0.dp..136.5.dp, 130.dp..278.5.dp)
        assertNear("top of the grid", 142.dp, first.top)
        assertNear("foot of the first row", 277.dp, first.bottom)
        assertNear("left edge", 0.dp, first.left)
        assertNear("right edge", 135.dp, first.right)
        val last = cell(274.5.dp..411.dp, 692.5.dp..840.dp)
        assertNear("left of the last column", 276.dp, last.left)
        assertNear("right of the last column", 411.dp, last.right)
        assertNear("foot of the grid", 829.dp, last.bottom)
    }

    @Test
    fun onePictureFillsItsPlace() = atBothSizes("reading-picture") { page, _ ->
        val picture = inkBox(page, 120.dp..700.dp)
        // It keeps its shape, and the display's width isn't a whole number of thirds.
        assertEquals("top", 142f, picture.top.value, 1f)
        assertEquals("foot", 690f, picture.bottom.value, 1f)
        assertNear("left edge", 0.dp, picture.left)
        assertNear("right edge", 411.dp, picture.right)
    }
}
