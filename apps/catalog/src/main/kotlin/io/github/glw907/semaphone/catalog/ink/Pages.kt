package io.github.glw907.semaphone.catalog.ink

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.glw907.semaphone.catalog.CatalogPage
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.frames.Gap
import io.github.glw907.semaphone.design.frames.PlainPage
import io.github.glw907.semaphone.design.ink.BigDigits
import io.github.glw907.semaphone.design.ink.Clock
import io.github.glw907.semaphone.design.lists.ListPage
import io.github.glw907.semaphone.design.lists.OneLine

internal val inkPages =
    listOf(
        CatalogPage("The clock") { Clocks() },
        CatalogPage("Changing digits") { ChangingDigits() },
        CatalogPage("Edges of words") { Edges() }
    )

@Composable
internal fun Clocks() = PlainPage("The clock") {
    Clock("2:29")
    Gap()
    Clock("10:45")
    Gap()
    Clock("8:41")
}

@Composable
internal fun ChangingDigits() = PlainPage("Changing digits") {
    // One digit differs from the first line in each, to show that the others stay in place.
    BigDigits("8:42", spoken = "8 minutes 42 seconds")
    BigDigits("8:41", spoken = "8 minutes 41 seconds")
    BigDigits("8:12", spoken = "8 minutes 12 seconds")
    BigDigits("1:42", spoken = "1 minute 42 seconds")
    Gap()
    BigDigits("7", spoken = "7")
    BigDigits("1,284.50", spoken = "1,284.50")
}

@Composable
internal fun Edges() = ListPage("Edges of words") {
    // Each of these letters has a different space beside it in the typeface.
    entry { OneLine("Weather", onTap = {}, right = "7:00 AM") }
    entry { OneLine("Birthdays", onTap = {}, right = "Weekdays") }
    entry { OneLine("Jobs", onTap = {}) }
    entry { OneLine("Kindergarten open house and garden", onTap = {}) }
    entry {
        OneLine(
            "All the neighbors who said they would bring a chair, a dish, or a game",
            onTap = {}
        )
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
