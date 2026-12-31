package io.github.glw907.semaphone.phone

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate

/**
 * Sends the latest broadcast that [filter] matches, for as long as someone is reading. A slow
 * reader misses the ones between. The first value comes at once. It is the last broadcast if Android
 * keeps that one, and null if it doesn't.
 */
internal fun Context.broadcasts(filter: IntentFilter): Flow<Intent?> = callbackFlow {
    val receiver =
        object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                trySend(intent)
            }
        }
    trySend(registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED))
    awaitClose { unregisterReceiver(receiver) }
}.conflate()
