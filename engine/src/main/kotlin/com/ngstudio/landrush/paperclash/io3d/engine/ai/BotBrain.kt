package com.ngstudio.landrush.paperclash.io3d.engine.ai

import com.ngstudio.landrush.paperclash.io3d.engine.core.MathX
import com.ngstudio.landrush.paperclash.io3d.engine.core.Rng
import com.ngstudio.landrush.paperclash.io3d.engine.world.Pickup
import com.ngstudio.landrush.paperclash.io3d.engine.world.PickupType
import com.ngstudio.landrush.paperclash.io3d.engine.world.Player
import com.ngstudio.landrush.paperclash.io3d.engine.world.World
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * A rival pilot on the object's surface. It plans loops out of its land in its own tangent frame
 * (out, across, back), heads home along a BFS path when a threat comes near its ribbon, chases
 * ribbons it can reach first, grabs power-ups and stars, and in early levels steers around the
 * player's ribbon. Positions and waypoints are unit directions.
 */
class BotBrain(
    private val p: Player,
    private val world: World,
    private val rng: Rng,
    var profile: BotProfile,
    private val paths: PathFinder,
) {
    private enum class Mode { IDLE, OUT, RETURN, CHASE, COLLECT, PICKUP }

    private var mode = Mode.IDLE
    private val wp = FloatArray(MAX_WP * 3)
    private var wpCount = 0
    private var wpIndex = 0
    private var wpTime = 0f
    private var thinkTimer = 0f
    private var chaseId = 0
    private var avoidTimer = 0f
    private val avoid = FloatArray(3)
    private var noisePhase = rng.nextFloat() * 10f
    private val planet = world.planet
    private val grid = world.grid
    private val v = FloatArray(12)

    /** Id of the human player (the one early rivals show mercy to). */
    var humanId = 1

    val isChasing: Boolean get() = mode == Mode.CHASE

    fun reset() {
        mode = Mode.IDLE
        wpCount = 0
        wpIndex = 0
        thinkTimer = 0f
        chaseId = 0
        avoidTimer = 0f
    }

    fun update(dt: Float) {
        if (!p.alive) return
        thinkTimer -= dt
        if (thinkTimer <= 0f) {
            think()
            thinkTimer = profile.think * (0.7f + 0.6f * rng.nextFloat())
        }
        // Rivals that steer around the player's ribbon only cut it when they are actually hunting.
        p.spares = if ((profile.mercy || profile.avoidRibbon) && mode != Mode.CHASE) humanId else 0
        steer(dt)
    }

    // ------------------------------------------------------------------ vector helpers

    /** Unit tangent at [p] toward direction (x, y, z), written to v[o..o+2]; false if degenerate. */
    private fun tangentTo(x: Float, y: Float, z: Float, o: Int): Boolean {
        val d = x * p.x + y * p.y + z * p.z
        var tx = x - p.x * d
        var ty = y - p.y * d
        var tz = z - p.z * d
        val l = sqrt(tx * tx + ty * ty + tz * tz)
        if (l < 1e-6f) return false
        tx /= l; ty /= l; tz /= l
        v[o] = tx; v[o + 1] = ty; v[o + 2] = tz
        return true
    }

    /** Heading at [p] for angle [a] in its frame (0 = current heading, +π/2 = its left). */
    private fun headingAt(a: Float, o: Int) {
        val c = cos(a)
        val s = sin(a)
        // left = p × h
        val lx = p.y * p.hz - p.z * p.hy
        val ly = p.z * p.hx - p.x * p.hz
        val lz = p.x * p.hy - p.y * p.hx
        v[o] = p.hx * c + lx * s
        v[o + 1] = p.hy * c + ly * s
        v[o + 2] = p.hz * c + lz * s
    }

    /** Angle of tangent v[o..] in [p]'s frame. */
    private fun angleOf(o: Int): Float {
        val lx = p.y * p.hz - p.z * p.hy
        val ly = p.z * p.hx - p.x * p.hz
        val lz = p.x * p.hy - p.y * p.hx
        return atan2(v[o] * lx + v[o + 1] * ly + v[o + 2] * lz, v[o] * p.hx + v[o + 1] * p.hy + v[o + 2] * p.hz)
    }

    /**
     * Point [dist] world units along the great circle from unit [a] (array, offset [ao]) in unit
     * tangent [t] (offset [to]); writes the point to [out]/[oo] and the new tangent to [outT]/[ot].
     */
    private fun walk(a: FloatArray, ao: Int, t: FloatArray, to: Int, dist: Float, out: FloatArray, oo: Int, outT: FloatArray? = null, ot: Int = 0) {
        val th = dist / planet.meanR
        val c = cos(th)
        val s = sin(th)
        val ax = a[ao]; val ay = a[ao + 1]; val az = a[ao + 2]
        val tx = t[to]; val ty = t[to + 1]; val tz = t[to + 2]
        out[oo] = ax * c + tx * s
        out[oo + 1] = ay * c + ty * s
        out[oo + 2] = az * c + tz * s
        if (outT != null) {
            outT[ot] = -ax * s + tx * c
            outT[ot + 1] = -ay * s + ty * c
            outT[ot + 2] = -az * s + tz * c
        }
    }

    private fun chord(ax: Float, ay: Float, az: Float, bx: Float, by: Float, bz: Float): Float {
        val dx = ax - bx
        val dy = ay - by
        val dz = az - bz
        return sqrt(dx * dx + dy * dy + dz * dz) * planet.meanR
    }

    private fun cellDist(c: Int, x: Float, y: Float, z: Float) = chord(grid.cx[c], grid.cy[c], grid.cz[c], x, y, z)

    // ------------------------------------------------------------------ steering

    private fun steer(dt: Float) {
        if (avoidTimer > 0f) {
            avoidTimer -= dt
            p.tx = avoid[0]; p.ty = avoid[1]; p.tz = avoid[2]
            return
        }
        if (wpIndex < wpCount) {
            wpTime += dt
            val o = wpIndex * 3
            val wx = wp[o]
            val wy = wp[o + 1]
            val wz = wp[o + 2]
            if (chord(wx, wy, wz, p.x, p.y, p.z) < 0.9f || wpTime > 7f) {
                wpIndex++
                wpTime = 0f
                if (wpIndex >= wpCount) {
                    think()
                    thinkTimer = profile.think
                }
            } else if (tangentTo(wx, wy, wz, 0)) {
                noisePhase += dt * 1.7f
                val n = (sin(noisePhase) + 0.6f * sin(noisePhase * 2.3f + 1.1f)) / 1.6f * profile.noise
                // rotate the tangent by n around the normal
                val c = cos(n)
                val s = sin(n)
                val lx = p.y * v[2] - p.z * v[1]
                val ly = p.z * v[0] - p.x * v[2]
                val lz = p.x * v[1] - p.y * v[0]
                p.tx = v[0] * c + lx * s
                p.ty = v[1] * c + ly * s
                p.tz = v[2] * c + lz * s
            }
        }
        if ((profile.mercy || profile.avoidRibbon) && mode != Mode.CHASE) mercyReflex()
    }

    /** Early-level rivals steer around the player's ribbon instead of snipping it by accident. */
    private fun mercyReflex() {
        val wanted = wantedAngle()
        if (!hitsHumanRibbon(0f) && !hitsHumanRibbon(wanted)) return
        for (k in 1..4) {
            val off = 0.55f * k
            if (!hitsHumanRibbon(wanted + off)) {
                setAvoid(wanted + off, 0.25f)
                return
            }
            if (!hitsHumanRibbon(wanted - off)) {
                setAvoid(wanted - off, 0.25f)
                return
            }
        }
        setAvoid(MathX.PI, 0.3f)
    }

    private fun wantedAngle(): Float {
        v[9] = p.tx; v[10] = p.ty; v[11] = p.tz
        if (!tangentTo(p.x + p.tx, p.y + p.ty, p.z + p.tz, 9)) return 0f
        return angleOf(9)
    }

    private fun setAvoid(a: Float, time: Float) {
        headingAt(a, 0)
        avoid[0] = v[0]; avoid[1] = v[1]; avoid[2] = v[2]
        avoidTimer = time
    }

    private val probe = FloatArray(6)

    private fun hitsHumanRibbon(a: Float): Boolean {
        headingAt(a, 0)
        // side vector = p × t
        val sx = p.y * v[2] - p.z * v[1]
        val sy = p.z * v[0] - p.x * v[2]
        val sz = p.x * v[1] - p.y * v[0]
        probe[0] = p.x; probe[1] = p.y; probe[2] = p.z
        var d = 0.5f
        while (d <= 3.2f) {
            walk(probe, 0, v, 0, d, probe, 3)
            for (side in -1..1) {
                val k = side * 0.55f / planet.meanR
                val c = grid.cellOf(probe[3] + sx * k, probe[4] + sy * k, probe[5] + sz * k)
                if (world.trail[c] == humanId) return true
            }
            d += 0.6f
        }
        return false
    }

    // ------------------------------------------------------------------ decisions

    private fun think() {
        if (!p.alive) return
        val trailLen = p.trail.size
        if (trailLen > 0) {
            when (mode) {
                Mode.CHASE -> {
                    if (!continueChase()) goHome()
                    return
                }
                Mode.COLLECT, Mode.PICKUP -> {
                    if (!continueTargetRun(outside = true)) goHome()
                    return
                }
                else -> {}
            }
            val home = paths.toOwnLand(p)
            if (home < 0) {
                fallbackHome()
                return
            }
            val threat = threatDistance()
            if (threat < home * 0.85f * profile.caution + 2.5f || trailLen > profile.maxTrail) {
                setReturnFromPath()
                return
            }
            if (mode != Mode.OUT) {
                setReturnFromPath()
                return
            }
            if (trailLen < 10 && tryChase()) return
            if (wpIndex >= wpCount) setReturnFromPath()
        } else {
            if (mode == Mode.RETURN || mode == Mode.OUT) {
                mode = Mode.IDLE
                wpCount = 0
                wpIndex = 0
            }
            if (mode == Mode.CHASE) {
                if (continueChase()) return
                mode = Mode.IDLE
            }
            if ((mode == Mode.COLLECT || mode == Mode.PICKUP) && continueTargetRun(outside = false)) return
            if (profile.collector && tryTargetRun(PickupType.STAR)) return
            if (profile.wantsPickups && world.allowRivalPickups && !p.isHuman && tryTargetRun(null)) return
            if (p.isHuman && profile.wantsPickups && tryTargetRun(null)) return
            if (tryChase()) return
            if (mode == Mode.IDLE || wpIndex >= wpCount) planLoop()
        }
    }

    private fun goHome() {
        val home = paths.toOwnLand(p)
        if (home < 0) fallbackHome() else setReturnFromPath()
    }

    private fun setReturnFromPath() {
        mode = Mode.RETURN
        wpCount = 0
        wpIndex = 0
        wpTime = 0f
        val path = paths.path
        if (path.size == 0) {
            fallbackHome()
            return
        }
        // no walls: aim straight at a point well along the path, then its end
        val k = min(path.size - 1, 16)
        addCell(path[k])
        val last = path[path.size - 1]
        if (k < path.size - 1) addCell(last)
        // a little past the border so the plane lands properly inside
        if (tangentTo(grid.cx[last], grid.cy[last], grid.cz[last], 0)) {
            probe[0] = grid.cx[last]; probe[1] = grid.cy[last]; probe[2] = grid.cz[last]
            // tangent at `last` pointing away from the plane ≈ the same great circle continued
            val d = v[0] * probe[0] + v[1] * probe[1] + v[2] * probe[2]
            v[3] = v[0] - probe[0] * d; v[4] = v[1] - probe[1] * d; v[5] = v[2] - probe[2] * d
            val l = sqrt(v[3] * v[3] + v[4] * v[4] + v[5] * v[5])
            if (l > 1e-5f) {
                v[3] /= l; v[4] /= l; v[5] /= l
                walk(probe, 0, v, 3, 1.5f, probe, 3)
                if (world.ownerAt(grid.cellOf(probe[3], probe[4], probe[5])) == p.id) addPoint(probe[3], probe[4], probe[5])
            }
        }
    }

    private fun fallbackHome() {
        mode = Mode.RETURN
        wpCount = 0
        wpIndex = 0
        addCell(p.homeCell)
    }

    /**
     * Effective distance (world units, scaled by relative speed) from the nearest threat to this
     * plane's ribbon: any other plane, or a scissor hazard.
     */
    private fun threatDistance(): Float {
        var best = Float.MAX_VALUE
        val n = p.trail.size
        val step = if (n > 60) 3 else if (n > 20) 2 else 1
        val mySpeed = max(0.5f, world.speedOf(p))
        for (o in world.players) {
            if (o === p || !o.alive) continue
            val ratio = max(0.35f, world.speedOf(o) / mySpeed)
            var dmin = chord(p.x, p.y, p.z, o.x, o.y, o.z)
            var k = 0
            while (k < n) {
                val d = cellDist(p.trail[k], o.x, o.y, o.z)
                if (d < dmin) dmin = d
                k += step
            }
            val eff = dmin / ratio
            if (eff < best) best = eff
        }
        for (h in world.hazards) {
            val ratio = max(0.35f, h.speed * planet.meanR / mySpeed)
            var dmin = Float.MAX_VALUE
            var k = 0
            while (k < n) {
                dmin = min(dmin, cellDist(p.trail[k], h.x, h.y, h.z))
                k += step
            }
            val eff = dmin / ratio
            if (eff < best) best = eff
        }
        return best
    }

    // ------------------------------------------------------------------ chasing

    private fun tryChase(): Boolean {
        if (profile.chase <= 0f || !rng.chance(profile.chase)) return false
        // The human is hunted less often than other rivals (scaled with difficulty).
        val spareHuman = profile.humanChase < 1f && !rng.chance(profile.humanChase)
        var anyBoss = false
        if (profile.targetBoss) for (o in world.players) if (o.alive && o.isBoss) anyBoss = true
        var bestId = 0
        var bestCell = -1
        var bestD = profile.chaseRange
        for (o in world.players) {
            if (o === p || !o.alive || o.trail.size == 0) continue
            if (o.id == humanId && (!profile.huntsHuman || spareHuman)) continue
            if (profile.targetBoss && anyBoss && !o.isBoss) continue
            if (o.shieldTime > 0f) continue
            var cell = -1
            var dmin = Float.MAX_VALUE
            var k = 0
            while (k < o.trail.size) {
                val c = o.trail[k]
                val d = cellDist(c, p.x, p.y, p.z)
                if (d < dmin) {
                    dmin = d
                    cell = c
                }
                k += if (o.trail.size > 40) 2 else 1
            }
            if (dmin > bestD || cell < 0) continue
            val theirs = homeEstimate(o) * world.speedOf(p) / max(0.5f, world.speedOf(o))
            if (dmin < theirs * (0.8f + profile.chase) + 1.5f) {
                bestD = dmin
                bestId = o.id
                bestCell = cell
            }
        }
        if (bestId == 0) return false
        mode = Mode.CHASE
        chaseId = bestId
        wpCount = 0
        wpIndex = 0
        wpTime = 0f
        addCell(bestCell)
        return true
    }

    private fun homeEstimate(o: Player): Float {
        val first = o.trail[0]
        return min(cellDist(first, o.x, o.y, o.z), cellDist(o.homeCell, o.x, o.y, o.z))
    }

    private fun continueChase(): Boolean {
        if (chaseId == 0) return false
        val o = world.player(chaseId)
        if (!o.alive || o.trail.size == 0 || o.shieldTime > 0f) return false
        if (p.trail.size > profile.maxTrail * 0.6f) return false
        var cell = -1
        var dmin = Float.MAX_VALUE
        for (k in 0 until o.trail.size) {
            val c = o.trail[k]
            val d = cellDist(c, p.x, p.y, p.z)
            if (d < dmin) {
                dmin = d
                cell = c
            }
        }
        if (cell < 0 || dmin > profile.chaseRange * 1.6f) return false
        if (p.trail.size > 0 && threatDistance() < 2.5f) return false
        wpCount = 0
        wpIndex = 0
        addCell(cell)
        return true
    }

    // ------------------------------------------------------------------ pickups and stars

    private var targetPickup: Pickup? = null

    private fun tryTargetRun(type: PickupType?): Boolean {
        var best: Pickup? = null
        var bestD = if (type == PickupType.STAR) 60f else 16f
        for (pk in world.pickups) {
            if (!pk.alive) continue
            if (type != null && pk.type != type) continue
            if (type == null && pk.type == PickupType.STAR) continue
            val d = chord(pk.x, pk.y, pk.z, p.x, p.y, p.z)
            if (d < bestD) {
                bestD = d
                best = pk
            }
        }
        if (best == null) return false
        targetPickup = best
        mode = if (type == PickupType.STAR) Mode.COLLECT else Mode.PICKUP
        wpCount = 0
        wpIndex = 0
        wpTime = 0f
        addPoint(best.x, best.y, best.z)
        return true
    }

    private fun continueTargetRun(outside: Boolean): Boolean {
        val pk = targetPickup ?: return false
        if (!pk.alive) {
            targetPickup = null
            // Grab the next star straight away if it's close and safe.
            if (profile.collector && (!outside || p.trail.size < profile.maxTrail / 2)) {
                if (tryTargetRun(PickupType.STAR)) {
                    if (!outside || threatDistance() > 6f) return true
                }
            }
            return false
        }
        if (outside) {
            if (p.trail.size > profile.maxTrail) return false
            val home = paths.toOwnLand(p)
            if (home < 0 || threatDistance() < home * 0.85f * profile.caution + 2.5f) return false
        }
        wpCount = 0
        wpIndex = 0
        addPoint(pk.x, pk.y, pk.z)
        return true
    }

    // ------------------------------------------------------------------ loops

    private fun planLoop() {
        for (attempt in 0 until 10) {
            val a = chooseDirection(attempt)
            if (tryLoop(a, shrink = attempt >= 6)) return
        }
        // nowhere good: drift a few cells in a random direction
        mode = Mode.IDLE
        wpCount = 0
        wpIndex = 0
        headingAt(rng.nextFloat() * MathX.TAU, 0)
        probe[0] = p.x; probe[1] = p.y; probe[2] = p.z
        walk(probe, 0, v, 0, 5f, probe, 3)
        addPoint(probe[3], probe[4], probe[5])
    }

    private fun chooseDirection(attempt: Int): Float {
        if (profile.huntBias && attempt < 6 && rng.chance(0.7f)) {
            val prey = preyTarget()
            if (prey != null && tangentTo(prey.x, prey.y, prey.z, 0)) return angleOf(0) + rng.range(-0.6f, 0.6f)
        }
        var bestA = rng.nextFloat() * MathX.TAU
        var bestScore = -1f
        val probes = if (attempt < 6) 4 else 1
        for (k in 0 until probes) {
            val a = rng.nextFloat() * MathX.TAU
            val score = openness(a) + rng.nextFloat() * 3f
            if (score > bestScore) {
                bestScore = score
                bestA = a
            }
        }
        return bestA
    }

    private fun preyTarget(): Player? {
        var best: Player? = null
        var bestD = Float.MAX_VALUE
        for (o in world.players) {
            if (o === p || !o.alive) continue
            if (profile.targetBoss && !o.isBoss) continue
            val d = chord(o.x, o.y, o.z, p.x, p.y, p.z)
            if (d < bestD) {
                bestD = d
                best = o
            }
        }
        return best
    }

    private fun openness(a: Float): Float {
        headingAt(a, 0)
        probe[0] = p.x; probe[1] = p.y; probe[2] = p.z
        var score = 0f
        var d = 2f
        while (d < profile.loopMax + 8f) {
            walk(probe, 0, v, 0, d, probe, 3)
            val o = world.owner[grid.cellOf(probe[3], probe[4], probe[5])]
            if (profile.mercy && o == humanId) break
            if (o != p.id) score += if (o == 0) 1f else 0.7f
            d += 1.5f
        }
        return score
    }

    private val loopPts = FloatArray(5 * 3)
    private val loopT = FloatArray(5 * 3)

    private fun tryLoop(a: Float, shrink: Boolean): Boolean {
        // exit point E: march out of our land along the chosen heading
        headingAt(a, 0)
        probe[0] = p.x; probe[1] = p.y; probe[2] = p.z
        var s = 0f
        var steps = 0
        loopPts[0] = p.x; loopPts[1] = p.y; loopPts[2] = p.z
        loopT[0] = v[0]; loopT[1] = v[1]; loopT[2] = v[2]
        while (steps < 200) {
            walk(probe, 0, v, 0, s, loopPts, 0, loopT, 0)
            if (world.owner[grid.cellOf(loopPts[0], loopPts[1], loopPts[2])] != p.id) break
            s += 0.5f
            steps++
        }
        val k = if (shrink) 0.55f else 1f
        var depth = rng.range(profile.loopMin, profile.loopMax) * k
        if (rng.chance(profile.overreach)) depth *= 1.6f
        val width = depth * profile.widthMul * rng.range(0.65f, 1.3f)
        val side = rng.sign()
        // E's across direction: side · (E × tE)
        sideOf(loopPts, 0, loopT, 0, side, v, 3)
        wpCount = 0
        wpIndex = 0
        wpTime = 0f
        if (rng.chance(0.3f)) {
            // triangle: out-and-across, then back beside the exit
            walk(loopPts, 0, loopT, 0, depth, loopPts, 3, loopT, 3)
            sideOf(loopPts, 3, loopT, 3, side, v, 6)
            walk(loopPts, 3, v, 6, width * 0.5f, loopPts, 6)
            walk(loopPts, 0, v, 3, width, loopPts, 9)
            if (!segmentOk(0, 6) || !segmentOk(6, 9)) return false
            addPoint(loopPts[0], loopPts[1], loopPts[2])
            addPoint(loopPts[6], loopPts[7], loopPts[8])
            addPoint(loopPts[9], loopPts[10], loopPts[11])
        } else {
            // box: out, across, back
            walk(loopPts, 0, loopT, 0, depth, loopPts, 3, loopT, 3)
            sideOf(loopPts, 3, loopT, 3, side, v, 6)
            walk(loopPts, 3, v, 6, width, loopPts, 6)
            walk(loopPts, 0, v, 3, width, loopPts, 9)
            if (!segmentOk(0, 3) || !segmentOk(3, 6) || !segmentOk(6, 9)) return false
            addPoint(loopPts[0], loopPts[1], loopPts[2])
            addPoint(loopPts[3], loopPts[4], loopPts[5])
            addPoint(loopPts[6], loopPts[7], loopPts[8])
            addPoint(loopPts[9], loopPts[10], loopPts[11])
        }
        mode = Mode.OUT
        return true
    }

    /** Unit tangent across a path at point a (tangent t): side · (a × t), written to out[o..]. */
    private fun sideOf(a: FloatArray, ao: Int, t: FloatArray, to: Int, side: Float, out: FloatArray, o: Int) {
        val x = a[ao + 1] * t[to + 2] - a[ao + 2] * t[to + 1]
        val y = a[ao + 2] * t[to] - a[ao] * t[to + 2]
        val z = a[ao] * t[to + 1] - a[ao + 1] * t[to]
        val l = max(1e-6f, sqrt(x * x + y * y + z * z))
        out[o] = x / l * side
        out[o + 1] = y / l * side
        out[o + 2] = z / l * side
    }

    /** Checks the great-circle segment between two loop points (offsets into [loopPts]). */
    private fun segmentOk(ao: Int, bo: Int): Boolean {
        val ax = loopPts[ao]; val ay = loopPts[ao + 1]; val az = loopPts[ao + 2]
        val bx = loopPts[bo]; val by = loopPts[bo + 1]; val bz = loopPts[bo + 2]
        val len = chord(ax, ay, az, bx, by, bz)
        val steps = max(1, (len / 0.8f).toInt())
        for (s in 0..steps) {
            val t = s / steps.toFloat()
            var x = ax + (bx - ax) * t
            var y = ay + (by - ay) * t
            var z = az + (bz - az) * t
            val l = sqrt(x * x + y * y + z * z)
            if (l < 1e-4f) return false
            x /= l; y /= l; z /= l
            val i = grid.cellOf(x, y, z)
            // Polite early rivals keep out of the player's ribbon and land.
            if (profile.mercy && (world.trail[i] == humanId || world.owner[i] == humanId)) return false
            if (profile.avoidRibbon && world.trail[i] == humanId) return false
            // Keep loops off every scissor's patrol circle.
            if (s % 2 == 0) {
                for (h in world.hazards) {
                    if (abs(x * h.ax + y * h.ay + z * h.az) * planet.meanR < 2.6f) return false
                }
            }
        }
        return true
    }

    private fun addCell(c: Int) = addPoint(grid.cx[c], grid.cy[c], grid.cz[c])

    private fun addPoint(x: Float, y: Float, z: Float) {
        if (wpCount >= MAX_WP) return
        val l = sqrt(x * x + y * y + z * z)
        if (l < 1e-6f) return
        val o = wpCount * 3
        wp[o] = x / l
        wp[o + 1] = y / l
        wp[o + 2] = z / l
        wpCount++
    }

    companion object {
        private const val MAX_WP = 6
    }
}
