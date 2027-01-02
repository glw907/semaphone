package io.github.glw907.semaphone.report

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** What the page shows. [outcome] is that of the last report, until the words change. */
data class ReportState(
    val typed: String = "",
    val sending: Boolean = false,
    val outcome: Outcome? = null
)

/**
 * The page's words and what became of them. Android may end the app while it is out of sight, so
 * the words are kept in [saved] too.
 */
class ReportViewModel(
    private val saved: SavedStateHandle,
    private val phone: Phone,
    private val gitHub: GitHub,
    private val background: CoroutineDispatcher
) : ViewModel() {
    // Not a flow. A line being typed on has to hold each letter at once, or the cursor jumps.
    var state by mutableStateOf(ReportState(saved[TYPED] ?: ""))
        private set

    fun type(words: String) {
        if (words != state.typed) show(ReportState(words, state.sending))
    }

    fun send() {
        if (state.sending) return
        val words = state.typed
        if (words.isBlank()) {
            show(state.copy(outcome = Outcome.NothingTyped))
            return
        }
        show(ReportState(words, sending = true))
        viewModelScope.launch {
            val outcome = withContext(background) { send(words, phone, gitHub) }
            // Words typed while it was sending are a new report.
            val done = outcome == Outcome.Sent && state.typed == words
            show(ReportState(if (done) "" else state.typed, outcome = outcome))
        }
    }

    private fun show(next: ReportState) {
        state = next
        saved[TYPED] = next.typed
    }

    internal companion object {
        /** The name the words are saved under. */
        const val TYPED = "typed"
    }
}
