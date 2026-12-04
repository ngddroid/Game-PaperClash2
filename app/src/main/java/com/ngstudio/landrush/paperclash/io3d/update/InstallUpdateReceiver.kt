package com.ngstudio.landrush.paperclash.io3d.update

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.google.android.play.core.appupdate.AppUpdateManagerFactory

/** Tapping the "update ready" notification lands here and installs the downloaded update. */
class InstallUpdateReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        AppUpdateManagerFactory.create(context.applicationContext).completeUpdate()
    }
}
