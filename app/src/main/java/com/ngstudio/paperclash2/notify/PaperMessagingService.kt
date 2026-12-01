package com.ngstudio.paperclash2.notify

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.ngstudio.paperclash2.R
import com.ngstudio.paperclash2.analytics.Crash

/**
 * Receives Firebase Cloud Messaging pushes.
 *
 * Notification-only payloads are drawn by the system while the app is in the background; this
 * service runs for data payloads and for any message received in the foreground.
 */
class PaperMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        // The registration token identifies this install for targeted pushes. Send it to your
        // backend here if you message individual devices; topic/broadcast pushes need no token.
        Crash.log("FCM token refreshed")
    }

    override fun onMessageReceived(message: RemoteMessage) {
        val notif = message.notification
        val title = notif?.title ?: message.data["title"] ?: getString(R.string.app_name)
        val body = notif?.body ?: message.data["body"] ?: return
        val channel = notif?.channelId ?: message.data["channel"] ?: Notifications.CHANNEL_GENERAL
        Notifications.show(this, channel, title, body)
    }
}
