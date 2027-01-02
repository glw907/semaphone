package io.github.glw907.semaphone.example

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class DeletePersonViewModel(private val id: Int, private val people: People) :
    ViewModel() {
    private val work = MutableStateFlow(Work.None)

    /** [Work.Done] when the page can close. */
    val state: StateFlow<Work> = work.asStateFlow()

    fun delete() = work.answer(viewModelScope) { people.delete(id) }
}
