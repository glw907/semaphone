package io.github.glw907.semaphone.catalog

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** What the catalog is drawn in: light or dark, at the normal or the larger size. */
data class Look(val dark: Boolean, val larger: Boolean)

/** Keeps the look picked on the "Look" page for as long as the catalog is open. */
class CatalogViewModel : ViewModel() {
    private val picked = MutableStateFlow<Look?>(null)

    /** It is null until somebody picks one, and then the phone's own look doesn't count. */
    val look: StateFlow<Look?> = picked.asStateFlow()

    fun pick(look: Look) {
        picked.value = look
    }
}
