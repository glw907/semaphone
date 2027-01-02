package io.github.glw907.semaphone.catalog.calls

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.catalog.frames.assertNear
import io.github.glw907.semaphone.catalog.frames.atBothSizes
import io.github.glw907.semaphone.design.ink.Picture
import io.github.glw907.semaphone.design.ink.inkBox
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/**
 * Measures the pictures that `CallsPicturesTest` saved against "Measures" in the design rules. The
 * comment on `FramesMeasuresTest` says how a line's box gives the place of its ink.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CallsMeasuresTest {
    /** Reads a capital that is flat at the foot, on a serif line with its middle at [middle]. */
    private fun assertSerif(page: Picture, middle: Dp, size: Float, columns: ClosedRange<Dp>) {
        val rows = middle - (size * 0.38f).dp..middle + (size * 0.46f).dp
        val capital = inkBox(page, rows, columns)
        assertNear("foot", middle + (size * 0.436f).dp, capital.bottom)
    }

    private fun assertSans(page: Picture, middle: Dp, size: Float, columns: ClosedRange<Dp>) {
        val capital = inkBox(page, middle - 14.dp..middle + 14.dp, columns)
        assertNear("left edge", 32.dp, capital.left)
        assertNear("foot", middle + (size * 0.342f).dp, capital.bottom)
    }

    private fun nameSize(isLarger: Boolean) = if (isLarger) 34f else 28f

    private fun smallSize(isLarger: Boolean) = if (isLarger) 24f else 20f

    /** Half of a small line, 20 on 30, or 24 on 34 with larger text. */
    private fun halfSmall(isLarger: Boolean) = if (isLarger) 17.dp else 15.dp

    @Test
    fun aShortNameIs60() {
        for (state in listOf("ringing", "ringing-plain", "ringing-locked")) {
            atBothSizes("calls-$state") { page, isLarger ->
                val a = inkBox(page, 60.dp..128.dp, 20.dp..72.dp)
                assertNear("left edge", 32.dp, a.left)
                assertNear("foot", 92.dp + (60 * 0.436f).dp, a.bottom)
                val line = 134.dp + halfSmall(isLarger)
                assertSmallC(page, line, isLarger)
            }
        }
    }

    /** The "C" of "Calling" is round, and dips 0.012 of its size. */
    private fun assertSmallC(page: Picture, middle: Dp, isLarger: Boolean) {
        val c = inkBox(page, middle - 12.dp..middle + 12.dp, 20.dp..46.dp)
        assertNear("left edge", 32.dp, c.left)
        assertNear("foot", middle + (smallSize(isLarger) * 0.354f).dp, c.bottom)
    }

    @Test
    fun aLongNameWraps() = atBothSizes("calls-ringing-long") { page, isLarger ->
        assertNear("left edge", 32.dp, inkBox(page, 60.dp..108.dp).left)
        val v = inkBox(page, 118.dp..165.dp, 20.dp..62.dp)
        assertNear("second line", 32.dp, v.left)
        assertSmallC(page, 172.dp + halfSmall(isLarger), isLarger)
    }

    @Test
    fun aNumberIs48() = atBothSizes("calls-ringing-number") { page, isLarger ->
        // A "9" of this typeface is 0.72 of its size in height.
        assertNear("left edge", 32.dp, inkBox(page, 58.dp..112.dp).left)
        val middle = 115.dp + halfSmall(isLarger)
        assertSans(page, middle, smallSize(isLarger), 20.dp..47.dp)
    }

    @Test
    fun cornerWordsOfAnUnlockedPhone() = atBothSizes("calls-ringing") { page, _ ->
        assertWords(page, 812.dp)
    }

    @Test
    fun wordsOfALockedPhone() = atBothSizes("calls-ringing-locked") { page, _ ->
        assertWords(page, 750.dp)
    }

    /** Reads "Decline" and "Answer". */
    private fun assertWords(page: Picture, middle: Dp) {
        val rows = middle - 20.dp..middle + 20.dp
        assertNear("left edge", 32.dp, inkBox(page, rows, 0.dp..200.dp).left)
        assertNear("right edge", 379.dp, inkBox(page, rows, 210.dp..411.dp).right)
        assertSerif(page, middle, 34f, 20.dp..58.dp)
    }

    @Test
    fun theLineAndItsDiamond() = atBothSizes("calls-ringing-locked") { page, _ ->
        val diamond = inkBox(page, 790.dp..834.dp, 193.dp..218.dp)
        assertNear("across", 205.5.dp, (diamond.left + diamond.right) / 2)
        assertNear("down", 812.dp, (diamond.top + diamond.bottom) / 2)
        assertNear("width", 23.dp, diamond.right - diamond.left)
        assertNear("height", 23.dp, diamond.bottom - diamond.top)
        val left = inkBox(page, 806.dp..818.dp, 20.dp..194.dp)
        val right = inkBox(page, 806.dp..818.dp, 217.dp..400.dp)
        assertNear("left end", 32.dp, left.left)
        assertNear("right end", 379.dp, right.right)
        // The gap closes at 45 degrees, so the line's two edges leave it a little further out.
        assertNear("gap at the left", 184.dp, left.right)
        assertNear("gap at the right", 227.dp, right.left)
    }

    @Test
    fun theDiamondAndItsGapMoveTogether() = atBothSizes("calls-slider-partway") { page, _ ->
        val middle = 205.5.dp + 162.dp * 0.55f
        val diamond = inkBox(page, 790.dp..834.dp, middle - 13.dp..middle + 13.dp)
        assertNear("across", middle, (diamond.left + diamond.right) / 2)
        val before = inkBox(page, 806.dp..818.dp, 20.dp..middle - 12.dp)
        assertNear("gap", middle - 21.5.dp, before.right)
    }

    @Test
    fun theWordsAfterOneTap() = atBothSizes("calls-slider-tapped") { page, isLarger ->
        val middle = (if (isLarger) 686.dp else 688.dp) + halfSmall(isLarger)
        val words = inkBox(page, middle - 12.dp..middle + 14.dp)
        assertNear("right edge", 379.dp, words.right)
        val t = inkBox(page, middle - 12.dp..middle + 14.dp, words.left - 1.dp..words.left + 9.dp)
        assertNear("foot", middle + (smallSize(isLarger) * 0.342f).dp, t.bottom)
    }

    @Test
    fun declineAndText() {
        for ((state, tops) in mapOf("" to (660 to 660), "-locked" to (618 to 606))) {
            atBothSizes("calls-ringing$state") { page, isLarger ->
                val middle = if (isLarger) tops.second.dp + 36.dp else tops.first.dp + 30.dp
                assertSans(page, middle, if (isLarger) 27.5f else 23f, 20.dp..46.dp)
            }
        }
    }

    @Test
    fun theFirstChoiceStaysAt334() {
        for (state in listOf("", "-calling", "-dim", "-long", "-two", "-held")) {
            atBothSizes("calls-talking$state") { page, isLarger ->
                // The "M" of "Mute", the line after "Speaker", is flat at the foot.
                val row = if (isLarger) 72.dp else 60.dp
                assertSans(page, 334.dp + row, nameSize(isLarger), 20.dp..54.dp)
                // An "S" is round, and dips 0.012 of its size.
                val s = inkBox(page, 320.dp..350.dp, 20.dp..48.dp)
                assertNear("Speaker", 334.dp + (nameSize(isLarger) * 0.354f).dp, s.bottom)
            }
        }
    }

    @Test
    fun theSecondGroupIs46Below() = atBothSizes("calls-talking") { page, isLarger ->
        val row = if (isLarger) 72.dp else 60.dp
        assertSans(page, 334.dp + row * 3 + 46.dp, nameSize(isLarger), 20.dp..54.dp)
    }

    @Test
    fun aNoteUnderTheFirstLineMovesNoOther() {
        atBothSizes("calls-talking-sound") { page, isLarger ->
            val row = if (isLarger) 72.dp else 60.dp
            assertSans(page, 334.dp + row, nameSize(isLarger), 20.dp..54.dp)
            assertSans(page, 334.dp + row * 3 + 46.dp, nameSize(isLarger), 20.dp..54.dp)
        }
    }

    @Test
    fun theLineUnderANameInACall() {
        for ((state, top) in mapOf("" to 114.dp, "-long" to 164.dp)) {
            atBothSizes("calls-talking$state") { page, isLarger ->
                val middle = top + halfSmall(isLarger)
                // "Mobile" and "Work" both start with a flat letter, and a "W" has no side bearing.
                val capital = inkBox(page, middle - 12.dp..middle + 12.dp, 20.dp..44.dp)
                assertNear("left edge", 32.dp, capital.left)
                assertNear("foot", middle + (smallSize(isLarger) * 0.342f).dp, capital.bottom)
            }
        }
    }

    @Test
    fun theClockOfAnAlarmIsTheFirstScreens() {
        for (state in listOf("", "-plain")) {
            atBothSizes("calls-alarm$state") { page, isLarger ->
                // A "7" dips 0.018 of its size, and its edge is the clock's.
                val seven = inkBox(page, 90.dp..220.dp, 10.dp..100.dp)
                assertNear("left edge", 32.dp, seven.left)
                assertNear("clock", 211.dp + (144 * 0.018f).dp, seven.bottom)
                val day = inkBox(page, 240.dp..273.dp, 20.dp..52.dp)
                assertNear("day", if (isLarger) 269.dp else 265.dp, day.bottom)
                val date = inkBox(page, 281.dp..316.dp, 20.dp..48.dp)
                assertNear("date", if (isLarger) 311.dp else 301.dp, date.bottom)
            }
        }
    }

    @Test
    fun anAlarmsWords() = atBothSizes("calls-alarm") { page, _ ->
        assertNear("right edge", 379.dp, inkBox(page, 790.dp..840.dp, 210.dp..411.dp).right)
    }

    /** Black reaches all four corners, and under the navigation bar. */
    @Test
    fun aBlackPageIsBlackAllOver() = atBothSizes("calls-ringing-black") { page, _ ->
        assertNear("not black", 0.dp, page.pixels.count { it != BLACK }.dp)
    }

    private companion object {
        const val BLACK = 0xFF000000.toInt()
    }
}
