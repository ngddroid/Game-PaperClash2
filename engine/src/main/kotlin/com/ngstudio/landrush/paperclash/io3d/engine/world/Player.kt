package com.ngstudio.landrush.paperclash.io3d.engine.world

import com.ngstudio.landrush.paperclash.io3d.engine.core.FloatList
import com.ngstudio.landrush.paperclash.io3d.engine.core.IntList

/** Why a plane popped. */
enum class Cause { SNIPPED, SURROUNDED, HAZARD }

/**
 * One plane on the object's surface. Its position ([x], [y], [z]) is a unit direction from the
 * object's centre; its heading ([hx], [hy], [hz]) a unit tangent there. [style] is an opaque skin
 * index the app maps to a look; the engine never interprets it.
 */
class Player(val id: Int, var name: String, var style: Int, val isHuman: Boolean) {
    var x = 0f
    var y = 0f
    var z = 1f
    var prevX = 0f
    var prevY = 0f
    var prevZ = 1f

    var hx = 1f
    var hy = 0f
    var hz = 0f

    /** Where the pilot wants to head (any vector; the world keeps the tangent part). */
    var tx = 1f
    var ty = 0f
    var tz = 0f

    /** Current turn speed in radians per second (signed, for banking). */
    var turn = 0f

    var cell = 0
    var homeCell = 0

    /** Personal speed factor (rivals in early levels fly slower than you). */
    var speedMul = 1f
    var turnRate = World.TURN_RATE

    /** True while someone actively steers this plane (the player's finger is down). */
    var steered = false

    /** Grid cells crossed outside own land (the ribbon). */
    val trail = IntList(256)

    /** The path actually flown while outside (x, y, z unit directions), for drawing the ribbon. */
    val trailPoints = FloatList(768)

    /** Bumped every time the ribbon is wiped (renderer cache key). */
    var trailGen = 0

    /** Land held when popped, so a revive can hand back what nobody took. */
    val lostCells = IntList(512)

    var alive = false
    var snips = 0
    var deathCause = Cause.SNIPPED
    /** Id of whoever popped this plane, 0 for hazards or nobody. */
    var killer = 0
    var deathX = 0f
    var deathY = 0f
    var deathZ = 1f

    var speedTime = 0f
    var shieldTime = 0f
    var frozenTime = 0f

    /** Coin Rush stars collected. */
    var stars = 0
    var respawnTimer = 0f
    var isBoss = false

    /**
     * Id of a plane whose ribbon this plane never snips (early-level "mercy" rivals spare the
     * player unless they are actively chasing). 0 = spares nobody.
     */
    var spares = 0

    /** Rendering size factor (the boss is bigger). */
    var scale = 1f

    val hasTrail: Boolean get() = trail.size > 0

    /** Sets the wanted heading toward a unit direction [dx], [dy], [dz] on the surface. */
    fun aimAt(dx: Float, dy: Float, dz: Float) {
        tx = dx - x
        ty = dy - y
        tz = dz - z
    }
}
