package io.github.glw907.semaphone.dialer.state

import kotlinx.coroutines.flow.MutableStateFlow

/**
 * The calls of this process, where the service leaves them for the page. Both are null while the
 * service isn't connected, as in a process that LineageOS started only to bring back an old page.
 */
internal object CurrentCalls {
    val calls = MutableStateFlow<Calls?>(null)

    /** The page calls it each time it comes to the front. */
    var onPageShown: (() -> Unit)? = null
}
