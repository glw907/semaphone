package io.github.glw907.semaphone.example

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.StateFlow

internal class ContactsViewModel(private val people: People) : ViewModel() {
    val state: StateFlow<Reading<List<Person>>> = people.all

    fun readAgain() = people.readAgain()
}
