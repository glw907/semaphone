package io.github.glw907.semaphone.phone

import android.content.Context
import android.content.SharedPreferences
import android.content.SharedPreferences.OnSharedPreferenceChangeListener
import java.time.LocalTime
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged

/** When morning starts on a phone whose owner hasn't chosen an hour. */
val STARTING_MORNING: LocalTime = LocalTime.of(7, 0)

/** The hours the owner can choose, from 5:00 to 9:30 by half hours. None needs a.m. or p.m. */
val MORNING_HOURS: List<LocalTime> = List(10) { LocalTime.of(5, 0).plusMinutes(it * 30L) }

/** The hour morning starts, which is when a Quiet that is on until morning ends. */
interface MorningStart {
    /** Sends the hour at once, then each change. It is always one of [MORNING_HOURS]. */
    val hour: Flow<LocalTime>

    /** Keeps [hour], which is one of [MORNING_HOURS]. */
    fun choose(hour: LocalTime)
}

/**
 * Keeps the hour in a file of the app's own, which can't be opened before the phone is first
 * unlocked. So only a page reads it, and never a receiver. Quiet's rule holds its own end.
 */
class PhoneMorningStart(private val saved: SharedPreferences) : MorningStart {
    constructor(context: Context) :
        this(context.getSharedPreferences(FILE, Context.MODE_PRIVATE))

    override val hour: Flow<LocalTime> =
        callbackFlow {
            // Android holds a listener only weakly. The unregistering below keeps this one alive.
            val listener = OnSharedPreferenceChangeListener { _, _ -> trySend(read()) }
            saved.registerOnSharedPreferenceChangeListener(listener)
            trySend(read())
            awaitClose { saved.unregisterOnSharedPreferenceChangeListener(listener) }
        }.conflate().distinctUntilChanged()

    override fun choose(hour: LocalTime) =
        saved.edit().putInt(MINUTES, minutesAfterMidnight(hour)).apply()

    private fun read(): LocalTime {
        val minutes = saved.getInt(MINUTES, minutesAfterMidnight(STARTING_MORNING))
        return MORNING_HOURS.firstOrNull { minutesAfterMidnight(it) == minutes }
            ?: STARTING_MORNING
    }
}

private fun minutesAfterMidnight(hour: LocalTime): Int =
    ChronoUnit.MINUTES.between(LocalTime.MIDNIGHT, hour).toInt()

private const val FILE = "morning"

/** The hour, as minutes after midnight. */
internal const val MINUTES = "minutes"
