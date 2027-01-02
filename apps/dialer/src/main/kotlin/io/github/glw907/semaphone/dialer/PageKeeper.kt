package io.github.glw907.semaphone.dialer

import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.HandlerThread
import android.os.IBinder
import android.os.Message
import android.os.Messenger
import android.telecom.TelecomManager

/**
 * Outlives the calls process, in the process of the lists, and has LineageOS's page opened when it
 * dies with a call (records 0013 and 0014). [KeeperLink] is the other end.
 */
class PageKeeper : Service() {
    override fun onBind(intent: Intent): IBinder? {
        val keeping = keeping(applicationContext)
        if (intent.action == START_FAILED) {
            keeping.post { asking.startFailed() }
            return null
        }
        return Messenger(keeping).binder
    }

    internal companion object {
        /** Bound with this action, the keeper asks at once. */
        const val START_FAILED = "io.github.glw907.semaphone.dialer.START_FAILED"

        /** A message with this number brings the [TOKEN]. */
        const val HOLD = 1
        const val LET_GO = 2
        const val TOKEN = "token"

        private var keeping: Keeping? = null

        // The death of the calls process ends the service too, before the asking is done. So the
        // thread belongs to the process. A list that hangs can't stop it either.
        @Synchronized
        private fun keeping(context: Context) = keeping ?: Keeping(context).also { keeping = it }
    }
}

/** The keeper's thread, and what the calls process tells it. */
private class Keeping(private val context: Context) :
    Handler(HandlerThread("page keeper").apply { start() }.looper) {
    val asking = PageAsking(
        later = { delay, then -> postDelayed(then, delay) },
        ask = { context.getSystemService(TelecomManager::class.java).showInCallScreen(false) },
        // Nobody else takes back the notice of a process that is gone.
        onDeath = { CallNotice(context).clear() }
    )

    override fun handleMessage(message: Message) {
        when (message.what) {
            PageKeeper.HOLD -> message.data.getBinder(PageKeeper.TOKEN)?.let(asking::hold)
            PageKeeper.LET_GO -> asking.letGo()
        }
    }
}
