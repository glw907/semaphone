package io.github.glw907.semaphone.dialer

import android.content.Intent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import io.github.glw907.semaphone.dialer.state.CurrentCalls
import io.github.glw907.semaphone.dialer.state.OneCall
import io.github.glw907.semaphone.dialer.state.Stage
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.android.controller.ActivityController
import org.robolectric.shadows.ShadowLooper

@RunWith(RobolectricTestRunner::class)
class CallActivityTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    private val ringing = OneCall(1, "Anna Beck", Stage.RINGING)
    private val calls = FakeCalls(ringing)
    private var shown = 0
    private val page: ActivityController<CallActivity> by lazy {
        Robolectric.buildActivity(CallActivity::class.java)
    }

    private fun open() {
        CurrentCalls.calls.value = calls
        CurrentCalls.onPageShown = { shown++ }
        page.setup()
        ShadowLooper.idleMainLooper()
    }

    @After
    fun close() {
        CurrentCalls.calls.value = null
        CurrentCalls.onPageShown = null
        page.close()
    }

    @Test
    fun aRingingCallCanBeAnsweredOrDeclined() {
        open()
        compose.onNodeWithText("Anna Beck").assertIsDisplayed()
        compose.onNodeWithText("Answer. Calling you").performClick()
        compose.onNodeWithText("Decline").performClick()
        assertEquals(listOf(1), calls.answered)
        assertEquals(listOf(1), calls.ended)
    }

    @Test
    fun anAnsweredCallCanBeEnded() {
        calls.all.value = listOf(ringing.copy(stage = Stage.LIVE))
        open()
        compose.onNodeWithText("End. In a call").performClick()
        assertEquals(listOf(1), calls.ended)
    }

    @Test
    fun theServiceHearsThatThePageShowsEachTimeItComesToTheFront() {
        open()
        assertEquals(1, shown)
        page.pause().newIntent(Intent()).resume()
        ShadowLooper.idleMainLooper()
        assertEquals(2, shown)
    }

    @Test
    fun backDoesNothingWhileItRings() {
        open()
        page.get().onBackPressedDispatcher.onBackPressed()
        compose.waitForIdle()
        assertFalse(page.get().isFinishing)
    }

    @Test
    fun backKeepsACallGoing() {
        calls.all.value = listOf(ringing.copy(stage = Stage.LIVE))
        open()
        page.get().onBackPressedDispatcher.onBackPressed()
        compose.waitForIdle()
        assertFalse(page.get().isFinishing)
        assertTrue(calls.ended.isEmpty())
    }

    @Test
    fun itClosesWhenTelecomLetsTheServiceGo() {
        open()
        CurrentCalls.calls.value = null
        ShadowLooper.idleMainLooper()
        assertTrue(page.get().isFinishing)
    }

    @Test
    fun anOldPageInANewProcessClosesAtOnce() {
        page.create()
        assertTrue(page.get().isFinishing)
    }
}
