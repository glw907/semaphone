package io.github.glw907.semaphone.catalog.first

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.catalog.frames.assertNear
import io.github.glw907.semaphone.catalog.frames.atBothSizes
import io.github.glw907.semaphone.design.Page
import io.github.glw907.semaphone.design.ink.Picture
import io.github.glw907.semaphone.design.ink.inkBox
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/**
 * Measures the pictures that `FirstPicturesTest` saved against "The first screen and More" in the
 * design rules. It reads letters and digits with flat feet, because a round one reaches past its
 * line.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class FirstMeasuresTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    /** Reads the first letter of a line alone. */
    private fun assertLine(page: Picture, baseline: Dp, height: Dp, width: Dp) {
        val letter = inkBox(page, baseline - height..baseline + 3.dp, 20.dp..32.dp + width)
        assertNear("left edge at $baseline", 32.dp, letter.left)
        assertNear("foot at $baseline", baseline, letter.bottom)
    }

    private fun assertBattery(page: Picture, middle: Dp) {
        val words = inkBox(page, 10.dp..60.dp, 300.dp..411.dp)
        assertNear("right edge", page.width - 32.dp, words.right)
        // The first digit alone, since a percent sign is higher than one.
        val digit = inkBox(page, 10.dp..60.dp, words.left..words.left + 9.dp)
        assertNear("middle", middle, (digit.top + digit.bottom) / 2)
    }

    @Test
    fun theClockStandsAtTheMarginOn211() = atBothSizes("first-screen") { page, _ ->
        assertLine(page, 211.dp, height = 110.dp, width = 40.dp)
    }

    @Test
    fun theDayAndTheDateStandOnTheirLines() = atBothSizes("first-screen") { page, isLarger ->
        assertLine(page, if (isLarger) 269.dp else 265.dp, height = 24.dp, width = 14.dp)
        assertLine(page, if (isLarger) 311.dp else 301.dp, height = 24.dp, width = 14.dp)
    }

    @Test
    fun theTimeAndTheDateStayWhereTheyAreBesideAReminder() =
        atBothSizes("first-long-reminder") { page, isLarger ->
            val day = if (isLarger) 269.dp else 265.dp
            val letter = inkBox(page, day - 24.dp..day + 3.dp, 20.dp..46.dp)
            assertNear("the day's foot", day, letter.bottom)
        }

    @Test
    fun theFourNamesStand72ApartAndMoreOneStepUnderThem() = atBothSizes("first-screen") { page, _ ->
        assertLine(page, 553.dp, height = 40.dp, width = 20.dp)
        assertLine(page, 625.dp, height = 40.dp, width = 20.dp)
        assertLine(page, 697.dp, height = 40.dp, width = 20.dp)
        assertLine(page, 841.dp, height = 28.dp, width = 20.dp)
    }

    @Test
    fun theBatteryIsLevelWithTheCameraAndEndsAtTheMargin() {
        // The hole that PreviewPage gives has its center at 29.5.
        for (name in listOf("first-screen", "first-low-battery")) {
            atBothSizes(name) { page, _ ->
                assertBattery(page, middle = 29.5.dp)
            }
        }
    }

    @Test
    fun theBatteryFollowsACameraHoleAtAnotherHeight() {
        compose.setContent {
            Page(dark = false, cameraHole = DpOffset(100.dp, 40.dp)) { First() }
        }
        compose.waitForIdle()
        assertBattery(compose.drawn(), middle = 40.dp)
    }

    @Test
    fun theDotFollowsTheNameAndStands12AboveItsLine() = atBothSizes("first-screen") { page, _ ->
        val rows = 590.dp..626.dp
        val name = inkBox(page, rows, 20.dp..262.dp)
        val dot = inkBox(page, rows, name.right + 8.dp..300.dp)
        assertNear("gap", 14.dp, dot.left - name.right)
        assertNear("width", 10.dp, dot.right - dot.left)
        assertNear("middle", 625.dp - 12.dp, (dot.top + dot.bottom) / 2)
    }

    @Test
    fun theSmallLineEndsAtTheMarginOnTheLineOfMore() =
        atBothSizes("first-timer") { page, isLarger ->
            val letters = inkBox(page, 815.dp..850.dp, 300.dp..411.dp)
            val capital = inkBox(page, 815.dp..850.dp, letters.right - 14.dp..411.dp)
            assertNear("right edge", page.width - 32.dp, letters.right)
            assertNear("foot at ${if (isLarger) "24" else "20"}", 841.dp, capital.bottom)
        }

    @Test
    fun theSmallLinesDotEndsAtTheMarginLevelWithTheLetterBesideIt() =
        atBothSizes("first-reminder") { page, isLarger ->
            val rows = 815.dp..850.dp
            val dot = inkBox(page, rows, 369.dp..411.dp)
            assertNear("right edge", page.width - 32.dp, dot.right)
            assertNear("width", 8.dp, dot.right - dot.left)
            val capital = inkBox(page, rows, 350.dp..dot.left - 4.dp)
            assertNear("gap", 8.dp, dot.left - capital.right)
            val middles = (dot.top + dot.bottom) / 2 to (capital.top + capital.bottom) / 2
            assertNear("middle, larger $isLarger", middles.second, middles.first)
        }

    @Test
    fun aLongSmallLineLeaves24ClearAfterMore() = atBothSizes("first-long-reminder") { page, _ ->
        val rows = 815.dp..850.dp
        val word = inkBox(page, rows, 20.dp..108.dp)
        val line = inkBox(page, rows, 108.dp..411.dp)
        assertTrue("It starts at ${line.left}", line.left >= word.right + 24.dp)
        assertNear("right edge", page.width - 32.dp, line.right)
    }

    @Test
    fun moreIsATitleOverALineAsWideAsItself() = atBothSizes("first-more") { page, _ ->
        assertLine(page, 85.dp, height = 28.dp, width = 20.dp)
        val word = inkBox(page, 55.dp..90.dp, 20.dp..200.dp)
        val line = inkBox(page, 92.dp..104.dp, 20.dp..200.dp)
        assertNear("the line's left end", word.left, line.left)
        assertNear("the line's right end", word.right, line.right)
        assertNear("the line's top", 97.dp, line.top)
        assertNear("the line's thickness", 1.dp, line.bottom - line.top)
    }

    @Test
    fun tenNamesStand72ApartDownToTheFootOfThePage() = atBothSizes("first-more") { page, _ ->
        // Airline, Bank, Maps, Notes, and Photos.
        for (place in listOf(0, 1, 6, 7, 8)) {
            assertLine(page, 193.dp + 72.dp * place, height = 26.dp, width = 14.dp)
        }
    }

    @Test
    fun twelveNamesCloseUpInTheSamePlace() = atBothSizes("first-more-twelve") { page, _ ->
        // Airline, Authenticator, Bank, Mail, Maps, Notes, and Photos.
        for (place in listOf(0, 1, 2, 7, 8, 9, 10)) {
            assertLine(page, 193.dp + 648.dp / 11 * place, height = 26.dp, width = 14.dp)
        }
    }

    @Test
    fun aLongerListKeepsTheStepOfTwelveAndShowsAnArrow() =
        atBothSizes("first-more-longer") { page, _ ->
            // Bank, Mail, Maps, Notes, and Payments.
            for (place in listOf(2, 8, 9, 10, 11)) {
                assertLine(page, 193.dp + 648.dp / 11 * place, height = 26.dp, width = 14.dp)
            }
            val arrow = inkBox(page, 815.dp..850.dp, 340.dp..411.dp)
            assertNear("the arrow's middle", 372.dp, (arrow.left + arrow.right) / 2)
        }
}
