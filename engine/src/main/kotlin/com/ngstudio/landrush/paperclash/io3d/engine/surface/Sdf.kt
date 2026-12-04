package com.ngstudio.landrush.paperclash.io3d.engine.surface

import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin
import kotlin.math.sqrt

/** A 3D signed distance (negative inside). Object space: y up, z toward the viewer. */
fun interface Sdf3 {
    fun d(x: Float, y: Float, z: Float): Float
}

/** A 2D signed distance in the xy plane. */
fun interface Sdf2 {
    fun d(x: Float, y: Float): Float
}

/** Signed-distance building blocks for the 3D objects (after Inigo Quilez's formulas). */
object Sdf {
    fun len(x: Float, y: Float, z: Float) = sqrt(x * x + y * y + z * z)
    fun len(x: Float, y: Float) = sqrt(x * x + y * y)

    fun sphere(r: Float, cx: Float = 0f, cy: Float = 0f, cz: Float = 0f) = Sdf3 { x, y, z -> len(x - cx, y - cy, z - cz) - r }

    fun ellipsoid(rx: Float, ry: Float, rz: Float, cx: Float = 0f, cy: Float = 0f, cz: Float = 0f) = Sdf3 { x0, y0, z0 ->
        val x = x0 - cx
        val y = y0 - cy
        val z = z0 - cz
        val k0 = len(x / rx, y / ry, z / rz)
        val k1 = len(x / (rx * rx), y / (ry * ry), z / (rz * rz))
        if (k1 < 1e-6f) -min(rx, min(ry, rz)) else k0 * (k0 - 1f) / k1
    }

    fun roundBox(bx: Float, by: Float, bz: Float, r: Float, cx: Float = 0f, cy: Float = 0f, cz: Float = 0f) = Sdf3 { x, y, z ->
        val qx = abs(x - cx) - bx + r
        val qy = abs(y - cy) - by + r
        val qz = abs(z - cz) - bz + r
        len(max(qx, 0f), max(qy, 0f), max(qz, 0f)) + min(max(qx, max(qy, qz)), 0f) - r
    }

    fun capsule(ax: Float, ay: Float, az: Float, bx: Float, by: Float, bz: Float, r: Float) = Sdf3 { x, y, z ->
        val pax = x - ax; val pay = y - ay; val paz = z - az
        val bax = bx - ax; val bay = by - ay; val baz = bz - az
        val h = ((pax * bax + pay * bay + paz * baz) / (bax * bax + bay * bay + baz * baz)).coerceIn(0f, 1f)
        len(pax - bax * h, pay - bay * h, paz - baz * h) - r
    }

    /** Rounded cylinder along y: radius [ra], half height [h], edge rounding [rb]. */
    fun roundCyl(ra: Float, h: Float, rb: Float, cx: Float = 0f, cy: Float = 0f, cz: Float = 0f) = Sdf3 { x, y, z ->
        val dx = len(x - cx, z - cz) - ra + rb
        val dy = abs(y - cy) - h + rb
        min(max(dx, dy), 0f) + len(max(dx, 0f), max(dy, 0f)) - rb
    }

    /** Round cone along y from radius [r1] at [y0] to radius [r2] at y0 + [h]. */
    fun roundCone(r1: Float, r2: Float, h: Float, y0: Float = 0f, cx: Float = 0f, cz: Float = 0f) = Sdf3 { x, y, z ->
        val b = (r1 - r2) / h
        val a = sqrt(max(0f, 1f - b * b))
        val qx = len(x - cx, z - cz)
        val qy = y - y0
        val k = -b * qx + a * qy
        when {
            k < 0f -> len(qx, qy) - r1
            k > a * h -> len(qx, qy - h) - r2
            else -> qx * a + qy * b - r1
        }
    }

    /** Rounded cone pointing along an arbitrary axis (tails, ears, horns). */
    fun spike(ax: Float, ay: Float, az: Float, bx: Float, by: Float, bz: Float, ra: Float, rb: Float) = Sdf3 { x, y, z ->
        val pax = x - ax; val pay = y - ay; val paz = z - az
        val bax = bx - ax; val bay = by - ay; val baz = bz - az
        val l2 = bax * bax + bay * bay + baz * baz
        val h = ((pax * bax + pay * bay + paz * baz) / l2).coerceIn(0f, 1f)
        len(pax - bax * h, pay - bay * h, paz - baz * h) - (ra + (rb - ra) * h)
    }

    fun octahedron(s: Float, round: Float) = Sdf3 { x, y, z -> (abs(x) + abs(y) + abs(z) - s) * 0.57735f - round }

    /** A 2D shape in the xy plane made puffy: thickness 2·[h], edges rounded by [r]. */
    fun puff(shape: Sdf2, h: Float, r: Float) = Sdf3 { x, y, z ->
        val wx = shape.d(x, y) + r
        val wy = abs(z) - h + r
        min(max(wx, wy), 0f) + len(max(wx, 0f), max(wy, 0f)) - r
    }

