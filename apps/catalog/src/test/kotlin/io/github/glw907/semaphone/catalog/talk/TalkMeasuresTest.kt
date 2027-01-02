package io.github.glw907.semaphone.catalog.talk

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
 * Measures the pictures `TalkPicturesTest` saved against "Measures" in the design rules, and
 * against the drawings where the rules give no number. `FramesMeasuresTest` says how a line's
 * middle gives its letters' foot.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TalkMeasuresTest {
    @Test
    fun theTitleIsOnItsLine() = atBothSizes("talk-two-people") { page, _ ->
        val capital = inkBox(page, 54.dp..111.dp, 20.dp..62.dp)
        assertNear("foot", 82.5.dp + (48 * 0.436f).dp, capital.bottom)
    }

    @Test
    fun theLineUnderTheFieldIsInItsPlace() = atBothSizes("talk-two-people") { page, isLarger ->
        val line = inkBox(page, 828.dp..840.dp)
        val top = if (isLarger) 834.dp else 831.dp
        assertNear("top", top, line.top)
        assertNear("left", 32.dp, line.left)
        assertNear("right", 379.dp, line.right)
    }

    @Test
    fun theLineStopsShortOfSend() = atBothSizes("talk-typing") { page, _ ->
        val line = inkBox(page, 576.dp..588.dp, 20.dp..290.dp)
        assertNear("left", 32.dp, line.left)
        assertNear("right", 282.dp, line.right)
    }

    @Test
    fun theNewestTurnIsJustOverTheField() = atBothSizes("talk-two-people") { page, isLarger ->
        val size = if (isLarger) 27.5f else 23f
        val line = if (isLarger) 39 else 34
        // The "T" of "That". The turn's words end 18 over the field's, whose top is at 792.
        val middle = 774.dp - line.dp / 2
        // The "g" further on goes under the line.
        val first = inkBox(page, middle - 14.dp..middle + 13.dp, 130.dp..200.dp)
        // The field and the turn each round to whole pixels, which adds up to almost 2 of them.
        assertEquals("foot", middle.value + size * 0.342f, first.bottom.value, 1f)
    }

    /** The turn ends in a "d", which would sit almost 2 further in with the font's blank left on. */
    @Test
    fun theOwnersWordsEndAtTheMargin() = atBothSizes("talk-short") { page, isLarger ->
        val middle = 774.dp - (if (isLarger) 39.dp else 34.dp) / 2
        val words = inkBox(page, middle - 14.dp..middle + 9.dp)
        // The page and the words each round to whole pixels, which adds up to almost 2 of them.
        assertEquals("right", 379f, words.right.value, 1f)
    }

    @Test
    fun theUpperArrowIsInItsPlace() = atBothSizes("talk-two-people") { page, isLarger ->
        val arrow = inkBox(page, 122.dp..138.dp, 384.dp..411.dp)
        assertNear("top", 128.dp, arrow.top)
        assertNear("left", if (isLarger) 386.dp else 387.dp, arrow.left)
    }
}
