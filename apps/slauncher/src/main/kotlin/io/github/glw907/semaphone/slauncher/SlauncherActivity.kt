package io.github.glw907.semaphone.slauncher

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.core.util.Consumer
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.glw907.semaphone.design.Page
import io.github.glw907.semaphone.design.setUpBars
import io.github.glw907.semaphone.phone.PhoneApps
import io.github.glw907.semaphone.phone.PhoneBattery
import io.github.glw907.semaphone.phone.PhoneClock
import io.github.glw907.semaphone.phone.PhoneLayoutSetting
import io.github.glw907.semaphone.phone.PhoneMissedMarks
import java.time.InstantSource
import java.time.ZoneId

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
                    InstantSource.system(),
                    ZoneId::systemDefault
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
                    firstScreen = { FirstScreen(firstScreen, open, ::openQuiet) },
                    list = { MoreScreen(more, swipe.list, open, swipe.listScrolls) }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        wasCovered = false
        firstScreen.onShown()
    }

    override fun onStop() {
        super.onStop()
        wasCovered = true
    }

    private fun openQuiet() = startActivity(Intent(this, QuietActivity::class.java))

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
}
