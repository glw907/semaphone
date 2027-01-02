package io.github.glw907.semaphone.example

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ContactsViewModelTest {
    @get:Rule val mainThread = MainThread()

    private val people = TestPeople()

    // Made in the test itself, because it starts on the thread that the rule stands in for.
    private val viewModel by lazy { ContactsViewModel(people) }

    @Test
    fun waitsForASlowRead() = runTest {
        watch(viewModel.state)
        assertEquals(Reading.Waiting, viewModel.state.value)
        people.finishRead(listOf(anna, sam))
        assertEquals(Reading.Done(listOf(anna, sam)), viewModel.state.value)
    }

    @Test
    fun readsAgainAfterAFailure() = runTest {
        watch(viewModel.state)
        people.failRead()
        assertEquals(Reading.Failed(), viewModel.state.value)
        viewModel.readAgain()
        assertEquals(Reading.Failed(again = true), viewModel.state.value)
        people.finishRead(listOf(sam))
        assertEquals(Reading.Done(listOf(sam)), viewModel.state.value)
    }

    @Test
    fun showsAChoiceThatAnotherPageSaved() = runTest {
        watch(viewModel.state)
        people.finishRead(listOf(anna, sam))
        people.finishSave(Saving.Done)
        people.setRingsInQuiet(sam.id, true)
        assertEquals(
            Reading.Done(listOf(anna, sam.copy(ringsInQuiet = true))),
            viewModel.state.value
        )
    }
}
