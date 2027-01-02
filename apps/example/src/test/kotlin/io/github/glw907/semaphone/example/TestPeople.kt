package io.github.glw907.semaphone.example

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow

internal val sam = Person(4, "Sam", texts = 12, calls = 3)
internal val anna = Person(1, "Anna", texts = 40, calls = 6)

/** People whose reads and saves each end when the test says so, and as it says. */
internal class TestPeople : People {
    override val all = MutableStateFlow<Reading<List<Person>>>(Reading.Waiting)

    private val answers = Channel<SaveResult>(Channel.UNLIMITED)

    private val savedBeforeReading = mutableListOf<(List<Person>) -> List<Person>>()

    /** How many saves were asked for. */
    var asked = 0
        private set

    fun finishRead(people: List<Person>) {
        all.value = Reading.Done(savedBeforeReading.fold(people) { now, change -> change(now) })
        savedBeforeReading.clear()
    }

    fun failRead() {
        all.value = Reading.Failed()
    }

    /** Ends the save that is going on, or else the next one. */
    fun finishSave(how: SaveResult) {
        answers.trySend(how)
    }

    override fun readAgain() {
        if (all.value is Reading.Failed) all.value = Reading.Failed(again = true)
    }

    override suspend fun setRingsInQuiet(id: Int, rings: Boolean) = save { people ->
        people.map { if (it.id == id) it.copy(ringsInQuiet = rings) else it }
    }

    override suspend fun clearHistory(id: Int) = save { people ->
        people.map { if (it.id == id) it.copy(texts = 0, calls = 0) else it }
    }

    override suspend fun delete(id: Int) = save { people -> people.filter { it.id != id } }

    private suspend fun save(change: (List<Person>) -> List<Person>): SaveResult {
        asked++
        val how = answers.receive()
        if (how == SaveResult.Done) {
            val now = all.value
            if (now is Reading.Done) finishRead(change(now.value)) else savedBeforeReading += change
        }
        return how
    }
}
