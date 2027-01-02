package io.github.glw907.semaphone.dialer.line

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** A stub. The cable's way to have [FakeLineService] bring a made-up call. */
class FakeLineReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) = Unit
}
