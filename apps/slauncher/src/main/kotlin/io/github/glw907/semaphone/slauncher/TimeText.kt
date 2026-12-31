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
