package io.github.glw907.semaphone.catalog.month

import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import android.view.accessibility.AccessibilityNodeInfo
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.TouchInjectionScope
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.catalog.frames.spoken
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.frames.PlainPage
import io.github.glw907.semaphone.design.month.Month
import io.github.glw907.semaphone.design.month.MonthPage
import io.github.glw907.semaphone.design.stack.PageStack
import java.time.LocalDate
import java.time.YearMonth
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.GraphicsMode

/** What a finger does. Each place is in dp from the top left of the display. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MonthTouchTest {
    /**
     * Runs what Compose leaves waiting when a page closes with the clock held. Robolectric throws
     * it away after each test, and Compose goes on waiting for it, so no page that a later class
     * opens would ever change. It goes outside [compose], which closes the page.
     */
    @get:Rule(order = 0)
    val nothingLeftWaiting = object : ExternalResource() {
        override fun after() = shadowOf(Looper.getMainLooper()).idle()
    }

    @get:Rule(order = 1)
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val picked = mutableListOf<LocalDate>()

    private fun show(larger: Boolean = false, page: @Composable BoxScope.() -> Unit) {
        compose.setContent { PreviewPage(dark = false, larger = larger, content = page) }
        compose.waitForIdle()
    }

    private fun touch(gesture: TouchInjectionScope.() -> Unit) {
        compose.onRoot().performTouchInput(gesture)
        compose.waitForIdle()
    }

    private fun TouchInjectionScope.at(x: Int, y: Int) = Offset(x.dp.toPx(), y.dp.toPx())

    private fun swipeUp(length: Int, millis: Long) =
        touch { swipe(at(200, 800), at(200, 800 - length), millis) }

    private fun swipeDown(length: Int, millis: Long) =
        touch { swipe(at(200, 200), at(200, 200 + length), millis) }

    private fun days(): List<SemanticsNode> =
        compose.onAllNodes(hasClickAction()).fetchSemanticsNodes()

    private fun SemanticsNode.top() = positionInRoot.y / compose.density.density

    /** The first day of the week at the top of the list. It fails when a week is cut off there. */
    private fun dayAtTop(): String {
        val week = days().filter { abs(it.top() - 184f) < 0.5f }
        val first = week.minByOrNull { it.positionInRoot.x }
        checkNotNull(first) { "No week is at 184. The tops are ${days().map { it.top() }}" }
        return first.spoken().single().split(", ").take(2).joinToString()
    }

    private fun title() = compose.onRoot().fetchSemanticsNode().spoken().first()

    @Test
    fun aTapOnADayGivesItsDate() {
        show { TodayOnly(onDay = { picked += it }) }
        touch { click(at(311, 215)) }
        touch { click(at(99, 685)) }
        assertEquals(listOf(LocalDate.of(2026, 12, 4), LocalDate.of(2027, 1, 4)), picked)
    }

    @Test
    fun aDayIsGivenWhenTheFingerLifts() {
        show { TodayOnly(onDay = { picked += it }) }
        touch { down(at(311, 215)) }
        assertEquals(emptyList<LocalDate>(), picked)
        touch { up() }
        assertEquals(listOf(LocalDate.of(2026, 12, 4)), picked)
    }

    @Test
    fun aBlankPlaceAndAHeadingTakeNoTap() {
        show { TodayOnly(onDay = { picked += it }) }
        touch { click(at(46, 215)) }
        touch { click(at(100, 545)) }
        assertEquals(emptyList<LocalDate>(), picked)
    }

    @Test
    fun aWeekThatIsHiddenTakesNoTap() {
        show { TodayOnly(onDay = { picked += it }) }
        // January 24's week is laid out from 840 and is cut off at 862.
        touch { click(at(46, 850)) }
        assertEquals(emptyList<LocalDate>(), picked)
        touch { click(at(46, 830)) }
        assertEquals(listOf(LocalDate.of(2027, 1, 17)), picked)
    }

    @Test
    fun theCircleMovesToTheDayTapped() {
        show { ChosenDay() }
        touch { click(at(311, 215)) }
        val words = compose.onRoot().fetchSemanticsNode().spoken().filter { "chosen" in it }
        assertEquals(listOf("Friday, December 4, chosen, button, tap to choose"), words)
        assertEquals("the page stays", "Tuesday, December 1", dayAtTop())
    }

    @Test
    fun everyDayIsAtLeast48EachWay() {
        for (larger in listOf(false, true)) {
            if (larger) compose.activityRule.scenario.recreate()
            show(larger) { TodayOnly() }
            val least = days().minOf { minOf(it.size.width, it.size.height) }
            assertTrue("$least pixels", least / compose.density.density >= 48f)
        }
    }

    @Test
    fun aShortSwipeSettlesOnAWeek() = assertSettles(length = 95, millis = 400)

    @Test
    fun aMiddlingSwipeSettlesOnAWeek() = assertSettles(length = 333, millis = 700)

    @Test
    fun aSwipeToTheHeadingSettlesOnAWeek() = assertSettles(length = 400, millis = 900)

    @Test
    fun aLongQuickSwipeSettlesOnAWeek() = assertSettles(length = 610, millis = 120)

    private fun assertSettles(length: Int, millis: Long) {
        show { TodayOnly() }
        assertEquals("Tuesday, December 1", dayAtTop())
        swipeUp(length, millis)
        assertNotEquals("Tuesday, December 1", dayAtTop())
    }

    @Test
    fun theTitleIsTheMonthOfTheWeekAtTheTop() {
        show { TodayOnly() }
        val seen = mutableListOf(title())
        repeat(40) {
            swipeUp(150, 600)
            assertEquals("${title()} over ${dayAtTop()}", monthAtTop(), title())
            seen += title()
        }
        assertEquals("$seen", 11, seen.distinct().size)
        repeat(20) { swipeDown(600, 120) }
        assertEquals("December, heading", title())
        assertEquals("Tuesday, December 1", dayAtTop())
    }

    private fun monthAtTop() = "${dayAtTop().substringAfter(", ").substringBefore(" ")}, heading"

    @Test
    fun theEndSettlesOnAWeekToo() {
        show { TodayOnly() }
        repeat(12) { swipeUp(600, 100) }
        val atEnd = dayAtTop()
        val last = days().maxBy { it.id }
        assertEquals("Tuesday, November 30", last.spoken().single().substringBefore(", button"))
        assertTrue("${last.top()}", last.top() + 62 <= 862f)
        swipeUp(300, 400)
        assertEquals("the end holds", atEnd, dayAtTop())
    }

    /** Whether anything shows between [from] and [until] in the first column. */
    private fun hasInk(from: Int, until: Int): Boolean = compose.runOnUiThread {
        val view = compose.activity.window.decorView
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        val density = compose.density.density

        fun pixels(from: Int, until: Int) = (from * density).toInt()..(until * density).toInt()
        val plain = bitmap.getPixel(0, 0)
        pixels(from, until).any { y -> pixels(25, 68).any { x -> bitmap.getPixel(x, y) != plain } }
    }

    @Test
    fun aWeekWhoseHeadingIsCutOffFadesOutOnceTheListStops() {
        // February 22's week is from 778 to 840, and March's heading under it would end at 938.
        val winter = List(3) { Month(YearMonth.of(2026, 1).plusMonths(it.toLong())) }
        show { MonthPage(winter, onDay = {}) }
        assertTrue("February 15", hasInk(730, 765))
        assertFalse("February 22 before", hasInk(780, 860))
        compose.mainClock.autoAdvance = false
        val root = compose.onRoot()
        root.performTouchInput {
            down(at(200, 700))
            moveBy(Offset(0f, -60f))
        }
        compose.mainClock.advanceTimeBy(300)
        assertTrue("February 22 while it moves", hasInk(780, 825))
        root.performTouchInput {
            moveBy(Offset(0f, 60f))
            up()
        }
        // The list is back where it was, and stops at once or nearly.
        compose.mainClock.advanceTimeBy(1000)
        assertFalse("February 22 after", hasInk(780, 860))
    }

    /** Asks the list to scroll, as a screen reader does, and says whether it could. */
    private fun scrollByReader(action: Int): Boolean {
        val list = compose.onNode(hasScrollAction()).fetchSemanticsNode()
        val done = compose.runOnUiThread {
            val view = (list.root as ViewRootForTest).view
            view.accessibilityNodeProvider.performAction(list.id, action, null)
        }
        compose.waitForIdle()
        return done
    }

    /** The days of each whole week that shows. */
    private fun wholeDays() = days()
        .filter { it.top() > 183.5f && it.top() + 62 <= 862.5f }
        .map { it.spoken().single().substringBefore(", button") }

    @Test
    fun aScreenReaderCanScrollToEveryDay() {
        val first = YearMonth.of(2026, 12)
        val months = List(3) { Month(first.plusMonths(it.toLong())) }
        show { MonthPage(months, onDay = {}) }
        val seen = wholeDays().toMutableSet()
        var pages = 1
        while (scrollByReader(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)) {
            dayAtTop()
            seen += wholeDays()
            check(++pages < 20) { "The list never ends" }
        }
        assertEquals(31 + 31 + 28, seen.size)
    }

    @Test
    fun backReturnsToTheSameWeek() {
        val stack = mutableStateListOf("Month")
        show {
            PageStack(stack) { page ->
                if (page == "Month") TodayOnly() else PlainPage(page) {}
            }
        }
        swipeUp(500, 300)
        val before = dayAtTop()
        assertNotEquals("Tuesday, December 1", before)
        compose.runOnIdle { stack += "Another page" }
        compose.waitForIdle()
        assertTrue("the month is gone", days().isEmpty())
        compose.runOnIdle { stack.removeAt(1) }
        compose.waitForIdle()
        assertEquals(before, dayAtTop())
    }

    @Test
    fun aPageThatLosesItsLastMonthsStillShowsWeeks() {
        var count by mutableIntStateOf(6)
        val first = YearMonth.of(2026, 12)
        show { MonthPage(List(count) { Month(first.plusMonths(it.toLong())) }, onDay = {}) }
        repeat(6) { swipeUp(600, 120) }
        compose.runOnIdle { count = 1 }
        compose.waitForIdle()
        assertEquals("December, heading", title())
        assertEquals("Tuesday, December 1", dayAtTop())
    }
}
