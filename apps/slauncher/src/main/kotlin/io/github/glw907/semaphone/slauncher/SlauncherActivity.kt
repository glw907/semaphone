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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.glw907.semaphone.design.Page
import io.github.glw907.semaphone.phone.PhoneApps
import io.github.glw907.semaphone.phone.PhoneBattery
import io.github.glw907.semaphone.phone.PhoneClock
import io.github.glw907.semaphone.phone.PhoneLayoutSetting

class SlauncherActivity : ComponentActivity() {
    private val firstScreen: FirstScreenViewModel by viewModels {
        viewModelFactory {
            // They outlast this activity, so they hold the application and never the activity.
            initializer {
                FirstScreenViewModel(
                    PhoneClock(applicationContext),
                    PhoneBattery(applicationContext),
                    CurrentLayout(PhoneLayoutSetting(applicationContext))
                )
            }
        }
    }
    private var moreIsOpen by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setUpBars()
        val apps = PhoneApps(this)
        setContent {
            // Always on, because Back on the first screen has nowhere to go.
            BackHandler { moreIsOpen = false }
            Page {
                if (moreIsOpen) {
                    MoreScreen()
                } else {
                    FirstScreen(
                        firstScreen,
                        // No page says yet that the phone lacks an app, so such a tap does nothing.
                        onOpen = { apps.open(it) },
                        onMore = { moreIsOpen = true }
                    )
                }
            }
        }
    }

    /** Android sends the Home button here while Slauncher is running. */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        moreIsOpen = false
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
