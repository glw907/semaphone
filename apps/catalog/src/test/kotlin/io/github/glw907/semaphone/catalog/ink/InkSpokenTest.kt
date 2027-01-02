package io.github.glw907.semaphone.catalog.ink

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onChildren
import androidx.compose.ui.test.onNodeWithContentDescription
import io.github.glw907.semaphone.design.Page
import io.github.glw907.semaphone.design.ink.BigDigits
import io.github.glw907.semaphone.design.ink.Clock
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** A screen reader hears each part as one item, and never digit by digit. */
@RunWith(RobolectricTestRunner::class)
class InkSpokenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun theClockSaysTheTime() {
        compose.setContent { Page { Clock("10:45") } }
        assertOneItemSays("10:45")
    }

    @Test
    fun bigDigitsSayTheirSpokenWords() {
        compose.setContent { Page { BigDigits("8:42", spoken = "8 minutes 42 seconds") } }
        assertOneItemSays("8 minutes 42 seconds")
    }

    private fun assertOneItemSays(words: String) {
        compose.onNodeWithContentDescription(words).assertContentDescriptionEquals(words)
        compose.onNodeWithContentDescription(words).onChildren().assertCountEquals(0)
        compose.onAllNodes(hasText("", substring = true)).assertCountEquals(0)
    }
}
