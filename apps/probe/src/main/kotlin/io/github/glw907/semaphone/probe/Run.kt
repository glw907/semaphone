package io.github.glw907.semaphone.probe

import android.app.Activity
import android.os.Bundle
import android.util.Log
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.concurrent.thread

private const val TAG = "semaphone-probe"

/** The name of one call from [BY_HAND], for the shell to give. */
private const val EXTRA_CALL = "call"

/** Whether a run is going on. It outlives [Run], because Back closes the screen and not the run. */
private val running = AtomicBoolean()

/**
 * Makes one full run, or the one call the shell names, and closes. It draws nothing.
 *
 * A start during a run does nothing. Two runs at once could each put back what the other changed, and
 * their lines would mix.
 *
 * It stays open while the run works, because Android gives the networks in range only to an app that
 * is open. The manifest keeps a turn of the phone from closing it.
 */
class Run : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState != null) {
            // Android stopped the app during a run and brought this screen back. Nobody asked for a
            // second run.
            finish()
            return
        }
        if (!running.compareAndSet(false, true)) {
            finish()
            return
        }
        val phone = AndroidPhone(applicationContext)
        val byHand = intent.hasExtra(EXTRA_CALL)
        val name = intent.getStringExtra(EXTRA_CALL).orEmpty()
        thread(name = TAG) {
            try {
                if (byHand) probeByHand(phone, name, ::log) else probe(phone, CALLS, ::log)
            } finally {
                running.set(false)
            }
            runOnUiThread(::finish)
        }
    }

    private fun log(line: String) {
        Log.i(TAG, line)
    }
}
