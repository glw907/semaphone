package io.github.glw907.semaphone.catalog.lists

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.accessibility.AccessibilityNodeInfo
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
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
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.frames.PlainPage
import io.github.glw907.semaphone.design.lists.ListPage
import io.github.glw907.semaphone.design.lists.OneLine
import io.github.glw907.semaphone.design.lists.rememberPageListState
import io.github.glw907.semaphone.design.stack.PageStack
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/** What a finger does to a list. Each place is in dp from the top left of the display. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ListsTouchTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val tapped = mutableListOf<String>()

    private fun show(larger: Boolean = false, page: @Composable BoxScope.() -> Unit) {
        compose.setContent { PreviewPage(dark = false, larger = larger, content = page) }
        compose.waitForIdle()
    }

    private fun touch(gesture: TouchInjectionScope.() -> Unit) {
        compose.onRoot().performTouchInput(gesture)
        compose.waitForIdle()
    }

    private fun TouchInjectionScope.at(x: Int, y: Int) = Offset(x.dp.toPx(), y.dp.toPx())

    private fun lines(): List<SemanticsNode> =
        compose.onAllNodes(hasClickAction()).fetchSemanticsNodes().sortedBy { it.top() }

    private fun SemanticsNode.top() = positionInRoot.y / compose.density.density

    private fun SemanticsNode.height() = size.height / compose.density.density

    /** The name of the entry whose top is at the top of the list. It fails when there is none. */
    private fun entryAtTop(larger: Boolean = false): String {
        // The middle of a page's first line is at 170, and a line is 60 high, or 72.
        val top = if (larger) 134f else 140f
        val line = lines().singleOrNull { abs(it.top() - top) < 0.5f }
        checkNotNull(line) { "No entry's top is at $top. The tops are ${lines().map { it.top() }}" }
        return line.spokenLines().single().substringBefore(",")
    }

    private fun swipeUp(length: Int, millis: Long) =
        touch { swipe(at(200, 800), at(200, 800 - length), millis) }

    /** The first name wraps, so an entry is cut off at the foot of the list until it rests. */
    @Composable
    private fun Counted(count: Int = 30) = ListPage("Counted", state = rememberPageListState()) {
        entry { OneLine("The first of a good many entries here", onTap = { tapped += "1" }) }
        entries((2..count).toList()) { OneLine("Entry $it", onTap = { tapped += "$it" }) }
    }

    @Test
    fun aShortSwipeSettlesOnAnEntry() = assertSettles(length = 95, millis = 400)

    @Test
    fun aMiddlingSwipeSettlesOnAnEntry() = assertSettles(length = 333, millis = 700)

    @Test
    fun aLongQuickSwipeSettlesOnAnEntry() = assertSettles(length = 610, millis = 120)

    private fun assertSettles(length: Int, millis: Long) {
        show { LongList(firstEntry = 0) }
        assertEquals("Bell", entryAtTop())
        swipeUp(length, millis)
        assertNotEquals("Bell", entryAtTop())
    }

    @Test
    fun theEndSettlesOnAnEntryToo() = assertEndSettles(larger = false)

    @Test
    fun theEndSettlesOnAnEntryWithLargerText() = assertEndSettles(larger = true)

    private fun assertEndSettles(larger: Boolean) {
        show(larger) { LongList(firstEntry = 0) }
        repeat(6) { swipeUp(600, 150) }
        val atEnd = entryAtTop(larger)
        val last = lines().last()
        assertEquals("Willow", last.spokenLines().single().substringBefore(","))
        assertTrue("${last.top()}", last.top() + last.height() <= 862f)
        swipeUp(300, 400)
        assertEquals("the end holds", atEnd, entryAtTop(larger))
    }

    @Test
    fun aListThatOpensAtItsLastEntryIsFilled() {
        show { LongList(firstEntry = 23) }
        // From there to the end is 672, and with the entry above it 732, which is over 722.
        assertEquals("Nightfall by the old stone mill", entryAtTop())
    }

    @Test
    fun anEntryTakenAwayAtTheEndLeavesTheListFilled() {
        val items = mutableStateListOf(*(1..30).map { "Entry $it" }.toTypedArray())
        show {
            ListPage("Blocked") {
                entry { OneLine("The first of a good many entries here", onTap = {}) }
                entries(items, key = { it }) { OneLine(it, onTap = {}) }
            }
        }
        repeat(6) { swipeUp(600, 150) }
        assertEquals("Entry 19", entryAtTop())
        compose.runOnIdle { items.removeAt(items.lastIndex) }
        compose.waitForIdle()
        assertEquals("Entry 18", entryAtTop())
    }

    @Test
    fun aLineActsWhenTheFingerLifts() {
        show { Counted() }
        touch { down(at(100, 260)) }
        assertEquals(emptyList<String>(), tapped)
        touch { up() }
        assertEquals(listOf("2"), tapped)
    }

    @Test
    fun aSwipeTapsNothing() {
        show { Counted() }
        swipeUp(300, 400)
        assertEquals(emptyList<String>(), tapped)
    }

    @Test
    fun anEntryThatIsHiddenTakesNoTap() {
        show { Counted() }
        // Eleven entries show, down to 836. The twelfth is laid out from there and is cut at 862.
        touch { click(at(100, 850)) }
        assertEquals(emptyList<String>(), tapped)
        touch { click(at(100, 825)) }
        assertEquals(listOf("11"), tapped)
    }

    @Test
    fun everyLineIsAtLeast48High() {
        show { ShortList() }
        val heights = lines().map { it.height() }
        assertEquals(4, heights.size)
        assertTrue("$heights", heights.all { it >= 48f })
    }

    /** Whether the twelfth name shows. Its capital starts at 856, and the list ends at 862. */
    private fun hasInkInTwelfthLine(): Boolean = compose.runOnUiThread {
        val view = compose.activity.window.decorView
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        val density = compose.density.density
        val row = (858 * density).toInt()
        val plain = bitmap.getPixel(0, row)
        (row..row + 1).any { y ->
            (0 until (200 * density).toInt()).any { x -> bitmap.getPixel(x, y) != plain }
        }
    }

    @Test
    fun anEntryThatIsCutOffFadesOutOnceTheListStops() {
        show { Counted() }
        assertFalse("before", hasInkInTwelfthLine())
        compose.mainClock.autoAdvance = false
        val root = compose.onRoot()
        root.performTouchInput {
            down(at(200, 700))
            moveBy(Offset(0f, -60f))
        }
        compose.mainClock.advanceTimeBy(300)
        assertTrue("while it moves", hasInkInTwelfthLine())
        root.performTouchInput {
            moveBy(Offset(0f, 60f))
            up()
        }
        // The list is back where it was, and stops at once or nearly.
        compose.mainClock.advanceTimeBy(80)
        assertTrue("half way through the fade", hasInkInTwelfthLine())
        compose.mainClock.advanceTimeBy(700)
        assertFalse("after it", hasInkInTwelfthLine())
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

    private fun wholeNames(larger: Boolean) = lines()
        .filter { it.top() > (if (larger) 133.5f else 139.5f) && it.top() + it.height() <= 862f }
        .map { it.spokenLines().single().substringBefore(",") }

    private fun assertReaderReachesEverything(larger: Boolean) {
        show(larger) { LongList(firstEntry = 0) }
        val pages = mutableListOf(wholeNames(larger))
        while (scrollByReader(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)) {
            assertEquals(wholeNames(larger).first(), entryAtTop(larger))
            pages += wholeNames(larger)
            check(pages.size < 20) { "The list never ends: $pages" }
        }
        assertEquals("$pages", Tones, pages.flatten().distinct())
        val back = mutableListOf(wholeNames(larger))
        while (scrollByReader(AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD)) {
            assertEquals(wholeNames(larger).first(), entryAtTop(larger))
            back += wholeNames(larger)
            check(back.size < 20) { "The list never begins: $back" }
        }
        assertEquals("Bell", entryAtTop(larger))
        assertEquals("$back", Tones.toSet(), back.flatten().toSet())
    }

    @Test
    fun aScreenReaderCanScrollToEveryEntry() = assertReaderReachesEverything(larger = false)

    @Test
    fun aScreenReaderCanScrollToEveryEntryWithLargerText() =
        assertReaderReachesEverything(larger = true)

    private fun assertKeepsItsPlace(swipes: Int) {
        val stack = mutableStateListOf("List")
        show {
            PageStack(stack) { page ->
                if (page == "List") LongList(firstEntry = 0) else PlainPage(page) {}
            }
        }
        repeat(swipes) { swipeUp(333, 300) }
        val before = entryAtTop()
        assertNotEquals("Bell", before)
        compose.runOnIdle { stack += "Another page" }
        compose.waitForIdle()
        assertTrue("the list is gone", lines().isEmpty())
        compose.runOnIdle { stack.removeAt(1) }
        compose.waitForIdle()
        assertEquals(before, entryAtTop())
    }

    @Test
    fun backReturnsToTheSameEntry() = assertKeepsItsPlace(swipes = 1)

    @Test
    fun backReturnsToTheSameEntryAtTheEnd() = assertKeepsItsPlace(swipes = 12)
}
