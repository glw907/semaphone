package io.github.glw907.semaphone.dialer

import android.content.Context
import android.os.Handler
import android.os.Process

/**
 * Opens LineageOS's Phone app in place of a list that hangs or crashes, so that a person can still
 * call. It acts only while a list is in front, because nobody is waiting for one otherwise.
 *
 * @param openTheirs opens LineageOS's Phone app.
 * @param endOurs ends this process.
 */
internal class ListsGuard(
    askMain: (() -> Unit) -> Unit,
    private val openTheirs: () -> Unit,
    private val endOurs: () -> Unit
) {
    private val watchdog = Watchdog(askMain) {
        try {
            openTheirs()
        } finally {
            endOurs()
        }
    }

    @Volatile
    private var inFront = false

    fun inFront(now: Boolean) {
        inFront = now
        watchdog.watch(now)
    }

    fun tick() = watchdog.tick()

    /** Goes before [next], which reports the crash and ends the process. */
    fun crashHandler(next: Thread.UncaughtExceptionHandler?) =
        Thread.UncaughtExceptionHandler { thread, crash ->
            try {
                if (inFront) openTheirs()
            } finally {
                next?.uncaughtException(thread, crash)
            }
        }

    private fun start() {
        watchdog.start()
        Thread.setDefaultUncaughtExceptionHandler(
            crashHandler(Thread.getDefaultUncaughtExceptionHandler())
        )
    }

    companion object {
        private var ours: ListsGuard? = null

        /** The one for this process, from its first list on. */
        fun of(context: Context): ListsGuard = ours ?: run {
            val main = Handler(context.mainLooper)
            ListsGuard(
                askMain = { main.post(it) },
                openTheirs = { openTheirPhoneApp(context) },
                endOurs = { Process.killProcess(Process.myPid()) }
            ).also {
                ours = it
                it.start()
            }
        }
    }
}

private fun openTheirPhoneApp(context: Context) {
    // LineageOS can't lack it, but a person can turn it off, and then there is nothing to open.
    context.packageManager.getLaunchIntentForPackage("com.android.dialer")
        ?.let(context::startActivity)
}
