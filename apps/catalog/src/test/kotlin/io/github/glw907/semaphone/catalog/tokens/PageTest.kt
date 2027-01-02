package io.github.glw907.semaphone.catalog.tokens

import android.graphics.Insets
import android.graphics.Path
import android.view.DisplayCutout
import android.view.WindowInsets
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.FontScale
import androidx.compose.ui.test.assertIsEqualTo
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.glw907.semaphone.design.Given
import io.github.glw907.semaphone.design.Page
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.given
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class PageTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private lateinit var read: Given
    private var fontScale = 0f

    /** Fills the page under the tag "content", and reads what the page gave it. */
    @Composable
    private fun Content() {
        read = given
        fontScale = LocalDensity.current.fontScale
        Box(Modifier.fillMaxSize().testTag("content"))
    }

    private fun show(page: @Composable () -> Unit) {
        compose.activity.runOnUiThread { compose.activity.setContent(content = page) }
        compose.waitForIdle()
    }

    private fun showAtTextSize(scale: Float) = show {
        DeviceConfigurationOverride(DeviceConfigurationOverride.FontScale(scale)) {
            Page { Content() }
        }
    }

    /** How much of the page is left empty below its content. */
    private fun roomAtFoot(): Dp = compose.onRoot().getBoundsInRoot().bottom -
        compose.onNodeWithTag("content").getBoundsInRoot().bottom

    @Test
    fun aTextSizeAboveOneGivesLarger() {
        showAtTextSize(1.3f)
        assertEquals(34.sp, read.nameSize)
        assertEquals(72.dp, read.oneRow)
    }

    @Test
    fun aTextSizeOfOneOrBelowGivesTheNormalSizes() {
        for (scale in listOf(1f, 0.85f)) {
            showAtTextSize(scale)
            assertEquals(28.sp, read.nameSize)
            assertEquals(60.dp, read.oneRow)
        }
    }

    @Test
    fun aLargerPageIsNotStretchedAsWell() {
        showAtTextSize(1.3f)
        assertEquals(1f, fontScale)
    }

    @Test
    fun aPageHandsOnTheHoleAndTheKeyboardItIsGiven() {
        val hole = DpOffset(100.dp, 20.dp)
        show { Page(cameraHole = hole, keyboard = 314.dp) { Content() } }
        assertEquals(hole, read.cameraHole)
        assertEquals(314.dp, read.keyboardHeight)
        roomAtFoot().assertIsEqualTo(314.dp, "the room at the foot")
    }

    @Test
    fun aPageReadsTheKeyboardFromThePhone() {
        show { Page { Content() } }
        assertEquals(0.dp, read.keyboardHeight)
        val insets =
            WindowInsets
                .Builder()
                .setInsets(WindowInsets.Type.navigationBars(), Insets.of(0, 0, 0, 126))
                .setInsets(WindowInsets.Type.ime(), Insets.of(0, 0, 0, 840))
                .build()
        compose.runOnUiThread {
            compose.activity.window.decorView
                .dispatchApplyWindowInsets(insets)
        }
        compose.waitForIdle()
        val height = with(compose.density) { 840.toDp() }
        assertEquals(height, read.keyboardHeight)
        // The bar's height is part of the keyboard's.
        roomAtFoot().assertIsEqualTo(height, "the room at the foot")
    }

    @Test
    fun aPageReadsTheHoleFromTheDisplay() {
        val path = Path().apply { addCircle(540f, 69f, 34f, Path.Direction.CW) }
        shadowOf(compose.activity.window.decorView.display)
            .setDisplayCutout(DisplayCutout.Builder().setCutoutPath(path).build())
        show { Page { Content() } }
        with(compose.density) { assertEquals(DpOffset(540.toDp(), 69.toDp()), read.cameraHole) }
    }

    @Test
    fun aDisplayWithNoHoleGivesNone() {
        show { Page { Content() } }
        assertNull(read.cameraHole)
    }

    @Test
    fun aPreviewLeavesTheTallerOfTheBarAndTheKeyboard() {
        show { PreviewPage(dark = false) { Content() } }
        roomAtFoot().assertIsEqualTo(48.dp, "the room at the foot")
        show { PreviewPage(dark = false, keyboard = 314.dp) { Content() } }
        roomAtFoot().assertIsEqualTo(314.dp, "the room at the foot")
        assertEquals(DpOffset(205.5.dp, 29.5.dp), read.cameraHole)
    }
}
