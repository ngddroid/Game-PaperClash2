package com.ngstudio.landrush.paperclash.io3d.notify

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.ngstudio.landrush.paperclash.io3d.R

/** Fired by [LocalReminder]'s alarm; posts the daily reminder notification. */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(LocalReminder.EXTRA_TITLE) ?: context.getString(R.string.app_name)
        val body = intent.getStringExtra(LocalReminder.EXTRA_BODY) ?: return
        Notifications.show(context, Notifications.CHANNEL_REMINDERS, title, body, id = 2001)
    }
}
