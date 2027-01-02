package io.github.glw907.semaphone.dialer

import android.content.Intent
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import io.github.glw907.semaphone.dialer.state.CurrentCalls
import io.github.glw907.semaphone.dialer.state.FakeCalls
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
        CurrentCalls.connect(calls) { shown++ }
        page.setup()
        ShadowLooper.idleMainLooper()
    }

    @After
    fun close() {
        CurrentCalls.release()
        page.close()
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
        CurrentCalls.release()
        ShadowLooper.idleMainLooper()
        assertTrue(page.get().isFinishing)
    }

    @Test
    fun itClosesOnceNoCallNeedsIt() {
        open()
        calls.all.value = listOf(ringing.copy(stage = Stage.ENDED))
        ShadowLooper.idleMainLooper()
        assertTrue(page.get().isFinishing)
    }

    @Test
    fun aFailureStaysAfterTheServiceUntilItIsRead() {
        open()
        calls.all.value = listOf(ringing.copy(stage = Stage.ENDED, failure = "The line is busy."))
        CurrentCalls.release()
        ShadowLooper.idleMainLooper()
        assertFalse(page.get().isFinishing)

        calls.all.value = emptyList()
        ShadowLooper.idleMainLooper()
        assertTrue(page.get().isFinishing)
    }

    @Test
    fun aNewCallTakesThePageOfOneThatFailed() {
        open()
        calls.all.value = listOf(ringing.copy(stage = Stage.ENDED, failure = "The line is busy."))
        CurrentCalls.release()
        val next = FakeCalls(ringing.copy(id = 2))
        CurrentCalls.connect(next) {}
        ShadowLooper.idleMainLooper()
        calls.all.value = emptyList()
        ShadowLooper.idleMainLooper()
        assertFalse(page.get().isFinishing)

        next.all.value = emptyList()
        ShadowLooper.idleMainLooper()
        assertTrue(page.get().isFinishing)
    }

    @Test
    fun anOldPageInANewProcessClosesAtOnce() {
        page.create()
        assertTrue(page.get().isFinishing)
    }
}
