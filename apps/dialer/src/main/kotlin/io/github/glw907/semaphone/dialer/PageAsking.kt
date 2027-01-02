package io.github.glw907.semaphone.dialer

import android.os.IBinder
import android.os.RemoteException

/**
 * Has LineageOS's Phone app open its page after the calls process dies. That app opens one by
 * itself for a ringing call, and posts only a quiet notice for one already answered. It does
 * nothing once its page shows, so asking again is safe. All of it runs on one thread.
 *
 * @param later runs its second argument after that many milliseconds, on the same thread.
 * @param ask asks once.
 * @param onDeath runs first when the calls process dies.
 */
internal class PageAsking(
    private val later: (Long, () -> Unit) -> Unit,
    private val ask: () -> Unit,
    private val onDeath: () -> Unit
) {
    private var token: IBinder? = null
    private var death: IBinder.DeathRecipient? = null
    private var asksLeft = 0

    /** There is a call, in the process that [token] dies with. */
    fun hold(token: IBinder) {
        letGo()
        // The phone tells of a death on a thread of its choosing.
        val recipient = IBinder.DeathRecipient { later(0) { died(token) } }
        this.token = token
        death = recipient
        try {
            token.linkToDeath(recipient, 0)
        } catch (_: RemoteException) {
            // The process was dead before its token arrived.
            died(token)
        }
    }

    /** The last call has ended, so the process may die with nobody asking. */
    fun letGo() {
        death?.let { token?.unlinkToDeath(it, 0) }
        token = null
        death = null
    }

    /** The calls process couldn't start, and has given its call away. */
    fun startFailed() = askForAWhile()

    private fun died(dead: IBinder) {
        // A death can be on its way when the token is taken back.
        if (dead !== token) return
        token = null
        death = null
        onDeath()
        askForAWhile()
    }

    private fun askForAWhile() {
        val asking = asksLeft > 0
        asksLeft = ASKS
        if (!asking) later(BETWEEN_ASKS, ::askAgain)
    }

    private fun askAgain() {
        ask()
        asksLeft--
        if (asksLeft > 0) later(BETWEEN_ASKS, ::askAgain)
    }

    companion object {
        const val BETWEEN_ASKS = 500L

        /** Five seconds of them. LineageOS may freeze the keeper after 10. */
        const val ASKS = 10
    }
}
