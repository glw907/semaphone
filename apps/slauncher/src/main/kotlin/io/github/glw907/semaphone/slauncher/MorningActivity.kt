package io.github.glw907.semaphone.slauncher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.glw907.semaphone.design.Page
import io.github.glw907.semaphone.design.fadeInAndOut
import io.github.glw907.semaphone.design.setUpBars
import io.github.glw907.semaphone.phone.PhoneMorningStart
import java.time.InstantSource
import java.time.ZoneId

/** The page that "Morning starts" on Quiet's page opens. */
class MorningActivity : ComponentActivity() {
    private val morning: MorningViewModel by viewModels {
        viewModelFactory {
            initializer {
                MorningViewModel(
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
        setContent { Page { MorningScreen(morning) } }
    }
}
