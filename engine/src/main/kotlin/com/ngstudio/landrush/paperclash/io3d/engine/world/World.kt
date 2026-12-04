package com.ngstudio.landrush.paperclash.io3d.engine.world

import com.ngstudio.landrush.paperclash.io3d.engine.core.IntList
import com.ngstudio.landrush.paperclash.io3d.engine.core.Rng
import com.ngstudio.landrush.paperclash.io3d.engine.surface.CubeGrid
import com.ngstudio.landrush.paperclash.io3d.engine.surface.Planet
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * The rules on a closed 3D surface. Planes fly over a [Planet] (positions are unit directions),
 * cells come from its cube-sphere grid. Leave your land and you draw a ribbon; fly back in and the
 * ribbon becomes land, plus every region your land now cuts off from the rest of the surface (on
 * a closed surface a loop has two sides; the smaller side is the inside). Cross a rival's ribbon
 * and it pops; a plane with no land left pops.
 */
class World(val planet: Planet, private val rng: Rng) {
    val grid: CubeGrid = planet.grid
    val size = grid.cells
    val area = planet.area
    val owner = IntArray(size)
    val trail = IntArray(size)

    /** Serial of the capture that last changed each cell (drives the renderer's capture wave). */
    val stamp = IntArray(size)
    var serial = 0
        private set

    val players = ArrayList<Player>()
    val counts = IntArray(MAX_PLAYERS + 1)
    val pickups = ArrayList<Pickup>()
    val hazards = ArrayList<Hazard>()
    val events = ArrayList<WorldEvent>()

    var time = 0f
        private set

    /** Rivals may take power-ups (later levels). Stars are always for the player only. */
    var allowRivalPickups = false
    var bombRadius = 4f

    /** Faces (bit per cube face) whose cells changed since the renderer last looked. */
    var dirtyFaces = 0
        private set

    private val queue = IntArray(size)
    private val mark = IntArray(size)
    private var markGen = 0
    private val changed = IntList(1024)
    private val disc = IntList(256)
    private val compStart = IntList(64)
    private var stolen = 0
    private val tmp = FloatArray(3)

    fun ownerAt(c: Int): Int = if (c < 0 || c >= size) -1 else owner[c]
    fun percent(id: Int): Float = counts[id] * 100f / area
    fun player(id: Int): Player = players[id - 1]

    fun addPlayer(p: Player) {
        check(p.id == players.size + 1 && p.id <= MAX_PLAYERS) { "player ids must be 1..$MAX_PLAYERS in order" }
        players.add(p)
    }

    fun hasDirty() = dirtyFaces != 0

    fun clearDirty() {
        dirtyFaces = 0
    }

    fun markAllDirty() {
        dirtyFaces = 63
    }

    // ------------------------------------------------------------------ tick

    fun tick(dt: Float) {
        time += dt
        for (i in players.indices) {
            val p = players[i]
            if (!p.alive) continue
            if (p.speedTime > 0f) p.speedTime -= dt
            if (p.shieldTime > 0f) p.shieldTime -= dt
            if (p.frozenTime > 0f) p.frozenTime -= dt
            move(p, dt)
        }
        updateHazards(dt)
        updatePickups(dt)
    }

    /** Current flying speed of [p] in world units (≈ cells) per second. */
    fun speedOf(p: Player): Float {
        var speed = SPEED * p.speedMul
        if (p.speedTime > 0f) speed *= SPEED_BOOST
        if (p.frozenTime > 0f) speed *= FREEZE_FACTOR
        return speed
    }

