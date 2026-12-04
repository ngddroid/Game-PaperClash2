package com.ngstudio.landrush.paperclash.io3d

import android.app.Application
import com.ngstudio.landrush.paperclash.io3d.ads.AdProvider
import com.ngstudio.landrush.paperclash.io3d.ads.AdService
import com.ngstudio.landrush.paperclash.io3d.analytics.Analytics
import com.ngstudio.landrush.paperclash.io3d.analytics.Crash
import com.ngstudio.landrush.paperclash.io3d.audio.AudioManager
import com.ngstudio.landrush.paperclash.io3d.audio.Haptics
import com.ngstudio.landrush.paperclash.io3d.data.SaveRepository
import com.ngstudio.landrush.paperclash.io3d.notify.LocalReminder
import com.ngstudio.landrush.paperclash.io3d.notify.Notifications

/** App-wide services, created once. */
class PaperClashApp : Application() {
    lateinit var save: SaveRepository
        private set
    lateinit var audio: AudioManager
        private set
    lateinit var haptics: Haptics
        private set
    val ads: AdService get() = AdProvider.service

    override fun onCreate() {
        super.onCreate()
        save = SaveRepository(this)
        audio = AudioManager(this)
        haptics = Haptics(this)
        val s = save.value.settings
        audio.sfxOn = s.sound
        audio.musicOn = s.music
        haptics.enabled = s.vibration
        Thread { audio.load() }.start()

        // Firebase: Analytics + Crashlytics. Collection is on by default; gate on a privacy
        // setting here if one is ever added (Analytics.setEnabled / Crash.setEnabled).
        Analytics.init(this)
        Analytics.appOpen()
        Crash.setKey("version", BuildConfig.VERSION_NAME)

        // Notifications: create channels and arm the daily local reminder. Both no-op until the
        // user grants the POST_NOTIFICATIONS permission (requested from MainActivity on Android 13+).
        Notifications.ensureChannels(this)
        LocalReminder.scheduleDaily(this)
    }
}
