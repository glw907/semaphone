package io.github.glw907.semaphone.catalog.lines

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.glw907.semaphone.catalog.CatalogPage
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.frames.Corner
import io.github.glw907.semaphone.design.lines.FactLine
import io.github.glw907.semaphone.design.lines.ThreeLine
import io.github.glw907.semaphone.design.lines.Tone
import io.github.glw907.semaphone.design.lines.TwoLine
import io.github.glw907.semaphone.design.lists.ListPage

internal val linesPages =
    listOf(
        CatalogPage("Calls") { Calls() },
        CatalogPage("Alarms") { Alarms() },
        CatalogPage("Messages") { Messages() },
        CatalogPage("Facts") { Facts() },
        CatalogPage("Long names") { LongNames() },
        CatalogPage("Words too long") { LongWords() }
    )

/** @param onTap is given the name of the entry that was tapped. */
@Composable
internal fun Calls(onTap: (String) -> Unit = {}) = ListPage("Phone", yes = Corner("Call", {})) {
    entry { Call("Voicemail", "New", "today at 2:12 PM", onTap, Tone.Ochre) }
    entry {
        Call(
            "Elizabeth Montgomery-Hale",
            "Missed twice,",
            "last today at 2:10 PM",
            onTap,
            Tone.Ochre
        )
    }
    entry { Call("Anna", "You called", "today at 1:15 PM", onTap) }
    entry { Call("Ben Ortiz", "Called you", "yesterday at 5:02 PM", onTap) }
    entry { Call("(907) 555-0199", "Missed", "yesterday at 11:20 AM", onTap, Tone.Ochre) }
    entry { Call("Rosa", "You called", "Saturday, December 26", onTap) }
}

@Composable
private fun Call(
    name: String,
    second: String,
    time: String,
    onTap: (String) -> Unit,
    tone: Tone = Tone.Plain
) = TwoLine(name, second, { onTap(name) }, time = time, tone = tone)

@Composable
internal fun Alarms() = ListPage("Alarms", yes = Corner("Add", onTap = {})) {
    entry { TwoLine("7:00 AM", "On,", onTap = {}, time = "weekdays", tone = Tone.Wisteria) }
    entry { TwoLine("8:30 AM", "Off,", onTap = {}, time = "Saturday and Sunday") }
    entry { TwoLine("2:15 PM", "Off", onTap = {}) }
}

@Composable
internal fun Messages(onTap: (String) -> Unit = {}) =
    ListPage("Messages", yes = Corner("Write", onTap = {})) {
        entries(Received, key = { it.name }) {
            ThreeLine(it.name, it.words, it.time, { onTap(it.name) }, new = it.isNew)
        }
    }

private class Message(
    val name: String,
    val words: String,
    val time: String,
    val isNew: Boolean = false
)

private val Received =
    listOf(
        Message(
            "Anna",
            "That would be great. See you at the harbor on Friday.",
            "today at 2:31 PM",
            isNew = true
        ),
        Message(
            "Ben, Joan, Marcus, Rosa",
            "Joan: I can bring the ladder if somebody has a truck.",
            "today at 1:04 PM",
            isNew = true
        ),
        Message("Elizabeth Montgomery-Hale", "Thanks for the soup!", "yesterday at 3:00 PM"),
        Message("Harbor Dental", "Your visit is Monday,\nJanuary 4.", "Saturday, December 26")
    )

@Composable
internal fun Facts() = ListPage("Device info") {
    entry { FactLine("Phone number", "(907) 555-0134") }
    entry { FactLine("Model", "Pixel 8a") }
    entry { FactLine("LineageOS", "24.0,", more = "December 23") }
    entry { FactLine("Missed", "Work,", more = "today at 2:10 PM") }
    entry { FactLine("You called, 12 minutes", "Mobile,", more = "Sunday at 7:20 PM") }
}

@Composable
internal fun LongNames() = ListPage("Long names") {
    entry { TwoLine(WRAPPED_NAME, "Monday", onTap = {}, time = "at 9:30 AM") }
    entry { TwoLine(BROKEN_NAME, "Tuesday", onTap = {}, time = "at 6:30 PM") }
    entry { FactLine("How long the phone has been on since it started", "12 hours") }
    entry { ThreeLine(BROKEN_NAME, "Bring a dish to share.", "Sunday at 4:40 PM", onTap = {}) }
    entry { ThreeLine(WRAPPED_NAME, "Doors open at six.", "today at 9:05 AM", onTap = {}) }
}

internal const val WRAPPED_NAME = "Kindergarten open house and ice cream social"
internal const val BROKEN_NAME =
    "Harbor neighborhood potluck, song circle, boat parade, and lantern walk"

/** Words and times that are too long for their line, at one size or at both. */
@Composable
internal fun LongWords() = ListPage("Long words") {
    entry { TwoLine("Rosa", "You called", onTap = {}, time = "Saturday, December 26") }
    entry { TwoLine("Open house", "Wednesday, January 20", onTap = {}, time = "at 6:30 PM") }
    entry {
        TwoLine(
            "7:00 AM",
            "On,",
            onTap = {},
            time = "Monday, Tuesday, Thursday, and Friday",
            tone = Tone.Wisteria
        )
    }
    entry { FactLine("Address", "1200 North Harbor Street, the blue house at the end") }
    entry {
        ThreeLine(
            "Ben",
            "You: The ferry leaves at a quarter past nine, so be there early.",
            "Wednesday, December 23",
            onTap = {},
            new = true
        )
    }
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun CallsPreview() = PreviewPage(dark = false) { Calls() }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun CallsNightPreview() = PreviewPage(dark = true, larger = true) { Calls() }
