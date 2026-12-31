package io.github.glw907.semaphone.probe

import android.app.Activity
import android.os.Bundle
import android.util.Log
import android.view.WindowManager
import kotlin.concurrent.thread

private const val TAG = "semaphone-probe"

/**
 * Makes one full run and closes. It draws nothing, and a tap goes to the app under it.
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
        window.addFlags(
            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
        )
        val phone = AndroidPhone(applicationContext)
        thread(name = TAG) {
            probe(phone, CALLS) { Log.i(TAG, it) }
            runOnUiThread(::finish)
        }
    }
}
