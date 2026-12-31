package io.github.glw907.semaphone.phone

import org.junit.Assert.assertEquals
import org.junit.Test

private const val CALLS = "org.example.phone"
private const val TEXTS = "org.example.texts"

class MarksByKeyTest {
    private val marks = MarksByKey()

    @Test
    fun anAppStaysMarkedUntilItsLastNotificationGoes() {
        marks.post("first", TEXTS)
        marks.post("second", TEXTS)
        marks.post("third", CALLS)
        marks.remove("first")
        assertEquals(setOf(TEXTS, CALLS), marks.packages)

        marks.remove("second")
        assertEquals(setOf(CALLS), marks.packages)
    }

    @Test
    fun aNotificationPostedAgainCanLoseItsMark() {
        marks.post("first", TEXTS)
        marks.post("first", marked = null)

        assertEquals(emptySet<String>(), marks.packages)
    }

    @Test
    fun nothingIsMarkedOnceTheListenerStops() {
        marks.post("first", TEXTS)
        marks.clear()

        assertEquals(emptySet<String>(), marks.packages)
    }
}
