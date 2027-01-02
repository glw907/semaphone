package io.github.glw907.semaphone.design.ink

import org.junit.Assert.assertEquals
import org.junit.Test

class ClockGapsTest {
    /** What goes between each digit, down, and the next one, across, in thousandths. */
    private val pairs =
        """
            0 1 2 3 4 5 6 7 8 9
        0 | 4 -30 -5 -7 2 9 3 -10 -3 7
        1 | -19 -53 -28 -30 -21 -14 -20 -33 -26 -16
        2 | 2 -32 -7 -9 0 7 1 -12 -5 5
        3 | -2 -36 -11 -13 -4 3 -3 -16 -9 1
        4 | 7 -27 -2 -4 5 12 6 -7 0 10
        5 | -2 -36 -11 -13 -4 3 -3 -16 -9 1
        6 | 1 -33 -8 -10 -1 6 0 -13 -6 4
        7 | -11 -45 -20 -22 -13 -6 -12 -25 -18 -8
        8 | -5 -39 -14 -16 -7 0 -6 -19 -12 -2
        9 | -4 -38 -13 -15 -6 1 -5 -18 -11 -1
        """.trimIndent().lines().drop(1).map { row ->
            row.substringAfter("| ").split(" ").map { it.toInt() }
        }

    @Test
    fun eachPairOfDigitsHasItsSpace() {
        for (first in 0..9) {
            for (second in 0..9) {
                assertEquals(
                    "$first$second",
                    listOf(0, pairs[first][second]),
                    clockGaps("$first$second")
                )
            }
        }
    }

    @Test
    fun eachDigitHasItsSpaceBeforeAColonAndAfterOne() {
        val before = listOf(-25, -68, -20, -25, 9, -25, -20, -35, -26, -31)
        val after = listOf(15, -19, 9, 14, 35, 22, 17, 11, 14, 26)
        for (digit in 0..9) {
            assertEquals("$digit:", listOf(0, before[digit]), clockGaps("$digit:"))
            assertEquals(":$digit", listOf(0, after[digit]), clockGaps(":$digit"))
        }
    }

    @Test
    fun aWholeTimeHasTheSpaceOfEachOfItsPairs() {
        assertEquals(listOf(0, -19, -25, 35, 12), clockGaps("10:45"))
    }

    @Test
    fun aNewMinuteMovesNeitherTheHourNorTheColon() {
        val kept = (0..59).map { clockGaps("12:%02d".format(it)).take(3) }
        assertEquals(1, kept.distinct().size)
    }

    @Test
    fun aCharacterThatIsNeitherADigitNorAColonAddsNoSpace() {
        assertEquals(listOf(0, 0, 0), clockGaps("٢:٢"))
        assertEquals(emptyList<Int>(), clockGaps(""))
    }
}
