package io.github.glw907.semaphone.slauncher

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.runtime.MonotonicFrameClock
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollSource.Companion.SideEffect
import androidx.compose.ui.input.nestedscroll.NestedScrollSource.Companion.UserInput
import androidx.compose.ui.unit.Velocity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

private const val TRAVEL = 1000f

/** Swipes on More's list, as Compose reports them: up is negative, in pixels. */
@OptIn(ExperimentalCoroutinesApi::class)
class MoreSwipeTest {
    @Test
    fun itStartsOnTheFirstScreenAndATapOnMoreGoesUp() = runTest {
        val swipe = swipe(onMore = false)
        assertEquals(0f, swipe.rise)

        swipe.moveTo(more = true)
        advanceUntilIdle()

        assertTrue(swipe.isOnMore)
    }

    @Test
    fun thePlaceIsKnownBeforeThePageIsMeasured() = runTest {
        assertEquals(1f, MoreSwipe(AnchoredDraggableState(true), ScrollState(0), this, 100f).rise)
    }

    @Test
    fun aSwipeDownFromTheTopOfTheListMovesThePageOneForOne() = runTest {
        val swipe = swipe(onMore = true)

        swipe.drag(300f)

        assertEquals(0.7f, swipe.rise, 0.001f)
        assertTrue("The list keeps the finger it has.", swipe.listScrolls)
    }

    @Test
    fun lettingGoAQuarterOfTheWayDownLeavesMore() = runTest {
        val swipe = swipe(onMore = true)
        swipe.drag(260f)
        swipe.letGo()
        advanceUntilIdle()

        assertTrue(swipe.isOnFirstScreen)
        assertFalse(swipe.listScrolls)
    }

    @Test
    fun lettingGoSoonerFallsBackToMore() = runTest {
        val swipe = swipe(onMore = true)
        swipe.drag(240f)
        swipe.letGo()
        advanceUntilIdle()

        assertTrue(swipe.isOnMore)
        assertTrue(swipe.listScrolls)
    }

    @Test
    fun aListPartwayDownKeepsItsSwipeAndTheNextOneGoesBack() = runTest {
        val list = ScrollState(50)
        val swipe = swipe(onMore = true, list)
        swipe.drag(300f)
        assertTrue(swipe.isOnMore)
        swipe.letGo(velocity = 500f)
        advanceUntilIdle()
        assertTrue(swipe.isOnMore)

        list.dispatchRawDelta(-50f)
        swipe.drag(300f)
        assertFalse(swipe.isOnMore)
    }

    @Test
    fun aSwipeThatTurnsBackReturnsThePageBeforeTheListScrolls() = runTest {
        val swipe = swipe(onMore = true)
        swipe.drag(300f)

        val taken = swipe.followList.onPreScroll(Offset(0f, -350f), UserInput)

        assertEquals(-300f, taken.y, 0.001f)
        assertTrue(swipe.isOnMore)
    }

    @Test
    fun aListThatGlidesToItsTopLeavesThePageAlone() = runTest {
        val swipe = swipe(onMore = true)
        swipe.drag(0f)
        swipe.followList.onPostScroll(Offset.Zero, Offset(0f, 300f), SideEffect)

        assertTrue(swipe.isOnMore)
    }

    @Test
    fun homeFromAnotherAppShowsTheFirstScreenAtOnce() = runTest {
        val swipe = swipe(onMore = true)
        swipe.jumpToFirstScreen()
        testScheduler.runCurrent()

        assertTrue(swipe.isOnFirstScreen)
    }

    /** Compose reports a screen reader's scroll as a finger's, with no letting go at the end. */
    @Test
    fun aScreenReaderScrollsTheListAndNeverThePage() = runTest {
        val swipe = swipe(onMore = true)
        swipe.fingerDown()
        swipe.fingerUp()
        testScheduler.runCurrent()

        swipe.scroll(-300f)
        swipe.scroll(700f)

        assertTrue(swipe.isOnMore)
        // The next finger starts afresh.
        swipe.drag(300f)
        assertEquals(0.7f, swipe.rise, 0.001f)
    }

    @Test
    fun aFlickSoQuickThatItsMovementComesAfterTheFingerLeftStillGoesBack() = runTest {
        val swipe = swipe(onMore = true)
        swipe.fingerDown()
        launch {
            swipe.scroll(60f)
            swipe.followList.onPreFling(Velocity(0f, 500f))
        }
        swipe.fingerUp()
        advanceUntilIdle()

        assertTrue(swipe.isOnFirstScreen)
    }

    @Test
    fun aFingerThatComesDownAtOnceIsNotTakenForTheOneThatLeft() = runTest {
        val swipe = swipe(onMore = true)
        swipe.fingerDown()
        swipe.fingerUp()
        swipe.fingerDown()
        testScheduler.runCurrent()

        swipe.scroll(300f)

        assertEquals(0.7f, swipe.rise, 0.001f)
    }

    @Test
    fun aSwipeOnTheTitleGoesBackOnlyWithTheListAtItsTop() = runTest {
        assertTrue(swipe(onMore = true, ScrollState(50)).listIsPartwayDown)
        assertFalse(swipe(onMore = true).listIsPartwayDown)
    }

    /** One movement of a finger that the list has no use for. */
    private fun MoreSwipe.drag(by: Float) {
        fingerDown()
        scroll(by)
    }

    private fun MoreSwipe.scroll(by: Float) {
        val moved = Offset(0f, by)
        val taken = followList.onPreScroll(moved, UserInput)
        followList.onPostScroll(Offset.Zero, moved - taken, UserInput)
    }

    private suspend fun MoreSwipe.letGo(velocity: Float = 0f) {
        fingerUp()
        followList.onPreFling(Velocity(0f, velocity))
    }

    private fun TestScope.swipe(onMore: Boolean, list: ScrollState = ScrollState(0)) = MoreSwipe(
        AnchoredDraggableState(onMore),
        list,
        CoroutineScope(coroutineContext + TestFrames()),
        flick = 100f
    ).also { it.setTravel(TRAVEL) }
}

/** Draws a frame every 16 ms of the test's own time. */
private class TestFrames : MonotonicFrameClock {
    private var now = 0L

    override suspend fun <R> withFrameNanos(onFrame: (Long) -> R): R {
        delay(16)
        now += 16_000_000
        return onFrame(now)
    }
}
