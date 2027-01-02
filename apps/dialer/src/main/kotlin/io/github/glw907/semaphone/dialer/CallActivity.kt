package io.github.glw907.semaphone.dialer

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import io.github.glw907.semaphone.design.Page
import io.github.glw907.semaphone.design.setUpBars
import io.github.glw907.semaphone.dialer.state.CurrentCalls
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * The page of the calls. It alone shows over the lock screen, so it holds nothing but calls (record
 * 0015). [CallService] opens it, and it closes when Telecom lets that service go.
 */
class CallActivity : ComponentActivity() {
    private var visible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // LineageOS brings the page back after our process died, but the call is with its own app.
        val calls = CurrentCalls.calls.value ?: return finishAndRemoveTask()
        setUpBars()
        lifecycleScope.launch {
            CurrentCalls.calls.first { it == null }
            finishAndRemoveTask()
        }
        setContent {
            val now = calls.all.collectAsStateWithLifecycle().value
            Page { CallPages(now, calls, onLeave = { moveTaskToBack(true) }) }
        }
    }

    override fun onStart() {
        super.onStart()
        visible = true
    }

    override fun onResume() {
        super.onResume()
        // It runs once the page is part of a window, with everything on it made.
        window.decorView.post { CurrentCalls.onPageShown?.invoke() }
    }

    override fun onStop() {
        super.onStop()
        visible = false
    }

    // The phone lights only for a page that is new. A second call can come while it is dark.
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (!visible) recreate()
    }
}
