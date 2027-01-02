package io.github.glw907.semaphone.slauncher

import android.app.Instrumentation
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.Lifecycle
import io.github.glw907.semaphone.phone.Quiet
import io.github.glw907.semaphone.phone.QuietChoice
import io.github.glw907.semaphone.phone.QuietState
import java.time.Instant
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf

/** A line that only Quiet's page has, and one that only "Morning starts" has. */
private const val ON_QUIET = "Until morning"
private const val ON_MORNING = "5:00 AM"

/** Quiet's two pages in its one activity, opened and left as a person does it. */
@RunWith(RobolectricTestRunner::class)
class QuietStackTest {
    @get:Rule
    val compose = createAndroidComposeRule<QuietActivity>()

    private val context: Context = RuntimeEnvironment.getApplication()
    private val opening = Intent(context, QuietActivity::class.java)

    /** Calls the activity as LineageOS does. */
    private val phone = Instrumentation()

    private fun openMorning() {
        compose.onNodeWithText("Morning starts").performClick()
        compose.onNodeWithText(ON_MORNING).assertIsDisplayed()
    }

    private fun back() =
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }

    private fun assertOnlyQuiet() {
        compose.onNodeWithText(ON_QUIET).assertIsDisplayed()
        compose.onNodeWithText(ON_MORNING).assertDoesNotExist()
    }

    @Test
    fun backAtQuietFinishesTheActivity() {
        compose.onNodeWithText(ON_QUIET).assertIsDisplayed()
        back()
        assertTrue(compose.activity.isFinishing)
    }

    @Test
    fun backAtMorningStartsReturnsToQuiet() {
        openMorning()
        back()
        assertOnlyQuiet()
        assertFalse(compose.activity.isFinishing)
    }

    @Test
    fun aNewIntentLeavesQuietAlone() {
        openMorning()
        compose.runOnUiThread {
            phone.callActivityOnNewIntent(compose.activity, opening)
        }
        assertOnlyQuiet()
        back()
        assertTrue(compose.activity.isFinishing)
    }

    /** LineageOS gives the new intent to the new activity before it draws. */
    @Test
    fun aNewIntentAfterLineageOsEndedTheAppLeavesQuietAlone() {
        openMorning()
        val saved = Bundle()
        compose.runOnUiThread { phone.callActivityOnSaveInstanceState(compose.activity, saved) }
        Robolectric.buildActivity(QuietActivity::class.java, opening).use { returned ->
            compose.activityRule.scenario.moveToState(Lifecycle.State.DESTROYED)
            returned.create(saved).start().restoreInstanceState(saved).newIntent(opening)
            returned.resume().visible()
            assertOnlyQuiet()
        }
    }

    @Test
    fun bothPagesAreThereAfterTheActivityIsMadeAgain() {
        openMorning()
        compose.activityRule.scenario.recreate()
        compose.onNodeWithText(ON_MORNING).assertIsDisplayed()
        back()
        assertOnlyQuiet()
    }

    /** Quiet's end passed while another app was in front, and no alarm ended it. */
    @Test
    fun comingBackReadsQuietAgain() {
        val notifications = context.getSystemService(NotificationManager::class.java)
        shadowOf(notifications).setNotificationPolicyAccessGranted(true)
        val quiet = phoneQuiet(context)
        compose.activityRule.scenario.moveToState(Lifecycle.State.STARTED)
        quiet.turnOn(QuietChoice.HOUR, until = Instant.now().minusSeconds(60))
        assertTrue(state(quiet) is QuietState.On)

        compose.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        compose.waitForIdle()

        assertEquals(QuietState.Off, state(quiet))
    }

    private fun state(quiet: Quiet) = runBlocking { quiet.state.first() }
}
