package io.github.glw907.semaphone.example

import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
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

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun startsFromWhatIsAlreadyRead() = runTest {
        people.finishRead(listOf(anna, sam))
        // Nothing launched on this dispatcher has run yet, as when a page first draws.
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        assertEquals(
            Reading.Done(PersonState(sam)),
            PersonViewModel(sam.id, people).state.value
        )
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun stopsReadingWhenNobodyWatchesAndCatchesUpAfter() = runTest {
        people.finishRead(listOf(sam))
        val page = launch { viewModel.state.collect {} }
        runCurrent()
        assertEquals(1, people.all.subscriptionCount.value)
        page.cancel()
        advanceTimeBy(6.seconds)
        assertEquals(0, people.all.subscriptionCount.value)
        people.finishSave(SaveResult.Done)
        people.clearHistory(sam.id)
        watch(viewModel.state)
        assertEquals(
            Reading.Done(PersonState(sam.copy(texts = 0, calls = 0))),
            viewModel.state.value
        )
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
