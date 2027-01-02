package io.github.glw907.semaphone.design.talk

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.glw907.semaphone.design.PageMargin
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.colors
import io.github.glw907.semaphone.design.frames.OchreText
import io.github.glw907.semaphone.design.frames.lineDp
import io.github.glw907.semaphone.design.frames.saidAs
import io.github.glw907.semaphone.design.frames.serif
import io.github.glw907.semaphone.design.frames.tappable
import io.github.glw907.semaphone.design.ink.InkEdge
import io.github.glw907.semaphone.design.ink.InkText
import io.github.glw907.semaphone.design.pressTint
import io.github.glw907.semaphone.design.reading.heightOfLine
import io.github.glw907.semaphone.design.reading.samplePicture
import io.github.glw907.semaphone.design.sizes

/**
 * One [turn] of a conversation with the space around it.
 *
 * ```
 * TurnRow(turn, other = "Anna", onTap = { onTurn(turn) })
 * ```
 *
 * @param other who a screen reader says a turn is from when it names nobody.
 * @param onTap makes the turn something to tap. A time never is.
 */
@Composable
internal fun TurnRow(
    turn: Turn,
    other: String,
    onTap: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    Box(modifier.fillMaxWidth()) {
        when (turn) {
            is Turn.Time -> TimeMark(turn.text)
            is Turn.Theirs -> Panel(turn, other, onTap)
            is Turn.Mine -> MyWords(turn, onTap, Modifier.align(Alignment.TopEnd))
            is Turn.Sent -> SentPicture(turn, other, onTap)
        }
    }
}

@Composable
private fun TimeMark(text: String) {
    val size = sizes.small.fontSize
    InkText(
        text,
        serif(size, (size.value + 10).sp),
        Modifier
            .fillMaxWidth()
            .padding(top = 14.dp, bottom = 6.dp)
            .wrapContentWidth()
            .padding(horizontal = PageMargin),
        colors.secondText,
        maxLines = 2
    )
}

@Composable
private fun Panel(turn: Turn.Theirs, other: String, onTap: (() -> Unit)?) {
    Column(
        Modifier
            .padding(start = PageMargin - PanelSide, top = SpaceOver, bottom = SpaceUnder)
            .widthIn(min = NarrowestTurn, max = sizes.widestPanel)
            .clip(Rounded)
            .background(colors.panel)
            .tapped(onTap)
            .saidAs("${turn.who ?: other}: ${turn.said}")
            .padding(PanelSide, PanelTop, PanelSide, PanelFoot)
    ) {
        if (turn.who != null) Who(turn.who)
        Said(turn.said)
    }
}

@Composable
private fun MyWords(turn: Turn.Mine, onTap: (() -> Unit)?, modifier: Modifier = Modifier) {
    val under = if (turn.notSent) 0.dp else TintPast
    Column(
        modifier
            .padding(
                top = SpaceOver - TintPast,
                end = PageMargin - PanelSide,
                bottom = if (turn.notSent) 0.dp else SpaceUnder - TintPast
            ).widthIn(min = NarrowestTurn)
            .clip(Rounded)
            .tapped(onTap)
            .saidAs(if (turn.notSent) "You: ${turn.said}. $NOT_SENT" else "You: ${turn.said}")
            .padding(PanelSide, TintPast, PanelSide, under),
        horizontalAlignment = Alignment.End
    ) {
        Said(turn.said, Modifier.widthIn(max = WidestMine), InkEdge.LongestRight)
        if (turn.notSent) {
            OchreText(
                NOT_SENT,
                sizes.small,
                Modifier.padding(top = SpaceOverNotSent),
                InkEdge.Right
            )
        }
    }
}

