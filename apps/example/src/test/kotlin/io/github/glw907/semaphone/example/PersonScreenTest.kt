package io.github.glw907.semaphone.example

import org.junit.Assert.assertEquals
import org.junit.Test

class PersonScreenTest {
    @Test
    fun countsTheHistoryInWords() {
        assertEquals("12 texts and 3 calls", historyWords(texts = 12, calls = 3))
        assertEquals("1 text", historyWords(texts = 1, calls = 0))
        assertEquals("1 call", historyWords(texts = 0, calls = 1))
        assertEquals(null, historyWords(texts = 0, calls = 0))
    }
}
