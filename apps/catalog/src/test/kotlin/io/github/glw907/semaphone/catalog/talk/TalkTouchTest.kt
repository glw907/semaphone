package io.github.glw907.semaphone.catalog.talk

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.TouchInjectionScope
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.talk.ConversationPage
import io.github.glw907.semaphone.design.talk.Turn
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
class TalkTouchTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private var turns by mutableStateOf(emptyList<Turn>())
    private var text by mutableStateOf("")
    private val tapped = mutableListOf<Turn>()
    private val state = LazyListState()

    private val dp get() = compose.density.density

    private fun show(opening: List<Turn>, keyboard: Dp = 0.dp) {
        turns = opening
        compose.setContent {
            PreviewPage(dark = false, keyboard = keyboard) {
                ConversationPage(
                    "Anna",
                    turns,
                    text,
                    onType = { text = it },
                    onSend = {
                        turns = turns + Turn.Mine(text)
                        text = ""
                    },
                    ghost = "Write",
                    onTurn = { tapped += it },
                    state = state
                )
            }
        }
        compose.waitForIdle()
    }

    private fun talk(count: Int) = List(count) {
        if (it % 2 == 0) Turn.Theirs(null, "Theirs $it") else Turn.Mine("Mine $it")
    }

    private fun turn(words: String) = compose.onNodeWithText(words)

    private fun SemanticsNodeInteraction.bounds() = fetchSemanticsNode().boundsInRoot

    private fun field() = compose.onNode(hasSetTextAction())

    private fun fieldTop() = field().bounds().top / dp

    private fun send() = compose.onNodeWithText("Send")

    private fun touch(gesture: TouchInjectionScope.() -> Unit) {
        compose.onRoot().performTouchInput(gesture)
        compose.waitForIdle()
    }

    private fun TouchInjectionScope.at(y: Int) = Offset(200.dp.toPx(), y.dp.toPx())

    private fun fling(from: Int, to: Int) = touch { swipe(at(from), at(to), durationMillis = 100) }

    /** Fails unless the lowest turn in view is whole at the foot of the turns' place. */
    private fun assertSettled() = assertEquals(0, state.firstVisibleItemScrollOffset)

    /** Fails unless a turn's words end over the field's. */
    private fun assertNewest(words: String) {
        assertEquals(0, state.firstVisibleItemIndex)
        assertSettled()
        val foot = turn(words).bounds().bottom / dp
        assertTrue("$words ends at $foot", foot > fieldTop() - 20 && foot <= fieldTop())
    }

    @Test
    fun thePageOpensAtItsNewestMessage() {
        show(talk(40))
        assertNewest("You: Mine 39")
        turn("Anna: Theirs 0").assertDoesNotExist()
    }

    @Test
    fun theFieldGrowsToFourLinesAndThenScrollsInsideItself() {
        show(talk(40), keyboard = 314.dp)
        val one = fieldTop()
        val foot = field().bounds().bottom
        val turnFoot = turn("You: Mine 39").bounds().bottom / dp
        for (lines in 2..6) {
            compose.runOnIdle { text = List(lines) { "Line $it" }.joinToString("\n") }
            compose.waitForIdle()
            val extra = 36 * (minOf(lines, 4) - 1)
            assertEquals("$lines lines", one - extra, fieldTop(), 1.5f)
            assertEquals("the foot stays", foot, field().bounds().bottom, 0.5f)
            val moved = turnFoot - turn("You: Mine 39").bounds().bottom / dp
            assertEquals("the turns give up the room", extra.toFloat(), moved, 1.5f)
        }
        val semantics = field().fetchSemanticsNode().config
        val scroll = semantics[SemanticsProperties.VerticalScrollAxisRange]
        assertEquals("two lines are out of view", 2 * 36 * dp, scroll.maxValue(), 4f)
    }

    @Test
    fun sendShowsWithTheFirstLetter() {
        show(talk(4), keyboard = 314.dp)
        send().assertDoesNotExist()
        compose.onNodeWithText("Write").assertExists()
        field().performTextInput("O")
        compose.waitForIdle()
        send().assertExists().assertHeightIsAtLeast(48.dp).assertWidthIsAtLeast(48.dp)
        compose.onNodeWithText("Write").assertDoesNotExist()
    }

    @Test
    fun spacesAloneCanNotBeSent() {
        show(talk(4))
        compose.runOnIdle { text = "  \n" }
        compose.waitForIdle()
        send().assertDoesNotExist()
    }

    @Test
    fun aTapOnSendSendsAndEmptiesTheField() {
        show(talk(40), keyboard = 314.dp)
        field().performTextInput("On my way")
        compose.waitForIdle()
        send().performClick()
        compose.waitForIdle()
        assertEquals(Turn.Mine("On my way"), turns.last())
        assertEquals("", typed())
        assertNewest("You: On my way")
    }

    @Test
    fun aTapOnATurnMarkedNotSentCallsOnTurn() {
        val unsent = Turn.Mine("On my way", notSent = true)
        show(talk(4) + unsent)
        turn("You: On my way. Not sent")
            .assertHeightIsAtLeast(48.dp)
            .assertWidthIsAtLeast(48.dp)
            .performClick()
        assertEquals(listOf<Turn>(unsent), tapped)
    }

    @Test
    fun aShortTurnIsEasyToTap() {
        show(listOf(Turn.Theirs(null, "Hi"), Turn.Mine("No")))
        for (words in listOf("Anna: Hi", "You: No")) {
            turn(words).assertHeightIsAtLeast(48.dp).assertWidthIsAtLeast(48.dp)
        }
    }

    @Test
    fun aNewTurnLeavesTheNewestMessageInView() {
        show(talk(40))
        compose.runOnIdle { turns = turns + Turn.Theirs(null, "I'm outside") }
        compose.waitForIdle()
        assertNewest("Anna: I'm outside")
    }

    @Test
    fun aNewTurnSlidesUpWithin300Milliseconds() {
        show(talk(40))
        val before = turn("You: Mine 39").bounds().top
        compose.mainClock.autoAdvance = false
        turns = turns + Turn.Theirs(null, "I'm outside")
        compose.mainClock.advanceTimeBy(112)
        val during = turn("You: Mine 39").bounds().top
        compose.mainClock.advanceTimeBy(240)
        val after = turn("You: Mine 39").bounds().top
        assertTrue("$before, $during, $after", during < before - 2 && during > after + 2)
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        assertEquals(after, turn("You: Mine 39").bounds().top, 0.5f)
    }

    @Test
    fun aTimeComesUpWithTheTurnUnderIt() {
        show(talk(40))
        compose.mainClock.autoAdvance = false
        turns = turns + Turn.Time("Today at 2:40 PM") + Turn.Theirs(null, "I'm outside")
        compose.mainClock.advanceTimeBy(64)
        turns = turns + Turn.Theirs(null, "By the gate")
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        assertNewest("Anna: By the gate")
    }

    @Test
    fun aNewTurnInAShortTalkIsAtTheFoot() {
        show(talk(2))
        compose.runOnIdle { turns = turns + Turn.Theirs(null, "I'm outside") }
        compose.waitForIdle()
        assertNewest("Anna: I'm outside")
    }

    @Test
    fun aNewTurnLeavesAReaderWhereTheyAre() {
        show(talk(40))
        fling(from = 300, to = 600)
        val lowest = state.layoutInfo.totalItemsCount - state.firstVisibleItemIndex
        assertNotEquals(40, lowest)
        compose.runOnIdle { turns = turns + Turn.Theirs(null, "I'm outside") }
        compose.waitForIdle()
        assertEquals(lowest, state.layoutInfo.totalItemsCount - state.firstVisibleItemIndex)
        assertSettled()
        compose.runOnIdle { turns = turns + Turn.Mine("Coming") }
        compose.waitForIdle()
        assertNewest("You: Coming")
    }

    @Test
    fun theTurnsSettleWhole() {
        show(talk(40))
        fling(from = 300, to = 500)
        assertTrue(state.firstVisibleItemIndex > 0)
        assertSettled()
        touch {
            down(at(300))
            repeat(10) { moveBy(Offset(0f, 6.3.dp.toPx())) }
            advanceEventTime(300)
            move()
            up()
        }
        assertSettled()
        repeat(12) { fling(from = 250, to = 700) }
        turn("Anna: Theirs 0").assertExists()
        assertTrue(!state.canScrollForward)
    }

    @Test
    fun aTurnTallerThanItsPlaceStopsOnItsLines() {
        show(talk(20) + Turn.Theirs(null, List(40) { "Line $it" }.joinToString("\n")) + talk(1))
        fling(from = 300, to = 450)
        val long = state.layoutInfo.visibleItemsInfo.single { it.index == 1 }
        // From the foot of the turn to its words there are 10 of panel and 8 of space.
        val line = 34.3f * dp
        val past = (-long.offset - 18 * dp) / line
        assertTrue("lines past: $past", past > 1)
        assertEquals(Math.round(past).toFloat(), past, 0.05f)
    }

    @Test
    fun aTurnThatIsCutOffCanNotBeTapped() {
        show(talk(40))
        val highest = state.layoutInfo.visibleItemsInfo.last()
        assertTrue(highest.offset + highest.size > state.layoutInfo.viewportSize.height)
        touch { click(Offset(360.dp.toPx(), 134.dp.toPx())) }
        touch { click(Offset(40.dp.toPx(), 134.dp.toPx())) }
        assertEquals(emptyList<Turn>(), tapped)
    }

    @Test
    fun aScreenReaderCanScrollBack() {
        show(talk(40))
        // The list is laid out from its foot, so a screen reader scrolls it forward to go up.
        compose
            .onNode(hasScrollToIndexAction())
            .performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, 300 * dp) }
        compose.waitForIdle()
        assertTrue(state.firstVisibleItemIndex > 0)
        assertSettled()
    }

    private fun typed() = field().fetchSemanticsNode().config[SemanticsProperties.EditableText].text

    @Test
    fun typedWordsSurviveANewActivity() {
        fun show() = compose.activity.setContent { PreviewPage(dark = false) { TwoPeople() } }
        compose.runOnUiThread { show() }
        compose.waitForIdle()
        field().performTextInput("See you then")
        compose.waitForIdle()
        compose.runOnUiThread { compose.activity.recreate() }
        compose.runOnUiThread { show() }
        compose.waitForIdle()
        assertEquals("See you then", typed())
    }
}
