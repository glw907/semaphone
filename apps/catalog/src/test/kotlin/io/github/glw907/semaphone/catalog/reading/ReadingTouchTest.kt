package io.github.glw907.semaphone.catalog.reading

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.TouchInjectionScope
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextInputSelection
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.choices.OpenLine
import io.github.glw907.semaphone.design.frames.Corner
import io.github.glw907.semaphone.design.given
import io.github.glw907.semaphone.design.reading.Picture
import io.github.glw907.semaphone.design.reading.PicturesPage
import io.github.glw907.semaphone.design.reading.TextPage
import io.github.glw907.semaphone.design.reading.WritingPage
import io.github.glw907.semaphone.design.reading.samplePicture
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/** What a finger and the keyboard do. Each place is in dp from the top left of the display. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ReadingTouchTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun show(keyboard: Dp = 0.dp, page: @Composable BoxScope.() -> Unit) {
        compose.setContent { PreviewPage(dark = false, keyboard = keyboard, content = page) }
        compose.waitForIdle()
    }

    private fun touch(gesture: TouchInjectionScope.() -> Unit) {
        compose.onRoot().performTouchInput(gesture)
        compose.waitForIdle()
    }

    private fun TouchInjectionScope.at(x: Int, y: Int) = Offset(x.dp.toPx(), y.dp.toPx())

    /** Moves a finger from one height to another and holds it there, so that it flings nothing. */
    private fun drag(from: Int, to: Int) = touch {
        down(at(200, from))
        repeat(10) { moveTo(at(200, from + (to - from) * (it + 1) / 10)) }
        advanceEventTime(300)
        move()
        up()
    }

    private fun fling(from: Int, to: Int) =
        touch { swipe(at(200, from), at(200, to), durationMillis = 100) }

    private val dp get() = compose.density.density

    /** The pictures that show. The grid keeps a few more ready, which have no place yet. */
    private fun pictures() = compose
        .onAllNodes(hasClickAction())
        .fetchSemanticsNodes()
        .filter { it.layoutInfo.isPlaced && it.boundsInRoot.height > 0 }

    /** The places of the pictures that show, as far as the grid doesn't cut them off. */
    private fun cells(): List<Rect> = pictures().map { it.boundsInRoot }

    /** Fails unless the grid is whole rows from its top, 142 dp down, to its foot. */
    private fun assertWholeRows(count: Int = 5) {
        val tops = cells().map { it.top }.distinct()
        assertEquals("rows", count, tops.size)
        assertEquals("top", 142 * dp, tops.first(), 1.5f)
        for (cell in cells()) assertEquals("height", 135 * dp, cell.height, 1f)
    }

    private fun firstPicture() =
        pictures().first().config[SemanticsProperties.ContentDescription].single()

    @Test
    fun aTapOnAPictureOpensIt() {
        val opened = mutableListOf<Picture>()
        val pictures = List(30) { samplePicture(it) }
        show { PicturesPage("Photos", pictures, onOpen = { opened += it }) }
        touch { click(at(200, 350)) }
        assertEquals(listOf(pictures[4]), opened)
    }

    @Test
    fun eachPictureIsEasyToTap() {
        show { Pictures(count = 15) }
        for (shade in 0 until 15) {
            compose
                .onNodeWithContentDescription(samplePicture(shade).spoken)
                .assertHeightIsAtLeast(48.dp)
                .assertWidthIsAtLeast(48.dp)
        }
    }

    @Test
    fun theGridOpensOnWholeRows() {
        show { Pictures(count = 40) }
        assertWholeRows()
    }

    @Test
    fun aDragSettlesOnWholeRows() {
        show { Pictures(count = 40) }
        drag(from = 600, to = 440)
        assertWholeRows()
        assertEquals(samplePicture(3).spoken, firstPicture())
    }

    @Test
    fun aFlingSettlesOnWholeRows() {
        show { Pictures(count = 90) }
        fling(from = 700, to = 300)
        assertWholeRows()
        assertNotEquals(samplePicture(0).spoken, firstPicture())
    }

    @Test
    fun theEndOfTheGridIsWholeRows() {
        show { Pictures(count = 40) }
        repeat(8) { fling(from = 800, to = 200) }
        assertWholeRows()
        // Forty pictures make fourteen rows, and the last five start at the tenth.
        assertEquals(samplePicture(27).spoken, firstPicture())
    }

    @Test
    fun aScreenReaderScrollsByWholeRows() {
        show { Pictures(count = 40) }
        compose.onNode(hasScrollAction()).performSemanticsAction(SemanticsActions.ScrollBy) {
            it(0f, 300 * dp)
        }
        compose.waitForIdle()
        assertWholeRows()
        assertEquals(samplePicture(6).spoken, firstPicture())
    }

    @Test
    fun aLongTitleLeavesWholeRows() {
        show {
            PicturesPage(
                "Photos from the harbor in the summer",
                List(40) { samplePicture(it) },
                onOpen = {}
            )
        }
        val heights = cells().map { it.height }
        assertTrue(heights.isNotEmpty())
        for (height in heights) assertEquals(135 * dp, height, 1f)
    }

    private fun place(words: String) = compose.onNodeWithText(words).fetchSemanticsNode()

    /** How far the text has scrolled, in pixels. */
    private fun scrolled() = 152 * dp - place(LINES.first()).positionInRoot.y

    @Composable
    private fun Lines(onUnder: () -> Unit = {}) = TextPage("Lines", LINES) {
        OpenLine("Under", onTap = onUnder)
    }

    @Test
    fun aTextStopsWithALineAtItsTop() {
        show { Lines() }
        drag(from = 600, to = 480)
        // Each paragraph is one line of 36 and a space of 20, so the third line is 112 down.
        assertEquals(112 * dp, scrolled(), 2f)
    }

    @Test
    fun aFlungTextStopsWithALineAtItsTop() {
        show { Lines() }
        fling(from = 700, to = 500)
        val pitch = place(LINES[1]).positionInRoot.y - place(LINES[0]).positionInRoot.y
        assertTrue(scrolled() > 0)
        assertEquals(0f, (scrolled() + 1).mod(pitch), 2f)
    }

    @Test
    fun aLongTextCanBeReadToItsEnd() {
        var taps = 0
        show { Lines(onUnder = { taps++ }) }
        repeat(6) { fling(from = 800, to = 200) }
        val end = under().boundsInRoot
        assertTrue("ends at ${end.bottom / dp}", end.bottom <= 862 * dp)
        touch { click(end.center) }
        assertEquals(1, taps)
    }

    @Test
    fun whatIsCutOffUnderATextTakesNoTap() {
        var taps = 0
        // Twelve lines and their spaces end at 804, so what is under them is cut off at 862.
        show { TextPage("Lines", LINES.take(12)) { OpenLine("Under", onTap = { taps++ }) } }
        touch { click(at(100, 845)) }
        assertEquals(0, taps)
    }

    @Test
    fun aTextThatFitsHasNowhereToScroll() {
        // Nineteen lines and a space are 1858 pixels high, in a place of 1862.
        val paragraphs =
            listOf(10, 9).map { lines -> List(lines) { "Line" }.joinToString("\n") }
        show { TextPage("Lines", paragraphs) }
        val range = compose
            .onNode(hasScrollAction())
            .fetchSemanticsNode()
            .config[SemanticsProperties.VerticalScrollAxisRange]
        assertEquals(0f, range.maxValue())
    }

    private fun under() = compose.onNodeWithText("Under", substring = true).fetchSemanticsNode()

    private fun typed() = compose
        .onNode(hasSetTextAction())
        .fetchSemanticsNode()
        .config[SemanticsProperties.EditableText]
        .text

    @Test
    fun whatIsTypedGoesAfterTheWords() {
        var text by mutableStateOf("Two gallons")
        show { WritingPage("Paint", text, { text = it }, Corner("Save", onTap = {})) }
        compose.onNode(hasSetTextAction()).performTextInput(", satin")
        compose.waitForIdle()
        assertEquals("Two gallons, satin", text)
    }

    @Test
    fun wordsTheCallerChangesShow() {
        var text by mutableStateOf("Two gallons")
        show { WritingPage("Paint", text, { text = it }, Corner("Save", onTap = {})) }
        text = "Three gallons"
        compose.waitForIdle()
        assertEquals("Three gallons", typed())
    }

    @Test
    fun wordsThatComeBackLateLeaveTheTyping() {
        var text by mutableStateOf("Paint")
        val heard = mutableListOf<String>()
        show { WritingPage("Paint", text, { heard += it }, Corner("Save", onTap = {})) }
        val field = compose.onNode(hasSetTextAction())
        field.performTextInputSelection(TextRange.Zero)
        for (letter in listOf("a", "b", "c")) {
            field.performTextInput(letter)
            compose.waitForIdle()
            // The first words come back when the second are typed already.
            if (heard.size == 2) text = heard[0]
            compose.waitForIdle()
        }
        assertEquals("abcPaint", typed())
        for (words in heard.toList()) {
            text = words
            compose.waitForIdle()
            assertEquals("abcPaint", typed())
        }
        assertEquals(listOf("aPaint", "abPaint", "abcPaint"), heard)
    }

    @Test
    fun writtenWordsAreTheSameAfterRecreate() {
        fun show() = compose.activity.setContent { PreviewPage(dark = false) { Writing() } }
        compose.runOnUiThread { show() }
        compose.waitForIdle()
        compose.onNode(hasSetTextAction()).performTextInput(", and the gate too.")
        compose.waitForIdle()
        val written = typed()
        assertTrue(written.endsWith("last year, and the gate too."))
        compose.runOnUiThread { compose.activity.recreate() }
        compose.runOnUiThread { show() }
        compose.waitForIdle()
        assertEquals(written, typed())
    }

    @Test
    fun theCursorStaysAboveTheKeyboard() {
        var keyboard by mutableStateOf(0.dp)
        var wisteria = Color.Unspecified
        val text = List(40) { "Line ${it + 1}" }.joinToString("\n")
        compose.setContent {
            PreviewPage(dark = false, keyboard = keyboard) {
                wisteria = given.wisteria
                WritingPage("Lines", text, onType = {}, yes = Corner("Save", onTap = {}))
            }
        }
        compose.waitForIdle()
        keyboard = 314.dp
        compose.waitForIdle()
        val cursor = rowsOf(wisteria)
        assertTrue("cursor at $cursor", cursor.first > 152 * dp && cursor.last < 490 * dp)
    }

    /** The rows of the display, in pixels, that have any of [color] in them. */
    private fun rowsOf(color: Color): IntRange {
        val pixels = compose.onRoot().captureToImage().toPixelMap()
        val rows =
            (0 until pixels.height).filter { y ->
                (0 until pixels.width).any { x -> pixels[x, y] == color }
            }
        return rows.first()..rows.last()
    }
}

private val LINES = List(30) { "Line ${it + 1}" }
