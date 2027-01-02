package io.github.glw907.semaphone.catalog.month

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import io.github.glw907.semaphone.catalog.CatalogPage
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.month.Month
import io.github.glw907.semaphone.design.month.MonthPage
import java.time.LocalDate
import java.time.YearMonth

internal val monthPages =
    listOf(
        CatalogPage("Today") { TodayOnly() },
        CatalogPage("A chosen day, and busy days") { ChosenDay() },
        CatalogPage("The next month") { NextMonth() }
    )

/** A new event, with no day yet. */
@Composable
internal fun TodayOnly(onDay: (LocalDate) -> Unit = {}) =
    MonthPage(Year, onDay, today = Today)

/** The drawing's days: an event on January 4, and things on some other days. A tap moves it. */
@Composable
internal fun ChosenDay() {
    var chosen by rememberSaveable { mutableStateOf(LocalDate.of(2027, 1, 4)) }
    MonthPage(BusyYear, onDay = { chosen = it }, chosen = chosen, today = Today)
}

/** A day too far on to show from December, so the page opens at its month. */
@Composable
internal fun NextMonth() {
    var chosen by rememberSaveable { mutableStateOf(LocalDate.of(2027, 1, 20)) }
    MonthPage(BusyYear, onDay = { chosen = it }, chosen = chosen, today = Today)
}

private val Today = LocalDate.of(2026, 12, 30)

private val Busy =
    listOf(4, 5, 7, 15, 20).map { LocalDate.of(2027, 1, it) }.toSet() +
        Today + LocalDate.of(2026, 12, 31)

private fun year(busy: Set<LocalDate> = emptySet()) =
    List(12) { Month(YearMonth.of(2026, 12).plusMonths(it.toLong()), busy) }

private val Year = year()
private val BusyYear = year(Busy)

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun ChosenDayPreview() = PreviewPage(dark = false) { ChosenDay() }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun ChosenDayNightPreview() = PreviewPage(dark = true, larger = true) { ChosenDay() }
