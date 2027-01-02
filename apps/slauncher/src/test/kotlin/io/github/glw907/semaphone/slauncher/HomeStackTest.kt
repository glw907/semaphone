package io.github.glw907.semaphone.slauncher

import android.app.Instrumentation
import android.content.Intent
import android.os.Bundle
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.Lifecycle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

/** The home app's one page in its activity, left and returned to as a person does it. */
@RunWith(RobolectricTestRunner::class)
class HomeStackTest {
    @get:Rule(order = 0)
    val leavesNothingWaiting = LeavesNothingWaiting()

    @get:Rule(order = 1)
    val compose = createAndroidComposeRule<SlauncherActivity>()

    private val home =
        Intent(RuntimeEnvironment.getApplication(), SlauncherActivity::class.java)

    /** Calls the activity as LineageOS does. */
    private val phone = Instrumentation()

    /** The top of the word "More", in pixels. */
    private fun word() = compose.onNodeWithText("More").fetchSemanticsNode().positionInRoot.y

    private fun openMore() {
        compose.onNodeWithText("More").performClick()
        compose.waitForIdle()
        assertOnMore()
    }

    private fun back() {
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()
    }

    private fun pressHome() =
        compose.runOnUiThread { phone.callActivityOnNewIntent(compose.activity, home) }

    private fun moveTo(state: Lifecycle.State) = compose.activityRule.scenario.moveToState(state)

    private fun assertOnFirstScreen() = compose.onNodeWithText("Phone").assertIsDisplayed()

    private fun assertOnMore() = compose.onNodeWithText("Phone").assertIsNotDisplayed()

    @Test
    fun backOnTheFirstScreenChangesNothingAndTheActivityStays() {
        val before = word()
        back()
        back()

        assertEquals(before, word(), 0f)
        assertOnFirstScreen()
        assertFalse(compose.activity.isFinishing)
    }

    @Test
    fun backOnMoreReturnsToTheFirstScreen() {
        val before = word()
        openMore()
        assertTrue(word() < before)
        back()

        assertEquals(before, word(), 0f)
        assertOnFirstScreen()
        assertFalse(compose.activity.isFinishing)
    }

    @Test
    fun theHomeButtonOnMoreLowersItAsBackDoes() {
        val first = word()
        openMore()
        val top = word()
        compose.mainClock.autoAdvance = false
        pressHome()
        compose.mainClock.advanceTimeBy(100)
        assertTrue("${word()}", word() > top && word() < first)

        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        assertEquals(first, word(), 0f)
        assertOnFirstScreen()
    }

    @Test
    fun theHomeButtonInAnotherAppShowsTheFirstScreenFromTheStart() {
        val first = word()
        openMore()
        moveTo(Lifecycle.State.CREATED)
        compose.mainClock.autoAdvance = false
        pressHome()
        moveTo(Lifecycle.State.RESUMED)
        repeat(2) { compose.mainClock.advanceTimeByFrame() }

        assertEquals(first, word(), 0f)
    }

    @Test
    fun moreIsStillOpenAfterAnAppOpenedFromItCloses() {
        openMore()
        moveTo(Lifecycle.State.CREATED)
        moveTo(Lifecycle.State.RESUMED)
        compose.waitForIdle()

        assertOnMore()
    }

    @Test
    fun moreIsStillOpenAfterTheActivityIsMadeAgain() {
        openMore()
        compose.activityRule.scenario.recreate()
        assertOnMore()
        back()
        assertOnFirstScreen()
    }

    /** LineageOS gives the new intent to the new activity before it draws. */
    @Test
    fun theHomeButtonAfterLineageOsEndedTheAppShowsTheFirstScreen() {
        openMore()
        val saved = Bundle()
        compose.runOnUiThread { phone.callActivityOnSaveInstanceState(compose.activity, saved) }
        Robolectric.buildActivity(SlauncherActivity::class.java, home).use { returned ->
            moveTo(Lifecycle.State.DESTROYED)
            returned.create(saved).start().restoreInstanceState(saved).newIntent(home)
            returned.resume().visible()
            compose.waitForIdle()
            assertOnFirstScreen()
        }
    }
}
