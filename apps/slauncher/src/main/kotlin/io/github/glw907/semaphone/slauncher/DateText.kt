package io.github.glw907.semaphone.slauncher

import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

// The rest of Slauncher's words are English, so the day and the month are too.
private val Day = DateTimeFormatter.ofPattern("EEEE", Locale.ENGLISH)
private val MonthAndDate = DateTimeFormatter.ofPattern("MMMM d", Locale.ENGLISH)

/** The date's two lines, such as `Wednesday afternoon` and `December 30`. */
fun dateText(now: LocalDateTime): String =
    "${Day.format(now)} ${partOfDay(now.toLocalTime())}\n${MonthAndDate.format(now)}"

private fun partOfDay(time: LocalTime): String = when (time.hour) {
    in 0..<12 -> "morning"
    in 12..<17 -> "afternoon"
    in 17..<21 -> "evening"
    else -> "night"
}