    fun move(p: Player, dt: Float) {
        // turn toward the wanted heading inside the tangent plane
        val px = p.x
        val py = p.y
        val pz = p.z
        var tx = p.tx
        var ty = p.ty
        var tz = p.tz
        val tdot = tx * px + ty * py + tz * pz
        tx -= px * tdot; ty -= py * tdot; tz -= pz * tdot
        val tl = sqrt(tx * tx + ty * ty + tz * tz)
        var hx = p.hx
        var hy = p.hy
        var hz = p.hz
        var turned = 0f
        if (tl > 1e-5f) {
            tx /= tl; ty /= tl; tz /= tl
            // signed angle from heading to target around the surface normal
            val cxp = hy * tz - hz * ty
            val cyp = hz * tx - hx * tz
            val czp = hx * ty - hy * tx
            val sinA = cxp * px + cyp * py + czp * pz
            val cosA = hx * tx + hy * ty + hz * tz
            val ang = atan2(sinA, cosA)
            val maxTurn = p.turnRate * dt
            turned = (ang * min(1f, dt * TURN_EASE)).coerceIn(-maxTurn, maxTurn)
            if (turned != 0f) {
                val c = cos(turned)
                val s = sin(turned)
                // rotate h around p: h·cos + (p × h)·sin
                val rx = py * hz - pz * hy
                val ry = pz * hx - px * hz
                val rz = px * hy - py * hx
                hx = hx * c + rx * s
                hy = hy * c + ry * s
                hz = hz * c + rz * s
            }
        }
        p.turn = if (dt > 0f) turned / dt else 0f
        p.prevX = px
        p.prevY = py
        p.prevZ = pz

        val r = planet.radiusAt(px, py, pz, tmp)
        val step = speedOf(p) * dt / max(0.5f, r)
        var nx = px + hx * step
        var ny = py + hy * step
        var nz = pz + hz * step
        val nl = 1f / sqrt(nx * nx + ny * ny + nz * nz)
        nx *= nl; ny *= nl; nz *= nl
        // carry the heading into the new tangent plane
        val hd = hx * nx + hy * ny + hz * nz
        hx -= nx * hd; hy -= ny * hd; hz -= nz * hd
        val hl = sqrt(hx * hx + hy * hy + hz * hz)
        if (hl > 1e-6f) {
            hx /= hl; hy /= hl; hz /= hl
        }
        p.x = nx; p.y = ny; p.z = nz
        p.hx = hx; p.hy = hy; p.hz = hz

        val c = grid.cellOf(nx, ny, nz)
        if (c != p.cell) {
            // Diagonal step: go through a shared neighbour so ribbons stay 4-connected
            // (a 4-connected path can never slip through another ribbon without touching it).
            if (!grid.isNeighbour(p.cell, c)) {
                val via = bridge(p.cell, c, (px + nx) * 0.5f, (py + ny) * 0.5f, (pz + nz) * 0.5f)
                if (via >= 0) {
                    enterCell(p, via)
                    if (!p.alive) return
                }
            }
            enterCell(p, c)
            if (!p.alive) return
        }
        if (p.trail.isNotEmpty()) appendTrailPoint(p)
    }

    /** A neighbour of [a] that also touches [b], the one nearest the midpoint of the move. */
    private fun bridge(a: Int, b: Int, mx: Float, my: Float, mz: Float): Int {
        var best = -1
        var bestDot = -2f
        for (k in 0..3) {
            val n = grid.nbr[a * 4 + k]
            if (!grid.isNeighbour(n, b)) continue
            val d = grid.cx[n] * mx + grid.cy[n] * my + grid.cz[n] * mz
            if (d > bestDot) {
                bestDot = d
                best = n
            }
        }
        return best
    }

