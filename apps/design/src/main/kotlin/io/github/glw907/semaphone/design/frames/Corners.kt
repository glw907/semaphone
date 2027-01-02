package io.github.glw907.semaphone.design.frames

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.glw907.semaphone.design.PageMargin
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.Times
import io.github.glw907.semaphone.design.colors
import io.github.glw907.semaphone.design.ink.InkEdge
import io.github.glw907.semaphone.design.ink.InkText
import io.github.glw907.semaphone.design.keyboardHeight
import io.github.glw907.semaphone.design.pressTint
import io.github.glw907.semaphone.design.serif

/**
 * A word in a bottom corner of a page, and what a tap on it does.
 *
 * ```
 * Corner("Send", onTap = ::send)
 * Corner("Sending…", onTap = {}, waiting = true)
 * ```
 *
 * @property waiting is for a word that says what the phone is doing. It is gray and takes no tap.
 */
data class Corner(val word: String, val onTap: () -> Unit, val waiting: Boolean = false)

/**
 * The two corner words, for the foot of a page. Each can be tapped across its half of the page, and
 * one alone takes no more than that. A word that changes fades to the next.
 */
@Composable
internal fun Corners(yes: Corner?, no: Corner?, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().padding(bottom = spaceBelow).height(CornerHeight)) {
        CornerWord(no, InkEdge.Left, Modifier.weight(1f))
        CornerWord(yes, InkEdge.Right, Modifier.weight(1f))
    }
}

/** How high [Corners] are, from their top to the foot of the page. */
internal val cornersHeight
    @Composable get() = CornerHeight + spaceBelow

private val spaceBelow: Dp
    @Composable get() = spaceBelowCorners(
        keyboardHeight,
        bar = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    )

/**
 * The space from the corner words to the navigation bar, or to the keyboard when it is higher. It
 * closes up as the keyboard rises past the bar, so that the words wait for the keyboard and then
 * ride on it. Both heights are from the display's foot.
 */
internal fun spaceBelowCorners(keyboard: Dp, bar: Dp): Dp {
    val risen = (keyboard - bar).coerceAtLeast(0.dp)
    return (SpaceAboveButtons - risen).coerceAtLeast(SpaceAboveKeyboard)
}

/** One of the [Corners], or a word set like them. It fills its place, and a tap counts there. */
@Composable
internal fun CornerWord(corner: Corner?, edge: InkEdge, modifier: Modifier = Modifier) {
    val tap =
        if (corner == null) {
            Modifier
        } else {
            Modifier.tappable(colors.pressTint, corner.onTap, enabled = !corner.waiting)
        }
    Crossfade(
        corner?.let { ShownWord(it.word, it.waiting) },
        modifier.then(tap).fillMaxSize(),
        tween(Times.FADE),
        label = "corner"
    ) { shown ->
        val side = if (edge == InkEdge.Left) Alignment.CenterStart else Alignment.CenterEnd
        if (shown != null) {
            InkText(
                shown.word.withLowDots(),
                CornerStyle,
                // A long word reaches past the half of the page that can be tapped.
                Modifier
                    .saidAs(shown.word)
                    .fillMaxSize()
                    .padding(horizontal = PageMargin)
                    .wrapContentSize(side, unbounded = true),
                if (shown.isWaiting) colors.faintText else colors.mainText,
                edge
            )
        }
    }
}

/** What is drawn of a [Corner]. A change in what its tap does isn't a reason to fade. */
private data class ShownWord(val word: String, val isWaiting: Boolean)

private val CornerStyle = serif(34.sp, 60.sp)
internal val CornerHeight = 60.dp
private val SpaceAboveButtons = 24.dp
private val SpaceAboveKeyboard = 12.dp

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun CornersPreview() = PreviewPage(dark = false) {
    Corners(Corner("Send", onTap = {}), Corner("Cancel", onTap = {}))
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun CornersNightPreview() = PreviewPage(dark = true, larger = true) {
    Corners(Corner("Sending…", onTap = {}, waiting = true), no = null)
}
