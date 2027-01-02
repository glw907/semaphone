package io.github.glw907.semaphone.example

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal class ClearHistoryViewModel(private val id: Int, private val people: People) :
    ViewModel() {
    private val work = MutableStateFlow(Work.None)

    /** [Work.Done] when the page can close. */
    val state: StateFlow<Work> = work.asStateFlow()

    fun clearHistory() {
        if (work.value == Work.Going || work.value == Work.Done) return
        work.value = Work.Going
        viewModelScope.launch {
            work.value =
                when (people.clearHistory(id)) {
                    Saving.Done -> Work.Done
                    Saving.Failed -> Work.Failed
                }
        }
    }
}
