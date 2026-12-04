package com.ngstudio.landrush.paperclash.io3d.update

import android.app.PendingIntent
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import com.ngstudio.landrush.paperclash.io3d.R
import com.ngstudio.landrush.paperclash.io3d.analytics.Crash
import com.ngstudio.landrush.paperclash.io3d.notify.Notifications

/**
 * Google Play in-app updates (flexible flow): the download happens in the background while the
 * player keeps playing, then we post a notification inviting them to restart and install.
 *
 * Only works for builds installed from Google Play. Off-store/debug builds simply find no update,
 * which is expected. Create this in the activity, call [register] in onCreate and [check] in
 * onResume, and [unregister] in onDestroy.
 */
class InAppUpdater(private val activity: ComponentActivity) {
    private val manager = AppUpdateManagerFactory.create(activity)
    private var launcher: ActivityResultLauncher<IntentSenderRequest>? = null

    private val listener = InstallStateUpdatedListener { state ->
        if (state.installStatus() == InstallStatus.DOWNLOADED) onDownloaded()
    }

    fun register() {
        launcher = activity.registerForActivityResult(
            ActivityResultContracts.StartIntentSenderForResult(),
        ) { /* result ignored: the next check() reflects the real state */ }
        manager.registerListener(listener)
    }

    fun unregister() {
        manager.unregisterListener(listener)
    }

    /** Check for an available update and start the flexible flow, or resume a finished download. */
    fun check() {
        manager.appUpdateInfo
            .addOnSuccessListener { info ->
                when {
                    info.installStatus() == InstallStatus.DOWNLOADED -> onDownloaded()

                    info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
                        info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE) -> {
                        val l = launcher ?: return@addOnSuccessListener
                        runCatching {
                            manager.startUpdateFlowForResult(
                                info, l, AppUpdateOptions.defaultOptions(AppUpdateType.FLEXIBLE),
                            )
                        }.onFailure { Crash.record(it) }
                    }
                }
            }
            .addOnFailureListener { Crash.record(it) }
    }

    /** Finish installing a downloaded flexible update (restarts the app). */
    fun completeUpdate() {
        manager.completeUpdate()
    }

    private fun onDownloaded() {
        Notifications.ensureChannels(activity)
        if (!Notifications.canPost(activity)) return

        val install = Intent(activity, InstallUpdateReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            activity, 3001, install,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val n = NotificationCompat.Builder(activity, Notifications.CHANNEL_GENERAL)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Update ready")
            .setContentText("A new version downloaded. Tap to restart and install.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()
        NotificationManagerCompat.from(activity).notify(3001, n)
    }
}
