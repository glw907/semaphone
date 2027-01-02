package io.github.glw907.semaphone.dialer

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import io.github.glw907.semaphone.dialer.state.CurrentCalls

/** Ends the call that the notice shows, from the notice's "Hang up". */
class EndCallReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        CurrentCalls.calls.value?.end(intent.getIntExtra(CALL, 0))
    }

    internal companion object {
        /** The call's id. No call has 0. */
        const val CALL = "call"
    }
}
