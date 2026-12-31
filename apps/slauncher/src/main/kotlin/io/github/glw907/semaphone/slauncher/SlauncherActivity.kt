package io.github.glw907.semaphone.slauncher

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.WindowInsets
import android.view.WindowInsetsController
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.core.util.Consumer
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.glw907.semaphone.design.Page
import io.github.glw907.semaphone.phone.PhoneApps
import io.github.glw907.semaphone.phone.PhoneBattery
import io.github.glw907.semaphone.phone.PhoneClock
import io.github.glw907.semaphone.phone.PhoneLayoutSetting
import io.github.glw907.semaphone.phone.PhoneMissedMarks
import java.time.InstantSource

class SlauncherActivity : ComponentActivity() {
    private val models =
        viewModelFactory {
            // They outlast this activity, so they hold the application and never the activity.
            // One layout serves both, so that an app is always on one screen or the other.
            val layout by lazy { CurrentLayout(PhoneLayoutSetting(applicationContext)) }
            initializer {
                FirstScreenViewModel(
                    PhoneClock(applicationContext),
                    PhoneBattery(applicationContext),
                    layout,
                    PhoneMissedMarks(),
                    phoneQuiet(applicationContext),
                    InstantSource.system()
                )
            }
            initializer {
                MoreViewModel(PhoneApps(applicationContext), layout)
            }
        }
    private val firstScreen: FirstScreenViewModel by viewModels { models }
    private val more: MoreViewModel by viewModels { models }

    /** Another app, or the lock screen, has covered Slauncher since it was last in front. */
    private var wasCovered = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setUpBars()
        val apps = PhoneApps(this)
        setContent {
            Page {
                val swipe = rememberMoreSwipe()
                // Always on, because Back on the first screen has nowhere to go.
                BackHandler { swipe.moveTo(more = false) }
                OnHome {
                    // Coming from another app, the first screen is there from the start.
                    if (wasCovered) swipe.jumpToFirstScreen() else swipe.moveTo(more = false)
                }
                // No page says yet that the phone lacks an app, so such a tap does nothing.
                val open: (packageName: String) -> Unit = { apps.open(it) }
                BothScreens(
                    swipe,
                    firstScreen = { FirstScreen(firstScreen, open) },
                    list = { MoreScreen(more, swipe.list, open, swipe.listScrolls) }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        wasCovered = false
        firstScreen.onReturn()
    }

    override fun onStop() {
        super.onStop()
        wasCovered = true
    }

    /** Calls [onHome] at each press of the Home button while Slauncher is running. */
    @Composable
    private fun OnHome(onHome: () -> Unit) {
        val latest by rememberUpdatedState(onHome)
        DisposableEffect(Unit) {
            val listener = Consumer<Intent> { latest() }
            addOnNewIntentListener(listener)
            onDispose { removeOnNewIntentListener(listener) }
        }
    }

    /**
     * Hides the status bar and makes the navigation bar see-through. Android restarts the activity
     * when the phone changes between light and dark, so the buttons' color is chosen again here.
     * The style is never [SystemBarStyle.auto], which puts a pale band behind the buttons, and puts
     * it back after each turn of the screen.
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
