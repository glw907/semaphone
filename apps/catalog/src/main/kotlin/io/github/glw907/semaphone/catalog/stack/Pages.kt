package io.github.glw907.semaphone.catalog.stack

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavKey
import io.github.glw907.semaphone.catalog.CatalogPage
import io.github.glw907.semaphone.design.OpeningLine
import io.github.glw907.semaphone.design.SettingsPage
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
                SettingsPage("Cities") {
                    OpeningLine("Lisbon", "9:41", onOpen = { stack.add(City("Lisbon")) })
                }

            is City -> SettingsPage(key.name) {}

            else -> error("No page for $key")
        }
    }
}
