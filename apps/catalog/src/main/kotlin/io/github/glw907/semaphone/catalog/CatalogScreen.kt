package io.github.glw907.semaphone.catalog

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation3.runtime.NavKey
import io.github.glw907.semaphone.design.ChoiceGroup
import io.github.glw907.semaphone.design.EdgeText
import io.github.glw907.semaphone.design.ListNameStyle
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
internal data class GroupKey(val group: Group) : NavKey

/** @param name the page's [CatalogPage.name]. */
@Serializable
internal data class PageKey(val group: Group, val name: String) : NavKey

/** The index of the groups, each group's list of its pages, and the pages. */
@Composable
fun CatalogScreen(modifier: Modifier = Modifier) {
    val stack = rememberPageStack(IndexKey)
    PageStack(stack, modifier) { key ->
        when (key) {
            is GroupKey ->
                NamesPage(
                    key.group.title,
                    key.group.pages.map { it.name },
                    onOpen = { stack.add(PageKey(key.group, it)) }
                )

            is PageKey ->
                key.group.pages
                    .single { it.name == key.name }
                    .content()

            else -> Index(onOpen = { stack.add(GroupKey(it)) })
        }
    }
}

@Composable
private fun Index(onOpen: (Group) -> Unit, modifier: Modifier = Modifier) = NamesPage(
    "Catalog",
    Group.entries.map { it.title },
    onOpen = { title -> onOpen(Group.entries.single { it.title == title }) },
    modifier
)

/** A page of names, each of which opens a page. */
@Composable
private fun NamesPage(
    title: String,
    names: List<String>,
    onOpen: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    SettingsPage(title, modifier) {
        // The only part that groups lines with no gap. With no choice in it, a screen reader hears
        // plain buttons.
        ChoiceGroup {
            for (name in names) {
                // The lowest line that is easy to tap, because the page doesn't scroll and the
                // index has 14 of them.
                TapRow(UnderDateHeight, "open", onTap = { onOpen(name) }) {
                    EdgeText(name, ListNameStyle, colors.mainText)
                }
            }
        }
    }
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
internal fun IndexPreview() = PreviewPage(dark = false) { Index(onOpen = {}) }

@Preview(widthDp = 411, heightDp = 914)
@Composable
internal fun IndexNightPreview() = PreviewPage(dark = true) { Index(onOpen = {}) }
