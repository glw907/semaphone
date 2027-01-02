package io.github.glw907.semaphone.example

import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Made-up people, kept until the app's process ends. Each read and save takes a second. The first
 * one fails, and so does every third after it, so that a person who tries the app sees each state.
 *
 * Copy the pages and [People], and write this class anew. It keeps the promises of [People] only
 * because its people are in memory: nothing else changes them, so one read is enough, and no call
 * can hang or hold up the main thread. `PhoneApps` in `apps/phone` shows only how to watch the
 * phone for changes. It has no shared value, no failures, and no saves, so the new class adds them.
 *
 * @param scope lives as long as the app, so that a save outlives its page. It runs on one thread,
 *   so that no two changes to [saved] overlap.
 */
internal class MadeUpPeople(private val scope: CoroutineScope) : People {
    private val reading = MutableStateFlow<Reading<List<Person>>>(Reading.Waiting)
    private var isReading = false
    private var saved = firstPeople
    private var tries = 0

    override val all: StateFlow<Reading<List<Person>>> = reading.asStateFlow()

    init {
        readAgain()
    }

    override fun readAgain() {
        if (isReading || reading.value is Reading.Done) return
        isReading = true
        reading.update { if (it is Reading.Failed) Reading.Failed(again = true) else it }
        scope.launch {
            reading.value = if (works()) Reading.Done(saved) else Reading.Failed()
            isReading = false
        }
    }

    override suspend fun setRingsInQuiet(id: Int, rings: Boolean) = save { people ->
        people.map { if (it.id == id) it.copy(ringsInQuiet = rings) else it }
    }

    override suspend fun clearHistory(id: Int) = save { people ->
        people.map { if (it.id == id) it.copy(texts = 0, calls = 0) else it }
    }

    override suspend fun delete(id: Int) = save { people -> people.filter { it.id != id } }

    private suspend fun save(change: (List<Person>) -> List<Person>): SaveResult = scope.async {
        if (!works()) return@async SaveResult.Failed
        saved = change(saved)
        reading.update { if (it is Reading.Done) Reading.Done(saved) else it }
        SaveResult.Done
    }.await()

    private suspend fun works(): Boolean {
        val failing = tries++ % 3 == 0
        delay(1.seconds)
        return !failing
    }
}

private val firstPeople =
    listOf(
        Person(1, "Anna", texts = 40, calls = 6),
        Person(2, "Ben Whitaker", texts = 1, calls = 0),
        Person(3, "Elizabeth Montgomery-Hale", texts = 0, calls = 1),
        Person(4, "Sam", texts = 12, calls = 3)
    )
