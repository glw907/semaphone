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
class Clock(private val context: Context) {
    fun now(): LocalDateTime = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES)

    /**
     * Sends the time at once, then at each new minute and whenever the time or the time zone is
     * changed.
     */
    val changes: Flow<LocalDateTime> =
        callbackFlow {
            val receiver =
                object : BroadcastReceiver() {
                    override fun onReceive(context: Context, intent: Intent) {
                        trySend(now())
                    }
                }
            val events =
                IntentFilter(Intent.ACTION_TIME_TICK).apply {
                    addAction(Intent.ACTION_TIME_CHANGED)
                    addAction(Intent.ACTION_TIMEZONE_CHANGED)
                }
            context.registerReceiver(receiver, events, Context.RECEIVER_NOT_EXPORTED)
            trySend(now())
            awaitClose { context.unregisterReceiver(receiver) }
        }
            .conflate()
}
