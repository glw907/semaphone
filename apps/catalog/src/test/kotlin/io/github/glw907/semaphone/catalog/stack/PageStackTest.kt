package io.github.glw907.semaphone.catalog.stack

import androidx.activity.BackEventCompat
import androidx.activity.BackEventCompat.Companion.EDGE_LEFT
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.navigation3.runtime.NavKey
import io.github.glw907.semaphone.catalog.back
import io.github.glw907.semaphone.design.OpeningLine
import io.github.glw907.semaphone.design.Page
import io.github.glw907.semaphone.design.SettingsPage
import io.github.glw907.semaphone.design.stack.PageStack
import io.github.glw907.semaphone.design.stack.rememberPageStack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PageStackTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val stack = mutableStateListOf(FIRST)

    private fun show(onBackAtFirst: (() -> Unit)? = null) = compose.setContent {
        Page { PageStack(stack, onBackAtFirst = onBackAtFirst) { SettingsPage(it) {} } }
    }

    private fun drawn(page: String) =
        compose.onAllNodesWithText(page).fetchSemanticsNodes().isNotEmpty()

    /** Steps the stopped clock a frame at a time until [page] is there. */
    private fun waitFor(page: String) =
        compose.mainClock.advanceTimeUntil(timeoutMillis = 200) { drawn(page) }

    @Test
    fun backAtOnePageFinishesTheActivity() {
        show()
        compose.waitForIdle()
        compose.back()
        assertTrue(compose.activity.isFinishing)
        assertEquals(listOf(FIRST), stack)
    }

    @Test
    fun backAtOnePageCallsWhatItWasGiven() {
        var calls = 0
        show(onBackAtFirst = { calls++ })
        compose.waitForIdle()
        compose.back()
        compose.waitForIdle()
        assertEquals(1, calls)
        assertFalse(compose.activity.isFinishing)
        assertEquals(listOf(FIRST), stack)
    }

    @Test
    fun backAtTwoPagesLeavesOne() {
        var calls = 0
        stack.add(SECOND)
        show(onBackAtFirst = { calls++ })
        compose.onNodeWithText(SECOND).assertIsDisplayed()
        compose.back()
        compose.onNodeWithText(FIRST).assertIsDisplayed()
        assertEquals(listOf(FIRST), stack)
        assertEquals(0, calls)
        assertFalse(compose.activity.isFinishing)
    }

    @Test
    fun aSecondBackBeforeTheFirstIsDrawnKeepsTheLastPage() {
        stack.add(SECOND)
        show()
        compose.waitForIdle()
        compose.back(times = 2)
        compose.onNodeWithText(FIRST).assertIsDisplayed()
        assertEquals(listOf(FIRST), stack)
    }

    @Test
    fun aNewPageFadesIn() {
        show()
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        compose.runOnUiThread { stack.add(SECOND) }
        waitFor(SECOND)
        assertFadeFrom(FIRST, SECOND)
    }

    @Test
    fun backFadesToThePageBelow() {
        stack.add(SECOND)
        show()
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        compose.back()
        waitFor(FIRST)
        assertFadeFrom(SECOND, FIRST)
    }

    /** The fade takes 150 ms, and [new] has just appeared over or under [old]. */
    private fun assertFadeFrom(old: String, new: String) {
        compose.mainClock.advanceTimeBy(100)
        assertTrue("both pages 100 ms in", drawn(old) && drawn(new))
        compose.mainClock.advanceTimeBy(100)
        assertTrue("the new page 200 ms in", drawn(new))
        assertFalse("the old page 200 ms in", drawn(old))
    }

    @Test
    fun thePreviewOfBackKeepsThePagesSize() {
        stack.add(SECOND)
        show()
        val width = widthOf(SECOND)
        compose.runOnUiThread {
            val dispatcher = compose.activity.onBackPressedDispatcher
            dispatcher.dispatchOnBackStarted(swipe(0f))
            dispatcher.dispatchOnBackProgressed(swipe(0.4f))
        }
        compose.waitForIdle()
        assertTrue("both pages during the swipe", drawn(FIRST) && drawn(SECOND))
        // Navigation 3's own preview shrinks the page that leaves.
        assertEquals(width, widthOf(SECOND), 0.5f)
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.dispatchOnBackCancelled() }
        compose.waitForIdle()
        assertEquals(listOf(FIRST, SECOND), stack)
    }

    private fun widthOf(page: String) =
        compose.onNodeWithText(page).fetchSemanticsNode().boundsInRoot.width

    private fun swipe(progress: Float) = BackEventCompat(0f, 0f, progress, EDGE_LEFT)

    /** Shows a first page with a line that opens the second, and stops the clock. */
    private fun showLine() {
        compose.setContent {
            Page {
                PageStack(stack) { name ->
                    SettingsPage(name) {
                        if (name == FIRST) OpeningLine(LINE, "", onOpen = { stack.add(SECOND) })
                    }
                }
            }
        }
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
    }

    private fun tapLine() = compose.onNodeWithText(LINE).performTouchInput { click() }

    @Test
    fun aSecondTapBeforeThePageIsDrawnOpensThePageOnce() {
        showLine()
        tapLine()
        tapLine()
        assertEquals(listOf(FIRST, SECOND), stack)
    }

    @Test
    fun aSecondTapDuringTheFadeOpensThePageOnce() {
        showLine()
        tapLine()
        waitFor(SECOND)
        compose.mainClock.advanceTimeBy(64)
        tapLine()
        assertEquals(listOf(FIRST, SECOND), stack)
    }

    @Test
    fun aNewPageTakesATapDuringTheFade() {
        var taps = 0
        compose.setContent {
            Page {
                PageStack(stack) { name ->
                    SettingsPage(name) {
                        if (name == SECOND) OpeningLine(LINE, "", onOpen = { taps++ })
                    }
                }
            }
        }
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        compose.runOnUiThread { stack.add(SECOND) }
        waitFor(SECOND)
        compose.mainClock.advanceTimeBy(64)
        tapLine()
        assertTrue("still fading", drawn(FIRST))
        assertEquals(1, taps)
    }

    @Test
    fun thePageBelowTakesNoTapUntilTheFadeEnds() {
        stack.add(SECOND)
        showLine()
        compose.back()
        waitFor(FIRST)
        compose.mainClock.advanceTimeBy(64)
        tapLine()
        assertTrue("still fading", drawn(SECOND))
        assertEquals(listOf(FIRST), stack)
        compose.mainClock.advanceTimeBy(200)
        tapLine()
        assertEquals(listOf(FIRST, SECOND), stack)
    }

    @Test
    fun aPageTakesATapAgainAfterBack() {
        showLine()
        tapLine()
        compose.mainClock.autoAdvance = true
        compose.onNodeWithText(SECOND).assertIsDisplayed()
        compose.back()
        compose.waitForIdle()
        tapLine()
        assertEquals(listOf(FIRST, SECOND), stack)
    }

    @Test
    fun aPagesOwnBackGoesBeforeTheStacks() {
        var own = 0
        var atFirst = 0
        compose.setContent {
            Page {
                PageStack(stack, onBackAtFirst = { atFirst++ }) { name ->
                    BackHandler { own++ }
                    SettingsPage(name) {}
                }
            }
        }
        compose.waitForIdle()
        compose.back()
        compose.waitForIdle()
        assertEquals(1, own)
        assertEquals(0, atFirst)
    }

    @Test
    fun aPageKeepsItsSavedStateUnderAnother() {
        var made = 0
        compose.setContent {
            Page {
                PageStack(stack) { name ->
                    val kept = rememberSaveable { "$name ${++made}" }
                    SettingsPage(kept) {}
                }
            }
        }
        compose.onNodeWithText("$FIRST 1").assertIsDisplayed()
        compose.runOnUiThread { stack.add(SECOND) }
        compose.onNodeWithText("$SECOND 2").assertIsDisplayed()
        compose.back()
        compose.onNodeWithText("$FIRST 1").assertIsDisplayed()
    }

    @Test
    fun aStackOpenedAtADeeperPageWalksBackUp() {
        lateinit var opened: MutableList<NavKey>
        compose.setContent {
            opened = rememberPageStack(Cities, City(SECOND))
            Page { PageStack(opened) { SettingsPage(if (it is City) it.name else FIRST) {} } }
        }
        compose.onNodeWithText(SECOND).assertIsDisplayed()
        compose.back()
        compose.onNodeWithText(FIRST).assertIsDisplayed()
        assertEquals(listOf<NavKey>(Cities), opened.toList())
    }

    @Test
    fun eachPageKeepsItsViewModelUntilItLeaves() {
        val seen = mutableMapOf<String, Model>()
        compose.setContent {
            Page {
                PageStack(stack) { name ->
                    val owner = checkNotNull(LocalViewModelStoreOwner.current)
                    seen[name] = ViewModelProvider.create(owner)[Model::class]
                    SettingsPage(name) {}
                }
            }
        }
        compose.waitForIdle()
        val first = seen.getValue(FIRST)
        compose.runOnUiThread { stack.add(SECOND) }
        compose.waitForIdle()
        val second = seen.getValue(SECOND)
        assertNotSame(first, second)
        compose.back()
        compose.waitForIdle()
        assertSame(first, seen.getValue(FIRST))
        assertFalse(first.cleared)
        assertTrue(second.cleared)
    }

    @Test
    fun aSavedStackIsTheSameAfterTheActivityIsMadeAgain() {
        lateinit var saved: MutableList<NavKey>
        val open: (ComponentActivity) -> Unit = { activity ->
            activity.setContent {
                saved = rememberPageStack(Cities)
                Page {
                    PageStack(saved) { SettingsPage(if (it is City) it.name else FIRST) {} }
                }
            }
        }
        compose.activityRule.scenario.onActivity(open)
        compose.runOnIdle { saved.add(City(SECOND)) }
        compose.onNodeWithText(SECOND).assertIsDisplayed()
        val before = saved
        compose.activityRule.scenario.recreate()
        compose.activityRule.scenario.onActivity(open)
        compose.onNodeWithText(SECOND).assertIsDisplayed()
        assertNotSame(before, saved)
        assertEquals(listOf(Cities, City(SECOND)), saved.toList())
    }

    class Model : ViewModel() {
        var cleared = false

        override fun onCleared() {
            cleared = true
        }
    }
}

private const val FIRST = "Cities"
private const val SECOND = "Lisbon"
private const val LINE = "Open Lisbon"
