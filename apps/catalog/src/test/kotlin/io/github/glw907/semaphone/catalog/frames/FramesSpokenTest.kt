package io.github.glw907.semaphone.catalog.frames

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import io.github.glw907.semaphone.design.Page
import io.github.glw907.semaphone.design.frames.Corner
import io.github.glw907.semaphone.design.frames.Gap
import io.github.glw907.semaphone.design.frames.PlainPage
import io.github.glw907.semaphone.design.frames.ProgressLine
import io.github.glw907.semaphone.design.frames.QuestionPage
import io.github.glw907.semaphone.design.frames.Sentence
import io.github.glw907.semaphone.design.frames.Stack
import io.github.glw907.semaphone.design.frames.Title
import io.github.glw907.semaphone.design.frames.Words
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** What a screen reader says for each item, in order. */
@RunWith(RobolectricTestRunner::class)
class FramesSpokenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun assertSays(vararg items: String, part: @Composable () -> Unit) {
        compose.setContent { Page { part() } }
        val said = compose.onRoot().fetchSemanticsNode().spoken()
        assertEquals(items.toList(), said)
    }

    /** Each item's words, then what it is, whether it is off, and what a tap does. */
    private fun SemanticsNode.spoken(): List<String> {
        val words =
            config.getOrNull(SemanticsProperties.ContentDescription)
                ?: config.getOrNull(SemanticsProperties.Text)?.map { it.text }
        val extras =
            listOfNotNull(
                "heading".takeIf { SemanticsProperties.Heading in config },
                "button".takeIf { config.getOrNull(SemanticsProperties.Role) == Role.Button },
                "disabled".takeIf { SemanticsProperties.Disabled in config },
                config.getOrNull(SemanticsActions.OnClick)?.label?.let { "tap to $it" }
            )
        val own = words?.let { listOf((it + extras).joinToString()) }.orEmpty()
        return own + children.flatMap { it.spoken() }
    }

    @Test
    fun aTitle() = assertSays("Anna, heading") { Title("Anna") }

    @Test
    fun aTitleThatOpens() = assertSays("Anna, heading, button, tap to open") {
        Title("Anna", onOpen = {})
    }

    @Test
    fun aTitleCutShortIsSaidWhole() {
        val title = "Bring a chair, a dish to share, and a game for the neighbors on the corner"
        assertSays("$title, heading") { Title(title) }
    }

    @Test
    fun aSentence() = assertSays("Mobile, 4:12", "Too early") {
        Stack {
            Sentence("Mobile, 4:12")
            Sentence("Too early", mistake = true)
        }
    }

    @Test
    fun wordsAParagraphAtATime() = assertSays("One.", "Two.", "It can't be undone.") {
        Words(listOf("One.", "Two."), warning = "It can't be undone.")
    }

    @Test
    fun aProgressLine() = assertSays("40 percent") { ProgressLine(0.4f, spoken = "40 percent") }

    @Test
    fun aGapSaysNothing() = assertSays { Stack { Gap() } }

    @Test
    fun aPlainPage() = assertSays(
        "Anna, heading",
        "Mobile",
        "Words.",
        "Cancel, button",
        "Sending..., button, disabled"
    ) {
        PlainPage(
            "Anna",
            sentence = "Mobile",
            yes = Corner("Sending…", onTap = {}, waiting = true),
            no = Corner("Cancel", onTap = {})
        ) { Words(listOf("Words.")) }
    }

    @Test
    fun aQuestionPage() = assertSays(
        "Delete Sam?, heading",
        "Their number leaves Contacts.",
        "Cancel, button",
        "Delete, button"
    ) {
        QuestionPage(
            "Delete Sam?",
            yes = Corner("Delete", onTap = {}),
            no = Corner("Cancel", onTap = {}),
            words = listOf("Their number leaves Contacts.")
        )
    }
}
