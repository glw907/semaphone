package io.github.glw907.semaphone.design.month

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.colors
import io.github.glw907.semaphone.design.frames.FootWithoutCorners
import io.github.glw907.semaphone.design.frames.HeadEnd
import io.github.glw907.semaphone.design.frames.HeadTop
import io.github.glw907.semaphone.design.frames.Title
import io.github.glw907.semaphone.design.frames.saidAs
import io.github.glw907.semaphone.design.frames.tappable
import io.github.glw907.semaphone.design.lists.PageList
import io.github.glw907.semaphone.design.lists.rememberPageListState
import io.github.glw907.semaphone.design.pressTint
import io.github.glw907.semaphone.design.sizes
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * A page to pick a day from, laid out as a paper calendar. It scrolls through [months] and stops
 * with whole weeks showing. Its title is the month of the week at the top.
 *
 * ```
 * MonthPage(
 *     months = List(12) { Month(thisMonth.plusMonths(it.toLong()), busy = days) },
 *     onDay = { onPick(it) },
 *     chosen = event.day,
 *     today = LocalDate.now()
 * )
 * ```
 *
 * It opens with the [chosen] day showing, or [today] when none is chosen.
 *
 * @param months at least one, in order.
 * @param onDay takes the day that was tapped.
 * @param chosen the day with a circle around it.
 * @param today the day with a line under it.
 */
@Composable
fun MonthPage(
    months: List<Month>,
    onDay: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    chosen: LocalDate? = null,
    today: LocalDate? = null
) {
    val weeks = remember(months) { weeksOf(months) }
    val state = rememberPageListState(weekToOpenAt(weeks, chosen ?: today, WEEKS_SHOWN))
    val atTop by remember(weeks, state) {
        derivedStateOf {
            // The list can be a frame behind when months are taken away.
            weeks[state.entries.firstVisibleItemIndex.coerceAtMost(weeks.lastIndex)].month.month
        }
    }
    Column(modifier.fillMaxSize().padding(top = HeadTop, bottom = FootWithoutCorners)) {
        Title(atTop.title)
        DayLetters(Modifier.padding(top = LettersTop - HeadEnd, bottom = SpaceUnderLetters))
        PageList(state, hasLines = false) {
            entries(weeks, key = { it.firstDay.toEpochDay() }) { week ->
                Column {
                    WeekRow(week, onDay, chosen, today)
                    week.next?.let { NextMonth(it) }
                }
            }
        }
    }
}

/** The days' first letters. A screen reader skips them, because each day says its whole name. */
@Composable
private fun DayLetters(modifier: Modifier = Modifier) {
    val style = sizes.small.copy(color = colors.secondText, textAlign = TextAlign.Center)
    Row(
        modifier
            .padding(start = GridMargin)
            .clearAndSetSemantics {}
    ) {
        for (letter in "SMTWTFS") {
            Box(Modifier.size(ColumnWidth, LettersHeight), Alignment.Center) {
                BasicText("$letter", Modifier.fillMaxWidth(), style)
            }
        }
    }
}

@Composable
private fun WeekRow(week: Week, onDay: (LocalDate) -> Unit, chosen: LocalDate?, today: LocalDate?) {
    Row(Modifier.padding(start = GridMargin)) {
        for (date in week.days) {
            val place = Modifier.size(ColumnWidth, WeekHeight)
            if (date == null) {
                Spacer(place)
            } else {
                Day(
                    date,
                    onTap = { onDay(date) },
                    isBusy = date in week.month.busy,
                    isToday = date == today,
                    isChosen = date == chosen,
                    place
                )
            }
        }
    }
}

