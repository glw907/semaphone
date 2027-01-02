package io.github.glw907.semaphone.dialer

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.os.IBinder
import android.telecom.Call

/** [CallService] as a debug build has it, which breaks when [FaultReceiver] was told to. */
class FaultyCallService : CallService() {
    private val faults by lazy { Faults(this) }

    override fun connect(intent: Intent): IBinder {
        check(!faults.take(FaultReceiver.FAIL_START)) { "Told to fail" }
        if (faults.take(FaultReceiver.HANG_BIND)) hang()
        return super.connect(intent)
    }

    override fun onCallAdded(call: Call) {
        if (faults.take(FaultReceiver.HANG_ADDED)) hang()
        super.onCallAdded(call)
    }

    override fun openPage() {
        if (faults.isArmed(FaultReceiver.BY_NOTICE)) openByNotice() else super.openPage()
    }

    /** The other way to open a page on a locked phone, for the sitting to compare. */
    private fun openByNotice() {
        val notices = getSystemService(NotificationManager::class.java)
        notices.createNotificationChannel(
            NotificationChannel("proof", "Proof", NotificationManager.IMPORTANCE_HIGH)
        )
        val page = PendingIntent.getActivity(
            this,
            0,
            Intent(this, CallActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )
        notices.notify(
            2,
            Notification.Builder(this, "proof")
                .setSmallIcon(R.drawable.ic_call)
                .setContentTitle("Proof")
                .setCategory(Notification.CATEGORY_CALL)
                .setFullScreenIntent(page, true)
                .setTimeoutAfter(10_000)
                .build()
        )
    }
}
