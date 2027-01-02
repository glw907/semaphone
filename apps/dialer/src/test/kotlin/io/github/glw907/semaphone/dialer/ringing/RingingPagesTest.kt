package io.github.glw907.semaphone.dialer.ringing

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
class RingingPagesTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun aRingingCallCanBeAnsweredOrDeclined() {
        val calls = FakeCalls(OneCall(1, "Anna Beck", Stage.RINGING))
        val now = calls.all.value
        compose.setContent { Page { RingingPages(now, calls) } }

        compose.onNodeWithText("Answer. Calling you").performClick()
        compose.onNodeWithText("Decline").performClick()

        assertEquals(listOf(1), calls.answered)
        assertEquals(listOf(1), calls.ended)
    }
}
