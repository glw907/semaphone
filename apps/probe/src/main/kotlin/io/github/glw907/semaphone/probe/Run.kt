package io.github.glw907.semaphone.probe

import android.app.Activity
import android.os.Bundle
import android.util.Log
import kotlin.concurrent.thread

private const val TAG = "semaphone-probe"

/**
 * Makes one full run and closes. It draws nothing.
 *
 * It stays open while the run works, because Android gives the networks in range only to an app that
 * is open.
 */
class Run : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState != null) {
            // Android made this screen again, for a turn of the phone. The run goes on without it.
            finish()
            return
        }
        val phone = AndroidPhone(applicationContext)
        thread(name = TAG) {
            probe(phone, CALLS) { Log.i(TAG, it) }
            runOnUiThread(::finish)
        }
    }
}
