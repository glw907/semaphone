package io.github.glw907.semaphone.slauncher

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation3.runtime.NavKey
import io.github.glw907.semaphone.design.Page
import io.github.glw907.semaphone.design.first.rememberMoreSwipe
import io.github.glw907.semaphone.design.setUpBars
import io.github.glw907.semaphone.design.stack.PageStack
import io.github.glw907.semaphone.phone.PhoneApps
import io.github.glw907.semaphone.phone.PhoneBattery
import io.github.glw907.semaphone.phone.PhoneClock
import io.github.glw907.semaphone.phone.PhoneLayoutSetting
import io.github.glw907.semaphone.phone.PhoneMissedMarks
import java.time.InstantSource
import java.time.ZoneId
import kotlinx.coroutines.channels.Channel
import kotlinx.serialization.Serializable

/** Names the home app's one page in its stack. */
@Serializable
internal data object HomeKey : NavKey

/**
 * The home app's one page. Back and the Home button both end on the first screen, and neither
 * leaves it. Nothing here reads what an intent carries.
 */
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

    /** Nobody has been looking at this page: it is new, or something has covered it. */
    private var isCovered = true

    /**
     * Each press of the Home button, and whether the page was covered then. A press waits here
     * until the page is drawn, because LineageOS can start the app again with one.
     */
    private val homePresses = Channel<Boolean>(Channel.CONFLATED)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setUpBars()
        setContent { Page { Home() } }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        homePresses.trySend(isCovered)
    }

    override fun onResume() {
        super.onResume()
        isCovered = false
        firstScreen.onShown()
    }

    override fun onStop() {
        super.onStop()
        isCovered = true
    }

    private fun openQuiet() = startActivity(Intent(this, QuietActivity::class.java))

    @Composable
    private fun Home() {
        val stack = remember { mutableStateListOf(HomeKey) }
        val swipe = rememberMoreSwipe()
        val apps = remember { PhoneApps(this) }
        LaunchedEffect(swipe) {
            for (covered in homePresses) {
                // Coming from another app, the first screen is there from the start.
                if (covered) swipe.jumpToFirstScreen() else swipe.moveTo(more = false)
            }
        }
        PageStack(stack, onBackAtFirst = { swipe.moveTo(more = false) }) {
            // No page says yet that the phone lacks an app, so such a tap does nothing.
            HomeScreen(firstScreen, more, onOpen = { apps.open(it) }, ::openQuiet, swipe)
        }
    }
}
