package io.github.glw907.semaphone.dialer.history

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The numbers are compared by LineageOS's own code, so this needs Robolectric. */
@RunWith(RobolectricTestRunner::class)
class MergeTest {
    private val saved = mutableMapOf<String, Person>()
    private var rows = emptyList<LoggedCall>()

    private fun entries() = entriesOf(rows, saved::get) { a, b -> isSameNumber(a, b, "us") }

    /** Logs the calls of one [number], the oldest first, a minute apart. */
    private fun log(number: String?, vararg outcomes: Outcome) {
        for (outcome in outcomes) {
            val id = rows.size + 1L
            rows = rows + LoggedCall(id, number, outcome, at = id * 60_000)
        }
    }

    @Test
    fun twoNumbersOfOnePersonMakeOneEntry() {
        saved["9075550142"] = Person("a", "Anna")
        saved["9075550167"] = Person("a", "Anna")
        log("9075550142", Outcome.CALLED_YOU)
        log("9075550167", Outcome.MISSED)
        val anna = entries().single()
        assertEquals(Person("a", "Anna"), anna.person)
        assertEquals(listOf("9075550167", "9075550142"), anna.calls.map { it.number })
    }

    @Test
    fun twoPeopleWithOneNameMakeTwoEntries() {
        saved["9075550142"] = Person("a", "Sam")
        saved["9075550167"] = Person("b", "Sam")
        log("9075550142", Outcome.CALLED_YOU)
        log("9075550167", Outcome.CALLED_YOU)
        assertEquals(listOf("b", "a"), entries().map { it.person?.lookupKey })
    }

    @Test
    fun eachHiddenCallIsAlone() {
        log(null, Outcome.MISSED, Outcome.MISSED)
        val (second, first) = entries()
        assertEquals(listOf("Missed", "Missed"), listOf(first.words, second.words))
        assertNotEquals(first.id, second.id)
    }

    @Test
    fun anUnknownNumberIsOneEntryHoweverItIsWritten() {
        log("(907) 555-0142", Outcome.CALLED_YOU)
        log("+19075550142", Outcome.CALLED_YOU)
        log("9075550142", Outcome.CALLED_YOU)
        val entry = entries().single()
        assertEquals(3, entry.calls.size)
        assertNull(entry.person)
    }

    @Test
    fun theSameDigitsInTwoAreaCodesStayApart() {
        log("9075550142", Outcome.CALLED_YOU)
        log("2065550142", Outcome.CALLED_YOU)
        log("5550142", Outcome.CALLED_YOU)
        assertEquals(3, entries().size)
    }

    @Test
    fun aNumberThatIsNoPhoneNumberIsStillOneEntry() {
        log("*98", Outcome.YOU_CALLED, Outcome.YOU_CALLED)
        log("sam@example.com", Outcome.CALLED_YOU, Outcome.CALLED_YOU)
        assertEquals(listOf(2, 2), entries().map { it.calls.size })
    }

    @Test
    fun theLatestCallComesFirst() {
        log("9075550142", Outcome.CALLED_YOU)
        log("9075550167", Outcome.CALLED_YOU)
        log("9075550142", Outcome.YOU_CALLED)
        rows = rows.shuffled()
        assertEquals(listOf("9075550142", "9075550167"), entries().map { it.latest.number })
        assertEquals(listOf(3L, 1L), entries().first().calls.map { it.id })
    }

    @Test
    fun noCallsMakeNoEntries() = assertEquals(emptyList<Entry>(), entries())

    @Test
    fun youCalledFollowsALaterCallOut() {
        log("9075550142", Outcome.YOU_CALLED, Outcome.MISSED)
        assertEquals("Missed", entries().single().words)
        log("9075550142", Outcome.YOU_CALLED)
        assertEquals("You called", entries().single().words)
    }

    @Test
    fun aCallToAPersonsOtherNumberReturnsTheMissedOne() {
        saved["9075550142"] = Person("a", "Anna")
        saved["9075550167"] = Person("a", "Anna")
        log("9075550142", Outcome.MISSED)
        log("9075550167", Outcome.YOU_CALLED)
        assertEquals("You called", entries().single().words)
    }

    @Test
    fun missedCallsAreCountedSinceTheLastCallThatWasNot() {
        log("9075550142", Outcome.MISSED, Outcome.CALLED_YOU, Outcome.MISSED, Outcome.MISSED)
        assertEquals("Missed twice", entries().single().words)
        log("9075550142", Outcome.MISSED)
        assertEquals("Missed 3 times", entries().single().words)
    }

    @Test
    fun anEntryIsFoundAgainAfterANewerCallAndAfterItIsSaved() {
        log("9075550142", Outcome.MISSED)
        log(null, Outcome.MISSED)
        val (hidden, unknown) = entries().map(Entry::id)
        log("+19075550142", Outcome.YOU_CALLED)
        saved["9075550142"] = Person("a", "Anna")
        saved["+19075550142"] = Person("a", "Anna")
        assertEquals("Anna", entries().withId(unknown)?.person?.name)
        assertEquals(2L, entries().withId(hidden)?.latest?.id)
        assertNull(entries().withId("number 9075550167"))
    }
}
