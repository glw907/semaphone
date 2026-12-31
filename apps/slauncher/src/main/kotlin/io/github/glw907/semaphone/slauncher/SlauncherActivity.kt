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
import io.github.glw907.semaphone.phone.Clock

class SlauncherActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setUpBars()
    val clock = Clock(this)
    setContent {
      val now by clock.changes.collectAsStateWithLifecycle(initialValue = clock.now())
      Page { FirstScreen(time = timeText(now.toLocalTime())) }
    }
  }

  /**
   * Hides the status bar and makes the navigation bar see-through. Android restarts the activity when the phone changes
   * between light and dark, so the buttons' color is chosen again here.
   */
  private fun setUpBars() {
    enableEdgeToEdge(navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT))
    // enableEdgeToEdge turns this on, which would put a pale band behind the buttons.
    window.isNavigationBarContrastEnforced = false
    window.insetsController?.run {
      hide(WindowInsets.Type.statusBars())
      systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }
  }
}
