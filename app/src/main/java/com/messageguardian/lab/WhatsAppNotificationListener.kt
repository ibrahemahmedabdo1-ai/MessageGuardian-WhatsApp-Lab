package com.messageguardian.lab

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.app.Notification

class WhatsAppNotificationListener : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (!isWhatsApp(sbn.packageName)) return

        val extras = sbn.notification.extras
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()
            ?: extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        val lines = extras.getCharSequenceArray(Notification.EXTRA_TEXT_LINES)
            ?.joinToString("\n") { it.toString() }
            .orEmpty()
        val body = if (lines.isNotBlank()) lines else text

        EventStore.add(
            applicationContext,
            LogEvent(
                time = sbn.postTime,
                app = sbn.packageName,
                title = title,
                body = body,
                kind = "إشعار وصل"
            )
        )
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        if (!isWhatsApp(sbn.packageName)) return

        // This only means Android removed/dismissed the notification.
        // It does NOT prove that a WhatsApp message was deleted.
        EventStore.add(
            applicationContext,
            LogEvent(
                time = System.currentTimeMillis(),
                app = sbn.packageName,
                title = sbn.notification.extras
                    .getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty(),
                body = "",
                kind = "إشعار أُزيل من شريط الإشعارات (ليس دليل حذف رسالة)"
            )
        )
    }

    private fun isWhatsApp(pkg: String): Boolean =
        pkg == "com.whatsapp" || pkg == "com.whatsapp.w4b"
}
