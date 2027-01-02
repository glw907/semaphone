package io.github.glw907.semaphone.slauncher

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation3.runtime.NavKey
import io.github.glw907.semaphone.design.Page
import io.github.glw907.semaphone.design.fadeInAndOut
import io.github.glw907.semaphone.design.setUpBars
import io.github.glw907.semaphone.design.stack.PageStack
import io.github.glw907.semaphone.design.stack.rememberPageStack
import io.github.glw907.semaphone.phone.PhoneClock
import io.github.glw907.semaphone.phone.PhoneMorningStart
import java.time.InstantSource
import java.time.ZoneId
import kotlinx.serialization.Serializable

// LineageOS saves these two names with the stack, so a rename breaks a stack saved before it.
@Serializable
internal data object QuietKey : NavKey

/** The hour that ends "Until morning". */
@Serializable
internal data object MorningKey : NavKey

/**
 * Quiet's page, and "Morning starts" over it. The first screen's line, the switch in the pull-down
 * panel, and LineageOS's page for the rule all open it. LineageOS refuses a do-not-disturb rule
 * that names neither a page nor a service. Nothing here reads what an intent carries.
 */
class QuietActivity : ComponentActivity() {
    private val quiet: QuietViewModel by viewModels {
        viewModelFactory {
            initializer {
                QuietViewModel(
                    PhoneClock(applicationContext),
                    PhoneMorningStart(applicationContext),
                    phoneQuiet(applicationContext),
                    InstantSource.system(),
                    ZoneId::systemDefault
                )
            }
        }
    }

    /**
     * Counted, because after LineageOS has ended the app, a new intent arrives before the pages
     * are drawn. A listener set among the pages would miss it.
     */
    private var newIntents by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setUpBars()
        fadeInAndOut()
        setContent { Page { Pages() } }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        newIntents++
    }

    override fun onResume() {
        super.onResume()
        quiet.onShown()
    }

    @Composable
    private fun Pages() {
        val stack = rememberPageStack(QuietKey)
        LaunchedEffect(newIntents) {
            if (newIntents > 0) stack.removeAll { it != QuietKey }
        }
        PageStack(stack) { key ->
            when (key) {
                QuietKey -> QuietScreen(quiet, onOpenMorning = { stack.add(MorningKey) })
                MorningKey -> MorningScreen(viewModel { morningViewModel() })
                else -> error("No page for $key")
            }
        }
    }

    private fun morningViewModel() = MorningViewModel(
        PhoneMorningStart(applicationContext),
        phoneQuiet(applicationContext),
        InstantSource.system(),
        ZoneId::systemDefault
    )
}
