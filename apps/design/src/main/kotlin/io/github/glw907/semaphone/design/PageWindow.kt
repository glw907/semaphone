package io.github.glw907.semaphone.design

import android.app.Activity
import android.graphics.Color
import android.view.WindowInsets
import android.view.WindowInsetsController
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge

/**
 * Hides the status bar and makes the navigation bar see-through. Android restarts the activity
 * when the phone changes between light and dark, so the buttons' color is chosen again here.
 * The style is never [SystemBarStyle.auto], which puts a pale band behind the buttons, and puts
 * it back after each turn of the screen.
 */
fun ComponentActivity.setUpBars() {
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

/**
 * Makes this page fade in over the page it was opened from, and fade out again at Back. Android
 * skips both when animations are turned off. It uses its own instead when the page opens from
 * outside the app, as from the pull-down panel. Call it in `onCreate`.
 */
fun Activity.fadeInAndOut() {
    overrideActivityTransition(
        Activity.OVERRIDE_TRANSITION_OPEN,
        R.anim.page_fade_in,
        R.anim.page_stay
    )
    overrideActivityTransition(
        Activity.OVERRIDE_TRANSITION_CLOSE,
        R.anim.page_stay,
        R.anim.page_fade_out
    )
}
