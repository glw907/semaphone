package io.github.glw907.semaphone.catalog.first

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.TouchInjectionScope
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.catalog.back
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.first.AppName
import io.github.glw907.semaphone.design.first.HomePages
import io.github.glw907.semaphone.design.first.MoreSwipe
import io.github.glw907.semaphone.design.first.SmallLine
import io.github.glw907.semaphone.design.first.rememberMoreSwipe
import io.github.glw907.semaphone.design.ink.Picture
import io.github.glw907.semaphone.design.stack.PageStack
import kotlin.math.abs
import kotlin.math.roundToInt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/** What a finger does to both screens. Each place is in dp from the top left of the display. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class FirstTouchTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val opened = mutableListOf<String>()
    private var smallLineTaps = 0
    private lateinit var swipe: MoreSwipe

    /** Draws both screens. What was kept comes back only when the same call draws them again. */
    private fun draw(apps: List<AppName>) {
        compose.runOnUiThread {
            compose.activity.setContent {
                PreviewPage(dark = false) {
                    swipe = rememberMoreSwipe()
                    val page = remember { mutableStateListOf("home") }
                    PageStack(page, onBackAtFirst = { swipe.moveTo(more = false) }) {
                        HomePages(
                            firstLook(small = SmallLine("Timer until", "5:15 PM")),
                            apps,
                            onOpen = { opened += it },
                            swipe = swipe,
                            onSmallLine = { smallLineTaps++ }
                        )
                    }
                }
            }
        }
        compose.waitForIdle()
    }

    private fun show(apps: List<AppName> = tenApps, onMore: Boolean = false) {
        draw(apps)
        if (onMore) {
            openMore()
            assertOnMore()
        }
    }

    private fun openMore() {
        compose.runOnUiThread { swipe.moveTo(more = true) }
        compose.waitForIdle()
    }

    private fun touch(gesture: TouchInjectionScope.() -> Unit) {
        compose.onRoot().performTouchInput(gesture)
        compose.waitForIdle()
    }

    private fun TouchInjectionScope.at(x: Int, y: Int) = Offset(x.dp.toPx(), y.dp.toPx())

    private fun TouchInjectionScope.moveUp(by: Int) = moveBy(at(0, -by))

    private fun tap(x: Int, y: Int) = touch { click(at(x, y)) }

    /** How far down the box of the word "More" starts. Its words stand 56.8 under that. */
    private fun word() = nameTop("More")

    private fun assertOnFirstScreen() {
        assertEquals(784.2f, word(), 0.5f)
        assertFalse(swipe.isOnMore)
        compose.onNodeWithText("Phone").assertIsDisplayed()
    }

    private fun assertOnMore() {
        assertEquals(28.2f, word(), 0.5f)
        assertTrue(swipe.isOnMore)
        compose.onNodeWithText("Phone").assertIsNotDisplayed()
    }

    /** Moves the finger by whole pixels, so that the word lands on the same one each time. */
    private fun moveWordTo(place: Float) {
        val by = ((place - word()) * compose.density.density).roundToInt()
        touch { moveBy(Offset(0f, by.toFloat())) }
    }

    /** The most that one color of one pixel differs by, of 255. */
    private fun farthestApart(one: Picture, other: Picture): Int =
        one.pixels.withIndex().maxOf { (place, color) ->
            listOf(0, 8, 16).maxOf {
                abs((color shr it and 0xFF) - (other.pixels[place] shr it and 0xFF))
            }
        }

    @Test
    fun moreFollowsTheFingerOneForOne() {
        show()
        touch {
            down(at(200, 600))
            moveUp(40)
        }
        val start = word()
        assertTrue("It has moved to $start", start < 784f)
        touch { moveUp(150) }
        assertEquals(start - 150, word(), 0.5f)
        touch { moveUp(-60) }
        assertEquals(start - 90, word(), 0.5f)
        touch { up() }
    }

    @Test
    fun itSettlesWithin300MsOfLettingGo() {
        show()
        compose.mainClock.autoAdvance = false
        compose.onRoot().performTouchInput { swipe(at(200, 700), at(200, 400), 400) }
        // One frame starts the movement, and 300 ms is the longest it takes.
        compose.mainClock.advanceTimeByFrame()
        compose.mainClock.advanceTimeBy(300)
        assertOnMore()
    }

    @Test
    fun aTapOnMoreTakesItUpWithin300Ms() {
        show()
        compose.mainClock.autoAdvance = false
        compose.onRoot().performTouchInput { click(at(60, 830)) }
        compose.mainClock.advanceTimeBy(100)
        assertTrue("It is on its way, at ${word()}", word() in 29f..780f)
        compose.mainClock.advanceTimeBy(232)
        assertOnMore()
    }

    @Test
    fun aQuickShortFlickOpensMoreAndASlowShortSwipeReturns() {
        show()
        // 60 dp in 400 ms is 150 a second, and 60 dp in 60 ms is 1,000.
        touch { swipe(at(200, 600), at(200, 540), 400) }
        assertOnFirstScreen()
        touch { swipe(at(200, 600), at(200, 540), 60) }
        assertOnMore()
    }

    @Test
    fun aFlickFasterThan500IsAFlickAndOneSlowerIsNot() {
        show()
        touch { swipe(at(200, 600), at(200, 510), 200) }
        assertOnFirstScreen()
        touch { swipe(at(200, 600), at(200, 510), 160) }
        assertOnMore()
    }

    @Test
    fun aSlowSwipePastAQuarterOfTheWayOpensMore() {
        show()
        touch { swipe(at(200, 700), at(200, 450), 1000) }
        assertOnMore()
    }

    @Test
    fun aSwipeDownClosesMoreFromTheTitleAndFromTheList() {
        show(onMore = true)
        touch { swipe(at(200, 70), at(200, 400), 600) }
        assertOnFirstScreen()
        openMore()
        touch { swipe(at(200, 300), at(200, 700), 600) }
        assertOnFirstScreen()
    }

    @Test
    fun aSlowSwipeDownHasToGoAQuarterOfTheWay() {
        show(onMore = true)
        touch { swipe(at(200, 300), at(200, 460), 1000) }
        assertOnMore()
        touch { swipe(at(200, 300), at(200, 520), 1000) }
        assertOnFirstScreen()
    }

    @Test
    fun aVeryQuickFlickOnTheListStillCloses() {
        show(onMore = true)
        touch { swipe(at(200, 300), at(200, 360), 30) }
        assertOnFirstScreen()
    }

    @Test
    fun aSwipeThatTurnsBackReturnsTheWordBeforeTheListScrolls() {
        show(fifteenApps, onMore = true)
        touch {
            down(at(200, 300))
            moveUp(-40)
        }
        val start = word()
        touch { moveUp(-200) }
        assertEquals(start + 200, word(), 0.5f)
        touch { moveUp(200) }
        assertEquals(start, word(), 0.5f)
        assertEquals(topOfNameOn(193f), nameTop("Airline"), 0.5f)
        touch { up() }
        assertOnMore()
    }

    @Test
    fun closingLooksTheSameAsOpeningAtEachPlace() {
        show()
        val places = listOf(700f, 500f, 300f, 110f)
        touch { down(at(300, 850)) }
        touch { moveUp(40) }
        val opening = places.map { place ->
            moveWordTo(place)
            compose.drawn()
        }
        touch { up() }
        assertOnMore()
        touch { down(at(300, 60)) }
        touch { moveUp(-40) }
        // The climb is 1,984.5 pixels, so whole ones from its two ends never meet without this.
        touch { moveBy(Offset(0f, 0.5f)) }
        val closing = places.reversed().map { place ->
            moveWordTo(place)
            compose.drawn()
        }
        touch { up() }
        for ((index, place) in places.withIndex()) {
            val farthest = farthestApart(opening[index], closing[places.lastIndex - index])
            assertTrue("With the word at $place a color is $farthest apart", farthest <= 2)
        }
        assertOnFirstScreen()
    }

    @Test
    fun backClosesMoreAndDoesNothingOnTheFirstScreen() {
        show(onMore = true)
        compose.back()
        compose.waitForIdle()
        assertOnFirstScreen()
        compose.back()
        compose.waitForIdle()
        assertOnFirstScreen()
        assertFalse(compose.activity.isFinishing)
    }

    @Test
    fun homeShowsTheFirstScreenWithNoMovement() {
        show(onMore = true)
        compose.mainClock.autoAdvance = false
        compose.runOnUiThread { swipe.jumpToFirstScreen() }
        compose.mainClock.advanceTimeByFrame()
        assertOnFirstScreen()
    }

    @Test
    fun aTapOnAnAppGivesItsIdOnBothScreens() {
        show()
        tap(300, 540)
        tap(60, 755)
        assertEquals(listOf("phone", "camera"), opened)
        tap(60, 830)
        assertOnMore()
        tap(300, 180)
        tap(60, 830)
        assertEquals(listOf("phone", "camera", "airline", "settings"), opened)
        assertEquals(0, smallLineTaps)
    }

    @Test
    fun aTapOnTheSmallLineIsReported() {
        show()
        tap(340, 835)
        assertEquals(1, smallLineTaps)
        assertOnFirstScreen()
    }

    @Test
    fun aLongListScrollsByWholeNamesAndComesBackToItsTop() {
        show(fifteenApps, onMore = true)
        touch { swipe(at(200, 700), at(200, 595), 700) }
        // Two names have gone, and the third stands where the first one stood.
        assertEquals(topOfNameOn(193f), nameTop("Bank"), 0.5f)
        assertOnMore()
        // The list keeps a swipe that starts partway down it.
        touch { swipe(at(200, 300), at(200, 750), 500) }
        assertOnMore()
        assertEquals(topOfNameOn(193f), nameTop("Airline"), 0.5f)
        touch { swipe(at(200, 300), at(200, 750), 500) }
        assertOnFirstScreen()
    }

    @Test
    fun aFlingStopsOnAWholeNameAtTheEndOfTheList() {
        show(fifteenApps, onMore = true)
        touch { swipe(at(200, 700), at(200, 300), 100) }
        assertEquals(topOfNameOn(841f), nameTop("Transit"), 0.5f)
        assertEquals(topOfNameOn(193f), nameTop("Calculator"), 0.5f)
    }

    @Test
    fun aListThatEndsAPixelEarlyStillComesToRest() {
        val thirteenApps = fifteenApps.take(13)
        show(thirteenApps, onMore = true)
        touch { swipe(at(200, 700), at(200, 300), 100) }
        assertEquals(topOfNameOn(841f), nameTop(thirteenApps.last().name), 0.5f)
        assertEquals(topOfNameOn(193f), nameTop(thirteenApps[1].name), 0.5f)
        assertOnMore()
    }

    @Test
    fun moreOpensAtItsTopAfterBackClosedItUnderAFinger() {
        show(fifteenApps, onMore = true)
        touch { swipe(at(200, 700), at(200, 595), 700) }
        touch {
            down(at(200, 700))
            moveUp(60)
        }
        compose.back()
        compose.waitForIdle()
        touch { up() }
        assertOnFirstScreen()
        openMore()
        assertEquals(topOfNameOn(193f), nameTop("Airline"), 0.5f)
        // It does so the next time as well, with no finger there.
        touch { swipe(at(200, 700), at(200, 595), 700) }
        assertEquals(topOfNameOn(193f), nameTop("Bank"), 0.5f)
        compose.back()
        compose.waitForIdle()
        openMore()
        assertEquals(topOfNameOn(193f), nameTop("Airline"), 0.5f)
    }

    @Test
    fun moreAndItsPlaceAreTheSameAfterRecreate() {
        show(fifteenApps, onMore = true)
        touch { swipe(at(200, 700), at(200, 595), 700) }
        compose.runOnUiThread { compose.activity.recreate() }
        draw(fifteenApps)
        assertOnMore()
        assertEquals(topOfNameOn(193f), nameTop("Bank"), 0.5f)
    }

    @Test
    fun aScreenReaderScrollsTheListAndNotThePage() {
        show(fifteenApps, onMore = true)
        val list = compose.onNode(hasScrollAction())
        list.performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, 400f) }
        compose.waitForIdle()
        list.performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, -900f) }
        compose.waitForIdle()
        assertOnMore()
        assertEquals(topOfNameOn(193f), nameTop("Airline"), 0.5f)
    }

    /** Where the box of a name on More starts, when there are twelve or more of them. */
    private fun topOfNameOn(baseline: Float) = baseline - 44.1f

    private fun nameTop(name: String): Float {
        val node = compose.onNodeWithText(name).fetchSemanticsNode()
        return node.positionInRoot.y / compose.density.density
    }
}
