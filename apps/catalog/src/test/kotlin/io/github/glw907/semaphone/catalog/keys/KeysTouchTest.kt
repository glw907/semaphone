package io.github.glw907.semaphone.catalog.keys

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.TouchInjectionScope
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.catalog.frames.spoken
import io.github.glw907.semaphone.design.Colors
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.colors
import io.github.glw907.semaphone.design.frames.Corner
import io.github.glw907.semaphone.design.keys.Key
import io.github.glw907.semaphone.design.keys.KeyGrid
import io.github.glw907.semaphone.design.keys.KeypadPage
import io.github.glw907.semaphone.design.keys.PinPage
import io.github.glw907.semaphone.design.keys.TimePage
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/** What a finger does. Each place is in dp from the top left of the display. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class KeysTouchTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    /** Each key as it acts, with "lift" for a call to `onLift`. */
    private val log = mutableListOf<String>()

    /** The colors that the page on the display is drawn in. */
    private lateinit var palette: Colors

    private fun show(page: @Composable BoxScope.() -> Unit) {
        compose.setContent {
            PreviewPage(dark = false) {
                palette = colors
                page()
            }
        }
        compose.waitForIdle()
    }

    private fun touch(gesture: TouchInjectionScope.() -> Unit) {
        compose.onRoot().performTouchInput(gesture)
        compose.waitForIdle()
    }

    private fun TouchInjectionScope.at(x: Int, y: Int) = Offset(x.dp.toPx(), y.dp.toPx())

    private fun tap(x: Int, y: Int) = touch { click(at(x, y)) }

    private fun assertLog(vararg calls: String) = assertEquals(calls.toList(), log)

    private fun said() = compose.onRoot().fetchSemanticsNode().spoken()

    @Composable
    private fun DigitRow(onLift: (() -> Unit)? = null) = KeyGrid(
        listOf(Key("1"), Key("2"), Key("3", isOn = false)),
        columns = 3,
        onKey = { log += it.face },
        onLift = onLift
    )

    private fun showTones() = show { DigitRow(onLift = { log += "lift" }) }

    @Test
    fun aKeyActsOnceWhenTheFingerLifts() {
        show { DigitRow() }
        touch { down(at(80, 50)) }
        assertLog()
        touch { up() }
        assertLog("1")
    }

    @Test
    fun aKeyDoesNothingWhenTheFingerSlidesOff() {
        show { DigitRow() }
        touch {
            down(at(80, 50))
            moveTo(at(80, 300))
            up()
        }
        assertLog()
    }

    @Test
    fun aLighterKeyDoesNothing() {
        show { DigitRow() }
        tap(330, 50)
        assertLog()
    }

    @Test
    fun aKeyWithATone() {
        showTones()
        touch { down(at(80, 50)) }
        assertLog("1")
        touch { up() }
        assertLog("1", "lift")
        tap(330, 50)
        assertLog("1", "lift")
    }

    @Test
    fun aToneEndsWhenTheGestureIsCancelled() {
        showTones()
        touch {
            down(at(80, 50))
            cancel()
        }
        assertLog("1", "lift")
    }

    @Test
    fun aToneEndsOnceWhenTheFingerSlidesOff() {
        showTones()
        touch {
            down(at(80, 50))
            moveTo(at(80, 300))
        }
        assertLog("1", "lift")
        touch { up() }
        assertLog("1", "lift")
    }

    @Test
    fun aToneEndsWhenTheGridLeavesThePage() {
        var isShown by mutableStateOf(true)
        show { if (isShown) DigitRow(onLift = { log += "lift" }) }
        touch { down(at(80, 50)) }
        isShown = false
        compose.waitForIdle()
        assertLog("1", "lift")
    }

    /** The caller draws the grid again at the touch, and turns the key off while it is held. */
    @Test
    fun aToneEndsOnceWhenTheGridChangesUnderTheFinger() {
        var count by mutableIntStateOf(0)
        var isOn by mutableStateOf(true)
        show {
            KeyGrid(
                listOf(Key("1", "1, $count", isOn)),
                columns = 1,
                onKey = {
                    count++
                    log += it.spoken
                },
                onLift = { log += "lift $count" }
            )
        }
        touch { down(at(80, 50)) }
        assertLog("1, 0")
        touch { up() }
        touch { down(at(80, 50)) }
        assertLog("1, 0", "lift 1", "1, 1")
        isOn = false
        compose.waitForIdle()
        assertLog("1, 0", "lift 1", "1, 1", "lift 2")
        touch { up() }
        assertLog("1, 0", "lift 1", "1, 1", "lift 2")
    }

    @Test
    fun aKeyLetGoDoesNotEndTheNextKeysTone() {
        showTones()
        touch {
            down(1, at(80, 50))
            down(2, at(205, 50))
            up(1)
        }
        assertLog("1", "2")
        touch { up(2) }
        assertLog("1", "2", "lift")
    }

    @Test
    fun aScreenReaderPlaysAWholeTone() {
        showTones()
        compose.onNodeWithText("2").performSemanticsAction(SemanticsActions.OnClick)
        assertLog("2", "lift")
    }

    private fun assertTinted(onLift: (() -> Unit)?) {
        show { DigitRow(onLift) }
        val plain = colorAt(x = 30, y = 10)
        compose.mainClock.autoAdvance = false
        compose.onRoot().performTouchInput { down(at(80, 50)) }
        compose.mainClock.advanceTimeBy(16)
        assertNotEquals("tinted at once", plain, colorAt(x = 30, y = 10))
        compose.onRoot().performTouchInput { up() }
        compose.mainClock.advanceTimeBy(200)
        assertEquals("once it is over", plain, colorAt(x = 30, y = 10))
    }

    @Test
    fun aKeyIsTintedWhileItIsPressed() = assertTinted(onLift = null)

    @Test
    fun aKeyWithAToneIsTintedWhileItIsPressed() = assertTinted(onLift = {})

    private fun colorAt(x: Int, y: Int): Int = draw { bitmap, density ->
        bitmap.getPixel((x * density).toInt(), (y * density).toInt())
    }

    private fun <T> draw(read: (Bitmap, density: Float) -> T): T = compose.runOnUiThread {
        val view = compose.activity.window.decorView
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        read(bitmap, view.resources.displayMetrics.density)
    }

    /** Whether any pixel is this color, between two heights in dp. No [bottom] is the whole way. */
    private fun shows(color: Color, top: Int = 0, bottom: Int? = null): Boolean =
        draw { bitmap, density ->
            val first = (top * density).toInt()
            val rows = (bottom?.let { (it * density).toInt() } ?: bitmap.height) - first
            val pixels = IntArray(bitmap.width * rows)
            bitmap.getPixels(pixels, 0, bitmap.width, 0, first, bitmap.width, rows)
            color.toArgb() in pixels
        }

    @Test
    fun aKeyThatDoesNothingIsLighter() {
        show { KeyGrid(listOf(Key("1"), Key("2", isOn = false)), columns = 1, onKey = {}) }
        assertEquals("the key that is on", true, shows(palette.mainText, 0, 104))
        assertEquals("the key that is off", false, shows(palette.mainText, 104, 208))
    }

    @Test
    fun everyKeyIsLargeEnough() {
        val isButton = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button)
        var shown by mutableStateOf<@Composable () -> Unit>({ Keys() })
        show { shown() }
        for (page in listOf<@Composable () -> Unit>(
            { Keys() },
            { Keypad("(907) 555-01") },
            { Pin(3) },
            { Time("Time", LocalTime.of(7, 30)) }
        )) {
            shown = page
            compose.waitForIdle()
            val buttons = compose.onAllNodes(isButton)
            val count = buttons.fetchSemanticsNodes().size
            check(count >= 11) { "Only $count buttons" }
            repeat(count) { buttons[it].assertWidthIsAtLeast(48.dp).assertHeightIsAtLeast(48.dp) }
        }
    }

    @Test
    fun theKeypadPassesEachKeyAndShowsCallWithANumber() {
        var number by mutableStateOf("")
        show {
            KeypadPage(number, onKey = { log += "$it" }, yes = Corner("Call", { log += "call" }))
        }
        tap(340, 812)
        assertLog()
        tap(80, 344)
        tap(80, 656)
        tap(205, 656)
        tap(330, 656)
        number = "1"
        compose.waitForIdle()
        tap(340, 812)
        assertLog("1", "*", "0", "#", "call")
    }

    @Test
    fun thePinPageTypesAndErases() {
        var typed by mutableIntStateOf(0)
        show { PinPage("PIN", typed, onKey = { log += "$it" }, onErase = { log += "undo" }) }
        tap(330, 656)
        assertLog()
        tap(205, 656)
        typed = 1
        compose.waitForIdle()
        tap(330, 656)
        assertLog("0", "undo")
    }

    @Test
    fun aTimeIsTypedFromItsFirstDigit() {
        show { Time("Time", LocalTime.of(7, 30)) }
        tap(205, 448)
        assertEquals(listOf("5", "AM, button, tap to change"), said().subList(1, 3))
        assertEquals("no Save", false, "Save, button" in said())
        // 6 can't come after 5, because no time has 6 tens of minutes.
        tap(330, 448)
        assertEquals("5", said()[1])
        tap(80, 448)
        tap(205, 656)
        tap(350, 180)
        assertEquals(
            listOf("5:40", "PM, button, tap to change", "In the evening"),
            said().subList(1, 4)
        )
        assertEquals("Save", true, "Save, button" in said())
        tap(330, 656)
        assertEquals("54", said()[1])
    }

    @Test
    fun aMistakeHidesSaveEvenWhenThePageIsGivenOne() {
        var isMistake by mutableStateOf(false)
        show {
            TimePage(
                "Ends",
                "8:30",
                "AM",
                "That's before it starts.",
                next = emptySet(),
                onKey = {},
                onErase = null,
                onHalf = {},
                save = Corner("Save", { log += "save" }),
                mistake = isMistake
            )
        }
        tap(340, 812)
        assertLog("save")
        assertEquals("ochre before the mistake", false, shows(palette.ochre))
        isMistake = true
        compose.waitForIdle()
        tap(340, 812)
        assertLog("save")
        assertEquals("ochre after it", true, shows(palette.ochre))
    }

    @Test
    fun aTimeWith24HoursHasNoHalf() {
        show {
            TimePage(
                "Time",
                "14:31",
                half = null,
                "In the afternoon",
                next = emptySet(),
                onKey = {},
                onErase = null,
                onHalf = { log += "half" },
                save = null
            )
        }
        tap(350, 180)
        assertLog()
        assertEquals(listOf("14:31", "In the afternoon"), said().subList(1, 3))
    }
}
