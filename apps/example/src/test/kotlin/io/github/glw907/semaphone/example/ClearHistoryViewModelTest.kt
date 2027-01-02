package io.github.glw907.semaphone.example

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ClearHistoryViewModelTest {
    @get:Rule val mainThread = MainThread()

    private val people = TestPeople().apply { finishRead(listOf(anna, sam)) }
    private val viewModel = ClearHistoryViewModel(sam.id, people)

    @Test
    fun clearsTheHistory() = runTest {
        assertEquals(Work.None, viewModel.state.value)
        viewModel.clearHistory()
        assertEquals(Work.Going, viewModel.state.value)
        assertEquals(Reading.Done(listOf(anna, sam)), people.all.value)
        people.finishSave(Saving.Done)
        assertEquals(Work.Done, viewModel.state.value)
        assertEquals(Reading.Done(listOf(anna, sam.copy(texts = 0, calls = 0))), people.all.value)
    }

    @Test
    fun clearsAgainAfterAFailure() = runTest {
        viewModel.clearHistory()
        people.finishSave(Saving.Failed)
        assertEquals(Work.Failed, viewModel.state.value)
        assertEquals(Reading.Done(listOf(anna, sam)), people.all.value)
        viewModel.clearHistory()
        people.finishSave(Saving.Done)
        assertEquals(Work.Done, viewModel.state.value)
    }

    @Test
    fun asksOnceForTwoTaps() = runTest {
        viewModel.clearHistory()
        viewModel.clearHistory()
        assertEquals(1, people.asked)
    }
}
