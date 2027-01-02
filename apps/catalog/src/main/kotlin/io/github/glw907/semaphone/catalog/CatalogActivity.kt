package io.github.glw907.semaphone.catalog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.glw907.semaphone.design.Page
import io.github.glw907.semaphone.design.fadeInAndOut
import io.github.glw907.semaphone.design.setUpBars

/** Shows every part of `design`, for developers. */
class CatalogActivity : ComponentActivity() {
    private val catalog: CatalogViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setUpBars()
        fadeInAndOut()
        // The phone makes the activity again when either of these changes.
        val phones =
            Look(
                dark = resources.configuration.isNightModeActive,
                larger = resources.configuration.fontScale > 1f
            )
        setContent {
            val picked by catalog.look.collectAsStateWithLifecycle()
            val look = picked ?: phones
            Page(dark = look.dark, larger = look.larger) { CatalogScreen(look, catalog::pick) }
        }
    }
}
