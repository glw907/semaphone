package io.github.glw907.semaphone.dialer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ListsGuardTest {
    private val did = mutableListOf<String>()
    private var opening = { did += "open theirs" }
    private val guard = ListsGuard(
        askMain = {},
        openTheirs = { opening() },
        endOurs = { did += "end ours" }
    )
    private val next = Thread.UncaughtExceptionHandler { _, _ -> did += "report" }

    private fun crash() =
        guard.crashHandler(next).uncaughtException(Thread.currentThread(), Exception())

    private fun hang(seconds: Int) = repeat(seconds * 4) { guard.tick() }

    @Test
    fun aListThatHangsGivesWayAfterThreeSeconds() {
        guard.inFront(true)
        hang(3)
        assertEquals(emptyList<String>(), did)
        guard.tick()
        assertEquals(listOf("open theirs", "end ours"), did)
    }

    @Test
    fun aListThatCrashesGivesWayAndIsReported() {
        guard.inFront(true)
        crash()
        assertEquals(listOf("open theirs", "report"), did)
    }

    @Test
    fun nothingOpensWithNoListInFront() {
        guard.inFront(true)
        guard.inFront(false)
        hang(60)
        crash()
        assertEquals(listOf("report"), did)
    }

    @Test
    fun oursEndsEvenWhenTheirsCannotOpen() {
        opening = { error("refused") }
        guard.inFront(true)
        hang(3)
        assertThrows(IllegalStateException::class.java) { guard.tick() }
        assertEquals(listOf("end ours"), did)
    }
}