    private fun appendTrailPoint(p: Player) {
        val pts = p.trailPoints
        if (pts.size < 3) {
            pts.add(p.x, p.y, p.z)
            return
        }
        val n = pts.size
        val dx = p.x - pts[n - 3]
        val dy = p.y - pts[n - 2]
        val dz = p.z - pts[n - 1]
        val r = planet.meanR
        val d2 = (dx * dx + dy * dy + dz * dz) * r * r
        if (d2 <= TRAIL_POINT_SPACING * TRAIL_POINT_SPACING) return
        if (n >= 6) {
            // On a straight stretch, slide the last point forward instead of adding one.
            val ax = pts[n - 3] - pts[n - 6]
            val ay = pts[n - 2] - pts[n - 5]
            val az = pts[n - 1] - pts[n - 4]
            val cx = ay * dz - az * dy
            val cy = az * dx - ax * dz
            val cz = ax * dy - ay * dx
            val dot = ax * dx + ay * dy + az * dz
            val la = ax * ax + ay * ay + az * az
            val lb = dx * dx + dy * dy + dz * dz
            if (dot > 0f && cx * cx + cy * cy + cz * cz < 0.0009f * la * lb) {
                pts[n - 3] = p.x
                pts[n - 2] = p.y
                pts[n - 1] = p.z
                return
            }
        }
        pts.add(p.x, p.y, p.z)
    }

    private fun enterCell(p: Player, c: Int) {
        p.cell = c
        val t = trail[c]
        if (t != 0 && t != p.id) {
            val v = player(t)
            if (v.alive && v.shieldTime <= 0f && p.spares != v.id) snip(v, p, Cause.SNIPPED)
        }
        if (owner[c] == p.id) {
            if (p.trail.isNotEmpty()) capture(p, c)
            return
        }
        // Crossing your own ribbon is safe; the cell is already part of it.
        if (trail[c] == p.id) return
        if (p.trail.isEmpty()) {
            p.trailPoints.clear()
            p.trailPoints.add(p.prevX, p.prevY, p.prevZ)
            events.add(WorldEvent.LeftLand(p.id))
        }
        p.trail.add(c)
        // A shielded rival's ribbon keeps its cell; ours just runs across it.
        if (trail[c] == 0) trail[c] = p.id
    }

    // ------------------------------------------------------------------ capture

    private fun capture(p: Player, c: Int) {
        val id = p.id
        val before = counts[id]
        stolen = 0
        changed.clear()
        serial++
        for (k in 0 until p.trail.size) {
            val t = p.trail[k]
            if (trail[t] == id) trail[t] = 0
            if (claim(t, id)) changed.add(t)
        }
        p.trail.clear()
        p.trailPoints.clear()
        p.trailGen++
        fillEnclosed(id)
        stampAndMark(changed, true)
        events.add(WorldEvent.Captured(id, counts[id] - before, serial, grid.cx[c], grid.cy[c], grid.cz[c], stolen))
        killLandless(p)
    }

    /**
     * Claims for [id] every region its land cuts off: the cells it doesn't own split into
     * connected regions, and all but the largest become its land.
     */
    private fun fillEnclosed(id: Int) {
        markGen++
        compStart.clear()
        var tail = 0
        var biggest = -1
        var biggestSize = -1
        for (s in 0 until size) {
            if (owner[s] == id || mark[s] == markGen) continue
            val start = tail
            compStart.add(start)
            mark[s] = markGen
            queue[tail++] = s
            var head = start
            while (head < tail) {
                val c = queue[head++]
                val o = c * 4
                for (k in 0..3) {
                    val n = grid.nbr[o + k]
                    if (owner[n] != id && mark[n] != markGen) {
                        mark[n] = markGen
                        queue[tail++] = n
                    }
                }
            }
            val len = tail - start
            if (len > biggestSize) {
                biggestSize = len
                biggest = compStart.size - 1
            }
        }
        if (compStart.size <= 1) return
        for (k in 0 until compStart.size) {
            if (k == biggest) continue
            val a = compStart[k]
            val b = if (k + 1 < compStart.size) compStart[k + 1] else tail
            for (q in a until b) {
                val c = queue[q]
                if (claim(c, id)) changed.add(c)
            }
        }
    }

    private fun claim(i: Int, id: Int): Boolean {
        val old = owner[i]
        if (old == id) return false
        if (old > 0) {
            counts[old]--
            stolen++
        }
        owner[i] = id
        counts[id]++
        return true
    }

