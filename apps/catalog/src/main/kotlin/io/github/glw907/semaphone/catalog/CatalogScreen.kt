package io.github.glw907.semaphone.catalog

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation3.runtime.NavKey
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.frames.PlainPage
import io.github.glw907.semaphone.design.lists.EmptySentence
import io.github.glw907.semaphone.design.lists.ListPage
import io.github.glw907.semaphone.design.lists.OnOffListLine
import io.github.glw907.semaphone.design.lists.OneLine
import io.github.glw907.semaphone.design.stack.PageStack
import io.github.glw907.semaphone.design.stack.rememberPageStack
import kotlinx.serialization.Serializable

@Serializable
internal data object IndexKey : NavKey

@Serializable
internal data object LookKey : NavKey

@Serializable
internal data class GroupKey(val group: PartGroup) : NavKey

/** @param name the page's [CatalogPage.name]. */
@Serializable
internal data class PageKey(val group: PartGroup, val name: String) : NavKey

/**
 * The index of the groups, each group's list of its pages, the pages, and "Look".
 *
 * @param look what the catalog is drawn in now.
 * @param onLook is given the look to draw in instead.
 */
@Composable
fun CatalogScreen(look: Look, onLook: (Look) -> Unit, modifier: Modifier = Modifier) {
    val stack = rememberPageStack(IndexKey)
    PageStack(stack, modifier) { key ->
        when (key) {
            IndexKey ->
                Index(
                    onOpen = { stack.add(GroupKey(it)) },
                    onOpenLook = { stack.add(LookKey) }
                )

            LookKey -> LookPage(look, onLook)

            is GroupKey -> Group(key.group, onOpen = { stack.add(PageKey(key.group, it)) })

            is PageKey ->
                key.group.pages
                    .single { it.name == key.name }
                    .content()

            else -> error("No page for $key")
        }
    }
}

@Composable
private fun Index(onOpen: (PartGroup) -> Unit, onOpenLook: () -> Unit) = ListPage("Catalog") {
    entry { OneLine("Look", onTap = onOpenLook) }
    entries(PartGroup.entries, key = { it.name }) { OneLine(it.name, onTap = { onOpen(it) }) }
}

@Composable
private fun Group(group: PartGroup, onOpen: (String) -> Unit) {
    if (group.pages.isEmpty()) {
        PlainPage(group.name) { EmptySentence("No pages yet.") }
        return
    }
    ListPage(group.name) {
        entries(group.pages, key = { it.name }) { OneLine(it.name, onTap = { onOpen(it.name) }) }
    }
}

@Composable
private fun LookPage(look: Look, onLook: (Look) -> Unit) = ListPage("Look") {
    entry {
        OnOffListLine("Dark", look.dark, onTap = { onLook(look.copy(dark = !look.dark)) })
    }
    entry {
        OnOffListLine(
            "Larger text",
            look.larger,
            onTap = { onLook(look.copy(larger = !look.larger)) }
        )
    }
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
internal fun IndexPreview() = PreviewPage(dark = false) { Index(onOpen = {}, onOpenLook = {}) }

@Preview(widthDp = 411, heightDp = 914)
@Composable
internal fun IndexNightPreview() = PreviewPage(dark = true, larger = true) {
    Index(onOpen = {}, onOpenLook = {})
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
internal fun LookPreview() = PreviewPage(dark = false) {
    LookPage(Look(dark = false, larger = false), onLook = {})
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
internal fun LookNightPreview() = PreviewPage(dark = true, larger = true) {
    LookPage(Look(dark = true, larger = true), onLook = {})
}
