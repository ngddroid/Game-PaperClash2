package com.ngstudio.landrush.paperclash.io3d.notify

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.util.Calendar

/**
 * A local, offline daily reminder scheduled with [AlarmManager]. Inexact on purpose, so it needs
 * no exact-alarm permission; the OS batches it near the chosen hour.
 */
object LocalReminder {
    private const val REQUEST = 1001
    const val EXTRA_TITLE = "title"
    const val EXTRA_BODY = "body"

    private const val DEFAULT_TITLE = "Your planes miss you ✈️"
    private const val DEFAULT_BODY = "Come back and conquer a new shape today!"

    /** Schedule (or reschedule) a daily reminder at [hourOfDay] local time. */
    fun scheduleDaily(context: Context, hourOfDay: Int = 19) {
        val am = context.getSystemService(AlarmManager::class.java) ?: return
        am.setInexactRepeating(
            AlarmManager.RTC,
            nextTimeAt(hourOfDay),
            AlarmManager.INTERVAL_DAY,
            pendingIntent(context),
        )
    }

    fun cancel(context: Context) {
        val am = context.getSystemService(AlarmManager::class.java) ?: return
        am.cancel(pendingIntent(context))
    }

    private fun pendingIntent(context: Context): PendingIntent {
        val i = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_TITLE, DEFAULT_TITLE)
            putExtra(EXTRA_BODY, DEFAULT_BODY)
        }
        return PendingIntent.getBroadcast(
            context, REQUEST, i,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun nextTimeAt(hour: Int): Long {
        val now = Calendar.getInstance()
        val at = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (!at.after(now)) at.add(Calendar.DAY_OF_MONTH, 1)
        return at.timeInMillis
    }
}
