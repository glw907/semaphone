package io.github.glw907.semaphone.slauncher

import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val TWELVE_HOUR = DateTimeFormatter.ofPattern("h:mm", Locale.ROOT)

/**
 * The time on a 12-hour clock with no AM or PM, such as `2:29`. The date line says which half of
 * the day it is.
 */
fun timeText(time: LocalTime): String = TWELVE_HOUR.format(time)

private val WRITTEN_OUT = DateTimeFormatter.ofPattern("h:mm a", Locale.US)

/** The time with AM or PM, such as `7:00 AM`, where no date beside it says which half it is in. */
fun fullTimeText(time: LocalTime): String = WRITTEN_OUT.format(time)
