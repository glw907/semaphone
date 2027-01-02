package io.github.glw907.semaphone.dialer

import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.thread
import kotlin.concurrent.withLock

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
    private val lock = ReentrantLock()
    private val changed = lock.newCondition()
    private var watching = false
    private var unanswered = 0
    private var ticksWithNoPage: Int? = null
    private var stopped = false

    /** Starts the thread that calls [tick]. It sleeps while there is nothing to watch. */
    fun start() {
        thread(name = "watchdog", isDaemon = true) {
            while (waitForWork()) {
                Thread.sleep(TICK)
                tick()
            }
        }
    }

    fun stop() = lock.withLock {
        stopped = true
        watching = false
        changed.signalAll()
    }

    /** Says whether anything would be lost if the main thread hung now. */
    fun watch(on: Boolean) = lock.withLock {
        if (on != watching) {
            watching = on
            unanswered = 0
            ticksWithNoPage = null
            changed.signalAll()
        }
    }

    /** Gives a page 4 seconds to show. Each new call starts them again. */
    fun expectPage() = lock.withLock {
        ticksWithNoPage = 0
    }

    fun pageShown() = lock.withLock {
        ticksWithNoPage = null
    }

    /** One quarter of a second has gone by. */
    fun tick() {
        if (isOverdue()) act()
    }

    private fun isOverdue(): Boolean = lock.withLock {
        if (!watching) return false
        unanswered++
        ticksWithNoPage = ticksWithNoPage?.plus(1)
        // The tick that finds the limit passed is the one after the last that was within it.
        if (unanswered > STALL_TICKS || (ticksWithNoPage ?: 0) > PAGE_TICKS) return true
        askMain(::answered)
        false
    }

    private fun answered() = lock.withLock {
        unanswered = 0
    }

    /** Returns once there is something to watch, or false once [stop] has come. */
    private fun waitForWork(): Boolean = lock.withLock {
        while (!watching && !stopped) changed.await()
        !stopped
    }

    companion object {
        const val TICK = 250L
        const val STALL_TICKS = 12
        const val PAGE_TICKS = 16
    }
}
