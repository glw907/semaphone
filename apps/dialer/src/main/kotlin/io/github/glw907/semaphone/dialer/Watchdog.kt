package io.github.glw907.semaphone.dialer

import kotlin.concurrent.thread

/**
 * Acts when the main thread stops answering for 3 seconds, or when a page that is expected hasn't
 * shown after 4. Telecom replaces a Phone app that dies and never one that hangs, so acting means
 * ending the process (record 0014).
 *
 * It counts its own ticks and reads no clock. A process that was frozen, or a phone that slept,
 * wakes with no time gone by, and isn't ended for it.
 *
 * @param askMain runs its argument on the main thread, soon.
 * @param act ends the process. It runs on this thread, because the main one may be stuck.
 */
internal class Watchdog(private val askMain: (() -> Unit) -> Unit, private val act: () -> Unit) {
    private var watching = false
    private var unanswered = 0
    private var ticksWithNoPage: Int? = null
    private var stopped = false

    /** Starts the thread that calls [tick]. */
    fun start() {
        thread(name = "watchdog", isDaemon = true) {
            while (!isStopped()) {
                Thread.sleep(TICK)
                tick()
            }
        }
    }

    @Synchronized
    fun stop() {
        stopped = true
        watching = false
    }

    /** Says whether anything would be lost if the main thread hung now. */
    @Synchronized
    fun watch(on: Boolean) {
        if (on == watching) return
        watching = on
        unanswered = 0
        ticksWithNoPage = null
    }

    /** Gives a page 4 seconds to show. Each new call starts them again. */
    @Synchronized
    fun expectPage() {
        ticksWithNoPage = 0
    }

    @Synchronized
    fun pageShown() {
        ticksWithNoPage = null
    }

    /** One quarter of a second has gone by. */
    fun tick() {
        if (isOverdue()) act()
    }

    @Synchronized
    private fun isOverdue(): Boolean {
        if (!watching) return false
        unanswered++
        ticksWithNoPage = ticksWithNoPage?.plus(1)
        // The tick that finds the limit passed is the one after the last that was within it.
        if (unanswered > STALL_TICKS || (ticksWithNoPage ?: 0) > PAGE_TICKS) return true
        askMain(::answered)
        return false
    }

    @Synchronized
    private fun answered() {
        unanswered = 0
    }

    @Synchronized
    private fun isStopped() = stopped

    companion object {
        const val TICK = 250L
        const val STALL_TICKS = 12
        const val PAGE_TICKS = 16
    }
}
