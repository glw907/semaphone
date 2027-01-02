package io.github.glw907.semaphone.catalog.lists

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.glw907.semaphone.catalog.CatalogPage
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.frames.Corner
import io.github.glw907.semaphone.design.frames.PlainPage
import io.github.glw907.semaphone.design.lists.EmptySentence
import io.github.glw907.semaphone.design.lists.ListPage
import io.github.glw907.semaphone.design.lists.OnOffListLine
import io.github.glw907.semaphone.design.lists.OneLine
import io.github.glw907.semaphone.design.lists.PickLine
import io.github.glw907.semaphone.design.lists.rememberPageListState

internal val listsPages =
    listOf(
        CatalogPage("Short list") { ShortList() },
        CatalogPage("Long list") { LongList(firstEntry = 0) },
        CatalogPage("Long list, middle") { LongList(firstEntry = 9) },
        CatalogPage("Long list, end") { LongList(firstEntry = Tones.lastIndex) },
        CatalogPage("Corner word") { WithCornerWord() },
        CatalogPage("Empty list") { EmptyList() }
    )

@Composable
internal fun ShortList() = ListPage("Places", sentence = "Saved on this phone") {
    entry { OneLine("Home", onTap = {}) }
    entry { OneLine("Library", onTap = {}, right = "Open") }
    entry { OneLine("The house at the end of the long road", onTap = {}, right = "Closed") }
    entry { OneLine("The old boathouse past the second bridge and the mill", onTap = {}) }
}

/** @param firstEntry the entry at the top. Near the end, the list is as far down as it goes. */
@Composable
internal fun LongList(firstEntry: Int) =
    ListPage("Ringtone", state = rememberPageListState(firstEntry)) {
        entries(Tones, key = { it }) { PickLine(it, chosen = it == "Lantern", onTap = {}) }
    }

@Composable
internal fun WithCornerWord() = ListPage("Alarms", yes = Corner("Add", onTap = {})) {
    entries(AlarmTimes, key = { it }) { OnOffListLine(it, on = it == "7:00 AM", onTap = {}) }
}

@Composable
internal fun EmptyList() = PlainPage("Blocked") { EmptySentence("Nobody is blocked.") }

private val AlarmTimes = (5..11).flatMap { listOf("$it:00 AM", "$it:30 AM") }

// Some names wrap, so that a whole number of entries never fills the list exactly.
internal val Tones =
    listOf(
        "Bell",
        "Brook",
        "Chime",
        "Clover",
        "Dawn",
        "Evening on the far side of the lake",
        "Fern",
        "Glass",
        "Harbor",
        "Juniper",
        "Kettle",
        "Lantern",
        "Marimba",
        "Meadow",
        "Nightfall by the old stone mill",
        "Orchard",
        "Pebble",
        "Quarry",
        "Ripple",
        "Sparrow",
        "Thicket",
        "Umbrella in the summer rain",
        "Violet",
        "Willow"
    )

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun LongListPreview() = PreviewPage(dark = false) { LongList(firstEntry = 9) }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun LongListNightPreview() =
    PreviewPage(dark = true, larger = true) { LongList(firstEntry = 9) }
