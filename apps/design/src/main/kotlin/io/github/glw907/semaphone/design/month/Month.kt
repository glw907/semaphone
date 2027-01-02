package io.github.glw907.semaphone.design.month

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
 * @property days Sunday first, up to seven. A null is a place before the month's first day.
 * @property next the month whose heading is under this week, when this is the last of its month.
 */
internal data class Week(val month: Month, val days: List<LocalDate?>, val next: YearMonth?) {
    val firstDay: LocalDate get() = days.firstNotNullOf { it }
}

/** The weeks of all the [months], in order. */
internal fun weeksOf(months: List<Month>): List<Week> = months.flatMapIndexed { at, month ->
    val rows = daysOf(month.month).chunked(DAYS_IN_WEEK)
    rows.mapIndexed { row, days ->
        val next = if (row == rows.lastIndex) months.getOrNull(at + 1)?.month else null
        Week(month, days, next)
    }
}

private fun daysOf(month: YearMonth): List<LocalDate?> {
    val first = month.atDay(1)
    val before = first.dayOfWeek.value % DAYS_IN_WEEK
    return List(before) { null } + List(month.lengthOfMonth()) { first.plusDays(it.toLong()) }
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

private const val DAYS_IN_WEEK = 7
