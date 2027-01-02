package io.github.glw907.semaphone.example

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class DeletePersonViewModelTest {
    @get:Rule val mainThread = MainThread()

    private val people = TestPeople().apply { finishRead(listOf(anna, sam)) }
    private lateinit var viewModel: DeletePersonViewModel

    @Before
    fun makeViewModel() {
        viewModel = DeletePersonViewModel(sam.id, people)
    }

    @Test
    fun deletesThePerson() = runTest {
        assertEquals(Work.None, viewModel.state.value)
        viewModel.delete()
        assertEquals(Work.Going, viewModel.state.value)
        assertEquals(Reading.Done(listOf(anna, sam)), people.all.value)
        people.finishSave(SaveResult.Done)
        assertEquals(Work.Done, viewModel.state.value)
        assertEquals(Reading.Done(listOf(anna)), people.all.value)
    }

    @Test
    fun deletesAgainAfterAFailure() = runTest {
        viewModel.delete()
        people.finishSave(SaveResult.Failed)
        assertEquals(Work.Failed, viewModel.state.value)
        assertEquals(Reading.Done(listOf(anna, sam)), people.all.value)
        viewModel.delete()
        people.finishSave(SaveResult.Done)
        assertEquals(Work.Done, viewModel.state.value)
    }

    @Test
    fun asksOnceHoweverOftenItIsTapped() = runTest {
        viewModel.delete()
        viewModel.delete()
        assertEquals(1, people.asked)
        people.finishSave(SaveResult.Done)
        viewModel.delete()
        assertEquals(1, people.asked)
    }
}
