package io.github.glw907.semaphone.design.reading

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ToldWordsTest {
    private val told = ToldWords("")

    @Test
    fun theCallerIsToldOnce() {
        assertFalse(told.tell(""))
        assertTrue(told.tell("a"))
        assertFalse(told.tell("a"))
    }

    @Test
    fun wordsThatComeBackLateAreNotNew() {
        for (words in listOf("a", "ab", "a")) told.tell(words)
        for (words in listOf("a", "ab", "a")) assertFalse(told.isNew(words))
    }

    @Test
    fun wordsTheCallerSkipsAreForgotten() {
        for (words in listOf("a", "ab", "abc")) told.tell(words)
        assertFalse(told.isNew("abc"))
        assertTrue(told.isNew("ab"))
    }

    @Test
    fun theCallersChangeIsNewAndIsNotToldBack() {
        told.tell("a")
        assertTrue(told.isNew("b"))
        assertFalse(told.tell("b"))
    }
}
