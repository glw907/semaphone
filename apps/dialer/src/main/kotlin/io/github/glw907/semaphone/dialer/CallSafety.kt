package io.github.glw907.semaphone.dialer

import io.github.glw907.semaphone.dialer.state.OneCall

/**
 * Opens the page for each call that needs one. While any does, the watchdog and the keeper stand by.
 *
 * @param hold has LineageOS's page asked for if this process dies.
 * @param letGo takes that back.
 */
internal class CallSafety(
    private val watchdog: Watchdog,
    private val hold: () -> Unit,
    private val letGo: () -> Unit,
    private val openPage: () -> Unit
) {
    private var known = emptySet<Int>()

    fun changed(calls: List<OneCall>) {
        val needing = calls.filter(OneCall::needsPage).map(OneCall::id).toSet()
        val new = needing - known
        known = needing
        // The keeper comes first, because the watchdog's act is what needs it.
        if (needing.isEmpty()) letGo() else hold()
        watchdog.watch(needing.isNotEmpty())
        if (new.isNotEmpty()) {
            watchdog.expectPage()
            openPage()
        }
    }
}
