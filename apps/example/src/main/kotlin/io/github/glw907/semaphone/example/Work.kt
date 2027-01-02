package io.github.glw907.semaphone.example

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

/** How far a save that a tap asked for has got, for the page to show. */
internal enum class Work { None, Going, Failed, Done }

/** Runs [save] once for a question, which closes when it works. A second tap does nothing. */
internal fun MutableStateFlow<Work>.answer(scope: CoroutineScope, save: suspend () -> SaveResult) {
    if (value == Work.Going || value == Work.Done) return
    value = Work.Going
    scope.launch {
        value =
            when (save()) {
                SaveResult.Done -> Work.Done
                SaveResult.Failed -> Work.Failed
            }
    }
}
