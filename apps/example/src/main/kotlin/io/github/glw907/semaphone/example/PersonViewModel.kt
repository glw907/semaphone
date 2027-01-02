package io.github.glw907.semaphone.example

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** @param saving how the last change to [Person.ringsInQuiet] is going. */
internal data class PersonState(val person: Person, val saving: Work = Work.None)

internal class PersonViewModel(private val id: Int, private val people: People) : ViewModel() {
    private val saving = MutableStateFlow(Work.None)

    val state: StateFlow<Reading<PersonState>> =
        combine(people.all, saving) { reading, saving ->
            when (reading) {
                Reading.Waiting -> Reading.Waiting

                is Reading.Failed -> reading

                // Once the person is deleted there is nothing new to show, and the page is closing.
                is Reading.Done ->
                    reading.value.find { it.id == id }?.let {
                        Reading.Done(PersonState(it, saving))
                    }
            }
        }.filterNotNull()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Reading.Waiting)

    fun readAgain() = people.readAgain()

    fun setRingsInQuiet(rings: Boolean) {
        if (saving.value == Work.Going) return
        saving.value = Work.Going
        viewModelScope.launch {
            saving.value =
                when (people.setRingsInQuiet(id, rings)) {
                    Saving.Done -> Work.None
                    Saving.Failed -> Work.Failed
                }
        }
    }
}
