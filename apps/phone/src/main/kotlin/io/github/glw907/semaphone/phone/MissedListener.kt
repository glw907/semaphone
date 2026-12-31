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
 * An app whose notification dots are turned off in Android is marked too, because Semaphone has no
 * page that would turn them on again.
 *
 * Android calls all of these on the main thread.
 */
class MissedListener : NotificationListenerService() {
    private val marks = MarksByKey()

    /** Notifications that came while nothing was listening are only found by reading them again. */
    override fun onListenerConnected() {
        marks.clear()
        current().forEach(::read)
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

    private fun current(): List<StatusBarNotification> = try {
        activeNotifications.orEmpty().toList()
    } catch (_: SecurityException) {
        // Android refuses this way when the permission was taken back while it was connecting.
        emptyList()
    }

    private fun read(posted: StatusBarNotification) {
        val notice =
            Notice(
                posted.packageName,
                posted.notification.channelId,
                posted.notification.category
            )
        val marked =
            markedPackage(
                notice,
                callApp = { getSystemService(TelecomManager::class.java).defaultDialerPackage },
                textApp = { Telephony.Sms.getDefaultSmsPackage(this) }
            )
        marks.post(posted.key, marked)
    }

    private fun send() {
        markedPackages.value = marks.packages
    }
}
