package com.ngstudio.landrush.paperclash.io3d.engine.game

import com.ngstudio.landrush.paperclash.io3d.engine.ai.BotBrain
import com.ngstudio.landrush.paperclash.io3d.engine.ai.BotProfile
import com.ngstudio.landrush.paperclash.io3d.engine.ai.PathFinder
import com.ngstudio.landrush.paperclash.io3d.engine.core.MathX
import com.ngstudio.landrush.paperclash.io3d.engine.core.Rng
import com.ngstudio.landrush.paperclash.io3d.engine.level.LevelSpec
import com.ngstudio.landrush.paperclash.io3d.engine.level.Mode
import com.ngstudio.landrush.paperclash.io3d.engine.surface.Planet
import com.ngstudio.landrush.paperclash.io3d.engine.world.Cause
import com.ngstudio.landrush.paperclash.io3d.engine.world.Hazard
import com.ngstudio.landrush.paperclash.io3d.engine.world.PickupType
import com.ngstudio.landrush.paperclash.io3d.engine.world.Player
import com.ngstudio.landrush.paperclash.io3d.engine.world.World
import com.ngstudio.landrush.paperclash.io3d.engine.world.WorldEvent
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/** Optional pre-level boosts the player can bring. */
data class Boosters(val bigStart: Boolean = false, val shieldStart: Boolean = false, val fullInk: Boolean = false)

enum class EndReason { GOAL, TIME, POPPED, FINISHED }

class SessionResult(
    val won: Boolean,
    val stars: Int,
    val percent: Float,
    val bestPercent: Float,
    val snips: Int,
    val time: Float,
    val reason: EndReason,
    val killerName: String?,
    val starsCollected: Int,
    val bossPopped: Boolean,
    val rank: Int,
    val maxCombo: Int,
    val captures: Int,
    /** How the player popped (null if they didn't), and whether the popper was hunting them. */
    val cause: Cause?,
    val hunted: Boolean,
    /** Shape journey: land the player gained this round (peak minus the starting disc), in %. */
    val gained: Float = 0f,
)

/** What the HUD, sound and effects need to know about; drained by the app every frame. */
sealed class SessionEvent {
    class Capture(val player: Int, val gained: Int, val serial: Int, val x: Float, val y: Float, val z: Float, val combo: Int, val human: Boolean) : SessionEvent()
    class Snip(val victim: Int, val killer: Int, val cause: Cause, val x: Float, val y: Float, val z: Float, val human: Boolean) : SessionEvent()
    class HumanDown(val killerName: String?, val cause: Cause, val canRevive: Boolean) : SessionEvent()
    object Revived : SessionEvent()
    class StarEarned(val stars: Int) : SessionEvent()
    object GoalReached : SessionEvent()
    class Picked(val player: Int, val type: PickupType, val x: Float, val y: Float, val z: Float, val human: Boolean) : SessionEvent()
    class PickupSpawned(val type: PickupType, val x: Float, val y: Float, val z: Float) : SessionEvent()
    class TimeWarning(val seconds: Int) : SessionEvent()
    object InkReady : SessionEvent()
    class InkBurst(val x: Float, val y: Float, val z: Float) : SessionEvent()
    object LeftLand : SessionEvent()
    object BossDown : SessionEvent()
    class Respawn(val player: Int) : SessionEvent()
    class Ended(val result: SessionResult) : SessionEvent()
}

/**
 * One attempt at a level: the board, the rivals' brains, the clock, goals and stars, power-up
 * drops, respawns, combos and the Ink Burst meter. The app and the balance simulator both drive
 * it with fixed ticks of [STEP] seconds.
 */
