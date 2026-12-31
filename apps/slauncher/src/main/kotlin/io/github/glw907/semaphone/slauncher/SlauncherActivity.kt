package io.github.glw907.semaphone.slauncher

import android.graphics.Color
import android.os.Bundle
import android.view.WindowInsets
import android.view.WindowInsetsController
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.glw907.semaphone.design.Page
import io.github.glw907.semaphone.phone.PhoneClock

class SlauncherActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setUpBars()
        val clock = PhoneClock(this)
        setContent {
            val now by clock.now.collectAsStateWithLifecycle(initialValue = null)
            Page { now?.let { FirstScreen(time = timeText(it.toLocalTime())) } }
        }
    }

    /**
     * Hides the status bar and makes the navigation bar see-through. Android restarts the activity
     * when the phone changes between light and dark, so the buttons' color is chosen again here. The
     * style is never [SystemBarStyle.auto], which puts a pale band behind the buttons, and puts it
     * back after each turn of the screen.
     */
    private fun setUpBars() {
        val clear = Color.TRANSPARENT
        val dark = resources.configuration.isNightModeActive
        enableEdgeToEdge(
            navigationBarStyle =
                if (dark) SystemBarStyle.dark(clear) else SystemBarStyle.light(clear, clear)
        )
        window.insetsController?.run {
            hide(WindowInsets.Type.statusBars())
            systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }
}
