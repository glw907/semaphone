package io.github.glw907.semaphone.design.calls

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.glw907.semaphone.design.PageMargin
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.TitleTop
import io.github.glw907.semaphone.design.frames.Corner
import io.github.glw907.semaphone.design.frames.Corners
import io.github.glw907.semaphone.design.frames.FittedWords
import io.github.glw907.semaphone.design.frames.Sentence
import io.github.glw907.semaphone.design.frames.TapRow
import io.github.glw907.semaphone.design.frames.serif
import io.github.glw907.semaphone.design.frames.tapGuard
import io.github.glw907.semaphone.design.ink.InkText
import io.github.glw907.semaphone.design.sizes

/**
 * The page while a call rings. It opens by itself, so Back does nothing and no tap counts in its
 * first second. It goes inside a `Page`.
 *
 * ```
 * CallingPage("Anna", "Calling from Mobile", onAnswer = ::answer, onDecline = ::decline)
 * ```
 *
 * @param name who is calling, or the number alone when nobody in Contacts has it.
 * @param line the gray line under the name.
 * @param note what answering does to a call that is already going on.
 * @param onDeclineAndText declines, then writes to the person. With none, there is no such line.
 * @param locked the phone is locked, so it takes a slide or two taps to choose. A screen reader
 * can't slide, and a pocket can't use one, so with one on the page is as if unlocked.
 * @param black something covers the ear sensor. The page is black and takes no touch, and its
 * first second starts again when this ends.
 */
@Composable
fun CallingPage(
    name: String,
    line: String,
    onAnswer: () -> Unit,
    onDecline: () -> Unit,
    modifier: Modifier = Modifier,
    note: String? = null,
    onDeclineAndText: (() -> Unit)? = null,
    locked: Boolean = false,
    black: Boolean = false
) {
    BackHandler {}
    if (black) {
        BlackPage(modifier)
        return
    }
    val slides = locked && !isScreenReaderOn()
    Box(modifier.fillMaxSize().tapGuard()) {
        Column(Modifier.padding(top = TitleTop)) {
            CallerName(name)
            Sentence(line, Modifier.padding(top = SpaceUnderName))
            if (note != null) {
                InkText(
                    note,
                    sizes.reading,
                    Modifier.padding(horizontal = PageMargin).padding(top = SpaceOverNote),
                    maxLines = Int.MAX_VALUE
                )
            }
        }
        if (onDeclineAndText != null) {
            val foot = if (slides) TextFootLocked else TextFoot - sizes.oneRow
            DeclineAndText(onDeclineAndText, foot)
        }
        if (slides) {
            DiamondSlider(
                SlideWord(DECLINE, "Tap again to decline", onDecline),
                SlideWord(ANSWER, "Tap again to answer", onAnswer),
                Modifier.align(Alignment.BottomCenter)
            )
        } else {
            Corners(
                yes = Corner(ANSWER, onAnswer),
                no = Corner(DECLINE, onDecline),
                Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

@Composable
private fun CallerName(name: String) {
    // The largest size is for a person's name. A number alone isn't as well known as that.
    val isNumber = name.none { it.isLetter() }
    FittedWords(
        name,
        large = if (isNumber) LongName else ShortName,
        small = LongName,
        mostLines = 2,
        Modifier.semantics(mergeDescendants = true) { heading() }.padding(horizontal = PageMargin)
    )
}

/** Lighter than the lines of other pages, because it is the least of the three choices. */
@Composable
private fun BoxScope.DeclineAndText(onTap: () -> Unit, foot: Dp) {
    TapRow(
        onTap,
        Modifier.align(Alignment.BottomCenter).padding(bottom = foot).height(sizes.oneRow)
    ) { InkText("Decline and text", sizes.reading) }
}

/** Black over the whole display, past the page's own edges and under the navigation bar. */
@Composable
private fun BlackPage(modifier: Modifier = Modifier) = Box(
    modifier.fillMaxSize().drawBehind {
        drawRect(Color.Black, size = Size(size.width, size.height * 2))
    }
)

private const val ANSWER = "Answer"
private const val DECLINE = "Decline"

private val ShortName = serif(60.sp, 76.sp)
private val LongName = serif(48.sp, 57.sp)
private val SpaceUnderName = 4.dp
private val SpaceOverNote = 16.dp

// From the foot of the page to "Decline and text". Unlocked, it is its top that stays in place.
private val TextFootLocked = 188.dp
private val TextFoot = 206.dp

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun CallingPagePreview() = PreviewPage(dark = false) {
    CallingPage("Anna", "Calling from Mobile", onAnswer = {}, onDecline = {})
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun CallingPageNightPreview() = PreviewPage(dark = true, larger = true) {
    CallingPage(
        "Christopher Vandenberg",
        "Calling from Work",
        onAnswer = {},
        onDecline = {},
        onDeclineAndText = {},
        locked = true
    )
}
