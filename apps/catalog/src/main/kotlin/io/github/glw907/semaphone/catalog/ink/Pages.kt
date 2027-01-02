package io.github.glw907.semaphone.catalog.ink

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import io.github.glw907.semaphone.catalog.CatalogPage
import io.github.glw907.semaphone.design.ChoiceGroup
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.SettingsPage
import io.github.glw907.semaphone.design.TapRow
import io.github.glw907.semaphone.design.colors
import io.github.glw907.semaphone.design.ink.BigDigits
import io.github.glw907.semaphone.design.ink.Clock
import io.github.glw907.semaphone.design.ink.InkEdge
import io.github.glw907.semaphone.design.ink.InkText
import io.github.glw907.semaphone.design.sizes

internal val inkPages =
    listOf(
        CatalogPage("The clock") { Clocks() },
        CatalogPage("Changing digits") { ChangingDigits() },
        CatalogPage("Edges of words") { Edges() }
    )

// `design` has no line that only holds words yet, so these pages use TapRow. A tap does nothing.
private const val NO_ACTION = "do nothing"

@Composable
internal fun Clocks() = SettingsPage("The clock") {
    for (time in listOf("2:29", "10:45", "8:41")) {
        TapRow(sizes.threeRows, NO_ACTION, onTap = {}) { Clock(time) }
    }
}

@Composable
internal fun ChangingDigits() = SettingsPage("Changing digits") {
    ChoiceGroup {
        // One digit differs from the first line in each, to show that the others stay in place.
        TapRow(sizes.twoRows, NO_ACTION, onTap = {}) {
            BigDigits("8:42", spoken = "8 minutes 42 seconds")
        }
        TapRow(sizes.twoRows, NO_ACTION, onTap = {}) {
            BigDigits("8:41", spoken = "8 minutes 41 seconds")
        }
        TapRow(sizes.twoRows, NO_ACTION, onTap = {}) {
            BigDigits("8:12", spoken = "8 minutes 12 seconds")
        }
        TapRow(sizes.twoRows, NO_ACTION, onTap = {}) {
            BigDigits("1:42", spoken = "1 minute 42 seconds")
        }
    }
    ChoiceGroup {
        TapRow(sizes.twoRows, NO_ACTION, onTap = {}) { BigDigits("7", spoken = "7") }
        TapRow(sizes.twoRows, NO_ACTION, onTap = {}) { BigDigits("1,284.50", spoken = "1,284.50") }
    }
}

@Composable
internal fun Edges() = SettingsPage("Edges of words") {
    ChoiceGroup {
        // Each of these letters has a different space beside it in the typeface.
        for (name in listOf("Weather", "Birthdays", "Jobs")) {
            TapRow(sizes.oneRow, NO_ACTION, onTap = {}) { InkText(name, sizes.name) }
        }
        for (word in listOf("7:00 AM", "Weekdays")) {
            TapRow(sizes.oneRow, NO_ACTION, onTap = {}) {
                InkText(
                    word,
                    sizes.small,
                    Modifier.weight(1f),
                    colors.secondText,
                    InkEdge.Right
                )
            }
        }
    }
    ChoiceGroup {
        TapRow(sizes.twoRows, NO_ACTION, onTap = {}) {
            InkText("Kindergarten open house and garden", sizes.name, maxLines = 2)
        }
        TapRow(sizes.twoRows, NO_ACTION, onTap = {}) {
            InkText(
                "All the neighbors who said they would bring a chair, a dish, or a game",
                sizes.name,
                maxLines = 2
            )
        }
    }
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun ClocksPreview() = PreviewPage(dark = false) { Clocks() }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun ChangingDigitsPreview() = PreviewPage(dark = false) { ChangingDigits() }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun EdgesNightPreview() = PreviewPage(dark = true, larger = true) { Edges() }
