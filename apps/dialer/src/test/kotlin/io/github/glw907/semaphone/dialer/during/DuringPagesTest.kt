package io.github.glw907.semaphone.dialer.during

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import io.github.glw907.semaphone.design.Page
import io.github.glw907.semaphone.dialer.state.FakeCalls
import io.github.glw907.semaphone.dialer.state.OneCall
import io.github.glw907.semaphone.dialer.state.Stage
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DuringPagesTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun anAnsweredCallCanBeEnded() {
        val calls = FakeCalls(OneCall(1, "Anna Beck", Stage.LIVE))
        val now = calls.all.value
        compose.setContent { Page { DuringPages(now, calls, onLeave = {}) } }

        compose.onNodeWithText("End. In a call").performClick()

        assertEquals(listOf(1), calls.ended)
    }
}
