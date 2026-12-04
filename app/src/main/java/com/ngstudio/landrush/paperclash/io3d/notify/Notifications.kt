package com.ngstudio.landrush.paperclash.io3d.notify

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.ngstudio.landrush.paperclash.io3d.MainActivity
import com.ngstudio.landrush.paperclash.io3d.R

/** Notification channels and a helper to post one. Used by push (FCM) and local reminders. */
object Notifications {
    const val CHANNEL_GENERAL = "general"
    const val CHANNEL_REMINDERS = "reminders"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_GENERAL, "News & updates", NotificationManager.IMPORTANCE_HIGH)
                .apply { description = "Announcements and messages from the game." },
        )
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_REMINDERS, "Play reminders", NotificationManager.IMPORTANCE_DEFAULT)
                .apply { description = "A daily nudge to come back and conquer a shape." },
        )
    }

    /** Whether we are currently allowed to post notifications. */
    fun canPost(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        }
        return NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    fun show(context: Context, channel: String, title: String, body: String, id: Int = channel.hashCode()) {
        ensureChannels(context)
        if (!canPost(context)) return

        val launch = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            context, id, launch,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val n = NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()

        NotificationManagerCompat.from(context).notify(id, n)
    }
}
