package io.github.glw907.semaphone.example

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

/** While a page is shown and five seconds longer, so that a new activity needn't start over. */
internal val whileShown = SharingStarted.WhileSubscribed(5_000)

internal class ContactsViewModel(private val people: People) : ViewModel() {
    val state: StateFlow<Reading<List<Person>>> =
        people.all.stateIn(viewModelScope, whileShown, Reading.Waiting)

    fun readAgain() = people.readAgain()
}
