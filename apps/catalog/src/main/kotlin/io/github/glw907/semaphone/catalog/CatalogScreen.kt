package io.github.glw907.semaphone.catalog

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation3.runtime.NavKey
import io.github.glw907.semaphone.design.ChoiceGroup
import io.github.glw907.semaphone.design.DateStyle
import io.github.glw907.semaphone.design.EdgeText
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.SettingsPage
import io.github.glw907.semaphone.design.TapRow
import io.github.glw907.semaphone.design.UnderDateHeight
import io.github.glw907.semaphone.design.colors
import io.github.glw907.semaphone.design.stack.PageStack
import io.github.glw907.semaphone.design.stack.rememberPageStack
import kotlinx.serialization.Serializable

@Serializable
internal data object IndexKey : NavKey

@Serializable
internal data class GroupKey(val group: PartGroup) : NavKey

/** @param name the page's [CatalogPage.name]. */
@Serializable
internal data class PageKey(val group: PartGroup, val name: String) : NavKey

/** The index of the groups, each group's list of its pages, and the pages. */
@Composable
fun CatalogScreen(modifier: Modifier = Modifier) {
    val stack = rememberPageStack(IndexKey)
    PageStack(stack, modifier) { key ->
        when (key) {
            IndexKey -> Index(onOpen = { stack.add(GroupKey(it)) })

            is GroupKey ->
                NamesPage(key.group.name) {
                    for (shown in key.group.pages) {
                        NameLine(shown.name, onOpen = { stack.add(PageKey(key.group, shown.name)) })
                    }
                }

            is PageKey ->
                key.group.pages
                    .single { it.name == key.name }
                    .content()

            else -> error("No page for $key")
        }
    }
}

@Composable
private fun Index(onOpen: (PartGroup) -> Unit) = NamesPage("Catalog") {
    for (group in PartGroup.entries) NameLine(group.name, onOpen = { onOpen(group) })
}

/** A page of [NameLine]s. */
@Composable
private fun NamesPage(title: String, lines: @Composable () -> Unit) = SettingsPage(title) {
    // The only part that groups lines with no gap. With no choice in it, a screen reader hears
    // plain buttons.
    ChoiceGroup { lines() }
}

/**
 * A stand-in until `design` has a plain list, so don't copy it. It is the lowest line that is easy
 * to tap, because the index has 14 and the page doesn't scroll.
 */
@Composable
private fun NameLine(name: String, onOpen: () -> Unit) =
    TapRow(UnderDateHeight, "open", onTap = onOpen) {
        // The one sans style that an app can use and that fits the line.
        EdgeText(name, DateStyle, colors.mainText)
    }

@Preview(widthDp = 411, heightDp = 914)
@Composable
internal fun IndexPreview() = PreviewPage(dark = false) { Index(onOpen = {}) }

@Preview(widthDp = 411, heightDp = 914)
@Composable
internal fun IndexNightPreview() = PreviewPage(dark = true) { Index(onOpen = {}) }
