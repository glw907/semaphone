package io.github.glw907.semaphone.example

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class PersonViewModelTest {
    @get:Rule val mainThread = MainThread()

    private val people = TestPeople()

    // Made in the test itself, because it starts on the thread that the rule stands in for.
    private val viewModel by lazy { PersonViewModel(sam.id, people) }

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
        people.finishSave(Saving.Done)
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
        people.finishSave(Saving.Failed)
        assertEquals(Reading.Done(PersonState(sam, Work.Failed)), viewModel.state.value)
        viewModel.setRingsInQuiet(true)
        people.finishSave(Saving.Done)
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
    fun keepsTheLastOfAPersonWhoIsDeleted() = runTest {
        watch(viewModel.state)
        people.finishRead(listOf(anna, sam))
        people.finishRead(listOf(anna))
        assertEquals(Reading.Done(PersonState(sam)), viewModel.state.value)
    }
}
