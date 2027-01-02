package io.github.glw907.semaphone.slauncher

import androidx.activity.compose.setContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.TouchInjectionScope
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.first.AppName
import io.github.glw907.semaphone.design.first.HomePages
import io.github.glw907.semaphone.design.first.MoreSwipe
import io.github.glw907.semaphone.design.first.rememberMoreSwipe
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Three movements of a finger on More that an earlier home app got wrong once. Each place is in dp
 * from the top left of the display. The catalog's `FirstTouchTest` holds the others.
 */
@RunWith(RobolectricTestRunner::class)
class MoreTouchTest {
    @get:Rule(order = 0)
    val leavesNothingWaiting = LeavesNothingWaiting()

    @get:Rule(order = 1)
    val compose = createAndroidComposeRule<SlauncherActivity>()

    private val manyApps = (10..49).map { AppName("$it", "App $it") }
    private lateinit var swipe: MoreSwipe

    private fun showMore(apps: List<AppName>) {
        compose.runOnUiThread {
            compose.activity.setContent {
                PreviewPage(dark = false) {
                    swipe = rememberMoreSwipe()
                    HomePages(previewLook, apps, onOpen = {}, swipe = swipe)
                }
            }
        }
        compose.waitForIdle()
        compose.runOnUiThread { swipe.moveTo(more = true) }
        compose.waitForIdle()
        assertTrue(swipe.isOnMore)
    }

    private fun touch(gesture: TouchInjectionScope.() -> Unit) {
        compose.onRoot().performTouchInput(gesture)
        compose.waitForIdle()
    }

    private fun TouchInjectionScope.at(x: Int, y: Int) = Offset(x.dp.toPx(), y.dp.toPx())

    private fun top(name: String) = with(compose.density) {
        compose.onNodeWithText(name).fetchSemanticsNode().positionInRoot.y.toDp().value
    }

    private fun word() = top("More")

    @Test
    fun aListThatGlidesToItsTopLeavesThePageAlone() {
        showMore(manyApps)
        val (title, firstName) = word() to top("App 10")
        repeat(4) { touch { swipe(at(200, 700), at(200, 595), durationMillis = 700) } }
        val scrolled = top("App 10")
        assertTrue(scrolled < firstName)

        compose.mainClock.autoAdvance = false
        touch { swipe(at(200, 300), at(200, 600), durationMillis = 80) }
        val atRelease = top("App 10")
        assertTrue("the finger left before the top", atRelease < firstName - 1)
        repeat(200) {
            compose.mainClock.advanceTimeByFrame()
            assertEquals(title, word(), 0f)
        }

        assertEquals(firstName, top("App 10"), 0.5f)
        assertTrue(swipe.isOnMore)
    }

    @Test
    fun aFingerThatComesDownAtOnceIsNotTakenForTheOneThatLeft() {
        showMore(previewApps)
        val title = word()
        touch {
            down(at(200, 400))
            up()
            down(at(200, 400))
            moveBy(at(0, 30))
        }
        val started = word()
        assertTrue(started > title)
        touch { moveBy(at(0, 100)) }
        assertEquals(started + 100, word(), 0.5f)
        touch { up() }
    }

    @Test
    fun aSwipeOnTheTitleGoesBackOnlyWithTheListAtItsTop() {
        showMore(manyApps)
        val (title, firstName) = word() to top("App 10")
        touch { swipe(at(200, 700), at(200, 595), durationMillis = 700) }
        assertTrue(top("App 10") < firstName)
        touch { swipe(at(60, 70), at(60, 500), durationMillis = 600) }
        assertTrue(swipe.isOnMore)
        assertEquals(title, word(), 0f)

        touch { swipe(at(200, 400), at(200, 700), durationMillis = 700) }
        assertEquals(firstName, top("App 10"), 0.5f)
        assertTrue(swipe.isOnMore)
        touch { swipe(at(60, 70), at(60, 500), durationMillis = 600) }
        assertFalse(swipe.isOnMore)
    }
}
