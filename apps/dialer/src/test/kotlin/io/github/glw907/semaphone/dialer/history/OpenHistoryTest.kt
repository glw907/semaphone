package io.github.glw907.semaphone.dialer.history

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OpenHistoryTest {
    private val history = FakeHistory(missed(1), missed(2, isNew = false))
    private val io = UnconfinedTestDispatcher()
    private val open = OpenHistory(history, io)

    private fun missed(id: Long, isNew: Boolean = true) = Entry(
        person = null,
        calls = listOf(LoggedCall(id, null, Outcome.MISSED, at = id, isNew = isNew))
    )

    private suspend fun new() = open.entries.first()?.map(Entry::isNew)

    @Test
    fun aNewCallStaysNewOnceTheNoticeIsCleared() = runTest(io) {
        assertEquals(listOf(true, false), new())
        assertEquals(1, history.cleared)
        assertEquals(listOf(false, false), history.entries.value?.map(Entry::isNew))
        // Another page of Phone, or this one again.
        assertEquals(listOf(true, false), new())
        assertEquals(1, history.cleared)
    }

    @Test
    fun leavingPhoneMakesItPlain() = runTest(io) {
        val shown = mutableListOf<List<Boolean>?>()
        backgroundScope.launch { open.entries.collect { shown += it?.map(Entry::isNew) } }
        assertEquals(listOf(true, false), shown.last())
        open.left()
        assertEquals(listOf(false, false), shown.last())
        assertEquals(listOf(false, false), new())
    }

    @Test
    fun aCallMissedWhilePhoneIsOpenIsNewToo() = runTest(io) {
        var shown: List<Entry>? = null
        backgroundScope.launch { open.entries.collect { shown = it } }
        history.entries.update { listOf(missed(3)) + it.orEmpty() }
        assertEquals(listOf(true, true, false), shown?.map(Entry::isNew))
        assertEquals(2, history.cleared)
    }

    @Test
    fun eachOpeningClearsTheNoticeOnceWithNothingNew() = runTest(io) {
        history.entries.value = listOf(missed(2, isNew = false))
        assertEquals(listOf(false), new())
        assertEquals(1, history.cleared)
        // Another page of Phone.
        new()
        assertEquals(1, history.cleared)
        open.left()
        new()
        assertEquals(2, history.cleared)
    }

    @Test
    fun callsThatMayNotBeReadAreToldApartFromNone() = runTest(io) {
        history.entries.value = null
        assertNull(open.entries.first())
        assertEquals(0, history.cleared)
        history.entries.value = emptyList()
        assertEquals(emptyList<Entry>(), open.entries.first())
    }
}