class GameSession(
    val spec: LevelSpec,
    val planet: Planet,
    humanName: String,
    humanStyle: Int,
    val boosters: Boosters,
    seed: Long,
    /** Shape journey: how much of the shape was already conquered before this round (%). */
    val conquerFrom: Float = 0f,
) {
    enum class State { READY, PLAYING, DOWN, ENDED }

    private val rng = Rng(seed)
    val world = World(planet, rng.fork(11))
    private val paths = PathFinder(world)
    val human: Player
    private val brains = arrayOfNulls<BotBrain>(World.MAX_PLAYERS + 1)
    private var autopilot: BotBrain? = null

    var state = State.READY
        private set
    var time = 0f
        private set
    /** Seconds left; a journey round has no timer (always plenty). */
    val timeLeft: Float get() = if (spec.timeLimit <= 0f) 9999f else max(0f, spec.timeLimit - time)

    /** The player's land when the round started (journey rounds count the gain above it). */
    var startPercent = 0f
        private set

    /** Shape journey: the shape's total including this round so far (capped at 100). */
    val conquerTotal: Float get() = min(100f, conquerFrom + max(0f, bestPercent - startPercent))

    /** Stars earned so far (never goes down). */
    var stars = 0
        private set
    var bestPercent = 0f
        private set
    var humanSnips = 0
        private set
    var bossPopped = false
        private set
    var ink = 0f
        private set
    var combo = 0
        private set
    var maxCombo = 0
        private set
    var captures = 0
        private set
    var revivesUsed = 0
        private set
    var result: SessionResult? = null
        private set
    var killerName: String? = null
        private set
    private var humanCause: Cause? = null
    private var hunted = false

    /** Steering request: a world direction the player wants to head toward; [steering] = finger down. */
    var steering = false
    var steerX = 0f
    var steerY = 0f
    var steerZ = 0f

    val events = ArrayList<SessionEvent>()

    private var lastCapture = -10f
    private var pickupTimer = spec.firstPowerUpAt
    private var warned10 = false
    private val inkCapacity = max(60f, planet.area * 0.05f)

    init {
        world.allowRivalPickups = spec.rivalsUsePowerUps
        world.bombRadius = 4f
        val radius = spec.startRadius + (if (boosters.bigStart) 2 else 0)
        human = Player(1, humanName, humanStyle, true)
        world.addPlayer(human)
        var styleSwap = humanStyle
        for ((i, r) in spec.rivals.withIndex()) {
            var style = r.style
            if (style == humanStyle) {
                styleSwap = (styleSwap + 7) % 45 + 1
                style = styleSwap
            }
            val p = Player(i + 2, r.name, style, false)
            p.speedMul = r.profile.speedMul
            p.turnRate = r.profile.turnRate
            if (r.boss) {
                p.isBoss = true
                p.scale = 1.45f
            }
            world.addPlayer(p)
            val brain = BotBrain(p, world, rng.fork(100L + i), r.profile, paths)
            brain.humanId = human.id
            brains[p.id] = brain
        }
        val spawns = planet.spawns
        world.spawnAt(human, spawns[0], radius)
        for (k in 1 until world.players.size) {
            val p = world.players[k]
            val cell = if (k < spawns.size) spawns[k] else world.findSpawnCell(spec.startRadius, human.x, human.y, human.z, 14f)
            world.spawnAt(p, cell, if (p.isBoss) spec.startRadius + 1 else spec.startRadius)
        }
        if (boosters.shieldStart) human.shieldTime = 6f
        if (boosters.fullInk && spec.inkEnabled) ink = 1f
        if (spec.starTokens > 0) placeStars(spec.starTokens)
        repeat(spec.hazards) { makeHazard()?.let { world.hazards.add(it) } }
        world.events.clear()
        world.markAllDirty()
        startPercent = world.percent(human.id)
        bestPercent = startPercent
    }

    /** Puts a [BotBrain] in the player's seat (balance simulation and the Home showcase). */
    fun enableAutopilot(profile: BotProfile) {
        val b = BotBrain(human, world, rng.fork(999), profile, paths)
        b.humanId = -1
        autopilot = b
    }

    fun begin() {
        if (state == State.READY) state = State.PLAYING
    }

    fun step(dt: Float) {
        if (state != State.PLAYING) return
        time += dt
        human.steered = steering
        if (steering) {
            human.tx = steerX
            human.ty = steerY
            human.tz = steerZ
        }
        autopilot?.update(dt)
        for (id in 2..world.players.size) brains[id]?.update(dt)
        world.tick(dt)
        drainWorld()
        if (state != State.PLAYING) return
        updateRespawns(dt)
        updatePickups(dt)
        updateGoal()
        if (state != State.PLAYING) return
        if (spec.timeLimit <= 0f) return
        val left = spec.timeLimit - time
        if (left <= 10f && !warned10) {
            warned10 = true
            events.add(SessionEvent.TimeWarning(10))
        }
        if (left <= 0f) onTimeUp()
    }

    // ------------------------------------------------------------------ world events

    private fun drainWorld() {
        val list = world.events
        var i = 0
        while (i < list.size) {
            when (val e = list[i]) {
                is WorldEvent.Captured -> onCaptured(e)
                is WorldEvent.Snipped -> onSnipped(e)
                is WorldEvent.Picked -> events.add(SessionEvent.Picked(e.player, e.type, e.x, e.y, e.z, e.player == human.id))
                is WorldEvent.LeftLand -> if (e.player == human.id) events.add(SessionEvent.LeftLand)
                is WorldEvent.Spawned -> {}
            }
            i++
        }
        list.clear()
    }

    private fun onCaptured(e: WorldEvent.Captured) {
        val mine = e.player == human.id
        if (mine && e.gained > 0) {
            combo = if (time - lastCapture < COMBO_WINDOW) combo + 1 else 1
            maxCombo = max(maxCombo, combo)
            lastCapture = time
            captures++
            if (spec.inkEnabled && ink < 1f) {
                ink = min(1f, ink + e.gained / inkCapacity)
                if (ink >= 1f) events.add(SessionEvent.InkReady)
            }
        }
        events.add(SessionEvent.Capture(e.player, e.gained, e.serial, e.x, e.y, e.z, if (mine) combo else 0, mine))
    }

    private fun onSnipped(e: WorldEvent.Snipped) {
        val victim = world.player(e.victim)
        val humanInvolved = e.victim == human.id || e.killer == human.id
        events.add(SessionEvent.Snip(e.victim, e.killer, e.cause, e.x, e.y, e.z, humanInvolved))
        if (victim.isHuman) {
            humanCause = e.cause
            hunted = e.killer > 1 && brains[e.killer]?.isChasing == true
            killerName = when {
                e.killer > 0 -> world.player(e.killer).name
                e.cause == Cause.HAZARD -> "a Scissor Spinner"
                else -> null
            }
            if (spec.goal.bankable && stars >= 1) {
                end(true, EndReason.POPPED)
            } else {
                state = State.DOWN
                val canRevive = revivesUsed == 0 && (spec.mode != Mode.CONQUER || bestPercent - startPercent >= 1f)
                events.add(SessionEvent.HumanDown(killerName, e.cause, canRevive))
            }
            return
        }
        if (e.killer == human.id) {
            humanSnips++
            if (victim.isBoss) {
                bossPopped = true
                events.add(SessionEvent.BossDown)
                return
            }
        }
        // Rivals come back; a boss popped by someone else returns too, so the goal stays possible.
        victim.respawnTimer = if (victim.isBoss) RESPAWN_TIME * 0.75f else RESPAWN_TIME
    }

    private fun updateRespawns(dt: Float) {
        for (k in 1 until world.players.size) {
            val p = world.players[k]
            if (p.alive || p.respawnTimer <= 0f) continue
            if (p.isBoss && bossPopped) continue
            p.respawnTimer -= dt
            if (p.respawnTimer > 0f || timeLeft < 6f) continue
            p.respawnTimer = 0f
            val r = if (p.isBoss) spec.startRadius + 1 else 3
            val cell = world.findSpawnCell(r, human.x, human.y, human.z, 16f)
            if (cell < 0) continue
            world.spawnAt(p, cell, r)
            brains[p.id]?.reset()
            world.events.clear()
            events.add(SessionEvent.Respawn(p.id))
        }
    }

    // ------------------------------------------------------------------ pickups and placement

    private fun updatePickups(dt: Float) {
        if (spec.powerUps.isEmpty()) return
        pickupTimer -= dt
        if (pickupTimer > 0f) return
        pickupTimer = spec.powerUpEvery * rng.range(0.8f, 1.2f)
        if (world.activePickups() >= spec.maxPowerUps) return
        val type = spec.powerUps[rng.nextInt(spec.powerUps.size)]
        val grid = planet.grid
        var best = -1
        var bestScore = -Float.MAX_VALUE
        for (t in 0 until 40) {
            val c = rng.nextInt(planet.cells)
            if (world.trail[c] != 0) continue
            val x = grid.cx[c]
            val y = grid.cy[c]
            val z = grid.cz[c]
            val dh = planet.dist(x, y, z, human.x, human.y, human.z)
            var near = 99f
            for (pk in world.pickups) if (pk.alive) near = min(near, planet.dist(x, y, z, pk.x, pk.y, pk.z))
            if (near < 6f) continue
            var score = -kotlin.math.abs(dh - 14f) + rng.nextFloat() * 4f
            if (world.owner[c] == human.id) score -= 6f
            if (score > bestScore) {
                bestScore = score
                best = c
            }
        }
        if (best < 0) return
        val x = grid.cx[best]
        val y = grid.cy[best]
        val z = grid.cz[best]
        world.addPickup(type, x, y, z)
        events.add(SessionEvent.PickupSpawned(type, x, y, z))
    }

    private fun placeStars(count: Int) {
        val grid = planet.grid
        val cand = ArrayList<Int>()
        for (i in 0 until planet.cells) if (world.owner[i] == 0) cand.add(i)
        if (cand.isEmpty()) return
        val minD = FloatArray(cand.size) { Float.MAX_VALUE }
        // Seed distances with every plane's start so stars sit out in the open.
        for (p in world.players) {
            for (k in cand.indices) {
                val c = cand[k]
                val d = chord2(grid.cx[c], grid.cy[c], grid.cz[c], p.x, p.y, p.z)
                if (d < minD[k]) minD[k] = d
            }
        }
        repeat(count) {
            var best = -1
            var bestD = -1f
            for (k in cand.indices) {
                val s = minD[k] * (0.85f + 0.3f * Rng.hash01(cand[k], it))
                if (s > bestD) {
                    bestD = s
                    best = k
                }
            }
            if (best < 0) return
            val c = cand[best]
            val cx = grid.cx[c]
            val cy = grid.cy[c]
            val cz = grid.cz[c]
            world.addPickup(PickupType.STAR, cx, cy, cz)
            for (k in cand.indices) {
                val o = cand[k]
                val d = chord2(grid.cx[o], grid.cy[o], grid.cz[o], cx, cy, cz)
                if (d < minD[k]) minD[k] = d
            }
        }
    }

    private fun chord2(ax: Float, ay: Float, az: Float, bx: Float, by: Float, bz: Float): Float {
        val dx = ax - bx
        val dy = ay - by
        val dz = az - bz
        return dx * dx + dy * dy + dz * dz
    }

    /** A scissor rolling along a great circle that passes well clear of the player's start. */
    private fun makeHazard(): Hazard? {
        val r = planet.meanR
        for (attempt in 0 until 80) {
            var ax = rng.range(-1f, 1f)
            var ay = rng.range(-1f, 1f)
            var az = rng.range(-1f, 1f)
            val al = sqrt(ax * ax + ay * ay + az * az)
            if (al < 0.2f || al > 1f) continue
            ax /= al; ay /= al; az /= al
            // the circle's nearest approach to the player: asin(|h·a|)·R
            val near = kotlin.math.asin(kotlin.math.abs(human.x * ax + human.y * ay + human.z * az).coerceIn(0f, 1f)) * r
            if (near < 9f) continue
            // any start point on the circle: a unit vector perpendicular to the axis
            var sx = ay * 0.3f - az * 0.9f
            var sy = az * 0.1f - ax * 0.3f
            var sz = ax * 0.9f - ay * 0.1f
            val sl = sqrt(sx * sx + sy * sy + sz * sz)
            if (sl < 1e-3f) continue
            sx /= sl; sy /= sl; sz /= sl
            val h = Hazard(ax, ay, az, sx, sy, sz, spec.hazardSpeed / r * rng.sign())
            h.angle = rng.nextFloat() * 6.28f
            h.update(0f)
            return h
        }
        return null
    }

    // ------------------------------------------------------------------ goals

    fun percent(): Float = world.percent(human.id)

    fun rankOf(p: Player): Int {
        var rank = 1
        val mine = world.counts[p.id]
        for (o in world.players) if (o !== p && (o.alive || world.counts[o.id] > 0) && world.counts[o.id] > mine) rank++
        return rank
    }

    /** Stars the player would get if the level ended right now (for the live goal bar). */
    fun previewStars(): Int {
        val g = spec.goal
        val pct = percent()
        return when (g.mode) {
            Mode.CLAIM, Mode.COIN_RUSH, Mode.BOSS, Mode.KNOCKOUT -> stars
            Mode.CONQUER -> 0
            Mode.DOMINATE -> if (rankOf(human) == 1) 1 + (if (pct >= g.t2) 1 else 0) + (if (pct >= g.t3) 1 else 0) else 0
            Mode.SURVIVE -> if (pct >= g.t1) 1 + (if (pct >= g.t2) 1 else 0) + (if (pct >= g.t3) 1 else 0) else 0
        }
    }

    private fun updateGoal() {
        val g = spec.goal
        val pct = percent()
        if (pct > bestPercent) bestPercent = pct
        when (g.mode) {
            Mode.CLAIM -> {
                val s = (if (bestPercent >= g.t1) 1 else 0) + (if (bestPercent >= g.t2) 1 else 0) + (if (bestPercent >= g.t3) 1 else 0)
                award(s)
                if (stars >= 3) end(true, EndReason.GOAL)
            }
            Mode.COIN_RUSH -> {
                val n = human.stars.toFloat()
                val s = (if (n >= g.t1) 1 else 0) + (if (n >= g.t2) 1 else 0) + (if (n >= g.t3) 1 else 0)
                award(s)
                if (stars >= 3 || world.pickups.none { it.alive && it.type == PickupType.STAR }) {
                    if (stars >= 1) end(true, EndReason.GOAL)
                }
            }
            Mode.KNOCKOUT -> if (humanSnips >= g.count) {
                val frac = timeLeft / spec.timeLimit
                award(1 + (if (frac >= g.t2) 1 else 0) + (if (frac >= g.t3) 1 else 0))
                end(true, EndReason.GOAL)
            }
            Mode.BOSS -> if (bossPopped) {
                award(1 + (if (bestPercent >= g.t2) 1 else 0) + (if (bestPercent >= g.t3) 1 else 0))
                if (stars >= 3) end(true, EndReason.GOAL)
            }
            Mode.DOMINATE, Mode.SURVIVE -> {}
            // the shape fills up (or the player holds nearly all of it): conquered
            Mode.CONQUER -> if (conquerTotal >= 100f || pct >= 99.5f) end(true, EndReason.GOAL)
        }
    }

    private fun award(s: Int) {
        if (s <= stars) return
        val first = stars == 0
        stars = s
        events.add(SessionEvent.StarEarned(s))
        if (first && spec.goal.bankable) events.add(SessionEvent.GoalReached)
    }

    private fun onTimeUp() {
        val g = spec.goal
        val pct = percent()
        when (g.mode) {
            Mode.CLAIM, Mode.COIN_RUSH, Mode.BOSS -> end(stars >= 1, EndReason.TIME)
            Mode.KNOCKOUT -> end(false, EndReason.TIME)
            Mode.DOMINATE -> if (rankOf(human) == 1) {
                stars = 1 + (if (pct >= g.t2) 1 else 0) + (if (pct >= g.t3) 1 else 0)
                end(true, EndReason.TIME)
            } else end(false, EndReason.TIME)
            Mode.SURVIVE -> if (pct >= g.t1) {
                stars = 1 + (if (pct >= g.t2) 1 else 0) + (if (pct >= g.t3) 1 else 0)
                end(true, EndReason.TIME)
            } else end(false, EndReason.TIME)
            Mode.CONQUER -> end(false, EndReason.TIME)
        }
    }

    // ------------------------------------------------------------------ player actions

    /** Banks the win once the first star is earned (FINISH button). */
    fun finish(): Boolean {
        if (state != State.PLAYING || stars < 1 || !spec.goal.bankable) return false
        end(true, EndReason.FINISHED)
        return true
    }

    val canFinish: Boolean get() = state == State.PLAYING && stars >= 1 && spec.goal.bankable

    /**
     * Ends a Shape Journey round by choice. The land gained so far is kept, exactly as if the
     * plane had been popped, so leaving a round is never worse than crashing on purpose.
     */
    fun bank(): Boolean {
        if (spec.mode != Mode.CONQUER || state == State.ENDED || state == State.READY) return false
        end(false, EndReason.FINISHED)
        return true
    }

    fun useInk(): Boolean {
        if (!spec.inkEnabled || ink < 1f || state != State.PLAYING || !human.alive) return false
        ink = 0f
        world.claimDisc(human, human.x, human.y, human.z, INK_RADIUS)
        human.shieldTime = max(human.shieldTime, 2f)
        events.add(SessionEvent.InkBurst(human.x, human.y, human.z))
        drainWorld()
        updateGoal()
        return true
    }

    fun revive(): Boolean {
        if (state != State.DOWN) return false
        revivesUsed++
        world.revive(human, human.killer)
        drainWorld()
        state = State.PLAYING
        events.add(SessionEvent.Revived)
        return true
    }

    fun giveUp() {
        if (state == State.DOWN) end(false, EndReason.POPPED)
    }

    /** Ends a level from outside (e.g. the player quits): counts as a loss. */
    fun abort() {
        if (state != State.ENDED) end(false, EndReason.POPPED)
    }

    private fun end(won: Boolean, reason: EndReason) {
        if (state == State.ENDED) return
        state = State.ENDED
        val r = SessionResult(
            won = won,
            stars = if (won && spec.mode != Mode.CONQUER) max(1, stars) else 0,
            percent = percent(),
            bestPercent = bestPercent,
            snips = humanSnips,
            time = time,
            reason = reason,
            killerName = killerName,
            starsCollected = human.stars,
            bossPopped = bossPopped,
            rank = rankOf(human),
            maxCombo = maxCombo,
            captures = captures,
            cause = humanCause,
            hunted = hunted,
            gained = max(0f, bestPercent - startPercent),
        )
        result = r
        events.add(SessionEvent.Ended(r))
    }

    companion object {
        const val STEP = 1f / 60f
        const val RESPAWN_TIME = 4f
        const val COMBO_WINDOW = 2.5f
        const val INK_RADIUS = 3.6f
    }
}