    private fun stampAndMark(list: IntList, stampIt: Boolean) {
        val nn = grid.n * grid.n
        for (k in 0 until list.size) {
            val c = list[k]
            if (stampIt) stamp[c] = serial
            dirtyFaces = dirtyFaces or (1 shl (c / nn))
        }
    }

    private fun killLandless(by: Player?) {
        for (i in players.indices) {
            val o = players[i]
            if (o !== by && o.alive && counts[o.id] == 0) snip(o, by, Cause.SURROUNDED)
        }
    }

    /** Claims a disc of land for [p] (Paint Bomb, Ink Burst). Returns the cells gained. */
    fun claimDisc(p: Player, fx: Float, fy: Float, fz: Float, r: Float): Int {
        if (!p.alive) return 0
        val id = p.id
        val before = counts[id]
        stolen = 0
        changed.clear()
        serial++
        markGen++
        planet.disc(fx, fy, fz, r, disc, mark, markGen)
        for (k in 0 until disc.size) {
            val i = disc[k]
            // Ribbons stay ribbons: ours closes normally once we fly onto the new land.
            if (trail[i] != 0) continue
            if (claim(i, id)) changed.add(i)
        }
        fillEnclosed(id)
        stampAndMark(changed, true)
        val gained = counts[id] - before
        events.add(WorldEvent.Captured(id, gained, serial, fx, fy, fz, stolen))
        killLandless(p)
        return gained
    }

    // ------------------------------------------------------------------ popping

    /** Pops [victim]. A living [killer] inherits its ribbon, its land and anything that now encloses. */
    fun snip(victim: Player, killer: Player?, cause: Cause) {
        if (!victim.alive) return
        victim.alive = false
        victim.deathCause = cause
        victim.killer = killer?.id ?: 0
        victim.deathX = victim.x
        victim.deathY = victim.y
        victim.deathZ = victim.z
        val heir = if (killer != null && killer !== victim && killer.alive) killer else null
        val before = if (heir != null) counts[heir.id] else 0
        stolen = 0
        changed.clear()
        if (heir != null) serial++
        for (k in 0 until victim.trail.size) {
            val c = victim.trail[k]
            if (trail[c] == victim.id) trail[c] = 0
            if (heir != null && claim(c, heir.id)) changed.add(c)
        }
        victim.trail.clear()
        victim.trailPoints.clear()
        victim.trailGen++
        if (victim.isHuman) victim.lostCells.clear()
        val vid = victim.id
        for (i in owner.indices) {
            if (owner[i] != vid) continue
            if (victim.isHuman) victim.lostCells.add(i)
            if (heir != null) {
                owner[i] = heir.id
                counts[heir.id]++
            } else {
                owner[i] = 0
            }
            changed.add(i)
        }
        counts[vid] = 0
        if (heir != null) fillEnclosed(heir.id)
        stampAndMark(changed, heir != null)
        if (killer != null && killer !== victim) killer.snips++
        val gained = if (heir != null) counts[heir.id] - before else 0
        events.add(WorldEvent.Snipped(vid, killer?.id ?: 0, cause, victim.x, victim.y, victim.z, gained))
        if (heir != null && gained > 0) events.add(WorldEvent.Captured(heir.id, gained, serial, victim.x, victim.y, victim.z, gained))
        if (heir != null) killLandless(heir)
    }

    // ------------------------------------------------------------------ spawning

    /** Puts [p] down on a fresh disc of land (radius in cells) centred on [cell]. */
    fun spawnAt(p: Player, cell: Int, radius: Int) {
        changed.clear()
        serial++
        stolen = 0
        val x = grid.cx[cell]
        val y = grid.cy[cell]
        val z = grid.cz[cell]
        markGen++
        planet.disc(x, y, z, radius + 0.3f, disc, mark, markGen)
        for (k in 0 until disc.size) {
            val i = disc[k]
            if (trail[i] != 0) continue
            if (claim(i, p.id)) changed.add(i)
        }
        stampAndMark(changed, true)
        place(p, cell)
        events.add(WorldEvent.Spawned(p.id))
        killLandless(p)
    }

