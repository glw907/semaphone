package io.github.glw907.semaphone.dialer

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class HungStartTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val mark by lazy { File(folder.root, "hung-start") }
    private var later = 0L

    // Each is a process of its own, and only the file goes from one to the next.
    private fun process() = HungStart(mark) { mark.lastModified() + later }

    @Test
    fun theNextStartHearsOfItOnce() {
        process().remember()
        assertEquals(true, process().recall())
        assertEquals(false, process().recall())
    }

    @Test
    fun aStartAfterAGoodOneHearsNothing() {
        assertEquals(false, process().recall())
    }

    @Test
    fun aCallLongAfterwardsIsTriedAgain() {
        process().remember()
        later = 61_000
        assertEquals(false, process().recall())
    }

    @Test
    fun aMarkFromTheFutureIsNotBelieved() {
        process().remember()
        later = -1
        assertEquals(false, process().recall())
    }
}
