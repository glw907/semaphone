package io.github.glw907.semaphone.slauncher

import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

// The rest of Slauncher's words are English, so the day and the month are too.
private val DAY = DateTimeFormatter.ofPattern("EEEE", Locale.ENGLISH)
private val MONTH_AND_DATE = DateTimeFormatter.ofPattern("MMMM d", Locale.ENGLISH)

/** The day and its part, such as `Wednesday afternoon`. */
fun dayText(now: LocalDateTime): String = "${DAY.format(now)} ${partOfDay(now.toLocalTime())}"

/** The date with no year, such as `December 30`. */
fun dateText(now: LocalDateTime): String = MONTH_AND_DATE.format(now)

private fun partOfDay(time: LocalTime): String = when (time.hour) {
    in 0..<12 -> "morning"
    in 12..<17 -> "afternoon"
    in 17..<21 -> "evening"
    else -> "night"
}