    private fun place(p: Player, cell: Int) {
        p.x = grid.cx[cell]
        p.y = grid.cy[cell]
        p.z = grid.cz[cell]
        p.prevX = p.x
        p.prevY = p.y
        p.prevZ = p.z
        p.cell = cell
        p.homeCell = cell
        p.trail.clear()
        p.trailPoints.clear()
        p.trailGen++
        p.killer = 0
        p.speedTime = 0f
        p.frozenTime = 0f
        p.turn = 0f
        p.alive = true
        // start heading "up" the object (toward +y), or sideways at the poles
        var ux = 0f
        var uy = 1f
        var uz = 0f
        if (abs(p.y) > 0.92f) {
            uy = 0f
            uz = 1f
        }
        val d = ux * p.x + uy * p.y + uz * p.z
        ux -= p.x * d; uy -= p.y * d; uz -= p.z * d
        val l = sqrt(ux * ux + uy * uy + uz * uz)
        p.hx = ux / l; p.hy = uy / l; p.hz = uz / l
        p.tx = p.hx; p.ty = p.hy; p.tz = p.hz
    }

    /**
     * A free, roomy cell for a respawn: no land or ribbon around it, away from every plane and at
     * least [avoidDist] (world units) from the direction ([ax], [ay], [az]). Constraints relax if
     * the board is crowded.
     */
    fun findSpawnCell(radius: Int, ax: Float, ay: Float, az: Float, avoidDist: Float): Int {
        var best = -1
        var bestScore = -Float.MAX_VALUE
        for (attempt in 0 until 160) {
            val c = rng.nextInt(size)
            val x = grid.cx[c]
            val y = grid.cy[c]
            val z = grid.cz[c]
            if (!areaFree(x, y, z, radius + 1f)) continue
            val da = planet.dist(x, y, z, ax, ay, az)
            val need = if (attempt < 110) avoidDist else avoidDist * 0.5f
            if (da < need) continue
            var near = 60f
            for (o in players) {
                if (!o.alive) continue
                near = min(near, planet.dist(o.x, o.y, o.z, x, y, z))
            }
            if (near < 8f && attempt < 110) continue
            val score = min(da, 40f) * 0.5f + near + rng.nextFloat() * 4f
            if (score > bestScore) {
                bestScore = score
                best = c
            }
        }
        if (best >= 0) return best
        for (attempt in 0 until 300) {
            val c = rng.nextInt(size)
            if (trail[c] == 0 && owner[c] == 0) return c
        }
        return rng.nextInt(size)
    }

    private fun areaFree(x: Float, y: Float, z: Float, r: Float): Boolean {
        markGen++
        planet.disc(x, y, z, r, disc, mark, markGen)
        for (k in 0 until disc.size) {
            val i = disc[k]
            if (owner[i] != 0 || trail[i] != 0) return false
        }
        return true
    }

    /**
     * Brings the player back with the land they held, minus what others took since (what the
     * popper inherited comes back). Falls back to a fresh spawn if almost nothing is left.
     */
    fun revive(p: Player, killerId: Int) {
        changed.clear()
        serial++
        stolen = 0
        var restored = 0
        for (k in 0 until p.lostCells.size) {
            val i = p.lostCells[k]
            if (trail[i] != 0) continue
            if (owner[i] != 0 && owner[i] != killerId) continue
            if (claim(i, p.id)) {
                changed.add(i)
                restored++
            }
        }
        stampAndMark(changed, true)
        if (restored < 12) {
            val cell = findSpawnCell(4, p.deathX, p.deathY, p.deathZ, 0f)
            spawnAt(p, cell, 4)
        } else {
            var best = -1
            var bestScore = -1
            for (k in 0 until p.lostCells.size) {
                val i = p.lostCells[k]
                if (owner[i] != p.id) continue
                var score = 0
                for (a in 0..3) {
                    val n = grid.nbr[i * 4 + a]
                    if (owner[n] == p.id) score++
                    for (b in 0..3) if (owner[grid.nbr[n * 4 + b]] == p.id) score++
                }
                if (score > bestScore) {
                    bestScore = score
                    best = i
                }
            }
            place(p, best)
            events.add(WorldEvent.Spawned(p.id))
        }
        p.shieldTime = 3f
        killLandless(p)
    }

