package io.github.glw907.semaphone.design.keys

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.design.PageMargin
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.colors
import io.github.glw907.semaphone.design.frames.Corner
import io.github.glw907.semaphone.design.frames.Title
import io.github.glw907.semaphone.design.frames.tappable
import io.github.glw907.semaphone.design.ink.BigDigits
import io.github.glw907.semaphone.design.ink.InkEdge
import io.github.glw907.semaphone.design.ink.InkText
import io.github.glw907.semaphone.design.pressTint
import io.github.glw907.semaphone.design.sizes

/**
 * The page for picking a time. A [TimeEntry] holds what is typed, and has most of what this asks.
 *
 * ```
 * TimePage(
 *     "Time", entry.text, entry.half, entry.says, entry.next,
 *     onKey = { entry = entry.type(it) },
 *     onErase = { entry = entry.erase() }.takeIf { entry.canErase },
 *     onHalf = { entry = entry.turnHalf() },
 *     save = entry.time?.let { Corner("Save", onTap = { save(it) }) }
 * )
 * ```
 *
 * @param time as it is shown, such as "7:30", or empty.
 * @param half "AM" or "PM", or null on a phone set to 24 hours.
 * @param says the time in words, or what is wrong with it.
 * @param next the digits that can come next. The others are lighter and do nothing.
 * @param onErase takes back the last digit. With null, Undo is lighter and does nothing.
 * @param onHalf turns AM to PM, or PM to AM.
 * @param save the word at the bottom right, or null while the time isn't whole.
 * @param mistake sets [says] in ochre and hides [save], for a time that can't be right.
 */
@Composable
fun TimePage(
    title: String,
    time: String,
    half: String?,
    says: String,
    next: Set<Char>,
    onKey: (Char) -> Unit,
    onErase: (() -> Unit)?,
    onHalf: () -> Unit,
    save: Corner?,
    modifier: Modifier = Modifier,
    mistake: Boolean = false
) {
    KeysPage(
        KeysTop,
        keys = { DigitGrid(next, onKey, onErase) },
        modifier,
        yes = save.takeUnless { mistake }
    ) {
        Title(title)
        Box(Modifier.padding(top = SpaceOverTime).fillMaxWidth().height(TimeHeight)) {
            BigDigits(time, time.ifEmpty { "No time" }, Modifier.padding(start = PageMargin))
            if (half != null) HalfWord(half, onHalf)
        }
        SentenceOverKeys(says, Modifier.padding(top = SpaceOverSentence), mistake)
    }
}

@Composable
private fun BoxScope.HalfWord(half: String, onTap: () -> Unit) {
    Box(
        Modifier
            .align(Alignment.CenterEnd)
            .width(HalfWidth)
            .fillMaxHeight()
            .tappable(colors.pressTint, onTap, action = "change")
            .padding(end = PageMargin),
        Alignment.CenterEnd
    ) {
        InkText(half, sizes.name.copy(fontWeight = FontWeight.Normal), edge = InkEdge.Right)
    }
}

private val KeysTop = 270.dp

/** With the title over it, this puts the time at 142 once each part is a whole number of pixels. */
private val SpaceOverTime = 27.5.dp
private val TimeHeight = 76.dp
private val HalfWidth = 110.dp
private val SpaceOverSentence = 10.dp

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun TimePagePreview() = PreviewPage(dark = false) {
    TimePage(
        "Time",
        "7:30",
        "AM",
        "In the morning",
        AllDigits,
        onKey = {},
        onErase = {},
        onHalf = {},
        save = Corner("Save", onTap = {})
    )
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun TimePageNightPreview() = PreviewPage(dark = true, larger = true) {
    TimePage(
        "Ends",
        "8:30",
        "AM",
        "That's before it starts.",
        AllDigits,
        onKey = {},
        onErase = {},
        onHalf = {},
        save = null,
        mistake = true
    )
}
