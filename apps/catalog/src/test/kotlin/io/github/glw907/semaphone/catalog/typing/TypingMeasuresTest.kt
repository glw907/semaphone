package io.github.glw907.semaphone.catalog.typing

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.catalog.frames.assertNear
import io.github.glw907.semaphone.catalog.frames.atBothSizes
import io.github.glw907.semaphone.design.ink.Picture
import io.github.glw907.semaphone.design.ink.inkBox
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/**
 * Measures the pictures `TypingPicturesTest` saved against "Measures" in the design rules, and
 * against `design-typing.png` where the rules give no number. `FramesMeasuresTest` says how a
 * line's middle gives its letters' foot.
 *
 * The page rounds each space above the thin line to whole pixels, and together they put the line
 * half a dp low. So the line itself is held to 1 dp, and the words near it are measured from it.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TypingMeasuresTest {
    private fun sansBaseline(middle: Dp, size: Float) = middle + (size * 0.342f).dp

    private fun thinLine(page: Picture) = inkBox(page, 190.dp..200.dp)

    /** Checks the [foot] of some letters, on a page whose thin line ends at 194. */
    private fun assertUnderRule(page: Picture, rule: Dp, foot: Dp) =
        assertNear("foot from the thin line", rule - 194.dp, foot - thinLine(page).bottom)

    @Test
    fun theCornerWordStandsOverTheKeyboard() = atBothSizes("typing-name") { page, _ ->
        // The keyboard is 314 high, so its top is at 600 and the word's middle is 42 above that.
        val baseline = 558.dp + (34 * 0.436f).dp
        val word = inkBox(page, 528.dp..588.dp, 210.dp..411.dp)
        assertNear("right edge", 379.dp, word.right)
        assertNear("foot over the keyboard", 600.dp - baseline, 600.dp - word.bottom)
    }

    @Test
    fun theTypedNameIsOnItsLine() = atBothSizes("typing-name") { page, isLarger ->
        val size = if (isLarger) 34f else 28f
        val capital = inkBox(page, 146.dp..190.dp, 20.dp..46.dp)
        assertNear("left edge", 32.dp, capital.left)
        assertUnderRule(page, sansBaseline(167.dp, size), capital.bottom)
        assertNear("height", (size * 0.7f).dp, capital.bottom - capital.top)
    }

    @Test
    fun theThinLineRunsFromMarginToMargin() = atBothSizes("typing-empty") { page, _ ->
        val rule = thinLine(page)
        assertNear("left edge", 32.dp, rule.left)
        assertNear("right edge", 379.dp, rule.right)
        assertEquals("foot", 194f, rule.bottom.value, 1f)
        assertEquals("thickness", 1f, (rule.bottom - rule.top).value, 0.5f)
    }

    /** Reads the "T" that starts "This is public." */
    @Test
    fun theNoteIsUnderTheThinLine() = atBothSizes("typing-waiting") { page, isLarger ->
        val size = if (isLarger) 24f else 20f
        val middle = if (isLarger) 220.5.dp else 218.dp
        val capital = inkBox(page, 200.dp..238.dp, 20.dp..(if (isLarger) 45.dp else 43.dp))
        assertNear("left edge", 32.dp, capital.left)
        assertUnderRule(page, sansBaseline(middle, size), capital.bottom)
    }

    /**
     * Reads the "A" of "Anna". The first line's top is at 208, so its name's middle is half a line
     * further down.
     */
    @Test
    fun theListStartsUnderTheThinLine() = atBothSizes("typing-find-all") { page, isLarger ->
        val row = if (isLarger) 72.dp else 60.dp
        val size = if (isLarger) 34f else 28f
        val capital = inkBox(page, 208.dp..208.dp + row, 20.dp..46.dp)
        assertNear("left edge", 32.dp, capital.left)
        assertUnderRule(page, sansBaseline(208.dp + row / 2, size), capital.bottom)
    }

    /** Reads the "N" that starts "Nobody", whose line has its top at 216. */
    @Test
    fun theSentenceForNobodyIsUnderTheThinLine() =
        atBothSizes("typing-find-none") { page, isLarger ->
            val size = if (isLarger) 27.5f else 23f
            val middle = if (isLarger) 237.dp else 234.dp
            val capital = inkBox(page, middle - 18.dp..middle + 18.dp, 20.dp..46.dp)
            assertNear("left edge", 32.dp, capital.left)
            assertUnderRule(page, sansBaseline(middle, size), capital.bottom)
        }
}
