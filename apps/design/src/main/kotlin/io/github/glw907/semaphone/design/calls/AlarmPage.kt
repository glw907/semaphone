package io.github.glw907.semaphone.design.calls

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.paddingFromBaseline
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.design.PageMargin
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.colors
import io.github.glw907.semaphone.design.frames.Corner
import io.github.glw907.semaphone.design.frames.Corners
import io.github.glw907.semaphone.design.frames.TapRow
import io.github.glw907.semaphone.design.frames.tapGuard
import io.github.glw907.semaphone.design.ink.Clock
import io.github.glw907.semaphone.design.ink.InkText
import io.github.glw907.semaphone.design.sizes

/**
 * The page while an alarm rings, with the time and the day where the first screen has them. It
 * opens by itself, so Back does nothing and no tap counts in its first second. It goes inside a
 * `Page`.
 *
 * ```
 * AlarmPage("7:00", "Wednesday morning", "December 30", onStop = ::stop, onSnooze = ::snooze)
 * ```
 *
 * @param time as [Clock] takes it.
 * @param onSnooze rings again in 10 minutes. With none, there is no such line.
 */
@Composable
fun AlarmPage(
    time: String,
    day: String,
    date: String,
    onStop: () -> Unit,
    modifier: Modifier = Modifier,
    onSnooze: (() -> Unit)? = null
) {
    BackHandler {}
    Box(modifier.fillMaxSize().tapGuard()) {
        Clock(time, Modifier.standsAt(ClockFoot))
        // Larger text moves both lines down, and sets them further apart.
        val extra = (sizes.oneRow - 60.dp) / 6
        InkText(day, sizes.day, Modifier.standsAt(DayFoot + extra * 2), colors.secondText)
        InkText(date, sizes.day, Modifier.standsAt(DateFoot + extra * 5), colors.secondText)
        if (onSnooze != null) {
            TapRow(
                onSnooze,
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = SnoozeTop - sizes.oneRow)
                    .height(sizes.oneRow)
            ) { InkText("Snooze for 10 minutes", sizes.name) }
        }
        Corners(Corner("Stop", onStop), no = null, Modifier.align(Alignment.BottomCenter))
    }
}

/** Puts text at the margin, standing on a line this far from the top of the display. */
private fun Modifier.standsAt(foot: Dp) =
    padding(horizontal = PageMargin).paddingFromBaseline(top = foot)

// From the first screen, in the design rules' "Measures".
private val ClockFoot = 211.dp
private val DayFoot = 265.dp
private val DateFoot = 301.dp

/** From the foot of the page up to the top of the line for snoozing. */
private val SnoozeTop = 206.dp

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun AlarmPagePreview() = PreviewPage(dark = false) {
    AlarmPage("7:00", "Wednesday morning", "December 30", onStop = {}, onSnooze = {})
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun AlarmPageNightPreview() = PreviewPage(dark = true, larger = true) {
    AlarmPage("7:00", "Wednesday morning", "December 30", onStop = {})
}
