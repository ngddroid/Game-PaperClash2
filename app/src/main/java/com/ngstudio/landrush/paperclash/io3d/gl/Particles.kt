package com.ngstudio.landrush.paperclash.io3d.gl

import com.ngstudio.landrush.paperclash.io3d.game.Palette
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Paper confetti and sparkles: simple physics on the CPU (gravity toward the object, a bounce on its surface,
 * tumbling), drawn as camera-facing quads squashed by their flip phase.
 */
class Particles(capacity: Int = 900) {
    private val cap = capacity
    private val x = FloatArray(cap)
    private val y = FloatArray(cap)
    private val z = FloatArray(cap)
    private val vx = FloatArray(cap)
    private val vy = FloatArray(cap)
    private val vz = FloatArray(cap)
    private val rot = FloatArray(cap)
    private val spin = FloatArray(cap)
    private val flip = FloatArray(cap)
    private val flipSpeed = FloatArray(cap)
    private val life = FloatArray(cap)
    private val maxLife = FloatArray(cap)
    private val size = FloatArray(cap)
    private val color = IntArray(cap)
    private val kind = IntArray(cap)
    private var count = 0
    private var seed = 1234567

    /** Fraction of the requested amount actually spawned (lower on battery-saving quality). */
    var density = 1f

    private fun rnd(): Float {
        seed = seed * 1103515245 + 12345
        return ((seed ushr 8) and 0xFFFF) / 65535f
    }

    private fun spawn(px: Float, py: Float, pz: Float, svx: Float, svy: Float, svz: Float, c: Int, k: Int, s: Float, l: Float) {
        if (count >= cap) return
        val i = count++
        x[i] = px; y[i] = py; z[i] = pz
        vx[i] = svx; vy[i] = svy; vz[i] = svz
        rot[i] = rnd() * 6.28f
        spin[i] = (rnd() - 0.5f) * 14f
        flip[i] = rnd() * 6.28f
        flipSpeed[i] = 6f + rnd() * 10f
        life[i] = l
        maxLife[i] = l
        size[i] = s
        color[i] = c
        kind[i] = k
    }

    private val tb = FloatArray(9)

    /** Up (radial) and a tangent basis at a world point: tb[0..2] up, [3..5] t1, [6..8] t2. */
    private fun frame(px: Float, py: Float, pz: Float) {
        val l = maxOf(1e-5f, kotlin.math.sqrt(px * px + py * py + pz * pz))
        val ux = px / l
        val uy = py / l
        val uz = pz / l
        var ax = 0f
        var ay = 1f
        var az = 0f
        if (abs(uy) > 0.9f) {
            ax = 1f; ay = 0f
        }
        var t1x = ay * uz - az * uy
        var t1y = az * ux - ax * uz
        var t1z = ax * uy - ay * ux
        val tl = kotlin.math.sqrt(t1x * t1x + t1y * t1y + t1z * t1z)
        t1x /= tl; t1y /= tl; t1z /= tl
        tb[0] = ux; tb[1] = uy; tb[2] = uz
        tb[3] = t1x; tb[4] = t1y; tb[5] = t1z
        tb[6] = uy * t1z - uz * t1y
        tb[7] = uz * t1x - ux * t1z
        tb[8] = ux * t1y - uy * t1x
    }

    private fun launch(px: Float, py: Float, pz: Float, a: Float, sp: Float, upV: Float, c: Int, k: Int, s: Float, l: Float) {
        val ca = cos(a) * sp
        val sa = sin(a) * sp
        spawn(px, py, pz,
            tb[3] * ca + tb[6] * sa + tb[0] * upV,
            tb[4] * ca + tb[7] * sa + tb[1] * upV,
            tb[5] * ca + tb[8] * sa + tb[2] * upV, c, k, s, l)
    }

    /** Confetti burst from a world point (captures, snips). */
    fun burst(px: Float, py: Float, pz: Float, n: Int, colors: IntArray, power: Float) {
        val count = (n * density).toInt()
        frame(px, py, pz)
        for (k in 0 until count) {
            val c = colors[(rnd() * colors.size).toInt().coerceIn(0, colors.size - 1)]
            launch(px, py, pz, rnd() * 6.28f, (2f + rnd() * 5f) * power, 4f + rnd() * 7f * power, c,
                if (rnd() < 0.6f) 0 else 1, 0.22f + rnd() * 0.22f, 1.2f + rnd() * 0.9f)
        }
    }

    /** Confetti strewn along a closed ribbon (world points, x y z), rising a little. */
    fun along(pts: FloatArray, size: Int, color: Int, every: Int) {
        var i = 0
        while (i + 2 < size) {
            if (rnd() < density) {
                frame(pts[i], pts[i + 1], pts[i + 2])
                launch(pts[i], pts[i + 1], pts[i + 2], rnd() * 6.28f, rnd() * 1.4f, 3f + rnd() * 4f,
                    if (rnd() < 0.5f) color else 0xFFFFFFFF.toInt(), if (rnd() < 0.5f) 0 else 1, 0.18f + rnd() * 0.16f, 0.9f + rnd() * 0.6f)
            }
            i += every * 3
        }
    }

