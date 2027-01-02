package io.github.glw907.semaphone.dialer

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Person
import android.content.Context
import android.content.Intent
import android.os.Bundle
import io.github.glw907.semaphone.dialer.state.OneCall
import io.github.glw907.semaphone.dialer.state.talkingIn

/** The notice of a call. It tells Slauncher who the call is with, and leads back to the page. */
internal class CallNotice(private val context: Context) {
    private val notices = context.getSystemService(NotificationManager::class.java)
    private val page = callPage(context)
    private var shown: Words? = null

    /** Shows the call that matters most, or nothing once they have all ended. */
    fun show(calls: List<OneCall>) {
        val call = noticed(calls)?.let { Words(it.id, it.who, it.hidden) } ?: return clear()
        if (call == shown) return
        // The service opens the page, so this never rings or drops down.
        notices.createNotificationChannel(
            NotificationChannel(CHANNEL, "Calls", NotificationManager.IMPORTANCE_LOW)
        )
        notices.notify(ID, build(call))
        shown = call
    }

    fun clear() {
        notices.cancel(ID)
        shown = null
    }

    private fun build(call: Words): Notification {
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
            .addExtras(Bundle().apply { putBoolean(HIDDEN_CALLER, call.hidden) })
            .build()
    }

    /** All that the notice says of a call. It is posted again only when one of these changes. */
    private data class Words(val id: Int, val who: String, val hidden: Boolean)

    companion object {
        /** An extra of the notice, true when the caller withheld their number. */
        const val HIDDEN_CALLER = "io.github.glw907.semaphone.dialer.HIDDEN_CALLER"
        private const val CHANNEL = "calls"
        private const val ID = 1
    }
}

/** What opens the page of the calls from a notice. */
internal fun callPage(context: Context): PendingIntent = PendingIntent.getActivity(
    context,
    0,
    Intent(context, CallActivity::class.java),
    PendingIntent.FLAG_IMMUTABLE
)

/**
 * The call you're on, as the page has it, or else the newest that needs a page. One that Quiet
 * silenced only becomes a missed call, so nothing says that it is there.
 */
internal fun noticed(calls: List<OneCall>): OneCall? =
    talkingIn(calls) ?: calls.lastOrNull(OneCall::needsPage)
