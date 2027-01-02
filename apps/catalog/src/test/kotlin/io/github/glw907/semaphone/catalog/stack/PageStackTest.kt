package io.github.glw907.semaphone.catalog.stack

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.navigation3.runtime.NavKey
import io.github.glw907.semaphone.design.Page
import io.github.glw907.semaphone.design.SettingsPage
import io.github.glw907.semaphone.design.stack.PageStack
import io.github.glw907.semaphone.design.stack.rememberPageStack
import kotlinx.serialization.Serializable
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [37], qualifiers = "w411dp-h914dp-420dpi")
class PageStackTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val stack = mutableStateListOf(FIRST)

    private fun show(onBackAtFirst: (() -> Unit)? = null) = compose.setContent {
        Page { PageStack(stack, onBackAtFirst = onBackAtFirst) { SettingsPage(it) {} } }
    }

    private fun back(times: Int = 1) = compose.runOnUiThread {
        repeat(times) { compose.activity.onBackPressedDispatcher.onBackPressed() }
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
        back()
        assertTrue(compose.activity.isFinishing)
        assertEquals(listOf(FIRST), stack)
    }

    @Test
    fun backAtOnePageCallsWhatItWasGiven() {
        var calls = 0
        show(onBackAtFirst = { calls++ })
        compose.waitForIdle()
        back()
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
        back()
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
        back(times = 2)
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
        back()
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
        back()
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

@Serializable
internal data object Cities : NavKey

@Serializable
internal data class City(val name: String) : NavKey
