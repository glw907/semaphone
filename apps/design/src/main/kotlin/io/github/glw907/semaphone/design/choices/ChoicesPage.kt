package io.github.glw907.semaphone.design.choices

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.frames.Corner
import io.github.glw907.semaphone.design.frames.MoreArrow
import io.github.glw907.semaphone.design.frames.PlainPage

/**
 * A page whose lines do different things, so space sets its groups apart. It goes inside a `Page`,
 * and its content is one [Group] after another. When they are too long for the page, they scroll,
 * with a small arrow in the margin at each end that has more.
 *
 * ```
 * ChoicesPage("Hotspot", sentence = "One device connected") {
 *     Group { OnOffLine("Hotspot", on = isOn, onTap = ::turn) }
 *     Group { OpenLine("Password", onTap = ::openPassword, note = "maple-river-42") }
 * }
 * ```
 *
 * @param sentence a fact about the whole page, in gray under the title.
 * @param onTitle opens the page that the title names.
 * @param yes the word at the bottom right, such as "Add". On a form it is "Save" and always shows.
 * Tapped too soon, "Save" gives [LineStatus.Failed] to the line that needs something, and the page
 * scrolls there. It looks once, so the line has to fail during the tap.
 * @param no the word at the bottom left. It is only ever "Cancel", "Keep", "Decline", or "Undo".
 */
@Composable
fun ChoicesPage(
    title: String,
    modifier: Modifier = Modifier,
    sentence: String? = null,
    onTitle: (() -> Unit)? = null,
    yes: Corner? = null,
    no: Corner? = null,
    content: @Composable () -> Unit
) {
    var tries by remember { mutableIntStateOf(0) }
    val countedYes =
        yes?.copy(
            onTap = {
                // Any other word has nothing to do with a line that failed before it.
                if (yes.word == FORM_WORD) tries++
                yes.onTap()
            }
        )
    PlainPage(title, modifier, sentence, onTitle, countedYes, no) {
        val scroll = rememberScrollState()
        Box(Modifier.fillMaxSize()) {
            Column(
                Modifier
                    .fillMaxSize()
                    // Where a page can scroll, Compose waits before it tints a pressed line.
                    .verticalScroll(scroll, enabled = scroll.maxValue > 0)
                    .showsFailedLine(tries),
                Arrangement.spacedBy(SpaceBetweenGroups)
            ) { content() }
            MoreArrow(
                up = true,
                Modifier
                    .align(Alignment.TopEnd)
                    .offset(ArrowIn, ArrowAbove)
                    .drawnWhile { scroll.canScrollBackward }
            )
            MoreArrow(
                up = false,
                Modifier
                    .align(Alignment.BottomEnd)
                    .offset(ArrowIn, ArrowBelow)
                    .drawnWhile { scroll.canScrollForward }
            )
        }
    }
}

/**
 * Asks when it draws, because a page knows whether it scrolls only once it is measured. Asked any
 * sooner, a page that fits would show an arrow for a moment.
 */
private fun Modifier.drawnWhile(isShown: () -> Boolean) = drawWithContent {
    if (isShown()) drawContent()
}

/** The word that the design rules give every form. */
private const val FORM_WORD = "Save"

/** The same as the `Gap` in a `Stack`. */
private val SpaceBetweenGroups = 46.dp

/** From the right edge of the page in to the arrow for more, whose middle is under a line's. */
private val ArrowIn = (-10).dp
private val ArrowAbove = (-12).dp
private val ArrowBelow = 9.dp

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun ChoicesPagePreview() = PreviewPage(dark = false) {
    ChoicesPage("Hotspot", sentence = "One device connected") {
        Group { OnOffLine("Hotspot", on = true, onTap = {}) }
        Group { OpenLine("Password", onTap = {}, note = "maple-river-42") }
    }
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun ChoicesPageNightPreview() = PreviewPage(dark = true, larger = true) {
    ChoicesPage("New event", yes = Corner("Save", onTap = {})) {
        Group { OpenLine("Name", onTap = {}, status = LineStatus.Failed("Give it a name first.")) }
    }
}
