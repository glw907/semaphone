package io.github.glw907.semaphone.catalog.first

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.tooling.preview.Preview
import io.github.glw907.semaphone.catalog.CatalogPage
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.first.AppName
import io.github.glw907.semaphone.design.first.Battery
import io.github.glw907.semaphone.design.first.FirstLook
import io.github.glw907.semaphone.design.first.HomePages
import io.github.glw907.semaphone.design.first.SmallLine
import io.github.glw907.semaphone.design.first.rememberMoreSwipe

internal val firstPages =
    listOf(
        CatalogPage("First screen") { First() },
        CatalogPage("A reminder") { Reminder() },
        CatalogPage("A long reminder") { LongReminder() },
        CatalogPage("Away from a call") { AwayFromACall() },
        CatalogPage("A timer") { Timer() },
        CatalogPage("Quiet") { Quiet() },
        CatalogPage("A city's time") { CityTime() },
        CatalogPage("Battery low") { LowBattery() },
        CatalogPage("More") { More(tenApps) },
        CatalogPage("More, twelve apps") { More(twelveApps) },
        CatalogPage("More, a longer list") { More(fifteenApps) }
    )

@Composable
internal fun First() = HomePages(firstLook(messages = true), tenApps, onOpen = {})

@Composable
internal fun Reminder() = HomePages(
    firstLook(
        time = "8:41",
        day = "Monday morning",
        date = "January 4",
        small = SmallLine("Dentist", "at 9:30 AM", dot = true)
    ),
    tenApps,
    onOpen = {},
    onSmallLine = {}
)

/** A reminder too long for its place, which keeps its time. */
@Composable
internal fun LongReminder() = HomePages(
    firstLook(
        time = "3:02",
        day = "Tuesday afternoon",
        date = "January 5",
        small = SmallLine("Dinner with Grandma Rosa", "at 6:30 PM", dot = true)
    ),
    tenApps,
    onOpen = {},
    onSmallLine = {}
)

@Composable
internal fun AwayFromACall() = HomePages(
    firstLook(time = "2:33", messages = true, small = SmallLine("In a call with Anna")),
    tenApps,
    onOpen = {},
    onSmallLine = {}
)

@Composable
internal fun Timer() = HomePages(
    firstLook(
        time = "4:58",
        day = "Saturday afternoon",
        date = "January 2",
        small = SmallLine("Timer until", "5:15 PM")
    ),
    tenApps,
    onOpen = {},
    onSmallLine = {}
)

@Composable
internal fun Quiet() = HomePages(
    firstLook(
        time = "9:40",
        day = "Wednesday night",
        small = SmallLine("Quiet until", "7:00 AM")
    ),
    tenApps,
    onOpen = {},
    onSmallLine = {}
)

/** The clock follows another city than the one at home, and the small line says which. */
@Composable
internal fun CityTime() = HomePages(
    firstLook(
        time = "4:58",
        day = "Saturday afternoon",
        date = "January 2",
        small = SmallLine("Lisbon time")
    ),
    tenApps,
    onOpen = {}
)

@Composable
internal fun LowBattery() =
    HomePages(firstLook(battery = Battery(percent = 9, low = true)), tenApps, onOpen = {})

/** More, opened as the page is shown. */
@Composable
internal fun More(apps: List<AppName>) {
    val swipe = rememberMoreSwipe()
    LaunchedEffect(swipe) { swipe.moveTo(more = true) }
    HomePages(firstLook(), apps, onOpen = {}, swipe = swipe)
}

internal fun firstLook(
    time: String = "2:29",
    day: String = "Wednesday afternoon",
    date: String = "December 30",
    messages: Boolean = false,
    small: SmallLine? = null,
    battery: Battery = Battery(percent = 62)
) = FirstLook(
    time,
    day,
    date,
    listOf(
        AppName("phone", "Phone"),
        AppName("messages", "Messages", dot = messages),
        AppName("music", "Music"),
        AppName("camera", "Camera")
    ),
    small,
    battery
)

internal val tenApps =
    appsNamed(
        "Airline",
        "Bank",
        "Calculator",
        "Calendar",
        "Clock",
        "Contacts",
        "Maps",
        "Notes",
        "Photos",
        "Settings"
    )

internal val twelveApps = tenApps.with("Authenticator", "Mail")

internal val fifteenApps = twelveApps.with("Chat", "Payments", "Transit")

private fun appsNamed(vararg names: String) = names.map { AppName(it.lowercase(), it) }

private fun List<AppName>.with(vararg names: String) =
    (this + appsNamed(*names)).sortedBy { it.name }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun FirstPreview() = PreviewPage(dark = false) { First() }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun LongReminderPreview() = PreviewPage(dark = true, larger = true) { LongReminder() }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun LongerMorePreview() = PreviewPage(dark = false) { More(fifteenApps) }
