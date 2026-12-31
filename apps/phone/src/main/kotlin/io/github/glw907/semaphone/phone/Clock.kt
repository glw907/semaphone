package io.github.glw907.semaphone.phone

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate

/** The phone's time to the minute, in its own time zone. */
interface Clock {
    /** Sends the time at once, then at each new minute and when the time or time zone is changed. */
    val now: Flow<LocalDateTime>
}

class PhoneClock(private val context: Context) : Clock {
    override val now: Flow<LocalDateTime> =
        callbackFlow {
            val receiver =
                object : BroadcastReceiver() {
                    override fun onReceive(context: Context, intent: Intent) {
                        trySend(currentMinute())
                    }
                }
            val events =
                IntentFilter(Intent.ACTION_TIME_TICK).apply {
                    addAction(Intent.ACTION_TIME_CHANGED)
                    addAction(Intent.ACTION_TIMEZONE_CHANGED)
                }
            context.registerReceiver(receiver, events, Context.RECEIVER_NOT_EXPORTED)
            trySend(currentMinute())
            awaitClose { context.unregisterReceiver(receiver) }
        }.conflate()

    private fun currentMinute() = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES)
}
