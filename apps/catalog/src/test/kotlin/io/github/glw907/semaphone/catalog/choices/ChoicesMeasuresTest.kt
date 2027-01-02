package io.github.glw907.semaphone.catalog.choices

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.catalog.frames.assertNear
import io.github.glw907.semaphone.catalog.frames.atBothSizes
import io.github.glw907.semaphone.design.ink.Picture
import io.github.glw907.semaphone.design.ink.inkBox
import kotlin.math.roundToInt
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/**
 * Measures the pictures that `ChoicesPicturesTest` saved against "Measures" in the design rules.
 * `FramesMeasuresTest` says how the height of a flat capital follows from its line.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ChoicesMeasuresTest {
    /**
     * The measures that Larger text changes. The height of a line is the nearest whole pixel to the
     * rule's, so that the tenth line of a page can be measured as closely as the first.
     */
    private class Measures(isLarger: Boolean) {
        /**
         * The top of the first line, which has its middle at 170. That is 134 or 140, and the head
         * of the page ends on the pixel nearest to it, or just above it where two are as near.
         */
        val first = ((if (isLarger) 352 else 367) / PIXELS).dp
        val line = (if (isLarger) 72.dp else 60.dp).onPixels()
        val name = if (isLarger) 34f else 28f
        val small = if (isLarger) 24f else 20f
        val noteLine = if (isLarger) 33.dp else 28.dp
        val headingLine = if (isLarger) 34.dp else 30.dp
        val trackMiddle = if (isLarger) 40.8.dp else 34.dp

        /** The top of a note on a line of 60, from the top of the line. */
        val note = line - 11.dp

        /** From the top of a line to where its name stands. */
        val nameFoot = line / 2 + foot(name)

        /** From the top of a line to the middle of the capitals of a value. */
        val valueMiddle = nameFoot - (small * 0.35f).dp

        fun foot(size: Float) = (size * 0.342f).dp
    }

    private fun measure(pictures: String, check: Measures.(Picture) -> Unit) =
        atBothSizes(pictures) { page, isLarger -> Measures(isLarger).check(page) }

    private val gap = 46.dp.onPixels()

    /** The ink in a line of 60, or of 72. */
    private fun Measures.inkIn(page: Picture, top: Dp, columns: ClosedRange<Dp>) =
        inkBox(page, top..top + line, columns)

    private fun Measures.assertName(page: Picture, top: Dp) {
        val capital = inkIn(page, top, 20.dp..44.dp)
        assertNear("left edge of a name", 32.dp, capital.left)
        assertNear("foot of a name", top + nameFoot, capital.bottom)
        assertNear("top of a name", top + nameFoot - (name * 0.7f).dp, capital.top)
    }

    private fun Measures.assertNoteLine(page: Picture, lineTop: Dp) {
        val capital = inkBox(page, lineTop..lineTop + noteLine, 20.dp..40.dp)
        assertNear("left edge of a note", 32.dp, capital.left)
        assertNear("foot of a note", lineTop + noteLine / 2 + foot(small), capital.bottom)
    }

    /** "For an hour", then "Morning starts" under a note of two lines and a gap. */
    @Test
    fun namesStandAtTheMargin() = measure("choices-quiet") { page ->
        assertName(page, first + line)
        assertName(page, first + line * 3 + noteLine * 2 + gap)
    }

    @Test
    fun aValueEndsAtTheMarginOnTheNamesBaseline() = measure("choices-quiet") { page ->
        val top = first + line * 3 + noteLine * 2 + gap
        // The "M" of "7:00 AM".
        val capital = inkIn(page, top, 368.dp..385.dp)
        assertNear("right edge", page.width - 32.dp, capital.right)
        assertNear("foot", top + nameFoot, capital.bottom)
        assertNear("top", top + nameFoot - (small * 0.7f).dp, capital.top)
    }

    /** "Ends at 7:00 AM" and, in ochre, "Give it a name first." */
    @Test
    fun aNoteStandsCloseUnderItsName() {
        measure("choices-quiet") { page -> assertNoteLine(page, first + line * 2 + note) }
        measure("choices-event") { page ->
            val noteTop = first + note
            val capital = inkBox(page, noteTop..noteTop + noteLine, 20.dp..46.dp)
            assertNear("left edge", 32.dp, capital.left)
            // A "G" is round, and reaches as far over its line as under it.
            val middle = noteTop + noteLine / 2 + foot(small) - (small * 0.35f).dp
            assertNear("middle", middle, (capital.top + capital.bottom) / 2)
        }
    }

    /** Beside the "M" of "7:00 AM". */
    @Test
    fun theArrowIsLevelWithTheValueBesideIt() = measure("choices-quiet") { page ->
        val top = first + line * 3 + noteLine * 2 + gap
        val value = inkIn(page, top, 368.dp..385.dp)
        val arrow = inkIn(page, top, 385.dp..411.dp)
        assertNear("middle", (value.top + value.bottom) / 2, (arrow.top + arrow.bottom) / 2)
    }

    /** Beside a name alone on a line with a note, and beside "January 4" on one with no note. */
    @Test
    fun theArrowIsInTheMarginAtOneHeightOnEveryLine() = measure("choices-event") { page ->
        for (top in listOf(first, first + (line + noteLine) * 2 + gap)) {
            val arrow = inkIn(page, top, 384.dp..411.dp)
            assertNear("across", 394.dp, (arrow.left + arrow.right) / 2)
            assertNear("down", top + valueMiddle, (arrow.top + arrow.bottom) / 2)
        }
    }

    @Test
    fun aSliderIsOnTheNamesLine() = measure("choices-sound") { page ->
        // Alarms is full, and Music is empty.
        val full = inkIn(page, first + line, 210.dp..385.dp)
        assertNear("left", 221.dp, full.left)
        assertNear("right", 379.dp, full.right)
        assertNear("height when full", 7.dp, full.bottom - full.top)
        assertNear("down", first + line + trackMiddle, (full.top + full.bottom) / 2)
        val empty = inkIn(page, first + line * 2, 210.dp..385.dp)
        assertNear("width", 158.dp, empty.right - empty.left)
        assertNear("height when empty", 5.dp, empty.bottom - empty.top)
        // The filled part of Calls is stronger than the track, so only it counts as ink.
        val part = inkIn(page, first, 210.dp..385.dp)
        assertNear("70 percent", 158.dp * 0.7f, part.right - part.left)
    }

    @Test
    fun theBarsEndAtTheMarginOnTheNamesBaseline() = measure("choices-wifi") { page ->
        val top = first + line * 2 + gap * 2 + headingLine + 2.dp
        val bars = inkIn(page, top, 345.dp..385.dp)
        assertNear("left", 354.dp, bars.left)
        assertNear("right", 379.dp, bars.right)
        assertNear("tallest", 16.dp, bars.bottom - bars.top)
        assertNear("foot", top + nameFoot, bars.bottom)
    }

    /** "Nearby" is over the first of its lines. */
    @Test
    fun aHeadingStandsOverItsGroup() = measure("choices-wifi") { page ->
        val top = first + line * 2 + gap * 2
        val capital = inkBox(page, top..top + headingLine, 20.dp..44.dp)
        assertNear("left edge", 32.dp, capital.left)
        assertNear("foot", top + headingLine / 2 + foot(small), capital.bottom)
        assertName(page, top + headingLine + 2.dp)
    }

    @Test
    fun theArrowForMoreIsUnderTheEndOfTheLines() = atBothSizes("choices-event") { page, _ ->
        val arrow = inkBox(page, 743.dp..753.dp, 380.dp..411.dp)
        assertNear("across", 394.dp, (arrow.left + arrow.right) / 2)
        assertNear("down", 747.dp, (arrow.top + arrow.bottom) / 2)
    }
}

/** How many pixels of a picture are 1 dp. */
private const val PIXELS = 2.625f

/** The nearest height that is a whole number of pixels. */
private fun Dp.onPixels() = ((value * PIXELS).roundToInt() / PIXELS).dp
