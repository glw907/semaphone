package io.github.glw907.semaphone.catalog.stack

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavKey
import io.github.glw907.semaphone.catalog.CatalogPage
import io.github.glw907.semaphone.design.frames.PlainPage
import io.github.glw907.semaphone.design.lists.ListPage
import io.github.glw907.semaphone.design.lists.OneLine
import io.github.glw907.semaphone.design.stack.PageStack
import io.github.glw907.semaphone.design.stack.rememberPageStack
import kotlinx.serialization.Serializable

internal val stackPages =
    listOf(
        CatalogPage("One page") { CityStack() },
        CatalogPage("Two pages") { CityStack(City("Lisbon")) }
    )

@Serializable
internal data object Cities : NavKey

@Serializable
internal data class City(val name: String) : NavKey

/** A stack inside the catalog's own, which takes Back once this one is down to one page. */
@Composable
private fun CityStack(vararg above: NavKey) {
    val stack = rememberPageStack(Cities, *above)
    PageStack(stack) { key ->
        when (key) {
            Cities ->
                ListPage("Cities") {
                    entry {
                        OneLine("Lisbon", onTap = { stack.add(City("Lisbon")) }, right = "9:41")
                    }
                }

            is City -> PlainPage(key.name) {}

            else -> error("No page for $key")
        }
    }
}
