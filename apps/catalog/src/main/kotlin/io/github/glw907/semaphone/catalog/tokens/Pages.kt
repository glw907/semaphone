package io.github.glw907.semaphone.catalog.tokens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.glw907.semaphone.catalog.CatalogPage
import io.github.glw907.semaphone.design.ChoiceGroup
import io.github.glw907.semaphone.design.EdgeText
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.SettingsPage
import io.github.glw907.semaphone.design.TapRow
import io.github.glw907.semaphone.design.colors
import io.github.glw907.semaphone.design.sizes

internal val tokensPages =
    listOf(
        CatalogPage("Text colors") { TextColors() },
        CatalogPage("Text sizes") { TextSizes() }
    )

@Composable
internal fun TextColors() = SettingsPage("Text colors") {
    ChoiceGroup {
        WordsLine { EdgeText("Main text", sizes.name, colors.mainText) }
        WordsLine { EdgeText("Secondary text", sizes.small, colors.secondText) }
        WordsLine { EdgeText("Times, ghost words", sizes.small, colors.faintText) }
        WordsLine { EdgeText("On, or chosen", sizes.name, colors.wisteria) }
        WordsLine { EdgeText("Needs attention", sizes.name, colors.ochre) }
    }
}

@Composable
internal fun TextSizes() = SettingsPage("Text sizes") {
    ChoiceGroup {
        WordsLine { EdgeText("Names on lines", sizes.name, colors.mainText) }
        WordsLine { EdgeText("The day", sizes.day, colors.mainText) }
        WordsLine { EdgeText("Words to read", sizes.reading, colors.mainText) }
        WordsLine { EdgeText("In a conversation", sizes.talk, colors.mainText) }
        WordsLine { EdgeText("Times and headings", sizes.small, colors.mainText) }
        WordsLine { EdgeText("Notes", sizes.note, colors.mainText) }
    }
}

/**
 * A stand-in until `design` has a line that only holds words, so don't copy it. A tap on it does
 * nothing.
 */
@Composable
private fun WordsLine(words: @Composable () -> Unit) =
    TapRow(sizes.oneRow, "do nothing", onTap = {}) { words() }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun TextColorsPreview() = PreviewPage(dark = false) { TextColors() }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun TextSizesNightPreview() = PreviewPage(dark = true, larger = true) { TextSizes() }
