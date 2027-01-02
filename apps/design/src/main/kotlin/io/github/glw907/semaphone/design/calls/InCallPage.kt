package io.github.glw907.semaphone.design.calls

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.choices.OnOffLine
import io.github.glw907.semaphone.design.frames.Corner
import io.github.glw907.semaphone.design.frames.Corners
import io.github.glw907.semaphone.design.frames.Gap
import io.github.glw907.semaphone.design.frames.HeadTop
import io.github.glw907.semaphone.design.frames.Sentence
import io.github.glw907.semaphone.design.frames.Title
import io.github.glw907.semaphone.design.frames.tapGuard
import io.github.glw907.semaphone.design.sizes

/**
 * The page during a call. Its choices stay in one place whatever the name's length, and no tap
 * counts in its first second, because it opens under the finger that answered. It goes inside a
 * `Page`.
 *
 * ```
 * InCallPage("Anna", "Mobile, 4:12", end = Corner("End", ::hangUp)) {
 *     OnOffLine("Speaker", on = isLoud, onTap = ::turnSpeaker)
 *     OnOffLine("Mute", on = isMuted, onTap = ::turnMute)
 *     Gap()
 *     OnOffLine("Hold", on = isHeld, onTap = ::turnHold)
 * }
 * ```
 *
 * @param name the person, or the number alone.
 * @param line the gray line under the name.
 * @param lineInOchre is for a person left on hold.
 * @param content the choices, as one line after another with a [Gap] between two groups. A note
 * under the first line moves that line up, so that the others stay where they were.
 */
@Composable
fun InCallPage(
    name: String,
    line: String,
    end: Corner,
    modifier: Modifier = Modifier,
    lineInOchre: Boolean = false,
    content: @Composable () -> Unit
) {
    Box(modifier.fillMaxSize().tapGuard()) {
        Column(Modifier.padding(top = HeadTop)) {
            Title(name)
            Sentence(line, mistake = lineInOchre)
        }
        Choices(sizes.oneRow, content)
        Corners(yes = end, no = null, Modifier.align(Alignment.BottomCenter))
    }
}

/** Lines one under another, the first with its middle at [FirstMiddle] when it has no note. */
@Composable
private fun Choices(oneRow: Dp, content: @Composable () -> Unit) {
    Layout(content) { measurables, constraints ->
        val lines = measurables.map { it.measure(constraints.copy(minHeight = 0)) }
        val row = oneRow.roundToPx()
        // Anything a whole row taller is a group of lines, and not a line with a note.
        val note = ((lines.firstOrNull()?.height ?: row) - row).takeIf { it in 0..<row } ?: 0
        layout(constraints.maxWidth, constraints.maxHeight) {
            var top = (FirstMiddle - oneRow / 2).roundToPx() - note
            for (each in lines) {
                each.place(0, top)
                top += each.height
            }
        }
    }
}

/** In the middle third of the display, which a thumb reaches soonest. */
private val FirstMiddle = 334.dp

@Composable
private fun TwoGroups() {
    OnOffLine("Speaker", on = false, onTap = {})
    OnOffLine("Mute", on = false, onTap = {})
    Gap()
    OnOffLine("Hold", on = true, onTap = {})
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun InCallPagePreview() = PreviewPage(dark = false) {
    InCallPage("Anna", "Mobile, 4:12", Corner("End", onTap = {})) { TwoGroups() }
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun InCallPageNightPreview() = PreviewPage(dark = true, larger = true) {
    InCallPage(
        "Christopher Vandenberg",
        "On hold",
        Corner("End", onTap = {}),
        lineInOchre = true
    ) { TwoGroups() }
}
