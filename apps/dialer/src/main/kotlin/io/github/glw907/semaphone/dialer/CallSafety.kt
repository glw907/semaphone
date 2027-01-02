package io.github.glw907.semaphone.dialer

import io.github.glw907.semaphone.dialer.state.OneCall
import io.github.glw907.semaphone.dialer.state.Stage

/**
 * Opens the page for each call that needs one. While any does, and while one may be about to come,
 * the watchdog and the keeper stand by. For a call that Quiet silenced, only the watchdog does.
 *
 * @param hold has LineageOS's page asked for if this process dies.
 * @param letGo takes that back.
 * @param inCall asks Telecom whether there is any call, ours to show or not.
 */
internal class CallSafety(
    private val watchdog: Watchdog,
    private val hold: () -> Unit,
    private val letGo: () -> Unit,
    private val openPage: () -> Unit,
    private val inCall: () -> Boolean
) {
    private var known = emptySet<Int>()

    /**
     * Telecom is about to give a call, and what it gives isn't known yet. A hang or a crash from
     * here on would take that call along. [changed] says soon enough whether it needs a page.
     */
    fun callComing() {
        // The keeper comes first, because the watchdog's act is what needs it.
        hold()
        watchdog.watch(true)
    }

    /**
     * The main thread is late between calls. Telecom stays connected for two seconds after the last
     * one, and hands the next to the main thread, which can't say so while it hangs. This runs on
     * the watchdog's thread.
     */
    fun mainIsLate() {
        if (inCall()) callComing()
    }

    fun changed(calls: List<OneCall>) {
        val needing = calls.filter(OneCall::needsPage).map(OneCall::id).toSet()
        val new = needing - known
        known = needing
        if (needing.isEmpty()) {
            letGo()
            // The page of a call that ended first may still be awaited, and the rest need none.
            watchdog.expectNoPage()
        } else {
            hold()
        }
        // A call that Quiet silenced counts too, or the next one could ring with no page.
        if (calls.any { it.stage != Stage.ENDED }) {
            watchdog.watch(true)
        } else {
            watchdog.watchForNextCall()
        }
        if (new.isNotEmpty()) {
            watchdog.expectPage()
            openPage()
        }
    }
}
