package io.github.glw907.semaphone.dialer

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import io.github.glw907.semaphone.design.Page
import io.github.glw907.semaphone.design.setUpBars
import io.github.glw907.semaphone.dialer.state.CurrentCalls
import io.github.glw907.semaphone.dialer.state.Shown
import io.github.glw907.semaphone.dialer.state.shown
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * The page of the calls. It alone shows over the lock screen, so it holds nothing but calls (record
 * 0015). [CallService] opens it, and it closes once the calls leave it nothing to show.
 */
class CallActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // LineageOS brings the page back after our process died, but the call is with its own app.
        val first = CurrentCalls.calls.value ?: return finishAndRemoveTask()
        setUpBars()
        lifecycleScope.launch {
            // A new call can come to a new service while this page tells of one that failed.
            CurrentCalls.calls.collectLatest { calls ->
                calls?.all?.first { shown(it) == Shown.Nothing }
                finishAndRemoveTask()
            }
        }
        // The last calls stay on the page while it fades.
        val latest = CurrentCalls.calls.filterNotNull()
        setContent {
            val calls = latest.collectAsStateWithLifecycle(first).value
            val now = calls.all.collectAsStateWithLifecycle().value
            Page { CallPages(now, calls, onLeave = { moveTaskToBack(true) }) }
        }
    }

    override fun onResume() {
        super.onResume()
        // It runs once the page is part of a window, with everything on it made.
        window.decorView.post { CurrentCalls.pageShown() }
    }

    // A second call can come while the page is open and the phone is dark. By its source, LineageOS
    // lights the phone for an open page too. No phone has shown that yet, so this makes a new one.
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (!lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) recreate()
    }
}
