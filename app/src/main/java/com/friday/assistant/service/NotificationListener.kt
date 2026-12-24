package com.friday.assistant.service

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

/**
 * NotificationListener — reads authorized notifications (WhatsApp, IMO,
 * Telegram, SMS, etc.) so FRIDAY can tell the user about new messages and
 * reply through supported notification actions. FRIDAY never auto-sends to
 * an unconfirmed recipient.
 */
class NotificationListener : NotificationListenerService() {

    // Keep a small in-memory ring buffer of recent notifications for FRIDAY.
    companion object {
        @Volatile var lastNotifText: String = ""
        @Volatile var lastApp: String = ""
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val pkg = sbn.packageName ?: return
        val extras = sbn.notification.extras
        val title = extras.getCharSequence("android.title")?.toString() ?: ""
        val text = extras.getCharSequence("android.text")?.toString() ?: ""
        lastApp = pkg
        lastNotifText = "$title | $text"
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {}

    override fun onListenerConnected() {}
}
