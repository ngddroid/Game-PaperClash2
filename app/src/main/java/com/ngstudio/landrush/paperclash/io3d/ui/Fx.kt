package com.ngstudio.landrush.paperclash.io3d.ui

import androidx.compose.runtime.staticCompositionLocalOf
import com.ngstudio.landrush.paperclash.io3d.audio.AudioManager
import com.ngstudio.landrush.paperclash.io3d.audio.Haptics
import com.ngstudio.landrush.paperclash.io3d.audio.Sfx

/** UI feedback: click sounds and haptics, available everywhere through [LocalFx]. */
class Fx(val audio: AudioManager, val haptics: Haptics) {
    fun play(s: Sfx, volume: Float = 1f, rate: Float = 1f) = audio.play(s, volume, rate)
}

val LocalFx = staticCompositionLocalOf<Fx> { error("Fx not provided") }
