package io.github.glw907.semaphone.slauncher

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.glw907.semaphone.design.Page
import io.github.glw907.semaphone.design.fadeInAndOut
import io.github.glw907.semaphone.design.setUpBars
import io.github.glw907.semaphone.phone.PhoneClock
import io.github.glw907.semaphone.phone.PhoneMorningStart
import java.time.InstantSource
import java.time.ZoneId

/**
 * Quiet's page. The first screen's line, the switch in the pull-down panel, and LineageOS's page
 * for the rule all open it. Android refuses a do-not-disturb rule that names no page.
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setUpBars()
        fadeInAndOut()
        setContent { Page { QuietScreen(quiet, ::openMorning) } }
    }

    override fun onResume() {
        super.onResume()
        quiet.onShown()
    }

    private fun openMorning() = startActivity(Intent(this, MorningActivity::class.java))
}