    /** White twinkles (pickups, stars). */
    fun sparkle(px: Float, py: Float, pz: Float, n: Int, c: Int) {
        frame(px, py, pz)
        for (k in 0 until n) {
            launch(px, py, pz, rnd() * 6.28f, 1f + rnd() * 3f, 2f + rnd() * 3f, c, 2, 0.35f + rnd() * 0.3f, 0.6f + rnd() * 0.4f)
        }
    }

    /** Surface the scraps land on (radial gravity toward the object's centre at the origin). */
    var ground: GroundHeight? = null

    fun update(dt: Float) {
        val g = ground
        var i = 0
        while (i < count) {
            life[i] -= dt
            if (life[i] <= 0f) {
                val last = count - 1
                if (i != last) copy(last, i)
                count--
                continue
            }
            val r = maxOf(1e-4f, kotlin.math.sqrt(x[i] * x[i] + y[i] * y[i] + z[i] * z[i]))
            val ux = x[i] / r
            val uy = y[i] / r
            val uz = z[i] / r
            val drag = if (kind[i] == 2) 0.9f else 0.97f
            vx[i] *= drag
            vy[i] *= drag
            vz[i] *= drag
            val grav = (if (kind[i] == 2) 6f else 14f) * dt
            vx[i] -= ux * grav
            vy[i] -= uy * grav
            vz[i] -= uz * grav
            var radial = vx[i] * ux + vy[i] * uy + vz[i] * uz
            if (kind[i] != 2 && radial < -3f) {
                // paper flutters down slowly
                val cut = -3f - radial
                vx[i] += ux * cut; vy[i] += uy * cut; vz[i] += uz * cut
                radial = -3f
            }
            x[i] += vx[i] * dt
            y[i] += vy[i] * dt
            z[i] += vz[i] * dt
            if (g != null) {
                val floorR = g.at(x[i], y[i], z[i]) + 0.02f
                val nr = kotlin.math.sqrt(x[i] * x[i] + y[i] * y[i] + z[i] * z[i])
                if (nr < floorR) {
                    val k = floorR / maxOf(1e-4f, nr)
                    x[i] *= k; y[i] *= k; z[i] *= k
                    val rv = vx[i] * ux + vy[i] * uy + vz[i] * uz
                    // bounce the radial part, damp the rest
                    val bounce = abs(rv) * 0.25f - rv
                    vx[i] = (vx[i] + ux * bounce) * 0.6f
                    vy[i] = (vy[i] + uy * bounce) * 0.6f
                    vz[i] = (vz[i] + uz * bounce) * 0.6f
                    spin[i] *= 0.5f
                    flipSpeed[i] *= 0.4f
                }
            }
            rot[i] += spin[i] * dt
            flip[i] += flipSpeed[i] * dt
            i++
        }
    }

    private fun copy(from: Int, to: Int) {
        x[to] = x[from]; y[to] = y[from]; z[to] = z[from]
        vx[to] = vx[from]; vy[to] = vy[from]; vz[to] = vz[from]
        rot[to] = rot[from]; spin[to] = spin[from]; flip[to] = flip[from]; flipSpeed[to] = flipSpeed[from]
        life[to] = life[from]; maxLife[to] = maxLife[from]; size[to] = size[from]; color[to] = color[from]; kind[to] = kind[from]
    }

    fun draw(batch: SpriteBatch, atlas: Atlas) {
        if (count == 0) return
        val square = atlas.sprite("confetti_square")
        val strip = atlas.sprite("confetti_strip")
        val sparkle = atlas.sprite("sparkle")
        val tex = atlas.texture
        for (i in 0 until count) {
            val t = life[i] / maxLife[i]
            val a = (t * 3f).coerceAtMost(1f)
            val c = color[i]
            val s = size[i]
            when (kind[i]) {
                2 -> batch.billboard(tex, sparkle, x[i], y[i], z[i], s * t, s * t, rot[i], Palette.r(c), Palette.g(c), Palette.b(c), a)
                else -> {
                    val sq = if (kind[i] == 0) square else strip
                    val f = 0.25f + 0.75f * abs(cos(flip[i]))
                    val shade = 0.82f + 0.18f * abs(sin(flip[i]))
                    batch.billboard(tex, sq, x[i], y[i], z[i], s * f * (if (kind[i] == 1) 0.5f else 1f), s * (if (kind[i] == 1) 1.4f else 1f),
                        rot[i], Palette.r(c) * shade, Palette.g(c) * shade, Palette.b(c) * shade, a)
                }
            }
        }
    }

    fun clear() {
        count = 0
    }
}
