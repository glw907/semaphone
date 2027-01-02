package io.github.glw907.semaphone.catalog

import androidx.compose.runtime.Composable

/**
 * One page of the catalog, which shows a part in several of its states.
 *
 * @param name what the page is called in its group. No two pages of a group share one.
 * @param content draws the whole page. Every name and number in it is made up.
 */
class CatalogPage(val name: String, val content: @Composable () -> Unit)
