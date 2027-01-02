package io.github.glw907.semaphone.dialer.state

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * The calls of this process, where the service leaves them for the page. There are none while the
 * service isn't connected, as in a process that LineageOS started only to bring back an old page.
 */
internal object CurrentCalls {
    private val current = MutableStateFlow<Calls?>(null)
    private var onPageShown = {}

    /** The page closes when this turns null, or has nothing to show. */
    val calls: StateFlow<Calls?> = current

    fun connect(calls: Calls, onPageShown: () -> Unit) {
        this.onPageShown = onPageShown
        current.value = calls
    }

    /** Telecom has let the service go. The page of a call that failed stays until it is read. */
    fun release() {
        onPageShown = {}
        current.value = current.value?.takeIf { shown(it.all.value) is Shown.Failed }
    }

    /** The page calls it each time it comes to the front. */
    fun pageShown() = onPageShown()
}
