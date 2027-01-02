package io.github.glw907.semaphone.catalog.first

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasStateDescription
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import io.github.glw907.semaphone.catalog.lists.spokenLines
import io.github.glw907.semaphone.design.PreviewPage
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private val HasText = SemanticsMatcher.keyIsDefined(SemanticsProperties.Text)
private val HasDescription = SemanticsMatcher.keyIsDefined(SemanticsProperties.ContentDescription)

@RunWith(RobolectricTestRunner::class)
class FirstSpokenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun show(page: @Composable BoxScope.() -> Unit) {
        compose.setContent { PreviewPage(dark = false, content = page) }
        compose.waitForIdle()
    }

    private fun lines(page: @Composable BoxScope.() -> Unit): List<String> {
        show(page)
        return placed(hasClickAction()).flatMap { it.spokenLines() }
    }

    /** A screen reader passes over what isn't placed, and Compose's own search doesn't. */
    private fun placed(matcher: SemanticsMatcher) =
        compose.onAllNodes(matcher).fetchSemanticsNodes().filter { it.layoutInfo.isPlaced }

    /** Everything that is read out, whether or not a tap does something. */
    private fun words() = placed(HasText or HasDescription).flatMap { node ->
        node.config.getOrNull(SemanticsProperties.ContentDescription)
            ?: node.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text }
    }

    @Test
    fun theFirstScreenSaysItsAppsThenMore() = assertEquals(
        listOf(
            "Phone, tap to open",
            "Messages, New, tap to open",
            "Music, tap to open",
            "Camera, tap to open",
            "More, tap to open"
        ),
        lines { First() }
    )

    @Test
    fun theFirstScreenSaysTheTimeTheDateAndTheBattery() {
        show { First() }
        val apps = listOf("Phone", "Messages", "Music", "Camera", "More")
        val rest = listOf("Battery 62%", "2:29", "Wednesday afternoon", "December 30")
        assertEquals((rest + apps).sorted(), words().sorted())
    }

    @Test
    fun aLowBatterySaysSo() {
        show { LowBattery() }
        compose.onNodeWithText("Battery low, 9%").assertExists()
    }

    @Test
    fun aCutReminderIsReadInFull() {
        val lines = lines { LongReminder() }
        assertEquals("Dinner with Grandma Rosa at 6:30 PM, New, tap to open", lines.last())
    }

    @Test
    fun aSmallLineThatOpensNothingIsOnlyRead() {
        val lines = lines { CityTime() }
        assertEquals("More, tap to open", lines.last())
        compose.onNodeWithText("Lisbon time").assertExists()
    }

    @Test
    fun aSmallLineWithNoDotHasNoState() {
        show { Timer() }
        compose.onNodeWithText("Timer until 5:15 PM").assert(!hasStateDescription("New"))
    }

    @Test
    fun moreSaysItsTitleAndItsNamesAndNothingOfTheFirstScreen() {
        val lines = lines { More(tenApps) }
        assertEquals(tenApps.map { "${it.name}, tap to open" }, lines)
        compose.onNodeWithText("More").assert(isHeading())
        assertEquals((tenApps.map { it.name } + "More").sorted(), words().sorted())
    }

    @Test
    fun aScreenThatHasGoneIsNoLongerRead() {
        show { First() }
        val first = words()
        compose.onNodeWithText("More").performClick()
        compose.waitForIdle()
        assertEquals((tenApps.map { it.name } + "More").sorted(), words().sorted())
        compose.onRoot().performTouchInput { swipeDown() }
        compose.waitForIdle()
        assertEquals(first.sorted(), words().sorted())
    }
}
