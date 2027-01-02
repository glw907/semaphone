package io.github.glw907.semaphone.catalog

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The catalog is dark or larger when its Look page says so, whatever the phone is. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class LookTest {
    @get:Rule
    val compose = createAndroidComposeRule<CatalogActivity>()

    private fun line(name: String): SemanticsNodeInteraction = compose.onNodeWithText(name)

    private fun tap(name: String) {
        line(name).performClick()
        compose.waitForIdle()
    }

    private fun isDark(): Boolean = compose.runOnUiThread {
        val view = compose.activity.window.decorView
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        Color.luminance(bitmap.getPixel(view.width / 2, view.height - 1)) < 0.5f
    }

    @Test
    fun darkTurnsOnAndOffOnALightPhone() {
        assertEquals(false, isDark())
        tap("Look")
        tap("Dark")
        assertEquals(true, isDark())
        compose.back()
        compose.waitForIdle()
        assertEquals("on the other pages too", true, isDark())
        tap("Look")
        tap("Dark")
        assertEquals(false, isDark())
    }

    @Test
    @Config(qualifiers = "+night")
    fun darkTurnsOffOnADarkPhone() {
        assertEquals(true, isDark())
        tap("Look")
        tap("Dark")
        assertEquals(false, isDark())
    }

    @Test
    fun largerTextMakesLinesTaller() {
        tap("Look")
        val before = line("Dark").getBoundsInRoot().height
        assertTrue("$before", before < 61.dp)
        tap("Larger text")
        line("Dark").assertHeightIsAtLeast(71.5.dp)
        assertEquals("dark stays as it was", false, isDark())
    }

    @Test
    fun theLookStaysWhenTheActivityIsMadeAgain() {
        tap("Look")
        tap("Dark")
        compose.activityRule.scenario.recreate()
        compose.waitForIdle()
        assertEquals(true, isDark())
    }
}
