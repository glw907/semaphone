package io.github.glw907.semaphone.dialer

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Person
import android.content.Context
import android.content.Intent
import io.github.glw907.semaphone.dialer.state.OneCall
import io.github.glw907.semaphone.dialer.state.Stage

/** The notice of a call. It tells Slauncher who the call is with, and leads back to the page. */
internal class CallNotice(private val context: Context) {
    private val notices = context.getSystemService(NotificationManager::class.java)

    /** Shows the call that matters most, or nothing once they have all ended. */
    fun show(calls: List<OneCall>) {
        val call = noticed(calls) ?: return clear()
        // The service opens the page, so this never rings or drops down.
        notices.createNotificationChannel(
            NotificationChannel(CHANNEL, "Calls", NotificationManager.IMPORTANCE_LOW)
        )
        notices.notify(ID, build(call))
    }

    fun clear() = notices.cancel(ID)

    private fun build(call: OneCall): Notification {
        val page = PendingIntent.getActivity(
            context,
            0,
            Intent(context, CallActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )
        val end = PendingIntent.getBroadcast(
            context,
            0,
            Intent(context, EndCallReceiver::class.java).putExtra(EndCallReceiver.CALL, call.id),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val person = Person.Builder().setName(call.who).build()
        return Notification.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_call)
            .setStyle(Notification.CallStyle.forOngoingCall(person, end))
            .setContentIntent(page)
            // LineageOS refuses this style without one. At a low importance it never opens.
            .setFullScreenIntent(page, true)
            .setOngoing(true)
            .build()
    }

    private companion object {
        const val CHANNEL = "calls"
        const val ID = 1
    }
}

/** The call a person is talking in, or else the newest that hasn't ended. */
internal fun noticed(calls: List<OneCall>): OneCall? =
    calls.find { it.stage == Stage.LIVE } ?: calls.lastOrNull { it.stage != Stage.ENDED }
