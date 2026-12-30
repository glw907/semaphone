package com.semaphone.home

import android.app.Notification
import android.provider.Telephony
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.telecom.TelecomManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Publishes which of the phone and text apps has something missed. */
class MissedListener : NotificationListenerService() {
  override fun onListenerConnected() = refresh()

  override fun onNotificationPosted(sbn: StatusBarNotification) = refresh()

  override fun onNotificationRemoved(sbn: StatusBarNotification) = refresh()

  override fun onListenerDisconnected() {
    state.value = emptySet()
  }

  private fun refresh() {
    val dialer = getSystemService(TelecomManager::class.java).defaultDialerPackage
    val texts = Telephony.Sms.getDefaultSmsPackage(this)
    state.value =
      activeNotifications.orEmpty().mapNotNullTo(mutableSetOf()) {
        when {
          it.notification.category == Notification.CATEGORY_MISSED_CALL -> dialer
          it.packageName == texts && it.isClearable -> texts
          else -> null
        }
      }
  }

  companion object {
    private val state = MutableStateFlow(emptySet<String>())
    val missed: StateFlow<Set<String>> = state
  }
}
