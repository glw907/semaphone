package io.github.glw907.semaphone.design.first

import androidx.compose.runtime.Immutable

/**
 * What the first screen shows, as plain words.
 *
 * @property time digits and a colon, such as `2:29`.
 * @property day the day and its part, such as "Wednesday afternoon".
 * @property date such as "December 30".
 * @property apps the large names, from the top down. They end one step above "More".
 * @property small what is going on now, at the bottom right.
 * @property battery is null while the phone doesn't know it, and then its place is empty.
 */
@Immutable
data class FirstLook(
    val time: String,
    val day: String,
    val date: String,
    val apps: List<AppName>,
    val small: SmallLine?,
    val battery: Battery?
)

/**
 * An app, by the name that is drawn.
 *
 * @property id tells this app from the others, and is what a tap reports.
 * @property dot whether the app has something new, such as a missed call.
 */
@Immutable
data class AppName(val id: String, val name: String, val dot: Boolean = false)

/**
 * The line beside "More", such as "Dinner with Grandma Rosa at 6:30 PM".
 *
 * @property name the part that is cut at a whole word when the line is too long.
 * @property end the part that always shows, such as "at 6:30 PM".
 * @property dot whether the line is new, as a reminder is until it is opened.
 */
@Immutable
data class SmallLine(val name: String, val end: String = "", val dot: Boolean = false)

/**
 * How full the battery is.
 *
 * @property low whether it is so low that it is drawn in ochre.
 */
@Immutable
data class Battery(val percent: Int, val low: Boolean = false)
