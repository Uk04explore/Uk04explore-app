package com.uk04explore.app.push

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

/** Receives Firebase pushes (only once Firebase is configured). */
class UK04MessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        PushManager.registerToken(applicationContext, token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        val data = message.data
        val title = message.notification?.title ?: data["title"] ?: return
        val body = message.notification?.body ?: data["body"]
        val id = data["notificationId"] ?: message.messageId ?: title
        NotificationHelper.show(applicationContext, id, title, body, data["refType"], data["refId"])
        // Keep the background checker from re-alerting the same item.
        java.time.Instant.now().toString().let { NotificationPrefsBridge.markAlerted(applicationContext, it) }
    }
}

private object NotificationPrefsBridge {
    fun markAlerted(context: android.content.Context, iso: String) {
        com.uk04explore.app.data.local.NotificationPrefs(context).lastAlertedIso = iso
    }
}
