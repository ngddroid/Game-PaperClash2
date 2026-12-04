package com.ngstudio.landrush.paperclash.io3d.notify

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Re-arms the daily local reminder after a device reboot (alarms do not survive a reboot). */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            LocalReminder.scheduleDaily(context)
        }
    }
}
