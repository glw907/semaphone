package io.github.glw907.semaphone.design.first

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.glw907.semaphone.design.PageMargin
import io.github.glw907.semaphone.design.colors
import io.github.glw907.semaphone.design.frames.saidAs
import io.github.glw907.semaphone.design.frames.serif
import io.github.glw907.semaphone.design.frames.tappable
import io.github.glw907.semaphone.design.ink.InkEdge
import io.github.glw907.semaphone.design.ink.InkText
import io.github.glw907.semaphone.design.pressTint
import io.github.glw907.semaphone.design.sizes
import kotlin.math.roundToInt

/** "More", which climbs to the top of its page, and the small line, which stays and fades. */
@Composable
internal fun BottomLine(
    small: SmallLine?,
    swipe: MoreSwipe,
    onSmallLine: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    Row(modifier.fillMaxWidth().offset(y = LowBaseline - RowBaseline)) {
        MoreWord(swipe)
        Box(Modifier.weight(1f), Alignment.TopEnd) {
            if (small != null) {
                SmallWords(
                    small,
                    onSmallLine,
                    Modifier
                        .placedWhile { !swipe.isOnMore }
                        .fading { smallLineAlpha(swipe.rise) }
                )
            }
        }
    }
}

/**
 * The word "More" on both screens: a button on the first one, and the title of the other. It is one
 * thing throughout, so a screen reader that has just pressed it stays on it.
 */
@Composable
private fun MoreWord(swipe: MoreSwipe, modifier: Modifier = Modifier) {
    val line = colors.arrow
    val part =
        if (swipe.isOnMore) {
            Modifier.semantics(mergeDescendants = true) { heading() }
        } else {
            Modifier.tappable(colors.pressTint, { swipe.moveTo(more = true) }, action = "open")
        }
    Box(
        modifier
            .offset { IntOffset(0, -(Climb.toPx() * swipe.rise).roundToInt()) }
            .height(NameStep)
            .then(part)
            .padding(start = PageMargin, end = HalfGap)
            .drawBehind {
                drawRect(
                    line,
                    Offset(0f, (RowBaseline + UnderlineGap).toPx()),
                    Size(size.width * underlinePart(swipe.rise), 1.dp.toPx())
                )
            }.standingOn(RowBaseline)
    ) {
        InkText("More", MoreStyle, color = lerp(colors.mainText, colors.secondText, swipe.rise))
    }
}

@Composable
private fun SmallWords(line: SmallLine, onTap: (() -> Unit)?, modifier: Modifier = Modifier) {
    val style = sizes.small
    val words = withEnd(line.name, line.end)
    val tap = onTap?.let { Modifier.tappable(colors.pressTint, it, action = "open") } ?: Modifier
    Box(
        modifier
            .height(NameStep)
            .then(tap)
            .semantics(mergeDescendants = true) {}
            .newWhen(line.dot)
            .padding(start = HalfGap, end = PageMargin)
    ) {
        Row(Modifier.standingOn(RowBaseline)) {
            CutWords(
                line.name,
                style,
                Modifier.weight(1f, fill = false).alignByBaseline().saidAs(words),
                line.end,
                edge = InkEdge.Right
            )
            if (line.dot) {
                val last = words.lastOrNull { it.isLetterOrDigit() } ?: 'x'
                Dot(size = 8.dp, gap = 8.dp, rise = heightOfLetter(last, style) / 2)
            }
        }
    }
}

private val MoreStyle = serif(30.sp, 48.sp)

/** From the baseline of "More" to the line under it. */
private val UnderlineGap = 12.dp

/** Half of what always stays clear between "More" and the small line. */
private val HalfGap = 12.dp
