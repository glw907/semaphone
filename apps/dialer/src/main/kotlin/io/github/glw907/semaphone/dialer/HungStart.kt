package io.github.glw907.semaphone.dialer

import java.io.File

/**
 * Remembers, across the end of the process, that the watchdog ended it while it was starting.
 * Telecom isn't told of such a death. LineageOS starts ours again, a second later or more when
 * memory is short, and that start has to give the call away or it would hang the same way.
 *
 * @param mark an empty file that is there only in between.
 */
internal class HungStart(private val mark: File, private val now: () -> Long) {
    fun remember() {
        mark.createNewFile()
    }

    /** Whether it happened within the last minute. It answers once. A later call starts anew. */
    fun recall(): Boolean {
        val recent = mark.exists() && now() - mark.lastModified() in 0..A_MINUTE
        mark.delete()
        return recent
    }

    private companion object {
        const val A_MINUTE = 60_000L
    }
}
