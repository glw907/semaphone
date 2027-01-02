package io.github.glw907.semaphone.report

import android.content.ClipData
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The whole app, opened as another app opens it. Nothing here taps "Send". */
@RunWith(RobolectricTestRunner::class)
class ReportLaunchTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    private val field get() = compose.onNode(hasSetTextAction())

    private fun nodesWith(words: String) =
        compose.onAllNodes(hasText(words, substring = true), useUnmergedTree = true)
            .fetchSemanticsNodes()
            .size

    /** Puts [words] in the usual places where an intent carries them. */
    private fun Intent.plant(words: String) {
        putExtra(ReportViewModel.TYPED, words)
        putExtra(Intent.EXTRA_TEXT, words)
        setData(Uri.fromParts("report", words, null))
        setClipData(ClipData.newPlainText(words, words))
    }

    private fun open(sent: String? = null, then: (ActivityScenario<ReportActivity>) -> Unit) {
        val intent = Intent(ApplicationProvider.getApplicationContext(), ReportActivity::class.java)
        if (sent != null) intent.plant(sent)
        ActivityScenario.launch<ReportActivity>(intent).use(then)
    }

    @Test
    fun wordsSentWithTheIntentReachNoNode() = open(sent = "planted words") {
        field.assertIsFocused()
        assertTrue("the page is up", nodesWith("Report a problem") > 0)
        assertTrue("nodes with the planted words", nodesWith("planted words") == 0)
    }

    @Test
    fun wordsSentToTheOpenPageReachNoNode() = open { scenario ->
        scenario.onActivity {
            val second = Intent(it, ReportActivity::class.java).apply { plant("planted words") }
            InstrumentationRegistry.getInstrumentation().callActivityOnNewIntent(it, second)
        }
        scenario.recreate()
        field.assertIsFocused()
        assertTrue("nodes with the planted words", nodesWith("planted words") == 0)
    }

    @Test
    fun backAtTheOnePageFinishesTheActivity() = open { scenario ->
        field.assertIsFocused()
        scenario.onActivity {
            assertFalse(it.isFinishing)
            it.onBackPressedDispatcher.onBackPressed()
            assertTrue(it.isFinishing)
        }
    }

    @Test
    fun typedWordsAreTheSameAfterRecreate() = open { scenario ->
        field.performTextInput("The alarm was quiet")
        compose.waitForIdle()
        scenario.recreate()
        field.assertTextEquals("Report a problem", "The alarm was quiet")
    }
}
