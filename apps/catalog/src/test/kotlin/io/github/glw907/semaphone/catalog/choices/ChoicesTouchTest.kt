package io.github.glw907.semaphone.catalog.choices

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.TouchInjectionScope
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.choices.ActLine
import io.github.glw907.semaphone.design.choices.BarsLine
import io.github.glw907.semaphone.design.choices.ChoicesPage
import io.github.glw907.semaphone.design.choices.ChosenLine
import io.github.glw907.semaphone.design.choices.DimLine
import io.github.glw907.semaphone.design.choices.Group
import io.github.glw907.semaphone.design.choices.LineStatus
import io.github.glw907.semaphone.design.choices.OnOffLine
import io.github.glw907.semaphone.design.choices.OpenLine
import io.github.glw907.semaphone.design.choices.SliderLine
import io.github.glw907.semaphone.design.frames.Corner
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/**
 * What a finger does to each line. Each place is in dp from the top left of the display, where the
 * lines of a page start at 140.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ChoicesTouchTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private var taps = 0
    private val onTap: () -> Unit = { taps++ }

    /** What a slider told its caller, in order. */
    private val told = mutableListOf<String>()

    private fun show(isLarger: Boolean = false, lines: @Composable () -> Unit) {
        compose.setContent {
            PreviewPage(dark = false, larger = isLarger) {
                ChoicesPage("Sam") { Group { lines() } }
            }
        }
        compose.waitForIdle()
    }

    private fun touch(gesture: TouchInjectionScope.() -> Unit) {
        compose.onRoot().performTouchInput(gesture)
        compose.waitForIdle()
    }

    private fun TouchInjectionScope.at(x: Int, y: Int) = Offset(x.dp.toPx(), y.dp.toPx())

    /** Touches the far left of the line, its right margin, and then slides off it. */
    private fun assertActsOnLift(line: @Composable () -> Unit) {
        show(lines = line)
        for (x in listOf(4, 407)) {
            taps = 0
            touch { down(at(x, 170)) }
            assertEquals("before the finger lifts", 0, taps)
            touch { up() }
            assertEquals("once it lifts", 1, taps)
        }
        touch {
            down(at(200, 170))
            moveTo(at(200, 500))
            up()
        }
        assertEquals("after sliding off", 1, taps)
    }

    private fun assertTakesNoTap(line: @Composable () -> Unit) {
        show(lines = line)
        touch { click(at(100, 170)) }
        assertEquals(0, taps)
    }

    @Test
    fun aLineThatOpensActsOnLift() = assertActsOnLift { OpenLine("Hearing", onTap) }

    @Test
    fun anOnOffLineActsOnLift() = assertActsOnLift { OnOffLine("Mute", on = false, onTap) }

    @Test
    fun aChosenLineActsOnLift() = assertActsOnLift { ChosenLine("Off", chosen = false, onTap) }

    @Test
    fun aLineThatActsDoesSoOnLift() = assertActsOnLift { ActLine("Copy all of it", onTap) }

    @Test
    fun aLineWithBarsActsOnLift() = assertActsOnLift { BarsLine("Library", bars = 2, onTap) }

    @Test
    fun theNoteCanBeTappedToo() {
        show {
            ActLine("Copy the code", onTap, note = "482 913", status = LineStatus.Done("Copied"))
        }
        touch { click(at(100, 222)) }
        assertEquals(1, taps)
    }

    private val waiting = LineStatus.Waiting("Waiting…")

    @Test
    fun aWaitingLineThatOpensTakesNoTap() = assertTakesNoTap {
        OpenLine("Home", onTap, status = waiting)
    }

    @Test
    fun aWaitingOnOffLineTakesNoTap() = assertTakesNoTap {
        OnOffLine("Wi-Fi", on = false, onTap, status = waiting)
    }

    @Test
    fun aWaitingLineThatActsTakesNoTap() = assertTakesNoTap {
        ActLine("Save the photo", onTap, status = waiting)
    }

    @Test
    fun aFailedLineShowsItsNoteInPlaceOfItsOwn() {
        val failed = LineStatus.Failed("Couldn't do it. Try again.")
        show {
            OpenLine("Home", onTap, note = "Its own note", status = failed)
            OnOffLine("Mute", on = false, onTap, note = "Its own note", status = failed)
            ActLine("Save the video", onTap, note = "Its own note", status = failed)
        }
        for (name in listOf("Home", "Mute", "Save the video")) {
            val words = compose.onNodeWithText(name).fetchSemanticsNode().lines().single()
            assertTrue(words, words.startsWith("$name, Couldn't do it. Try again."))
            assertTrue(words, "Its own note" !in words)
        }
    }

    private fun showSlider(name: String = "Calls") = show {
        var part by remember { mutableFloatStateOf(0.5f) }
        SliderLine(
            name,
            part,
            spoken = "50 percent",
            onChange = {
                part = it
                told += "%.2f".format(it)
            },
            onRelease = { told += "release" }
        )
    }

    /** The track is from 221 to 379, and the line from 140 to 200. */
    @Test
    fun aSliderFollowsADragAnywhereInItsLinesHeight() {
        showSlider()
        for (y in listOf(141, 174, 199)) {
            told.clear()
            touch { down(at(240, y)) }
            assertEquals("a finger down changes nothing yet", emptyList<String>(), told)
            touch { moveTo(at(300, y)) }
            assertEquals("during the drag at $y", "0.50", told.last())
            // The finger can leave the line once the drag began.
            touch { moveTo(at(379, 400)) }
            assertEquals("1.00", told.last())
            touch { moveTo(at(150, y)) }
            assertEquals("past the end", "0.00", told.last())
            assertTrue("no release yet", "release" !in told)
            touch { up() }
            assertEquals("one release, at the end", 1, told.count { it == "release" })
            assertEquals("release", told.last())
        }
    }

    /** Its name is on two lines, so it is from 140 to 236. */
    @Test
    fun aTallSliderFollowsADragAtItsFoot() {
        showSlider("Sound for texts and reminders")
        touch { down(at(240, 232)) }
        touch { moveTo(at(379, 232)) }
        assertEquals("1.00", told.last())
        touch { up() }
        assertEquals("release", told.last())
    }

    /** The phone cancels a touch that it takes for a swipe back. */
    @Test
    fun aDragThatThePhoneTakesAwayPutsTheAmountBack() {
        showSlider()
        touch { down(at(405, 170)) }
        touch { moveTo(at(350, 170)) }
        assertEquals("0.82", told.last())
        touch { cancel() }
        assertEquals("0.50", told.last())
        assertTrue("no release", "release" !in told)
    }

    @Test
    fun aScrollThatStartsOnTheTrackLeavesTheSliderAlone() {
        show {
            SliderLine(
                "Calls",
                0.5f,
                "50 percent",
                onChange = { told += "change" },
                onRelease = { told += "release" }
            )
            repeat(20) { ActLine("Copy $it", onTap) }
        }
        touch { swipe(at(300, 170), at(300, 20)) }
        compose.onNodeWithText("Calls").assertIsNotDisplayed()
        assertEquals(emptyList<String>(), told)
    }

    /** A thumb seldom moves straight across, so its drag can end far above where it began. */
    @Test
    fun aDragThatTurnsUpwardLeavesThePageStill() {
        show {
            SliderLine(
                "Calls",
                0.5f,
                "50 percent",
                onChange = { told += "%.2f".format(it) },
                onRelease = { told += "release" }
            )
            repeat(20) { ActLine("Copy $it", onTap) }
        }
        touch { down(at(240, 190)) }
        touch { moveTo(at(300, 190)) }
        for (y in 170 downTo 30 step 20) touch { moveTo(at(300, y)) }
        val top = compose.onNodeWithText("Calls").getUnclippedBoundsInRoot().top
        assertEquals(140f, top.value, 0.5f)
        assertEquals("0.50", told.last())
        touch { up() }
        assertEquals("one release", 1, told.count { it == "release" })
    }

    @Test
    fun aTapOnTheTrackSetsTheSlider() {
        showSlider()
        touch { click(at(300, 190)) }
        assertEquals(listOf("0.50", "release"), told)
    }

    @Test
    fun aTapOnItsNameLeavesTheSliderAlone() {
        showSlider()
        touch { click(at(60, 170)) }
        assertEquals(emptyList<String>(), told)
    }

    @Test
    fun aScreenReaderSetsTheSlider() {
        showSlider()
        compose.onNodeWithText("Calls").performSemanticsAction(SemanticsActions.SetProgress) {
            it(0.25f)
        }
        compose.waitForIdle()
        assertEquals(listOf("0.25", "release"), told)
    }

    private val note = "Ends at 7:00 AM."
    private val longNote = "Ends at 7:00 AM. Favorites, alarms, and repeat calls ring."

    @Composable
    private fun OneOfEach() {
        OpenLine("Hearing", onTap)
        OnOffLine("Mute", on = false, onTap)
        ChosenLine("Off", chosen = false, onTap)
        ActLine("Copy all of it", onTap)
        SliderLine("Calls", part = 0.5f, spoken = "50 percent", onChange = {})
        BarsLine("Library", bars = 2, onTap)
        DimLine("Hold")
        ChosenLine("One line", chosen = true, onTap, note = note)
        ChosenLine("Two lines", chosen = true, onTap, note = longNote)
    }

    private fun assertHeight(rule: Dp, name: String) {
        val height = compose.onNodeWithText(name).getUnclippedBoundsInRoot().height
        assertEquals(name, rule.value, height.value, 0.5f)
    }

    private val noNote =
        listOf("Hearing", "Mute", "Off", "Copy all of it", "Calls", "Library", "Hold")

    /** So each is at least the 48 that is easy to tap. */
    @Test
    fun eachLineIs60AndANoteAdds28ForEachOfItsLines() {
        show { OneOfEach() }
        noNote.forEach { assertHeight(60.dp, it) }
        assertHeight(88.dp, "One line")
        assertHeight(116.dp, "Two lines")
    }

    @Test
    fun withLargerTextALineIs72AndANoteAdds33ForEachOfItsLines() {
        show(isLarger = true) { OneOfEach() }
        noNote.forEach { assertHeight(72.dp, it) }
        assertHeight(105.dp, "One line")
        assertHeight(138.dp, "Two lines")
    }

    @Test
    fun aNameOnTwoLinesAdds36() {
        val name = "Neighbors upstairs and down the street"
        show { BarsLine(name, bars = 2, onTap) }
        assertHeight(96.dp, name)
    }

    /** Within one frame, at the foot of the line, where no letter is. */
    private fun isTintedAtOnce(): Boolean {
        val plain = colorAt(x = 200, y = 196)
        compose.mainClock.autoAdvance = false
        compose.onRoot().performTouchInput { down(at(200, 170)) }
        compose.mainClock.advanceTimeBy(16)
        return colorAt(x = 200, y = 196) != plain
    }

    @Test
    fun theTintIsAtOnceOnAPageThatFits() {
        show { ActLine("Copy all of it", onTap) }
        assertTrue(isTintedAtOnce())
    }

    @Test
    fun theTintWaitsOnAPageThatScrolls() {
        show { repeat(20) { ActLine("Copy $it", onTap) } }
        assertFalse(isTintedAtOnce())
    }

    @Test
    fun theArrowsForMoreShowWhereThereIsMore() {
        show { repeat(20) { ActLine("Copy $it", onTap) } }
        val plain = colorAt(x = 5, y = 5)
        // The points of the two arrows, above the lines and below them.
        assertEquals("nothing above", plain, colorAt(x = 394, y = 129))
        assertNotEquals("more below", plain, colorAt(x = 394, y = 869))
        compose.onRoot().performTouchInput { swipeUp() }
        compose.waitForIdle()
        assertNotEquals("more above", plain, colorAt(x = 394, y = 129))
    }

    @Test
    fun aFormScrollsToTheLineThatNeedsSomething() {
        var status by mutableStateOf<LineStatus>(LineStatus.None)
        val save = Corner("Save", onTap = { status = LineStatus.Failed("Give it a name first.") })
        compose.setContent {
            PreviewPage(dark = false) {
                ChoicesPage("New event", yes = save) {
                    Group { OpenLine("Name", onTap, status = status) }
                    Group { repeat(20) { OpenLine("Guest $it", onTap) } }
                }
            }
        }
        // The second time, the line has failed already, with the same note.
        repeat(2) {
            touch { swipeUp(startY = at(0, 700).y, endY = at(0, 150).y) }
            compose.onNodeWithText("Name").assertIsNotDisplayed()
            touch { click(at(340, 812)) }
            compose.onNodeWithText("Name").assertIsDisplayed()
            val top = compose.onNodeWithText("Name").getUnclippedBoundsInRoot().top
            assertEquals(140f, top.value, 1f)
        }
    }

    /** Saves a form with two lines to fill in, far apart, from where [scroll] leaves the page. */
    private fun assertSaveShowsTheFirstOfTwo(scroll: TouchInjectionScope.() -> Unit) {
        var status by mutableStateOf<LineStatus>(LineStatus.None)
        val save = Corner("Save", onTap = { status = LineStatus.Failed("Fill this in first.") })
        compose.setContent {
            PreviewPage(dark = false) {
                ChoicesPage("New event", yes = save) {
                    Group { OpenLine("Name", onTap, status = status) }
                    Group { repeat(20) { OpenLine("Guest $it", onTap) } }
                    Group { OpenLine("Place", onTap, status = status) }
                }
            }
        }
        touch(scroll)
        touch { click(at(340, 812)) }
        val top = compose.onNodeWithText("Name").getUnclippedBoundsInRoot().top
        assertEquals(140f, top.value, 1f)
    }

    @Test
    fun aFormThatNeedsTwoLinesStaysAtTheFirst() = assertSaveShowsTheFirstOfTwo {}

    @Test
    fun aFormThatNeedsTwoLinesScrollsToTheFirst() = assertSaveShowsTheFirstOfTwo {
        swipeUp(startY = at(0, 700).y, endY = at(0, 300).y)
    }

    @Test
    fun aLineThatFailsLateLeavesThePageStill() {
        var status by mutableStateOf<LineStatus>(LineStatus.Waiting("Joining…"))
        show {
            OpenLine("Home", onTap, status = status)
            repeat(20) { OpenLine("Library $it", onTap) }
        }
        touch { swipeUp(startY = at(0, 700).y, endY = at(0, 150).y) }
        compose.runOnUiThread { status = LineStatus.Failed("Couldn't connect.") }
        compose.waitForIdle()
        compose.onNodeWithText("Home").assertIsNotDisplayed()
    }

    @Test
    fun aWordThatIsntSaveLeavesAPageWithAFailedLineStill() {
        compose.setContent {
            PreviewPage(dark = false) {
                ChoicesPage("Wi-Fi", yes = Corner("Add", onTap)) {
                    Group {
                        OpenLine("Home", onTap, status = LineStatus.Failed("Couldn't connect."))
                        repeat(20) { OpenLine("Library $it", onTap) }
                    }
                }
            }
        }
        touch { swipeUp(startY = at(0, 700).y, endY = at(0, 150).y) }
        val before = compose.onNodeWithText("Library 12").getUnclippedBoundsInRoot().top
        touch { click(at(345, 812)) }
        assertEquals(1, taps)
        val after = compose.onNodeWithText("Library 12").getUnclippedBoundsInRoot().top
        assertEquals(before.value, after.value, 0.5f)
        compose.onNodeWithText("Home").assertIsNotDisplayed()
    }

    /** Changes a line's status, and reads the darkest of a place before, during, and after. */
    private fun assertFadesIn(status: LineStatus, x: IntRange, y: IntRange) {
        var shown by mutableStateOf<LineStatus>(LineStatus.None)
        show { ActLine("Copy the code", onTap, status = shown) }
        val before = darkest(x, y)
        compose.mainClock.autoAdvance = false
        compose.runOnUiThread { shown = status }
        // Draws each frame, as a phone does, because a fade starts only once its word is drawn.
        val frames =
            List(6) {
                compose.mainClock.advanceTimeBy(16)
                darkest(x, y)
            }
        val during = frames.last()
        compose.mainClock.advanceTimeBy(200)
        val after = darkest(x, y)
        assertTrue("$before, $during, $after", during in after + 20..before - 20)
    }

    @Test
    fun aNewWordFadesIn() = assertFadesIn(LineStatus.Done("Copied"), x = 300..378, y = 155..185)

    @Test
    fun aNewNoteFadesIn() =
        assertFadesIn(LineStatus.Failed("Couldn't copy it."), x = 32..160, y = 192..212)

    private fun darkest(x: IntRange, y: IntRange): Int {
        val picture = picture()
        return x.minOf { column -> y.minOf { Color.green(picture.at(column, it)) } }
    }

    private fun colorAt(x: Int, y: Int) = picture().at(x, y)

    private fun Bitmap.at(x: Int, y: Int): Int {
        val density = compose.activity.resources.displayMetrics.density
        return getPixel((x * density).toInt(), (y * density).toInt())
    }

    private fun picture(): Bitmap = compose.runOnUiThread {
        val view = compose.activity.window.decorView
        Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888).also {
            view.draw(Canvas(it))
        }
    }
}
