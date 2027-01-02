package io.github.glw907.semaphone.design.first

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import io.github.glw907.semaphone.design.PreviewPage

/**
 * The first screen, and More under it. A swipe up or a tap on "More" sends the word to the top of
 * the screen. The first screen fades as the word passes it, and the other apps' names appear behind
 * it. A swipe down runs it in reverse.
 *
 * It fills a `Page`, and its measures are from the top of the display.
 *
 * ```
 * val swipe = rememberMoreSwipe()
 * PageStack(pages, onBackAtFirst = { swipe.moveTo(more = false) }) {
 *     HomePages(look, otherApps, onOpen = ::openApp, swipe = swipe)
 * }
 * ```
 *
 * @param more the apps that aren't on the first screen, in the order they are shown.
 * @param onOpen takes the id of the app that was tapped, on either screen.
 * @param onSmallLine what a tap on the small line does. With none, it can't be tapped.
 */
@Composable
fun HomePages(
    first: FirstLook,
    more: List<AppName>,
    onOpen: (String) -> Unit,
    modifier: Modifier = Modifier,
    swipe: MoreSwipe = rememberMoreSwipe(),
    onSmallLine: (() -> Unit)? = null
) {
    // Kept, so that the start and end of a swipe don't compose every name again.
    val whileMoreShows = remember(swipe) { Modifier.placedWhile { !swipe.isOnFirstScreen } }
    val whileFirstShows = remember(swipe) { Modifier.placedWhile { !swipe.isOnMore } }
    Box(modifier.fillMaxSize().then(swipe.gestures)) {
        MoreNames(more, swipe, onOpen, whileMoreShows)
        FirstScreen(first, onOpen, { swipe.rise }, whileFirstShows)
        BottomLine(first.small, swipe, onSmallLine)
    }
}

@Composable
private fun AnyEvening() = HomePages(
    FirstLook(
        time = "6:04",
        day = "Friday evening",
        date = "January 8",
        apps = listOf("Phone", "Messages", "Music", "Camera").map { AppName(it, it) },
        small = SmallLine("Timer until", "6:15 PM"),
        battery = Battery(percent = 62)
    ),
    more = emptyList(),
    onOpen = {}
)

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun HomePagesPreview() = PreviewPage(dark = false) { AnyEvening() }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun HomePagesNightPreview() = PreviewPage(dark = true, larger = true) { AnyEvening() }
