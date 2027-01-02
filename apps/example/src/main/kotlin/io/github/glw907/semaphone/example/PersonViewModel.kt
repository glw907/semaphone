package io.github.glw907.semaphone.example

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** @param saving how the last change to [Person.ringsInQuiet] is going. */
internal data class PersonState(val person: Person, val saving: Work = Work.None)

/** The state is [Reading.Done] with null when nobody has this [id], as after a delete elsewhere. */
internal class PersonViewModel(private val id: Int, private val people: People) : ViewModel() {
    private val saving = MutableStateFlow(Work.None)

    val state: StateFlow<Reading<PersonState?>> =
        combine(people.all, saving) { reading, saving ->
            when (reading) {
                Reading.Waiting -> Reading.Waiting

                is Reading.Failed -> reading

                is Reading.Done ->
                    Reading.Done(
                        reading.value.find { it.id == id }?.let { PersonState(it, saving) }
                    )
            }
        }.stateIn(viewModelScope, whileShown, Reading.Waiting)

    fun readAgain() = people.readAgain()

    /** Unlike [answer], this ends ready for another tap, because the choice can change again. */
    fun setRingsInQuiet(rings: Boolean) {
        if (saving.value == Work.Going) return
        saving.value = Work.Going
        viewModelScope.launch {
            saving.value =
                when (people.setRingsInQuiet(id, rings)) {
                    SaveResult.Done -> Work.None
                    SaveResult.Failed -> Work.Failed
                }
        }
    }
}
