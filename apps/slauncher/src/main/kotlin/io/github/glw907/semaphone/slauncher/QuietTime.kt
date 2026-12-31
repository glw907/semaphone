package io.github.glw907.semaphone.slauncher

import io.github.glw907.semaphone.phone.QuietChoice
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit

/**
 * When a Quiet turned on at [now] ends. "For an hour" is 60 minutes, whatever the clocks do. "Until
 * morning" is the next time the clock reads [morning]. The end is in whole seconds, as the rule
 * keeps it.
 */
fun quietEnd(now: ZonedDateTime, choice: QuietChoice, morning: LocalTime): Instant = when (choice) {
    QuietChoice.HOUR -> now.toInstant().plus(1, ChronoUnit.HOURS).truncatedTo(ChronoUnit.SECONDS)
    QuietChoice.MORNING -> nextMorning(now, morning).toInstant()
}

private fun nextMorning(now: ZonedDateTime, morning: LocalTime): ZonedDateTime {
    val today = now.toLocalDate()
    return today.atTime(morning).atZone(now.zone).takeIf { it.isAfter(now) }
        ?: today.plusDays(1).atTime(morning).atZone(now.zone)
}

/**
 * Where the end of an "until morning" Quiet goes when morning is moved to [morning]. It keeps the
 * date that [until] has in [zone], so it can be in the past.
 */
fun movedQuietEnd(until: Instant, morning: LocalTime, zone: ZoneId): Instant =
    until.atZone(zone).toLocalDate().atTime(morning).atZone(zone).toInstant()

/** The end of a Quiet as the owner reads it, such as `7:00`. */
fun quietEndText(until: Instant, zone: ZoneId): String = timeText(until.atZone(zone).toLocalTime())

/** Quiet is over at [until] itself, because that is when its alarm goes off. */
fun quietIsOver(now: Instant, until: Instant): Boolean = !now.isBefore(until)
