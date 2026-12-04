package com.ngstudio.landrush.paperclash.io3d

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.ngstudio.landrush.paperclash.io3d.game.GameController
import com.ngstudio.landrush.paperclash.io3d.ui.AppState
import com.ngstudio.landrush.paperclash.io3d.ui.PaperClashRoot
import com.ngstudio.landrush.paperclash.io3d.update.InAppUpdater

class MainActivity : ComponentActivity() {
    private lateinit var controller: GameController
    private lateinit var state: AppState
    private lateinit var updater: InAppUpdater

    private val requestNotifications =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { /* best effort */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
        )
        val app = application as PaperClashApp
        controller = GameController(applicationContext, app.audio, app.haptics)
        state = AppState(app, controller)
        state.applySettings()

        updater = InAppUpdater(this).also { it.register() }
        requestNotificationPermissionIfNeeded()

        setContent { PaperClashRoot(state) }
    }

    /** Trigger an in-app update check on demand (used by the debug developer panel). */
    fun checkForUpdates() {
        updater.check()
    }

    /** Ask for POST_NOTIFICATIONS once on Android 13+; older versions need no runtime grant. */
    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
            android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            requestNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    /** Full-screen while playing; system bars come back with a swipe. */
    fun setGameImmersive(on: Boolean) {
        val c = WindowCompat.getInsetsController(window, window.decorView)
        if (on) {
            c.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            c.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            c.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    override fun onResume() {
        super.onResume()
        controller.surface?.onResume()
        (application as PaperClashApp).audio.onResume()
        updater.check()
    }

    override fun onDestroy() {
        updater.unregister()
        super.onDestroy()
    }

    override fun onPause() {
        controller.surface?.onPause()
        val app = application as PaperClashApp
        app.audio.onPause()
        app.save.flush()
        super.onPause()
    }
}
