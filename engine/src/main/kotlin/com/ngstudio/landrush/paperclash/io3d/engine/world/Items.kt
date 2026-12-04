package com.ngstudio.landrush.paperclash.io3d.engine.world

import kotlin.math.cos
import kotlin.math.sin

enum class PickupType { SPEED, SHIELD, BOMB, FREEZE, STAR }

/** A power-up badge or a Coin Rush star lying on the surface ([x], [y], [z] = unit direction). */
class Pickup(val type: PickupType, val x: Float, val y: Float, val z: Float) {
    var alive = true
    var age = 0f
    /** Seconds since it was taken (renderer plays a pop), -1 while still lying there. */
    var takenAge = -1f
    var takenBy = 0
}

/**
 * Scissor Spinner: rolls along a great circle of the object (around unit [axis], starting at unit
 * [start], perpendicular to it) and snips any ribbon it touches. [speed] is in radians per second.
 */
class Hazard(
    val ax: Float, val ay: Float, val az: Float,
    val sx: Float, val sy: Float, val sz: Float,
    val speed: Float,
) {
    var angle = 0f
    var x = sx
    var y = sy
    var z = sz
    var spin = 0f

    fun update(dt: Float) {
        angle += speed * dt
        val c = cos(angle)
        val s = sin(angle)
        // start·cos + (axis × start)·sin
        val cx = ay * sz - az * sy
        val cy = az * sx - ax * sz
        val cz = ax * sy - ay * sx
        x = sx * c + cx * s
        y = sy * c + cy * s
        z = sz * c + cz * s
        spin += dt * 9f
    }

    /** A point of its path at [a] radians (renderer draws the patrol hint). */
    fun pathPoint(a: Float, out: FloatArray) {
        val c = cos(a)
        val s = sin(a)
        out[0] = sx * c + (ay * sz - az * sy) * s
        out[1] = sy * c + (az * sx - ax * sz) * s
        out[2] = sz * c + (ax * sy - ay * sx) * s
    }
}

/** Things that happened during a tick; drained by the session (and turned into sounds and effects). */
sealed class WorldEvent {
    class Captured(val player: Int, val gained: Int, val serial: Int, val x: Float, val y: Float, val z: Float, val stolen: Int) : WorldEvent()
    class Snipped(val victim: Int, val killer: Int, val cause: Cause, val x: Float, val y: Float, val z: Float, val gained: Int) : WorldEvent()
    class Picked(val player: Int, val type: PickupType, val x: Float, val y: Float, val z: Float) : WorldEvent()
    class LeftLand(val player: Int) : WorldEvent()
    class Spawned(val player: Int) : WorldEvent()
}
