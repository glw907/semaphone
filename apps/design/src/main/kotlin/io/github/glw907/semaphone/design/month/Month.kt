package io.github.glw907.semaphone.design.month

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

/**
 * One month of a [MonthPage].
 *
 * @property month which month it is.
 * @property busy the days that have something on them, which are darker and heavier. A day of
 * another month is passed over, so one set can serve every month of a page.
 */
data class Month(val month: YearMonth, val busy: Set<LocalDate> = emptySet())

internal val YearMonth.title: String get() = month.getDisplayName(TextStyle.FULL, Locale.US)

/**
 * A row of a [MonthPage].
 *
 * @property days seven places, Sunday first. A null is a place whose day is in another month.
 * @property next the month whose heading is under this week, when this is the last of its month.
 */
internal data class Week(val month: Month, val days: List<LocalDate?>, val next: Month?) {
    val firstDay: LocalDate get() = days.firstNotNullOf { it }
}

/** The weeks of all the [months], in order. */
internal fun weeksOf(months: List<Month>): List<Week> = months.flatMapIndexed { at, month ->
    val rows = daysOf(month.month).chunked(DAYS_IN_WEEK)
    rows.mapIndexed { row, days ->
        Week(month, days, next = if (row == rows.lastIndex) months.getOrNull(at + 1) else null)
    }
}

private fun daysOf(month: YearMonth): List<LocalDate?> {
    val first = month.atDay(1)
    val before = first.dayOfWeek.value % DayOfWeek.SUNDAY.value
    val days = List(before) { null } + List(month.lengthOfMonth()) { first.plusDays(it.toLong()) }
    return days + List((DAYS_IN_WEEK - days.size % DAYS_IN_WEEK) % DAYS_IN_WEEK) { null }
}

/**
 * The week to open at, so that [day] shows. It is the first of all when [day] is in the [fitting]
 * weeks from there, and otherwise the first of the day's month.
 */
internal fun weekToOpenAt(weeks: List<Week>, day: LocalDate?, fitting: Int): Int {
    val week = weeks.indexOfFirst { day != null && day in it.days }
    if (week < fitting) return 0
    return weeks.indexOfFirst { it.month == weeks[week].month }
}

internal const val DAYS_IN_WEEK = 7
