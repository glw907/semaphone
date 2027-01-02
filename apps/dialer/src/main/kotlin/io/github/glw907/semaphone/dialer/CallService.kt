package io.github.glw907.semaphone.dialer

import android.content.Intent
import android.os.Handler
import android.os.IBinder
import android.os.Process
import android.telecom.Call
import android.telecom.CallEndpoint
import android.telecom.InCallService
import android.telecom.TelecomManager
import android.util.Log
import io.github.glw907.semaphone.dialer.state.CurrentCalls
import io.github.glw907.semaphone.dialer.state.OneCall
import io.github.glw907.semaphone.dialer.state.Shown
import io.github.glw907.semaphone.dialer.state.TelecomCalls
import io.github.glw907.semaphone.dialer.state.shown
import java.io.File

/**
 * Telecom connects here for each call, or run of calls, and lets go about two seconds after the
 * last one. It has a process of its own, so that the lists can't take a call down with them.
 *
 * Nothing is made before [onBind], where [guardedStart] catches every failure. What a start can do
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
        Watchdog(
            askMain = { main.post(it) },
            mainIsLate = { safety.mainIsLate() },
            act = ::endProcess
        )
    }
    private val keeper by lazy { KeeperLink(applicationContext) }
    private val safety: CallSafety by lazy {
        CallSafety(watchdog, keeper::hold, keeper::letGo, ::openPage, ::inCall)
    }
    private val notice by lazy { CallNotice(this) }
    private val calls by lazy { TelecomCalls(this, ::callsChanged) }

    final override fun onBind(intent: Intent): IBinder? {
        starting = true
        val binder = guardedStart(
            lastStartHung = { hungStart.recall() },
            watch = {
                safety.callComing()
                watchdog.start()
            },
            bind = { connect(intent) },
            handOver = { failure ->
                Log.e(TAG, "The start failed, so LineageOS's Phone app has the call", failure)
                keeper.startFailed()
                watchdog.stop()
                // There will be no call here, and `onUnbind` takes nothing back after this.
                keeper.letGo()
            }
        )
        starting = false
        started = binder != null
        return binder
    }

    /** Gives Telecom its way in. A debug build can make it fail, or hang. */
    protected open fun connect(intent: Intent): IBinder = checkNotNull(super.onBind(intent))

    override fun onCallAdded(call: Call) {
        safety.callComing()
        calls.add(call)
        // The page looks only after this, so it never finds the calls without this one.
        CurrentCalls.connect(calls.calls, watchdog::pageShown)
    }

    override fun onCallRemoved(call: Call) = calls.remove(call)

    // Another app asked for the page of the call, by `TelecomManager.showInCallScreen`.
    override fun onBringToForeground(showDialpad: Boolean) {
        if (shown(calls.calls.all.value) != Shown.Nothing) openPage()
    }

    override fun onCallEndpointChanged(callEndpoint: CallEndpoint) {
        calls.sound.chosen(callEndpoint)
    }

    override fun onAvailableCallEndpointsChanged(availableEndpoints: List<CallEndpoint>) {
        calls.sound.available(availableEndpoints)
    }

    override fun onMuteStateChanged(isMuted: Boolean) {
        calls.sound.muted(isMuted)
    }

    override fun onUnbind(intent: Intent): Boolean {
        // What failed in the start would fail here again.
        if (!started) return false
        calls.release()
        CurrentCalls.release()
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

    /** Runs on the watchdog's thread, where a failure would end the process. */
    private fun inCall() = try {
        getSystemService(TelecomManager::class.java).isInCall
    } catch (_: SecurityException) {
        // We just lost the phone role, and with it the next call.
        false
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
        const val TAG = "semaphone-calls"
    }
}
