package io.github.glw907.semaphone.catalog.frames

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.design.ink.Picture
import io.github.glw907.semaphone.design.ink.inkBox
import io.github.glw907.semaphone.design.ink.savedPicture
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/**
 * Measures the pictures that `FramesPicturesTest` saved against "Measures" in the design rules. The
 * rows and columns each measure reads are only wide enough to hold the one thing it measures.
 *
 * The rules place a line by its box, and a picture shows only ink. So a height here is where the
 * typeface puts a flat capital in that box. Shippori Mincho has an ascent of 1.16, a descent of
 * 0.288, and capitals of 0.726 of its size. Zen Kaku Gothic New has 0.928, 0.244, and 0.7.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class FramesMeasuresTest {
    /** Reads the page [name] at normal size, then at Larger. */
    private fun atBothSizes(name: String, measure: (Picture, isLarger: Boolean) -> Unit) {
        measure(savedPicture("$name-light"), false)
        measure(savedPicture("$name-dark-larger"), true)
    }

    private fun assertNear(what: String, rule: Dp, measured: Dp) =
        assertEquals(what, rule.value, measured.value, 0.5f)

    /** Where a serif capital stands on a line with its middle at [middle]. */
    private fun serifBaseline(middle: Dp, size: Float) = middle + (size * 0.436f).dp

    private fun sansBaseline(middle: Dp, size: Float) = middle + (size * 0.342f).dp

    /** Reads the first capital of a title alone. Each is flat at the top or the foot. */
    private fun assertTitle(page: Picture, lineTop: Dp, line: Dp, size: Float) {
        val capital = inkBox(page, lineTop..lineTop + line, 20.dp..50.dp)
        val baseline = serifBaseline(lineTop + line / 2, size)
        assertNear("left edge", 32.dp, capital.left)
        assertNear("foot", baseline, capital.bottom)
        assertNear("top", baseline - (size * 0.726f).dp, capital.top)
    }

    @Test
    fun aTitleOfOneLineStandsAtTheMargin() = atBothSizes("frames-short-question") { page, _ ->
        assertTitle(page, lineTop = 54.dp, line = 57.dp, size = 48f)
    }

    @Test
    fun aLongTitleStandsOnTheSameBaseline() = atBothSizes("frames-two-line-title") { page, _ ->
        assertTitle(page, lineTop = 61.dp, line = 50.dp, size = 40f)
        // The second line, "saving?", has only small letters, so this reads just its left edge.
        assertNear("second line", 32.dp, inkBox(page, 120.dp..158.dp).left)
    }

    @Test
    fun theArrowOfATitleIsInTheMargin() = atBothSizes("frames-title-that-opens") { page, _ ->
        assertNear("left edge", 32.dp, inkBox(page, 60.dp..108.dp, 20.dp..60.dp).left)
        val arrow = inkBox(page, 60.dp..108.dp, 380.dp..411.dp)
        // It is drawn about one middle at both sizes, from 390 to 398 at normal size.
        assertNear("across", 394.dp, (arrow.left + arrow.right) / 2)
        assertNear("down", 89.dp, (arrow.top + arrow.bottom) / 2)
    }

    @Test
    fun theSentenceStandsUnderTheTitle() =
        atBothSizes("frames-title-that-opens") { page, isLarger ->
            val size = if (isLarger) 24f else 20f
            val line = if (isLarger) 34.dp else 30.dp
            val capital = inkBox(page, 114.dp..144.dp, 20.dp..46.dp)
            assertNear("left edge", 32.dp, capital.left)
            assertNear("foot", sansBaseline(114.dp + line / 2, size), capital.bottom)
        }

    @Test
    fun theFirstLineHasItsMiddleAt170() = atBothSizes("frames-words") { page, isLarger ->
        val size = if (isLarger) 27.5f else 23f
        val capital = inkBox(page, 152.dp..188.dp, 20.dp..47.dp)
        assertNear("left edge", 32.dp, capital.left)
        assertNear("foot", sansBaseline(170.dp, size), capital.bottom)
    }

    @Test
    fun cornerWordsStandAtTheMargins() = atBothSizes("frames-short-question") { page, _ ->
        assertCornerWords(page, middle = 812.dp)
    }

    @Test
    fun cornerWordsStandAboveTheKeyboard() = atBothSizes("frames-keyboard") { page, _ ->
        assertCornerWords(page, middle = 558.dp)
    }

    /** Reads "Cancel" and "Forget". Only the "F" is flat at the top and the foot. */
    private fun assertCornerWords(page: Picture, middle: Dp) {
        val rows = middle - 30.dp..middle + 30.dp
        assertNear("left edge", 32.dp, inkBox(page, rows, 0.dp..200.dp).left)
        val word = inkBox(page, rows, 210.dp..411.dp)
        assertNear("right edge", 379.dp, word.right)
        val capital = inkBox(page, rows, word.left - 2.dp..word.left + 12.dp)
        assertNear("foot", serifBaseline(middle, 34f), capital.bottom)
        assertNear("top", serifBaseline(middle, 34f) - (34 * 0.726f).dp, capital.top)
    }
}