    /** Surface of revolution around y from a radius profile, between [y0] and [y1]. */
    fun lathe(y0: Float, y1: Float, round: Float, profile: (Float) -> Float) = Sdf3 { x, y, z ->
        val yy = y.coerceIn(y0, y1)
        val dr = (len(x, z) - profile(yy)) * 0.8f
        val dy = max(y0 - y, y - y1)
        if (dy > 0f) len(max(dr, 0f), dy) - round else max(dr, dy) - round
    }

    /** A rounded tetrahedron (approximate distance). */
    fun tetra(s: Float, round: Float) = Sdf3 { x, y, z ->
        (maxOf(maxOf(-x - y - z, x + y - z), maxOf(-x + y + z, x - y + z)) - s) * 0.57735f - round
    }

    /** Cuts [base] flat below height [y0] (a dome on a flat floor). */
    fun floor(base: Sdf3, y0: Float) = Sdf3 { x, y, z -> max(base.d(x, y, z), y0 - y) }

    fun translate(s: Sdf3, tx: Float, ty: Float, tz: Float) = Sdf3 { x, y, z -> s.d(x - tx, y - ty, z - tz) }

    fun union(vararg s: Sdf3) = Sdf3 { x, y, z ->
        var d = Float.MAX_VALUE
        for (e in s) d = min(d, e.d(x, y, z))
        d
    }

    fun smooth(k: Float, vararg s: Sdf3) = Sdf3 { x, y, z ->
        var d = s[0].d(x, y, z)
        for (i in 1 until s.size) d = smin(d, s[i].d(x, y, z), k)
        d
    }

    fun carve(base: Sdf3, k: Float, vararg holes: Sdf3) = Sdf3 { x, y, z ->
        var d = base.d(x, y, z)
        for (h in holes) d = smax(d, -h.d(x, y, z), k)
        d
    }

    /** Pushes the surface out by [amount]·f(direction) (lobes, ribs, rays). */
    fun bumps(base: Sdf3, amount: Float, f: (Float, Float, Float) -> Float) = Sdf3 { x, y, z ->
        val l = len(x, y, z)
        if (l < 1e-5f) base.d(x, y, z) else base.d(x, y, z) - amount * f(x / l, y / l, z / l)
    }

    fun scaled(s: Sdf3, sx: Float, sy: Float, sz: Float) = Sdf3 { x, y, z -> s.d(x / sx, y / sy, z / sz) * min(sx, min(sy, sz)) }

    fun smin(a: Float, b: Float, k: Float): Float {
        val h = (0.5f + 0.5f * (b - a) / k).coerceIn(0f, 1f)
        return b + (a - b) * h - k * h * (1f - h)
    }

    fun smax(a: Float, b: Float, k: Float): Float = -smin(-a, -b, k)

    // ------------------------------------------------------------------ 2D shapes

    fun circle2(r: Float) = Sdf2 { x, y -> len(x, y) - r }

    /** A star with [points] tips between radii [ri] and [ro] (approximate distance). */
    fun star2(points: Int, ri: Float, ro: Float, sharp: Float = 1.6f) = Sdf2 { x, y ->
        val a = atan2(x, y)
        val t = (0.5f + 0.5f * cos(a * points)).pow(sharp)
        (len(x, y) - (ri + (ro - ri) * t)) * 0.62f
    }

    /** A heart about 1.2 tall, centred. */
    fun heart2() = Sdf2 { x0, y0 ->
        val x = abs(x0) * 0.95f
        val y = y0 * 0.95f + 0.62f
        if (y + x > 1f) {
            len(x - 0.25f, y - 0.75f) - 0.35355f
        } else {
            val d1 = (x * x + (y - 1f) * (y - 1f))
            val m = 0.5f * max(x + y, 0f)
            val d2 = (x - m) * (x - m) + (y - m) * (y - m)
            sqrt(min(d1, d2)) * sign(x - y)
        }
    }

    /** A rounded triangle (point up), circumradius [r]. */
    fun triangle2(r: Float, round: Float) = Sdf2 { x0, y0 ->
        val k = sqrt(3f)
        var x = abs(x0) - r * 0.866f + round
        var y = y0 + r * 0.5f - round * 0.5f
        if (x + k * y > 0f) {
            val nx = (x - k * y) / 2f
            val ny = (-k * x - y) / 2f
            x = nx; y = ny
        }
        x -= x.coerceIn(-2f * (r * 0.866f - round), 0f)
        -len(x, y) * sign(y) - round
    }

    /** Equatorial angle helper for lobes: cos(k·φ) around y. */
    fun lobes(k: Int) = { x: Float, _: Float, z: Float -> cos(atan2(z, x) * k) }

    /** Direction-based spikes along the 3 axes, 6 tips (sun rays use a finer mix). */
    fun rays(k: Int) = { x: Float, y: Float, z: Float ->
        val a = atan2(z, x)
        val b = atan2(y, len(x, z))
        max(0f, cos(a * k) * cos(b * k)).pow(3f)
    }

    fun sinPow(v: Float, p: Float) = abs(sin(v)).pow(p)
}
