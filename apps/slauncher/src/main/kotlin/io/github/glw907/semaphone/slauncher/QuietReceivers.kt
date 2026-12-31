package io.github.glw907.semaphone.slauncher

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import java.time.InstantSource
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

/** Ends Quiet when its alarm goes off. */
class QuietAlarm : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) = check(context)
}

/**
 * Checks Quiet when the phone starts, since a restart clears every alarm. Android reports the start
 * twice, before the first unlock and after it, and checking twice does no harm.
 */
class QuietAtStart : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_LOCKED_BOOT_COMPLETED, Intent.ACTION_BOOT_COMPLETED -> check(context)
        }
    }
}

/** Android may stop Slauncher once a receiver returns, so this one says when it is done. */
private fun BroadcastReceiver.check(context: Context) {
    val result = goAsync()
    MainScope().launch {
        try {
            checkQuiet(phoneQuiet(context), InstantSource.system())
        } finally {
            result.finish()
        }
    }
}
