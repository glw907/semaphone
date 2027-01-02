package io.github.glw907.semaphone.dialer

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Binder
import android.os.Bundle
import android.os.IBinder
import android.os.Message
import android.os.Messenger
import android.os.RemoteException

/** The calls process's hold on [PageKeeper]. */
internal class KeeperLink(private val context: Context) {
    private val token = Binder()
    private var connection: Connection? = null

    /** Has LineageOS's page asked for if this process dies. */
    @Synchronized
    fun hold() {
        if (connection != null) return
        connection = Connection().also {
            // The answer comes on a thread of the phone's, because the main one may hang first.
            context.bindService(keeper(), Context.BIND_AUTO_CREATE, Runnable::run, it)
        }
    }

    @Synchronized
    fun letGo() {
        val held = connection ?: return
        connection = null
        held.letGo()
        context.unbindService(held)
    }

    /** Has LineageOS's page asked for now, because this process couldn't start. */
    fun startFailed() {
        context.bindService(
            keeper().setAction(PageKeeper.START_FAILED),
            Context.BIND_AUTO_CREATE,
            Runnable::run,
            object : ServiceConnection {
                override fun onServiceConnected(name: ComponentName, service: IBinder) = Unit

                override fun onServiceDisconnected(name: ComponentName) = Unit

                // The keeper answers with nothing once it has begun to ask.
                override fun onNullBinding(name: ComponentName) = context.unbindService(this)
            }
        )
    }

    /** LineageOS gave up on the keeper, as it does when the lists crash twice, so begin again. */
    @Synchronized
    private fun holdAgain(lost: Connection) {
        if (connection !== lost) return
        letGo()
        hold()
    }

    private fun keeper() = Intent(context, PageKeeper::class.java)

    private inner class Connection : ServiceConnection {
        private var keeper: Messenger? = null
        private var over = false

        // It comes again when the lists' process died and came back.
        @Synchronized
        override fun onServiceConnected(name: ComponentName, service: IBinder) {
            if (over) return
            keeper = Messenger(service)
            tell(
                Message.obtain(null, PageKeeper.HOLD).apply {
                    data = Bundle().apply { putBinder(PageKeeper.TOKEN, token) }
                }
            )
        }

        @Synchronized
        override fun onServiceDisconnected(name: ComponentName) {
            keeper = null
        }

        // It comes on a thread of the phone's, like the rest.
        override fun onBindingDied(name: ComponentName) = holdAgain(this)

        @Synchronized
        fun letGo() {
            over = true
            tell(Message.obtain(null, PageKeeper.LET_GO))
        }

        private fun tell(message: Message) {
            try {
                keeper?.send(message)
            } catch (_: RemoteException) {
                // The keeper died and took the token with it. LineageOS connects us again, or says
                // that it won't.
                keeper = null
            }
        }
    }
}
