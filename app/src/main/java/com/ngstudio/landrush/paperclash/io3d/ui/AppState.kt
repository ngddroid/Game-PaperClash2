package com.ngstudio.landrush.paperclash.io3d.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.ngstudio.landrush.paperclash.io3d.BuildConfig
import com.ngstudio.landrush.paperclash.io3d.PaperClashApp
import com.ngstudio.landrush.paperclash.io3d.data.Progress
import com.ngstudio.landrush.paperclash.io3d.data.SaveData
import com.ngstudio.landrush.paperclash.io3d.engine.game.Boosters
import com.ngstudio.landrush.paperclash.io3d.game.GameController
import com.ngstudio.landrush.paperclash.io3d.game.PlayerLook
import com.ngstudio.landrush.paperclash.io3d.game.SceneSettings

sealed interface Screen {
    data object Splash : Screen
    data object Onboarding : Screen
    data object Main : Screen
    /**
     * A level, or with [journey] >= 0 a Shape Journey round on that shape: its [round] number and
     * how much of the shape was already conquered ([from] %).
     */
    data class Game(
        val level: Int,
        val boosters: Boosters,
        val nonce: Long = System.nanoTime(),
        val journey: Int = -1,
        val round: Int = 0,
        val from: Float = 0f,
    ) : Screen
    data object Settings : Screen
    data class Legal(val page: String) : Screen
    data object Profile : Screen
    data object HowToPlay : Screen
}

/** Dock order follows the game's priorities: Shapes, Levels, Home, Shop, Quests. */
enum class Tab { SHAPES, LEVELS, HOME, SHOP, QUESTS }

/** Navigation and transient UI state (single activity, survives configuration changes). */
class AppState(val app: PaperClashApp, val controller: GameController) {
    var screen by mutableStateOf<Screen>(Screen.Splash)
        private set
    var tab by mutableStateOf(Tab.HOME)
    private val stack = ArrayList<Screen>()

    var levelSheet by mutableStateOf<Int?>(null)
    var unlockFor by mutableStateOf<Int?>(null)
    /** Journey shape whose "locked" dialog is open. */
    var unlockShape by mutableStateOf<Int?>(null)
    var dailyOpen by mutableStateOf(false)
    var spinOpen by mutableStateOf(false)
    var exitAsk by mutableStateOf(false)
    var toast by mutableStateOf<String?>(null)
    var celebrate by mutableStateOf<String?>(null)

    val save get() = app.save
    val data: SaveData get() = app.save.value
    val isDebug = BuildConfig.DEBUG

    fun look(d: SaveData = data) = PlayerLook(d.nickname.ifBlank { "You" }, d.skin, d.ribbon)

    fun go(s: Screen) {
        if (s is Screen.Settings || s is Screen.Legal || s is Screen.Profile || s is Screen.HowToPlay) stack += screen
        screen = s
    }

    /** Replaces the screen without remembering the current one (main flow). */
    fun reset(s: Screen) {
        stack.clear()
        screen = s
    }

    fun back(): Boolean {
        if (stack.isEmpty()) return false
        screen = stack.removeAt(stack.size - 1)
        return true
    }

    fun play(level: Int, boosters: Boosters) {
        levelSheet = null
        unlockFor = null
        reset(Screen.Game(level, boosters))
    }

    /** Plays a Shape Journey round on shape [k] (it must be open). */
    fun playShape(k: Int) {
        unlockShape = null
        val d = data
        save.update { it.copy(journeyShape = k) }
        reset(Screen.Game(k + 1, Boosters(), journey = k, round = Progress.roundOf(d, k), from = Progress.shapePercent(d, k)))
    }

    /** Taps on a shape card: open shapes play, locked ones explain how to open them. */
    fun openShape(k: Int) {
        if (Progress.isShapeUnlocked(data, k)) playShape(k) else unlockShape = k
    }

    fun openLevel(level: Int) {
        if (Progress.isUnlocked(data, level)) levelSheet = level else unlockFor = level
    }

    fun applySettings(d: SaveData = data) {
        val s = d.settings
        app.audio.sfxOn = s.sound
        app.audio.musicOn = s.music
        app.haptics.enabled = s.vibration
        controller.settings = SceneSettings(
            quality = if (s.quality == 3) 2 else s.quality,
            reduceMotion = s.reduceMotion,
            colorAssist = s.colorAssist,
            showFps = s.showFps,
            theme = d.theme,
        )
    }
}
