package io.github.glw907.semaphone.dialer

import android.os.IBinder

/**
 * The start of the calls process, in which nothing may throw. Telecom hears of a death only once it
 * has connected, so a crash here would leave the phone ringing with no page while LineageOS starts
 * ours again and again. Null from `onBind` has Telecom connect LineageOS's Phone app at once.
 *
 * @param lastStartHung whether the process before this one was ended while it started.
 * @param watch starts the watchdog.
 * @param bind gives Telecom its way in.
 * @param handOver has LineageOS's page asked for, and is told what failed.
 */
internal class CallStart(
    private val lastStartHung: () -> Boolean,
    private val watch: () -> Unit,
    private val bind: () -> IBinder,
    private val handOver: (Throwable) -> Unit
) {
    // Everything is caught, by the spec's word, because the answer to every failure is the same:
    // the call goes to LineageOS's app. An Error counts too, such as a class that won't load.
    fun run(): IBinder? = try {
        check(!lastStartHung()) { "The last start hung" }
        watch()
        bind()
    } catch (failure: Throwable) {
        try {
            handOver(failure)
        } catch (_: Throwable) {
            // Telecom still takes null for its answer, and that alone hands the call over.
        }
        null
    }
}