    // ------------------------------------------------------------------ pickups and hazards

    fun addPickup(type: PickupType, x: Float, y: Float, z: Float): Pickup {
        val pk = Pickup(type, x, y, z)
        pickups.add(pk)
        return pk
    }

    fun activePickups(): Int {
        var n = 0
        for (pk in pickups) if (pk.alive && pk.type != PickupType.STAR) n++
        return n
    }

    private fun updatePickups(dt: Float) {
        var i = pickups.size - 1
        while (i >= 0) {
            val pk = pickups[i]
            pk.age += dt
            if (!pk.alive) {
                pk.takenAge += dt
                if (pk.takenAge > 0.7f) pickups.removeAt(i)
                i--
                continue
            }
            for (p in players) {
                if (!p.alive) continue
                if (!p.isHuman && (pk.type == PickupType.STAR || !allowRivalPickups)) continue
                if (planet.dist(p.x, p.y, p.z, pk.x, pk.y, pk.z) < PICK_R) {
                    take(pk, p)
                    break
                }
            }
            i--
        }
    }

    private fun take(pk: Pickup, p: Player) {
        pk.alive = false
        pk.takenAge = 0f
        pk.takenBy = p.id
        events.add(WorldEvent.Picked(p.id, pk.type, pk.x, pk.y, pk.z))
        when (pk.type) {
            PickupType.SPEED -> p.speedTime = 5f
            PickupType.SHIELD -> p.shieldTime = 5f
            PickupType.BOMB -> claimDisc(p, p.x, p.y, p.z, bombRadius)
            PickupType.FREEZE -> for (o in players) if (o !== p && o.alive) o.frozenTime = 4f
            PickupType.STAR -> p.stars++
        }
    }

    private fun updateHazards(dt: Float) {
        for (h in hazards) {
            h.update(dt)
            val c = grid.cellOf(h.x, h.y, h.z)
            hazardCell(h, c)
            for (k in 0..3) hazardCell(h, grid.nbr[c * 4 + k])
        }
    }

    private fun hazardCell(h: Hazard, c: Int) {
        val t = trail[c]
        if (t == 0) return
        if (planet.dist(grid.cx[c], grid.cy[c], grid.cz[c], h.x, h.y, h.z) > HAZARD_R) return
        val v = player(t)
        if (v.alive && v.shieldTime <= 0f) snip(v, null, Cause.HAZARD)
    }

    // ------------------------------------------------------------------ test and tooling hooks

    /** Moves [p] straight through the given cells (tests): each must neighbour the last. */
    fun walkForTest(p: Player, cells: IntArray) {
        for (c in cells) {
            if (!p.alive) return
            p.prevX = p.x; p.prevY = p.y; p.prevZ = p.z
            p.x = grid.cx[c]; p.y = grid.cy[c]; p.z = grid.cz[c]
            enterCell(p, c)
            if (p.alive && p.trail.isNotEmpty()) appendTrailPoint(p)
        }
    }

    companion object {
        const val MAX_PLAYERS = 12
        /** World units (≈ cells) per second for everyone at speed factor 1. */
        const val SPEED = 6.5f
        /** Top turn speed in radians per second. */
        const val TURN_RATE = 20f
        const val TURN_EASE = 26f
        const val SPEED_BOOST = 1.35f
        const val FREEZE_FACTOR = 0.4f
        private const val TRAIL_POINT_SPACING = 0.35f
        private const val PICK_R = 1.15f
        private const val HAZARD_R = 1.05f
    }
}
