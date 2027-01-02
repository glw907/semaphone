package io.github.glw907.semaphone.catalog.stack

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import io.github.glw907.semaphone.catalog.CatalogPage
import io.github.glw907.semaphone.design.OpeningLine
import io.github.glw907.semaphone.design.SettingsPage
import io.github.glw907.semaphone.design.stack.PageStack

internal val stackPages =
    listOf(
        CatalogPage("One page") { CityStack("Cities") },
        CatalogPage("Two pages") { CityStack("Cities", "Lisbon") }
    )

/** A stack inside the catalog's own, which takes Back once this one is down to one page. */
@Composable
private fun CityStack(vararg open: String, modifier: Modifier = Modifier) {
    val stack = remember { mutableStateListOf(*open) }
    PageStack(stack, modifier) { city ->
        SettingsPage(city) {
            if (city == "Cities") OpeningLine("Lisbon", "9:41", onOpen = { stack.add("Lisbon") })
        }
    }
}
