package io.github.glw907.semaphone.example

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

internal class ContactsViewModel(private val people: People) : ViewModel() {
    val state: StateFlow<Reading<List<Person>>> =
        people.all.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            Reading.Waiting
        )

    fun readAgain() = people.readAgain()
}