@Composable
private fun Day(
    date: LocalDate,
    onTap: () -> Unit,
    isBusy: Boolean,
    isToday: Boolean,
    isChosen: Boolean,
    modifier: Modifier = Modifier
) {
    val isMarked = isBusy || isToday || isChosen
    val color = if (isMarked) colors.mainText else colors.secondText
    val wisteria = colors.wisteria
    var laid by remember { mutableStateOf<TextLayoutResult?>(null) }
    Box(
        modifier
            .tappable(colors.pressTint, onTap, action = "choose")
            .drawBehind {
                if (!isChosen) return@drawBehind
                val line = CircleLine.toPx()
                drawCircle(
                    wisteria,
                    radius = (CircleWidth.toPx() - line) / 2,
                    center = Offset(size.width / 2, size.height * CIRCLE_MIDDLE),
                    style = Stroke(line)
                )
            },
        Alignment.Center
    ) {
        BasicText(
            "${date.dayOfMonth}",
            Modifier
                .saidAs(spokenDay(date, isBusy, isToday, isChosen))
                // The line centers its digits a pixel nearer the column's middle than the Box does.
                .fillMaxWidth()
                .drawBehind {
                    val line = laid
                    if (!isToday || line == null) return@drawBehind
                    val left = line.getLineLeft(0)
                    val drop = if (isChosen) UnderlineDropInCircle else UnderlineDrop
                    drawRect(
                        color,
                        Offset(left, line.firstBaseline + drop.toPx()),
                        Size(line.getLineRight(0) - left, UnderlineThickness.toPx())
                    )
                },
            style = sizes.reading.copy(
                color = color,
                fontWeight = if (isMarked) FontWeight.Medium else null,
                textAlign = TextAlign.Center
            ),
            onTextLayout = { laid = it },
            maxLines = 1
        )
    }
}

/** The day, then each thing that its look says about it. */
private fun spokenDay(
    date: LocalDate,
    isBusy: Boolean,
    isToday: Boolean,
    isChosen: Boolean
): String = listOfNotNull(
    date.format(SpokenDate),
    "today".takeIf { isToday },
    "busy".takeIf { isBusy },
    "chosen".takeIf { isChosen }
).joinToString()

/**
 * The heading of a month, under the last week of the one before. It goes with that week, so a week
 * is always at the top when the list stops, and never this heading right under the page's title.
 */
@Composable
private fun NextMonth(month: YearMonth) =
    Title(month.title, Modifier.padding(top = SpaceOverHeading, bottom = SpaceUnderHeading))

private val SpokenDate = DateTimeFormatter.ofPattern("EEEE, MMMM d", Locale.US)

private val LettersTop = 130.dp
private val LettersHeight = 48.dp
private val SpaceUnderLetters = 6.dp
private val GridMargin = 20.dp

/** Set, and not a seventh of the row, whose spare pixels would all go to the first columns. */
private val ColumnWidth = 53.dp
private val WeekHeight = 62.dp

/** With the 64 of the heading itself, 98 from one month's last week to the next one's first. */
private val SpaceOverHeading = 18.dp
private val SpaceUnderHeading = 16.dp

/** The weeks that surely show from the top of the list, even with a heading or two among them. */
private const val WEEKS_SHOWN = 7

private val CircleWidth = 46.dp
private val CircleLine = 1.5.dp

/** Down the height of a week, where the middle of a digit is. */
private const val CIRCLE_MIDDLE = 0.48f

/** From the foot of the digits to the line under today. */
private val UnderlineDrop = 6.dp

/** Nearer the digits, so that the line's ends stay clear of the circle with Larger text. */
private val UnderlineDropInCircle = 2.dp
private val UnderlineThickness = 1.5.dp

@Composable
private fun Winter() {
    val december = YearMonth.of(2026, 12)
    MonthPage(
        List(3) { Month(december.plusMonths(it.toLong()), setOf(LocalDate.of(2027, 1, 7))) },
        onDay = {},
        chosen = LocalDate.of(2027, 1, 4),
        today = LocalDate.of(2026, 12, 30)
    )
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun MonthPagePreview() = PreviewPage(dark = false) { Winter() }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun MonthPageNightPreview() = PreviewPage(dark = true, larger = true) { Winter() }
