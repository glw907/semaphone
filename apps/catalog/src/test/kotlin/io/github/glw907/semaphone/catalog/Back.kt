package io.github.glw907.semaphone.catalog

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.AndroidComposeTestRule

/** Presses Back [times] in a row, with nothing drawn between. */
internal fun AndroidComposeTestRule<*, out ComponentActivity>.back(times: Int = 1) = runOnUiThread {
    repeat(times) { activity.onBackPressedDispatcher.onBackPressed() }
}
