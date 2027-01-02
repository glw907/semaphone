package io.github.glw907.semaphone.design.frames

import org.junit.Assert.assertEquals
import org.junit.Test

class CutAtWordTest {
    /** The [text] cut to as many as [most] characters, the dots included. */
    private fun cut(text: String, most: Int) =
        cutAtWord(text, last = text.length) { it.length <= most }

    @Test
    fun aWordThatDoesNotFitLeavesWhole() {
        assertEquals("Bring a...", cut("Bring a chair", most = 12))
        assertEquals("Bring...", cut("Bring a chair", most = 9))
    }

    @Test
    fun nothingPastTheLastPlaceIsKept() =
        assertEquals("Bring...", cutAtWord("Bring a chair", last = 5) { true })

    @Test
    fun aTextThatEndsInALineBreakIsCutBeforeIt() = assertEquals("a\nb\nc...", cut("a\nb\nc\n", 9))

    @Test
    fun oneLongWordIsCutWhereItFits() = assertEquals("neigh...", cut("neighborhood", most = 8))

    @Test
    fun anEmojiStaysWhole() {
        assertEquals("ab\uD83C\uDF88...", cut("ab\uD83C\uDF88cd", most = 7))
        assertEquals("ab...", cut("ab\uD83C\uDF88cd", most = 6))
        assertEquals("Party \uD83C\uDF88...", cut("Party \uD83C\uDF88 tomorrow", most = 14))
    }

    @Test
    fun aCommaBeforeTheCutLeaves() = assertEquals("A chair...", cut("A chair, a dish", most = 11))

    @Test
    fun whenNothingFitsOnlyTheDotsAreLeft() {
        assertEquals("...", cut("Bring", most = 0))
        assertEquals("...", cut("", most = 0))
    }
}
