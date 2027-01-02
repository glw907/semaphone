package io.github.glw907.semaphone.catalog.talk

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import io.github.glw907.semaphone.catalog.frames.spoken
import io.github.glw907.semaphone.design.Page
import io.github.glw907.semaphone.design.reading.samplePicture
import io.github.glw907.semaphone.design.talk.ConversationPage
import io.github.glw907.semaphone.design.talk.Turn
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/** What a screen reader says for each turn, from the top of the page down. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TalkSpokenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun said(page: @Composable () -> Unit): List<String> {
        compose.setContent { Page { page() } }

        fun SemanticsNode.all(): List<SemanticsNode> = listOf(this) + children.flatMap { it.all() }
        // The list holds its newest turn first, and a screen reader goes by where each one is.
        return compose
            .onRoot()
            .fetchSemanticsNode()
            .all()
            .filter { it.children.isEmpty() }
            .sortedBy { it.boundsInRoot.top }
            .flatMap { it.spoken() }
    }

    @Test
    fun eachTurnSaysWhoSaidItAndWhat() = assertEquals(
        listOf(
            "Anna, heading",
            "Sunday at 4:15 PM",
            "Anna: Did you find the ladder?, button, tap to open",
            "You: It's behind the shed, button, tap to open"
        ),
        said { ShortTalk() }.take(4)
    )

    @Test
    fun aGroupNamesEachPerson() {
        val turns =
            listOf(
                Turn.Theirs("Ben", "How tall?"),
                Turn.Sent(samplePicture(0), mine = false, who = "Joan"),
                Turn.Mine("Two stories")
            )
        val said = said { ConversationPage("Ben and 3 others", turns, "", {}, {}) }
        assertEquals(
            listOf("Ben: How tall?", "Joan: ${samplePicture(0).spoken}", "You: Two stories"),
            said.subList(1, 4)
        )
    }

    @Test
    fun aTurnThatWasNotSentSaysSo() {
        val turns =
            listOf(
                Turn.Sent(samplePicture(0), mine = true),
                Turn.Mine("On my way", notSent = true)
            )
        val said = said { ConversationPage("Marcus", turns, "", {}, {}) }
        assertEquals(
            listOf("You: ${samplePicture(0).spoken}", "You: On my way. Not sent"),
            said.subList(1, 3)
        )
    }
}
