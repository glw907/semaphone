package io.github.glw907.semaphone.catalog.tokens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.glw907.semaphone.catalog.CatalogPage
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.choices.ActLine
import io.github.glw907.semaphone.design.choices.ChoicesPage
import io.github.glw907.semaphone.design.choices.Group
import io.github.glw907.semaphone.design.frames.Words
import io.github.glw907.semaphone.design.lines.Tone
import io.github.glw907.semaphone.design.lines.TwoLine
import io.github.glw907.semaphone.design.lists.ListPage

internal val tokensPages =
    listOf(
        CatalogPage("Text colors") { TextColors() },
        CatalogPage("Text sizes") { TextSizes() }
    )

@Composable
internal fun TextColors() = ListPage("Text colors") {
    entry { TwoLine("Main text", "Secondary text,", onTap = {}, time = "then a time") }
    entry { TwoLine("Wisteria", "On, or chosen", onTap = {}, tone = Tone.Wisteria) }
    entry { TwoLine("Ochre", "Needs attention", onTap = {}, tone = Tone.Ochre) }
}

/** The pages "Alarm" and "Two people" show the other two sizes, for the day and a conversation. */
@Composable
internal fun TextSizes() = ChoicesPage("Text sizes") {
    Group(heading = "Times and headings") {
        ActLine("Names on lines", onTap = {}, note = "Notes")
    }
    Group { Words(listOf("Words to read")) }
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun TextColorsPreview() = PreviewPage(dark = false) { TextColors() }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun TextSizesNightPreview() = PreviewPage(dark = true, larger = true) { TextSizes() }
