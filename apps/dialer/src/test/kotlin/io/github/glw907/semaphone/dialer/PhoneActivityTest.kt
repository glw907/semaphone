package io.github.glw907.semaphone.dialer

import android.content.Intent
import android.net.Uri
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.android.controller.ActivityController

@RunWith(RobolectricTestRunner::class)
class PhoneActivityTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    private var lists: ActivityController<PhoneActivity>? = null

    private fun open(intent: Intent) {
        lists = Robolectric.buildActivity(PhoneActivity::class.java, intent).setup()
    }

    @After
    fun close() {
        lists?.close()
    }

    private val link = Intent(Intent.ACTION_VIEW, Uri.parse("tel:907-555-0142"))

    @Test
    fun theHomeScreenOpensTheFirstPage() {
        open(Intent(Intent.ACTION_MAIN))
        compose.onNodeWithText("Phone").assertIsDisplayed()
    }

    @Test
    fun aRequestWithNoNumberOpensTheKeypad() {
        open(Intent(Intent.ACTION_DIAL))
        compose.onNodeWithText("Keypad").assertIsDisplayed()
    }

    @Test
    fun aLinkOpensTheKeypadAndNeverCalls() {
        open(link)
        compose.onNodeWithText("Keypad").assertIsDisplayed()
        assertNull(shadowOf(RuntimeEnvironment.getApplication()).nextStartedActivity)
    }

    @Test
    fun aLinkReachesAListThatIsOpen() {
        open(Intent(Intent.ACTION_MAIN))
        lists?.newIntent(link)
        compose.onNodeWithText("Keypad").assertIsDisplayed()
    }

    @Test
    fun backFromTheKeypadLeadsToTheFirstPage() {
        open(link)
        compose.waitForIdle()
        lists?.get()?.onBackPressedDispatcher?.onBackPressed()
        compose.onNodeWithText("Phone").assertIsDisplayed()
    }

    @Test
    fun aLinksNumberIsWhatAPersonWouldType() {
        assertEquals("9075550142", dialable("907-555-0142"))
        assertEquals("+19075550142", dialable("+1 (907) 555-0142"))
        assertEquals("9075550142", dialable("907-555-0142;phone-context=+1"))
        assertEquals("9075550142", dialable("907-555-0142\n"))
        // A keypad has letters, and some businesses give their number in them.
        assertEquals("9075553569", dialable("907-555-FLOW"))
        assertEquals("", dialable(""))
    }
}
