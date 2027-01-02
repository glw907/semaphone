package io.github.glw907.semaphone.example

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class PersonViewModelTest {
    @get:Rule val mainThread = MainThread()

    private val people = TestPeople()

    private lateinit var viewModel: PersonViewModel

    @Before
    fun makeViewModel() {
        viewModel = PersonViewModel(sam.id, people)
    }

    @Test
    fun waitsForASlowRead() = runTest {
        watch(viewModel.state)
        assertEquals(Reading.Waiting, viewModel.state.value)
        people.finishRead(listOf(anna, sam))
        assertEquals(Reading.Done(PersonState(sam)), viewModel.state.value)
    }

    @Test
    fun readsAgainAfterAFailure() = runTest {
        watch(viewModel.state)
        people.failRead()
        assertEquals(Reading.Failed(), viewModel.state.value)
        viewModel.readAgain()
        assertEquals(Reading.Failed(again = true), viewModel.state.value)
        people.finishRead(listOf(sam))
        assertEquals(Reading.Done(PersonState(sam)), viewModel.state.value)
    }

    @Test
    fun savesAChoice() = runTest {
        watch(viewModel.state)
        people.finishRead(listOf(sam))
        viewModel.setRingsInQuiet(true)
        assertEquals(Reading.Done(PersonState(sam, Work.Going)), viewModel.state.value)
        people.finishSave(SaveResult.Done)
        assertEquals(
            Reading.Done(PersonState(sam.copy(ringsInQuiet = true))),
            viewModel.state.value
        )
    }

    @Test
    fun savesAgainAfterAFailure() = runTest {
        watch(viewModel.state)
        people.finishRead(listOf(sam))
        viewModel.setRingsInQuiet(true)
        people.finishSave(SaveResult.Failed)
        assertEquals(Reading.Done(PersonState(sam, Work.Failed)), viewModel.state.value)
        viewModel.setRingsInQuiet(true)
        people.finishSave(SaveResult.Done)
        assertEquals(
            Reading.Done(PersonState(sam.copy(ringsInQuiet = true))),
            viewModel.state.value
        )
    }

    @Test
    fun savesOnceForTwoTaps() = runTest {
        watch(viewModel.state)
        people.finishRead(listOf(sam))
        viewModel.setRingsInQuiet(true)
        viewModel.setRingsInQuiet(true)
        assertEquals(1, people.asked)
    }

    @Test
    fun saysThatNobodyIsThere() = runTest {
        watch(viewModel.state)
        people.finishRead(listOf(anna))
        assertEquals(Reading.Done(null), viewModel.state.value)
    }
}
