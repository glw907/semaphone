package io.github.glw907.semaphone.catalog.choices

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import io.github.glw907.semaphone.catalog.CatalogPage
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.choices.ActLine
import io.github.glw907.semaphone.design.choices.BarsLine
import io.github.glw907.semaphone.design.choices.ChoicesPage
import io.github.glw907.semaphone.design.choices.ChosenLine
import io.github.glw907.semaphone.design.choices.DimLine
import io.github.glw907.semaphone.design.choices.Group
import io.github.glw907.semaphone.design.choices.LineStatus
import io.github.glw907.semaphone.design.choices.OnOffLine
import io.github.glw907.semaphone.design.choices.OpenLine
import io.github.glw907.semaphone.design.choices.SliderLine
import io.github.glw907.semaphone.design.frames.Corner
import kotlin.math.roundToInt

internal val choicesPages =
    listOf(
        CatalogPage("Sliders and values") { Sound() },
        CatalogPage("Signal bars") { WiFi() },
        CatalogPage("Lines that can't be used") { DuringACall() },
        CatalogPage("Done, waiting, and failed") { ThisText() },
        CatalogPage("One of several") { Quiet() },
        CatalogPage("Form that scrolls") { NewEvent() }
    )

@Composable
internal fun Sound() = ChoicesPage("Sound") {
    Group {
        Volume("Calls", 0.7f)
        Volume("Alarms", 1f)
        Volume("Music", 0f)
    }
    Group {
        OpenLine("Ringtone", onTap = {}, value = "Chime")
        OpenLine("Headphones", onTap = {}, value = "Connected")
        OnOffLine("Vibrate for calls", on = true, onTap = {})
    }
    Group {
        OpenLine("Quiet", onTap = {}, value = "Off")
        OpenLine("Hearing", onTap = {})
    }
}

/** A slider that keeps what a finger sets, so that it can be tried on a phone. */
@Composable
private fun Volume(name: String, start: Float) {
    var part by remember { mutableFloatStateOf(start) }
    SliderLine(
        name,
        part,
        spoken = "${(part * 100).roundToInt()} percent",
        onChange = { part = it }
    )
}

@Composable
internal fun WiFi() = ChoicesPage("Wi-Fi", yes = Corner("Add", onTap = {})) {
    Group { OnOffLine("Wi-Fi", on = true, onTap = {}) }
    Group { OpenLine("Home", onTap = {}, status = LineStatus.Waiting("Joining…")) }
    Group(heading = "Nearby") {
        BarsLine("Birch Street Cafe", bars = 4, onTap = {})
        BarsLine("Library", bars = 3, onTap = {})
        BarsLine("Neighbors upstairs and down", bars = 2, onTap = {})
        BarsLine("Harbor", bars = 1, onTap = {})
    }
}

@Composable
internal fun DuringACall() = ChoicesPage(
    "Anna",
    sentence = "Mobile, 4:12",
    yes = Corner("End", onTap = {})
) {
    Group {
        OnOffLine("Speaker", on = true, onTap = {})
        OnOffLine(
            "Mute",
            on = false,
            onTap = {},
            status = LineStatus.Failed("Couldn't mute. Try again.")
        )
        DimLine("Hold", note = "This carrier can't hold calls.")
    }
    Group {
        OpenLine("Keypad", onTap = {})
        DimLine("Add a call", note = "Wi-Fi calls take one person at a time.")
    }
}

@Composable
internal fun ThisText() = ChoicesPage("This text") {
    Group {
        ActLine("Copy all of it", onTap = {})
        ActLine("Copy the code", onTap = {}, note = "482 913", status = LineStatus.Done("Copied"))
        ActLine("Save the photo", onTap = {}, status = LineStatus.Waiting("Saving…"))
        ActLine(
            "Save the video",
            onTap = {},
            status = LineStatus.Failed("Couldn't save it. The phone is full.")
        )
        OpenLine("Open the link", onTap = {}, note = "harbordental.example")
    }
    Group { OpenLine("Delete this text", onTap = {}) }
}

@Composable
internal fun Quiet() = ChoicesPage("Quiet") {
    Group {
        ChosenLine("Off", chosen = false, onTap = {})
        ChosenLine("For an hour", chosen = false, onTap = {})
        ChosenLine(
            "Until morning",
            chosen = true,
            onTap = {},
            note = "Ends at 7:00 AM. Favorites, alarms, and repeat calls ring."
        )
    }
    Group {
        OpenLine("Morning starts", onTap = {}, value = "7:00 AM")
        OnOffLine("Favorites", on = true, onTap = {}, note = "They ring at any hour.")
        DimLine("Vibrate", right = "Off")
    }
}

@Composable
internal fun NewEvent() = ChoicesPage("New event", yes = Corner("Save", onTap = {})) {
    Group {
        OpenLine("Name", onTap = {}, status = LineStatus.Failed("Give it a name first."))
        OpenLine("Where", onTap = {}, note = "Harbor Dental")
    }
    Group {
        OpenLine("Day", onTap = {}, value = "January 4")
        OpenLine("Starts", onTap = {}, value = "9:30 AM")
        OpenLine("Ends", onTap = {}, value = "10:30 AM")
        OpenLine("Reminder", onTap = {}, value = "An hour before")
    }
    Group {
        OpenLine("Repeats", onTap = {}, value = "Never")
        OpenLine("Calendar", onTap = {}, value = "Family")
        OpenLine("Delete this event", onTap = {})
    }
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun SoundPreview() = PreviewPage(dark = false) { Sound() }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun SoundNightPreview() = PreviewPage(dark = true, larger = true) { Sound() }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun DuringACallPreview() = PreviewPage(dark = false) { DuringACall() }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun NewEventNightPreview() = PreviewPage(dark = true, larger = true) { NewEvent() }
