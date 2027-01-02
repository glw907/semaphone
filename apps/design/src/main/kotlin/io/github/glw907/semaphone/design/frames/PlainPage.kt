package io.github.glw907.semaphone.design.frames

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.TitleLine
import io.github.glw907.semaphone.design.TitleTop
import io.github.glw907.semaphone.design.sizes

/**
 * A page with a title, whatever it holds, and as many as two words in its bottom corners. It goes
 * inside a `Page`, and its content is a [Stack] that ends above the corner words.
 *
 * ```
 * PlainPage("Update", no = Corner("Cancel", onTap = ::cancel)) {
 *     Words(listOf("Downloading, 40 percent. You can keep using the phone."))
 *     ProgressLine(part = 0.4f, spoken = "40 percent")
 * }
 * ```
 *
 * The content doesn't scroll. A long title or sentence moves it down.
 *
 * @param sentence a short gray one under the title.
 * @param onTitle opens the page that the title names.
 * @param yes the word at the bottom right, for what the page is for.
 * @param no the word at the bottom left. It is only ever "Cancel", "Keep", "Decline", or "Undo".
 */
@Composable
fun PlainPage(
    title: String,
    modifier: Modifier = Modifier,
    sentence: String? = null,
    onTitle: (() -> Unit)? = null,
    yes: Corner? = null,
    no: Corner? = null,
    content: @Composable () -> Unit
) {
    Box(modifier.fillMaxSize()) {
        val foot = if (yes == null && no == null) FootWithoutCorners else cornersHeight + FootGap
        Column(Modifier.padding(top = HeadTop, bottom = foot)) {
            Title(title, onOpen = onTitle)
            if (sentence != null) Sentence(sentence)
            Stack(Modifier.weight(1f).padding(top = spaceUnderHead(sentence != null)), content)
        }
        Corners(yes, no, Modifier.align(Alignment.BottomCenter))
    }
}

/**
 * From the title or the sentence to the content, whose first line then has its middle at 170 from
 * the top of the display, or 46 lower under a sentence.
 */
@Composable
private fun spaceUnderHead(hasSentence: Boolean): Dp {
    val underTitle = FirstMiddle - sizes.oneRow / 2 - HeadEnd
    if (!hasSentence) return underTitle
    return underTitle + SentenceDrop - sizes.small.lineDp
}

/** The top of what can be tapped of a title. */
internal val HeadTop = TitleTop - SpaceOverTitle

/** The foot of a title of one line, where a sentence starts. */
internal val HeadEnd = TitleTop + TitleLine + SpaceUnderTitle
private val FirstMiddle = 170.dp
private val SentenceDrop = 46.dp

/** Under the content of a page with no corner words, which then ends at 862. */
internal val FootWithoutCorners = 4.dp

private val FootGap = 40.dp

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun PlainPagePreview() = PreviewPage(dark = false) {
    PlainPage("Anna", sentence = "Mobile, 4:12", yes = Corner("End", onTap = {})) {}
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun PlainPageNightPreview() = PreviewPage(dark = true, larger = true) {
    PlainPage("Update", no = Corner("Cancel", onTap = {})) {
        Words(listOf("Downloading, 40 percent. You can keep using the phone."))
        ProgressLine(part = 0.4f, spoken = "40 percent")
    }
}
