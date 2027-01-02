package io.github.glw907.semaphone.example

import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MadeUpPeopleTest {
    @Test
    fun theFirstReadIsSlowAndFailsAndTheNextWorks() = runTest {
        val people = MadeUpPeople(this)
        watch(people.all)
        runCurrent()
        assertEquals(Reading.Waiting, people.all.first())
        advanceTimeBy(2.seconds)
        // Watching again reads again, so this sees the second read begin.
        assertEquals(Reading.Failed(again = true), people.all.first())
        advanceUntilIdle()
        assertTrue(people.all.first() is Reading.Done)
    }

    @Test
    fun keepsEachSave() = runTest {
        val people = readPeople()
        assertEquals(SaveResult.Done, people.setRingsInQuiet(4, true))
        assertEquals(true, people.person(4)?.ringsInQuiet)
        assertEquals(SaveResult.Failed, people.clearHistory(4))
        assertEquals(12, people.person(4)?.texts)
        assertEquals(SaveResult.Done, people.clearHistory(4))
        assertEquals(0, people.person(4)?.texts)
        assertEquals(SaveResult.Done, people.delete(4))
        assertEquals(null, people.person(4))
    }

    @Test
    fun aSaveAboutSomebodyWhoIsGoneChangesNobodyElse() = runTest {
        val people = readPeople()
        assertEquals(SaveResult.Done, people.delete(4))
        val left = people.all.first()
        assertEquals(SaveResult.Failed, people.clearHistory(4))
        assertEquals(SaveResult.Done, people.clearHistory(4))
        assertEquals(SaveResult.Done, people.delete(4))
        assertEquals(left, people.all.first())
    }

    @Test
    fun savesTakeEffectInTheOrderTheyWereAskedFor() = runTest {
        val people = readPeople()
        // These two use up the save that fails, so that both of the next ones work.
        people.setRingsInQuiet(4, true)
        people.clearHistory(4)
        launch { people.setRingsInQuiet(4, true) }
        launch { people.setRingsInQuiet(4, false) }
        advanceUntilIdle()
        assertEquals(false, people.person(4)?.ringsInQuiet)
    }

    @Test
    fun aSaveOutlivesThePageThatAskedForIt() = runTest {
        val people = readPeople()
        val page = launch { people.setRingsInQuiet(4, true) }
        runCurrent()
        page.cancel()
        advanceUntilIdle()
        assertEquals(true, people.person(4)?.ringsInQuiet)
    }

    @Test
    fun aReadKeepsASaveThatEndedDuringIt() = runTest {
        val people = MadeUpPeople(this)
        people.readAgain()
        advanceUntilIdle()
        val save = launch { people.setRingsInQuiet(4, true) }
        advanceTimeBy(500.milliseconds)
        people.readAgain()
        save.join()
        assertEquals(Reading.Failed(again = true), people.all.first())
        advanceUntilIdle()
        assertEquals(true, people.person(4)?.ringsInQuiet)
    }

    /** The people, after the first read has failed and the second has worked. */
    private fun TestScope.readPeople() = MadeUpPeople(this).apply {
        readAgain()
        advanceUntilIdle()
        readAgain()
        advanceUntilIdle()
    }

    private suspend fun MadeUpPeople.person(id: Int): Person? =
        (all.first() as Reading.Done).value.find { it.id == id }
}
