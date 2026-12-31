package io.github.glw907.semaphone.phone

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** The phone's time to the minute, in its own time zone. */
interface Clock {
    /** Sends the time at once, then at each new minute and when the time or time zone is changed. */
    val now: Flow<LocalDateTime>
}

class PhoneClock(context: Context) : Clock {
    private val changes =
        IntentFilter(Intent.ACTION_TIME_TICK).apply {
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        }

    override val now: Flow<LocalDateTime> =
        context.broadcasts(changes).map { LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES) }
}
