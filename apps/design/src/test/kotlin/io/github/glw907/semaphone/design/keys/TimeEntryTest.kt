package io.github.glw907.semaphone.design.keys

import java.time.LocalDateTime
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class TimeEntryTest {
    private val halfPastSeven = TimeEntry(LocalTime.of(7, 30), is24Hour = false)
    private val empty = TimeEntry(null, is24Hour = false)
    private val empty24 = TimeEntry(null, is24Hour = true)

    private fun TimeEntry.typeAll(digits: String) = digits.fold(this) { entry, digit ->
        entry.type(digit)
    }

    private fun assertNext(digits: String, entry: TimeEntry) =
        assertEquals(digits, entry.next.sorted().joinToString(""))

    @Test
    fun theTimeFromTheStartShowsAndIsWhole() {
        assertEquals("7:30", halfPastSeven.text)
        assertEquals("AM", halfPastSeven.half)
        assertEquals(LocalTime.of(7, 30), halfPastSeven.time)
    }

    @Test
    fun theSecondsOfTheStartAreDropped() {
        val noon = TimeEntry(LocalTime.of(12, 0, 30), is24Hour = false)
        assertEquals(LocalTime.NOON, noon.time)
        assertEquals("Noon", noon.says)
    }

    @Test
    fun takingBackTheFirstDigitKeepsAmOrPm() {
        val turned = halfPastSeven.type('8').turnHalf().erase()
        assertEquals(LocalTime.of(19, 30), turned.time)
    }

    @Test
    fun theFirstDigitReplacesTheTimeShown() {
        assertEquals("8", halfPastSeven.type('8').text)
        assertNull(halfPastSeven.type('8').time)
    }

    @Test
    fun digitsFillInFromTheRight() {
        val shown = "1230".runningFold(empty, TimeEntry::type).map { it.text }
        assertEquals(listOf("", "1", "12", "1:23", "12:30"), shown)
    }

    @Test
    fun onlyDigitsThatCanLeadToATimeComeNext() {
        assertNext("123456789", empty)
        assertNext("012345", empty.typeAll("7"))
        assertNext("0123456789", empty.typeAll("73"))
        assertNext("", empty.typeAll("730"))
        assertNext("0123456789", empty.typeAll("123"))
        assertNext("", empty.typeAll("130"))
        assertNext("", empty.typeAll("1230"))
    }

    @Test
    fun onlyDigitsThatCanLeadToATimeComeNextWith24Hours() {
        assertNext("0123456789", empty24)
        assertNext("0123456789", empty24.typeAll("1"))
        assertNext("012345", empty24.typeAll("16"))
        assertNext("012345", empty24.typeAll("2"))
        assertNext("0123456789", empty24.typeAll("143"))
        assertNext("", empty24.typeAll("250"))
    }

    @Test
    fun aDigitThatCannotComeNextDoesNothing() {
        val entry = empty.type('7')
        assertSame(entry, entry.type('6'))
        assertSame(empty, empty.type('0'))
    }

    @Test
    fun aTimeIsWholeFromItsThirdDigit() {
        assertNull(empty.time)
        assertNull(empty.typeAll("12").time)
        assertEquals(LocalTime.of(1, 23), empty.typeAll("123").time)
        assertEquals(LocalTime.of(0, 30), empty.typeAll("1230").time)
    }

    @Test
    fun aTimeStillToBeFinishedIsNotWhole() {
        val entry = empty24.typeAll("073")
        assertNull(entry.time)
        assertEquals("", entry.says)
        assertEquals(LocalTime.of(7, 30), entry.type('0').time)
    }

    @Test
    fun undoTakesBackTheLastDigitThenTheWholeChange() {
        val typed = halfPastSeven.typeAll("815")
        assertEquals("81", typed.erase().text)
        assertEquals("7:30", typed.erase().erase().erase().text)
        assertEquals("", empty.type('8').erase().text)
    }

    @Test
    fun undoHasNothingToTakeBackBeforeADigit() {
        assertEquals(false, halfPastSeven.canErase)
        assertEquals(halfPastSeven, halfPastSeven.erase())
        assertEquals(true, halfPastSeven.type('8').canErase)
    }

    @Test
    fun oneWordTurnsBetweenMorningAndAfternoon() {
        val turned = halfPastSeven.turnHalf()
        assertEquals("PM", turned.half)
        assertEquals("7:30", turned.text)
        assertEquals(LocalTime.of(19, 30), turned.time)
        assertEquals(LocalTime.of(7, 30), turned.turnHalf().time)
        assertEquals(LocalTime.of(20, 15), turned.typeAll("815").time)
        assertEquals(LocalTime.of(12, 30), turned.typeAll("1230").time)
    }

    @Test
    fun a24HourTimeHasNoHalf() {
        val entry = TimeEntry(LocalTime.of(14, 31), is24Hour = true)
        assertNull(entry.half)
        assertEquals("14:31", entry.text)
        assertEquals(LocalTime.of(14, 31), entry.time)
        assertEquals(LocalTime.of(9, 5), entry.typeAll("905").time)
    }

    @Test
    fun wordsSayTheSameTimeAnotherWay() {
        val words =
            listOf(0, 1, 4, 11, 12, 13, 17, 20, 21).associateWith {
                TimeEntry(LocalTime.of(it, 0), is24Hour = true).says
            }
        assertEquals(
            mapOf(
                0 to "Midnight",
                1 to "At night",
                4 to "In the morning",
                11 to "In the morning",
                12 to "Noon",
                13 to "In the afternoon",
                17 to "In the evening",
                20 to "In the evening",
                21 to "At night"
            ),
            words
        )
        assertEquals("At night", TimeEntry(LocalTime.of(0, 1), is24Hour = false).says)
        assertEquals("In the afternoon", TimeEntry(LocalTime.of(12, 1), is24Hour = false).says)
        assertEquals("", empty.says)
    }

    @Test
    fun movingTheStartKeepsTheLength() {
        val start = LocalDateTime.of(2027, 1, 4, 9, 30)
        val end = LocalDateTime.of(2027, 1, 4, 10, 45)
        assertEquals(
            LocalDateTime.of(2027, 1, 4, 15, 15),
            movedEnd(start, end, LocalDateTime.of(2027, 1, 4, 14, 0))
        )
        assertEquals(
            LocalDateTime.of(2027, 1, 5, 0, 45),
            movedEnd(start, end, LocalDateTime.of(2027, 1, 4, 23, 30))
        )
    }

    @Test
    fun anEndBeforeTheStartIsAMistake() {
        val start = LocalDateTime.of(2027, 1, 4, 9, 30)
        assertEquals("That's before it starts.", mistakeInEnd(start, start.minusMinutes(1)))
        assertNull(mistakeInEnd(start, start))
        assertNull(mistakeInEnd(start, start.plusDays(1).minusHours(2)))
    }
}