@Composable
private fun SentPicture(turn: Turn.Sent, other: String, onTap: (() -> Unit)?) {
    val who = if (turn.mine) "You" else turn.who ?: other
    Column(
        Modifier
            .fillMaxWidth()
            .padding(PageMargin, SpaceOver, PageMargin, SpaceUnder),
        horizontalAlignment = if (turn.mine) Alignment.End else Alignment.Start
    ) {
        // The picture says it too, so a screen reader passes this by.
        if (turn.who != null && !turn.mine) Who(turn.who, Modifier.clearAndSetSemantics {})
        Box(Modifier.size(220.dp, 150.dp).clip(Rounded)) {
            Image(
                turn.picture.image,
                null,
                Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            // The tint is behind what it is on, so a place of its own puts it over the picture.
            Box(
                Modifier
                    .fillMaxSize()
                    .tapped(onTap)
                    .semantics { contentDescription = "$who: ${turn.picture.spoken}" }
            )
        }
    }
}

@Composable
private fun Who(name: String, modifier: Modifier = Modifier) =
    InkText(name, whoStyle, modifier, colors.secondText)

@Composable
private fun Said(words: String, modifier: Modifier = Modifier, edge: InkEdge = InkEdge.Left) {
    val rows = words.count { it == '\n' } + 1
    InkText(
        words,
        sizes.talk,
        modifier.wideWhenWrapped(sizes.talk.lineDp * rows),
        edge = edge,
        maxLines = Int.MAX_VALUE
    )
}

@Composable
private fun Modifier.tapped(onTap: (() -> Unit)?) =
    if (onTap == null) this else tappable(colors.pressTint, onTap, action = "open")

/**
 * Gives words that wrapped all the width they had, so that their place doesn't hug whichever line
 * came out longest.
 *
 * @param unwrapped how high the words are when no line of them wraps.
 */
private fun Modifier.wideWhenWrapped(unwrapped: Dp) = layout { measurable, limits ->
    val words = measurable.measure(limits)
    val hasWrapped = words.height > unwrapped.roundToPx() + HalfALine.roundToPx()
    val width = if (hasWrapped) limits.maxWidth else words.width
    layout(width, words.height) { words.place(0, 0) }
}

/**
 * Gives the [Lines] of a turn, or null for a time or a picture, which are never taller than their
 * place.
 */
@Composable
internal fun rememberLinesOf(): (Turn) -> Lines? {
    val density = LocalDensity.current
    val line = heightOfLine(sizes.talk)
    val name = whoStyle.lineDp
    val small = sizes.small.lineDp
    return remember(density, line, name, small) {
        { turn ->
            fun lines(over: Dp, under: Dp) =
                with(density) { Lines(over.roundToPx(), under.roundToPx(), line) }
            when (turn) {
                is Turn.Theirs -> {
                    val who = if (turn.who == null) 0.dp else name
                    lines(SpaceOver + PanelTop + who, PanelFoot + SpaceUnder)
                }

                is Turn.Mine ->
                    lines(SpaceOver, if (turn.notSent) SpaceOverNotSent + small else SpaceUnder)

                is Turn.Time, is Turn.Sent -> null
            }
        }
    }
}

private val whoStyle: TextStyle
    @Composable get() = sizes.small.copy(
        fontWeight = FontWeight.Medium,
        lineHeight = (sizes.small.lineHeight.value - 2).sp
    )

private const val NOT_SENT = "Not sent"

// Two turns are 18 apart. The last one is as far from the field, which has 10 over its words.
private val SpaceOver = 10.dp
private val SpaceUnder = 8.dp
private val SpaceOverNotSent = 2.dp

private val PanelSide = 14.dp
private val PanelTop = 8.dp
private val PanelFoot = 10.dp
private val Rounded = RoundedCornerShape(12.dp)
private val WidestMine = 300.dp

/** A turn of one letter is still easy to tap. */
private val NarrowestTurn = 48.dp

/** How far the tint of the owner's words goes past them, which makes one line easy to tap. */
private val TintPast = 7.dp
private val HalfALine = 17.dp

@Composable
private fun EachTurn() = Column {
    val turns =
        listOf(
            Turn.Time("Today at 2:40 PM"),
            Turn.Theirs("Marcus", "I have the long ladder until Sunday."),
            Turn.Sent(samplePicture(1), mine = true),
            Turn.Mine("On my way", notSent = true)
        )
    for (turn in turns) TurnRow(turn, other = "Marcus", onTap = {})
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun TurnRowPreview() = PreviewPage(dark = false) { EachTurn() }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun TurnRowNightPreview() = PreviewPage(dark = true, larger = true) { EachTurn() }
