package io.github.glw907.semaphone.report

import androidx.lifecycle.SavedStateHandle
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ReportViewModelTest {
    private val saved = SavedStateHandle()
    private val phone = TestPhone()
    private val gitHub = TestGitHub()

    @Before
    fun standInForTheMainThread() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun putTheMainThreadBack() = Dispatchers.resetMain()

    private fun report(background: CoroutineDispatcher = UnconfinedTestDispatcher()) =
        ReportViewModel(saved, phone, gitHub, background)

    private fun afterSending(words: String): ReportState {
        val report = report()
        report.type(words)
        report.send()
        return report.state
    }

    private fun saying(note: String) = Outcome.entries.single { it.said == note }

    private fun notSent(note: String) = ReportState("Too quiet", outcome = saying(note))

    @Test
    fun aSentReportClearsTheLine() {
        assertEquals(ReportState(outcome = saying("Sent.")), afterSending("Too quiet"))
        assertEquals(1, gitHub.requests.size)
    }

    @Test
    fun withNoTokenTheWordsStayAndNothingIsSent() {
        phone.token = null
        assertEquals(notSent("Not sent. The phone needs the laptop."), afterSending("Too quiet"))
        assertEquals(0, gitHub.requests.size)
    }

    @Test
    fun withATokenGitHubRefusesTheWordsStay() {
        for (expired in listOf(401, 403, 404)) {
            gitHub.answer = expired
            assertEquals(
                notSent("Not sent. The phone needs the laptop."),
                afterSending("Too quiet")
            )
        }
    }

    @Test
    fun withNoConnectionTheWordsStay() {
        gitHub.answer = null
        assertEquals(notSent("No connection. Try again later."), afterSending("Too quiet"))
    }

    @Test
    fun afterAnyOtherAnswerTheWordsStay() {
        // 302 is a redirect, which the connection doesn't follow.
        for (answer in listOf(200, 302, 422, 500)) {
            gitHub.answer = answer
            assertEquals(notSent("GitHub didn't take it. Try later."), afterSending("Too quiet"))
        }
    }

    @Test
    fun nothingTypedIsNotSent() {
        assertEquals(
            ReportState(" \n", outcome = saying("Nothing to send. Type a few words.")),
            afterSending(" \n")
        )
        assertEquals(0, gitHub.requests.size)
    }

    @Test
    fun typingClearsTheNote() {
        phone.token = null
        val report = report()
        report.type("Too quiet")
        report.send()
        report.type("Too quiet!")
        assertEquals(ReportState("Too quiet!"), report.state)
    }

    @Test
    fun aSecondTapWhileSendingSendsNothingMore() {
        val background = StandardTestDispatcher()
        val report = report(background)
        report.type("Too quiet")
        report.send()
        report.send()
        assertEquals(ReportState("Too quiet", sending = true), report.state)
        background.scheduler.advanceUntilIdle()
        assertEquals(1, gitHub.requests.size)
    }

    @Test
    fun wordsTypedWhileSendingStay() {
        val background = StandardTestDispatcher()
        val report = report(background)
        report.type("Too quiet")
        report.send()
        report.type("Too quiet, and late")
        background.scheduler.advanceUntilIdle()
        assertEquals(ReportState("Too quiet, and late", outcome = saying("Sent.")), report.state)
    }

    @Test
    fun theWordsOutliveTheApp() {
        report().type("Too quiet")
        assertEquals(ReportState("Too quiet"), report().state)
    }
}
