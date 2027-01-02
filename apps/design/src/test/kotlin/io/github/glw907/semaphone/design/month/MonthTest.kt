package io.github.glw907.semaphone.design.month

import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Test

class MonthTest {
    private fun weeks(year: Int, month: Int) = weeksOf(listOf(Month(YearMonth.of(year, month))))

    /** The day numbers of each week, with a dot for a blank place. */
    private fun days(year: Int, month: Int) = weeks(year, month).map { week ->
        week.days.joinToString(" ") { "${it?.dayOfMonth ?: "."}" }
    }

    @Test
    fun aFebruaryOf28DaysThatStartsOnASundayHasFourFullWeeks() = assertEquals(
        listOf(
            "1 2 3 4 5 6 7",
            "8 9 10 11 12 13 14",
            "15 16 17 18 19 20 21",
            "22 23 24 25 26 27 28"
        ),
        days(2026, 2)
    )

    @Test
    fun aFebruaryOf29Days() = assertEquals(
        listOf(
            ". . 1 2 3 4 5",
            "6 7 8 9 10 11 12",
            "13 14 15 16 17 18 19",
            "20 21 22 23 24 25 26",
            "27 28 29 . . . ."
        ),
        days(2028, 2)
    )

    @Test
    fun aMonthOfSixWeeks() = assertEquals(
        listOf(
            ". . . . . . 1",
            "2 3 4 5 6 7 8",
            "9 10 11 12 13 14 15",
            "16 17 18 19 20 21 22",
            "23 24 25 26 27 28 29",
            "30 31 . . . . ."
        ),
        days(2027, 5)
    )

    @Test
    fun theNextMonthIsUnderTheLastWeekOnly() {
        val months = listOf(12, 13, 14).map { Month(YearMonth.of(2026, 1).plusMonths(it - 1L)) }
        val next = weeksOf(months).mapNotNull { week -> week.next?.let { week.firstDay to it } }
        assertEquals(
            listOf(
                LocalDate.of(2026, 12, 27) to months[1],
                LocalDate.of(2027, 1, 31) to months[2]
            ),
            next
        )
    }

    @Test
    fun aMonthIsCalledByItsNameAlone() = assertEquals("January", YearMonth.of(2027, 1).title)

    private val winter = weeksOf(List(4) { Month(YearMonth.of(2026, 12).plusMonths(it.toLong())) })

    @Test
    fun aDayThatShowsFromTheFirstWeekOpensThere() {
        // January 4 is in the seventh week from the start of December.
        assertEquals(0, weekToOpenAt(winter, LocalDate.of(2027, 1, 4), fitting = 7))
    }

    @Test
    fun aLaterDayOpensAtItsMonth() {
        val open = weekToOpenAt(winter, LocalDate.of(2027, 1, 10), fitting = 7)
        assertEquals(LocalDate.of(2027, 1, 1), winter[open].firstDay)
    }

    @Test
    fun noDayAndADayInNoMonthOpenAtTheStart() {
        assertEquals(0, weekToOpenAt(winter, day = null, fitting = 7))
        assertEquals(0, weekToOpenAt(winter, LocalDate.of(2030, 1, 1), fitting = 7))
    }
}
