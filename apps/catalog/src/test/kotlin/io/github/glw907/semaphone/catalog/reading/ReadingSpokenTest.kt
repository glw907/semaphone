package io.github.glw907.semaphone.catalog.reading

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import io.github.glw907.semaphone.catalog.frames.spoken
import io.github.glw907.semaphone.design.Page
import io.github.glw907.semaphone.design.reading.samplePicture
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/** What a screen reader says for each item, in order. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ReadingSpokenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun said(page: @Composable () -> Unit): List<String> {
        compose.setContent { Page { page() } }
        return compose.onRoot().fetchSemanticsNode().spoken()
    }

    @Test
    fun eachPictureSaysItsSpokenWords() {
        val pictures = List(4) { "${samplePicture(it).spoken}, button, tap to open" }
        assertEquals(listOf("Photos, heading") + pictures, said { Pictures(count = 4) })
    }

    @Test
    fun onePictureSaysItsSpokenWords() = assertEquals(
        listOf(
            "Sunday, heading",
            "Photo, Sunday at 2:10 PM",
            "From Anna, at 2:10 PM.",
            "Send, button"
        ),
        said { OnePicture() }
    )

    @Test
    fun aTextIsReadByParagraphs() {
        val said = said { ShortText() }
        assertEquals("Porch paint, heading", said.first())
        assertTrue(said[1].startsWith("Two gallons") && said[1].endsWith("under our name."))
        assertEquals(listOf("Changed Sunday", "Edit, button"), said.takeLast(2))
    }

    @Test
    fun writingOpensReadyToType() {
        said { Writing() }
        val field = compose.onNode(hasSetTextAction()).assertIsFocused().fetchSemanticsNode()
        val words = field.config[SemanticsProperties.EditableText].text
        assertEquals(words.length, field.config[SemanticsProperties.TextSelectionRange].start)
    }
}
