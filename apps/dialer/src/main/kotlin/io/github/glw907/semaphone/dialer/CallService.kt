package io.github.glw907.semaphone.dialer

import android.content.Intent
import android.os.Handler
import android.os.IBinder
import android.os.Process
import android.telecom.Call
import android.telecom.CallEndpoint
import android.telecom.InCallService
import android.util.Log
import io.github.glw907.semaphone.dialer.state.CurrentCalls
import io.github.glw907.semaphone.dialer.state.OneCall
import io.github.glw907.semaphone.dialer.state.TelecomCalls
import io.github.glw907.semaphone.dialer.state.TelecomSound
import java.io.File

/**
 * Telecom connects here for each call, or run of calls, and lets go about two seconds after the
 * last one. It has a process of its own, so that the lists can't take a call down with them.
 *
 * Nothing is made before [onBind], where [CallStart] catches every failure. What a start can do
 * without waits for the first call, because Telecom does hear of a crash from then on.
 */
open class CallService : InCallService() {
    @Volatile
    private var starting = false
    private var started = false

    // `by lazy` keeps a fault in any of these inside the guarded start, or after it.
    private val hungStart by lazy {
        HungStart(File(noBackupFilesDir, "hung-start"), System::currentTimeMillis)
    }
    private val watchdog by lazy {
        val main = Handler(mainLooper)
        Watchdog(askMain = { main.post(it) }, act = ::endProcess)
    }
    private val keeper by lazy { KeeperLink(applicationContext) }
    private val safety by lazy { CallSafety(watchdog, keeper::hold, keeper::letGo, ::openPage) }
    private val notice by lazy { CallNotice(this) }
    private val sound by lazy { TelecomSound() }
    private val calls by lazy { TelecomCalls(::callsChanged) }

    final override fun onBind(intent: Intent): IBinder? {
        starting = true
        val binder = CallStart(
            lastStartHung = { hungStart.recall() },
            watch = {
                watchdog.watch(true)
                watchdog.start()
            },
            bind = { connect(intent) },
            handOver = { failure ->
                Log.e(TAG, "The start failed, so LineageOS's Phone app has the call", failure)
                keeper.startFailed()
                watchdog.stop()
            }
        ).run()
        starting = false
        started = binder != null
        return binder
    }

    /** Gives Telecom its way in. A debug build can make it fail, or hang. */
    protected open fun connect(intent: Intent): IBinder = checkNotNull(super.onBind(intent))

    override fun onCallAdded(call: Call) {
        CurrentCalls.calls.value = calls
        CurrentCalls.onPageShown = watchdog::pageShown
        calls.add(call)
    }

    override fun onCallRemoved(call: Call) = calls.remove(call)

    // Another app asked for the page of the call, by `TelecomManager.showInCallScreen`.
    override fun onBringToForeground(showDialpad: Boolean) {
        if (calls.all.value.isNotEmpty()) openPage()
    }

    override fun onCallEndpointChanged(callEndpoint: CallEndpoint) {
        sound.endpoint.value = callEndpoint
    }

    override fun onAvailableCallEndpointsChanged(availableEndpoints: List<CallEndpoint>) {
        sound.endpoints.value = availableEndpoints
    }

    override fun onMuteStateChanged(isMuted: Boolean) {
        sound.muted.value = isMuted
    }

    override fun onUnbind(intent: Intent): Boolean {
        // What failed in the start would fail here again.
        if (!started) return false
        CurrentCalls.calls.value = null
        CurrentCalls.onPageShown = null
        watchdog.stop()
        keeper.letGo()
        notice.clear()
        return super.onUnbind(intent)
    }

    /** Opens the page over whatever is there, the lock screen included. */
    protected open fun openPage() {
        startActivity(
            Intent(this, CallActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }

    private fun callsChanged(now: List<OneCall>) {
        safety.changed(now)
        notice.show(now)
    }

    /** Runs on the watchdog's thread. */
    private fun endProcess() {
        try {
            if (starting) hungStart.remember()
        } finally {
            Process.killProcess(Process.myPid())
        }
    }

    internal companion object {
        private const val TAG = "semaphone-calls"
    }
}
