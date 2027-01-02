package io.github.glw907.semaphone.design.keys

import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

/**
 * A time as it is typed on a [TimePage]. Each change returns a new one.
 *
 * ```
 * var entry by remember { mutableStateOf(TimeEntry(alarm.time, is24Hour)) }
 * entry = entry.type('7')
 * ```
 *
 * The first digit replaces the time shown, and digits fill in from the right, so 1, 2, 3, 0 shows
 * "1", "12", "1:23", and "12:30".
 *
 * @param start the time shown before anything is typed, or null for none.
 * @param is24Hour writes "14:31", with no AM or PM.
 */
@ConsistentCopyVisibility
data class TimeEntry private constructor(
    private val start: LocalTime?,
    private val is24Hour: Boolean,
    private val digits: String,
    private val isAfternoon: Boolean
) {
    constructor(start: LocalTime?, is24Hour: Boolean) :
        this(
            start?.truncatedTo(ChronoUnit.MINUTES),
            is24Hour,
            digits = "",
            isAfternoon = start != null && start.hour >= NOON
        )

    /** The time, or null while it isn't whole. "Save" shows only for a whole one. */
    val time: LocalTime?
        get() = when {
            digits.isEmpty() -> start?.let { it.withHour(hourOfDay(it.hour)) }

            digits !in wholeTimes(is24Hour) -> null

            else -> LocalTime.of(
                hourOfDay(digits.dropLast(MINUTE_DIGITS).toInt()),
                digits.takeLast(MINUTE_DIGITS).toInt()
            )
        }

    /** What is shown large. Empty until a digit is typed, if there is no time to start. */
    val text: String
        get() = when {
            digits.isEmpty() -> start?.format(if (is24Hour) Hours24 else Hours12).orEmpty()
            digits.length <= MINUTE_DIGITS -> digits
            else -> "${digits.dropLast(MINUTE_DIGITS)}:${digits.takeLast(MINUTE_DIGITS)}"
        }

    /** "AM" or "PM", or null on a phone set to 24 hours. */
    val half: String?
        get() = when {
            is24Hour -> null
            isAfternoon -> "PM"
            else -> "AM"
        }

    /** The time of day in words, such as "In the morning". It is empty until the time is whole. */
    val says: String get() = time?.let(::inWords).orEmpty()

    /** The digits that can still lead to a time. */
    val next: Set<Char>
        get() = ('0'..'9').filterTo(mutableSetOf()) { digit ->
            wholeTimes(is24Hour).any { it.startsWith(digits + digit) }
        }

    /** Whether there is a typed digit for [erase] to take back. */
    val canErase: Boolean get() = digits.isNotEmpty()

    /** Adds [digit], or changes nothing when it isn't one of [next]. */
    fun type(digit: Char): TimeEntry = if (digit in next) copy(digits = digits + digit) else this

    /**
     * Takes back the last digit. Taking back the first one brings back the time from the start,
     * with AM or PM as it is now.
     */
    fun erase(): TimeEntry = copy(digits = digits.dropLast(1))

    /** Turns AM to PM, or PM to AM. */
    fun turnHalf(): TimeEntry = copy(isAfternoon = !isAfternoon)

    private fun hourOfDay(hour: Int): Int = when {
        is24Hour -> hour
        isAfternoon -> hour % NOON + NOON
        else -> hour % NOON
    }
}

/** The end of an event after its start moves. The event keeps its length. */
fun movedEnd(start: LocalDateTime, end: LocalDateTime, newStart: LocalDateTime): LocalDateTime =
    newStart + Duration.between(start, end)

/** What is wrong with an event's [end], for its `TimePage` to say, or null when it can be right. */
fun mistakeInEnd(start: LocalDateTime, end: LocalDateTime): String? =
    if (end < start) "That's before it starts." else null

private fun inWords(time: LocalTime): String = when {
    time == LocalTime.MIDNIGHT -> "Midnight"
    time == LocalTime.NOON -> "Noon"
    time.hour < MORNING -> "At night"
    time.hour < NOON -> "In the morning"
    time.hour < EVENING -> "In the afternoon"
    time.hour < NIGHT -> "In the evening"
    else -> "At night"
}

/** The digits of every time that can be typed. With 24 hours, "730" and "0730" are one time. */
private fun wholeTimes(is24Hour: Boolean) = if (is24Hour) Times24 else Times12

private val Minutes = (0..59).map { "$it".padStart(MINUTE_DIGITS, '0') }
private val Times12 = timesOf((1..12).map { "$it" })
private val Times24 = timesOf((0..23).flatMap { listOf("$it", "$it".padStart(2, '0')) })

private fun timesOf(hours: List<String>): Set<String> =
    hours.flatMapTo(mutableSetOf()) { hour -> Minutes.map { hour + it } }

private val Hours12 = DateTimeFormatter.ofPattern("h:mm", Locale.US)
private val Hours24 = DateTimeFormatter.ofPattern("HH:mm", Locale.US)

private const val MINUTE_DIGITS = 2
private const val MORNING = 4
private const val NOON = 12
private const val EVENING = 17
private const val NIGHT = 21
