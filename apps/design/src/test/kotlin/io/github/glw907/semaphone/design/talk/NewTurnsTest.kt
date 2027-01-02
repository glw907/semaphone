package io.github.glw907.semaphone.design.talk

import org.junit.Assert.assertEquals
import org.junit.Test

class NewTurnsTest {
    private fun talk(vararg said: String) = said.map { Turn.Theirs(null, it) }

    @Test
    fun turnsAddedAtTheEndAreNew() {
        assertEquals(1, newTurns(talk("a", "b"), talk("a", "b", "c")))
        assertEquals(2, newTurns(talk("a"), talk("a", "b", "c")))
        assertEquals(1, newTurns(emptyList(), talk("a")))
        assertEquals(1, newTurns(talk("a", "a"), talk("a", "a", "a")))
    }

    @Test
    fun theSameTurnsAreNotNew() = assertEquals(0, newTurns(talk("a", "b"), talk("a", "b")))

    @Test
    fun olderTurnsReadLaterAreNotNew() =
        assertEquals(0, newTurns(talk("c", "d"), talk("a", "b", "c", "d")))

    @Test
    fun theOldestCanGoAsANewOneComes() =
        assertEquals(1, newTurns(talk("a", "b", "c"), talk("b", "c", "d")))

    @Test
    fun aTurnThatChangesIsNotNew() {
        val waiting = talk("a") + Turn.Mine("b")
        val failed = talk("a") + Turn.Mine("b", notSent = true)
        assertEquals(0, newTurns(waiting, failed))
        assertEquals(0, newTurns(waiting, emptyList()))
        val twice = listOf(Turn.Mine("a"), Turn.Mine("a"))
        assertEquals(0, newTurns(twice, twice.dropLast(1) + Turn.Mine("a", notSent = true)))
    }
}
