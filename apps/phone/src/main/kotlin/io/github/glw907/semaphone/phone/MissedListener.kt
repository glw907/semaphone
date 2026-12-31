package io.github.glw907.semaphone.phone

import android.provider.Telephony
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.telecom.TelecomManager

/**
 * Watches notifications for missed calls and texts, and tells [PhoneMissedMarks]. It keeps which
 * app each one marks and nothing of what it says. A mark goes when its last notification does:
 * once the call or text is seen in its app, or the notification is swiped away.
 *
 * A group's summary counts like any other notification. Android shows one alone when the
 * notifications under it are gone, so the mark and the notification shade still agree.
 *
 * Android calls all of these on the main thread.
 */
class MissedListener : NotificationListenerService() {
    /** The package each notification marks, by the notification's key. */
    private val marks = mutableMapOf<String, String>()

    /** Notifications that came while nothing was listening are only found by reading them again. */
    override fun onListenerConnected() {
        marks.clear()
        activeNotifications.orEmpty().forEach(::read)
        send()
    }

    override fun onNotificationPosted(notification: StatusBarNotification) {
        read(notification)
        send()
    }

    override fun onNotificationRemoved(notification: StatusBarNotification) {
        marks.remove(notification.key)
        send()
    }

    override fun onListenerDisconnected() {
        marks.clear()
        send()
    }

    private fun read(posted: StatusBarNotification) {
        val notice =
            Notice(
                posted.packageName,
                posted.notification.channelId,
                posted.notification.category
            )
        val callApp = getSystemService(TelecomManager::class.java).defaultDialerPackage
        val marked = markedPackage(notice, callApp, Telephony.Sms.getDefaultSmsPackage(this))
        // An app can post again under the same key, so a notification can also lose its mark.
        if (marked == null) marks.remove(posted.key) else marks[posted.key] = marked
    }

    private fun send() {
        markedPackages.value = marks.values.toSet()
    }
}
