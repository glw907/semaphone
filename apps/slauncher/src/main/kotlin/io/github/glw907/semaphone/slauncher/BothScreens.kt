package io.github.glw907.semaphone.slauncher

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import io.github.glw907.semaphone.design.MoreBottom
import io.github.glw907.semaphone.design.MoreListBottom
import io.github.glw907.semaphone.design.MoreRowHeight
import io.github.glw907.semaphone.design.MoreTitle
import io.github.glw907.semaphone.design.TitleLine
import io.github.glw907.semaphone.design.TitleTop

/** The first screen and More, with the swipe that changes them. */
@Composable
fun BothScreens(
    swipe: MoreSwipe,
    firstScreen: @Composable () -> Unit,
    list: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    BothScreens(
        rise = { swipe.rise },
        isOnMore = swipe.isOnMore,
        onMore = { swipe.moveTo(more = true) },
        firstScreen,
        list,
        modifier
            .onSizeChanged { swipe.setTravel(density.moreTravel(it.height)) }
            .then(swipe.gestures)
    )
}

/**
 * Draws both screens as they are when "More" has gone [rise] of the way up. "More" is one word
 * above both, so it never blinks or changes on the way.
 */
@Composable
internal fun BothScreens(
    rise: () -> Float,
    isOnMore: Boolean,
    onMore: () -> Unit,
    firstScreen: @Composable () -> Unit,
    list: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        val travel = LocalDensity.current.moreTravel(constraints.maxHeight)
        // The first screen moves with "More", as one page.
        val lift = { moreDrop(rise(), travel) - travel }
        val firstScreenShows by remember(rise) {
            derivedStateOf { firstScreenAlpha(rise()) > 0f }
        }
        Box(
            Modifier
                .placedWhile { firstScreenShows }
                .graphicsLayer {
                    translationY = lift()
                    alpha = firstScreenAlpha(rise())
                }
        ) { firstScreen() }
        Box(Modifier.fillMaxSize().padding(bottom = MoreListBottom).clipToBounds()) {
            Box(
                Modifier.graphicsLayer {
                    translationY = moreDrop(rise(), travel)
                    alpha = listAlpha(rise())
                }
            ) { list() }
        }
        MoreTitle(
            isHeading = isOnMore,
            onTap = onMore,
            Modifier
                .align(Alignment.BottomStart)
                .padding(bottom = MoreBottom)
                .graphicsLayer { translationY = lift() }
        )
    }
}

/** How far "More" goes between its two places on a page of this [height], in pixels. */
private fun Density.moreTravel(height: Int): Float {
    val top = TitleTop - (MoreRowHeight - TitleLine) / 2
    return height - (MoreBottom + MoreRowHeight + top).toPx()
}

/**
 * Leaves the content out of the page while [shows] is false, so that a faded screen takes no taps
 * and a screen reader passes it by. It is still measured, and comes back with nothing to work out.
 */
private fun Modifier.placedWhile(shows: () -> Boolean) = layout { measurable, constraints ->
    val content = measurable.measure(constraints)
    layout(content.width, content.height) { if (shows()) content.place(0, 0) }
}
