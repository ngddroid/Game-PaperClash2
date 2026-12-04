package com.ngstudio.landrush.paperclash.io3d.engine.surface

import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

enum class SolidCategory(val title: String) {
    BASICS("Basics"),
    TREATS("Treats"),
    ANIMALS("Animals"),
    THINGS("Things"),
    SKY("Sky"),
}

enum class DecorKind { EYE, BALL, CONE, RING, PIP }

/**
 * A render-only ornament on an object (eyes, beaks, stems, a planet's ring). Paint never covers
 * it. [x], [y], [z] is the object-space direction of its foot on the surface; RING uses it as the
 * ring's axis instead. Sizes are in object units (the object is about 1 across).
 */
class Decor(
    val kind: DecorKind,
    x: Float,
    y: Float,
    z: Float,
    val size: Float,
    val color: Int,
    /** CONE: length; RING: radius; BALL: how far it floats off the surface. */
    val extent: Float = 0f,
) {
    val x: Float
    val y: Float
    val z: Float

    init {
        val l = sqrt(x * x + y * y + z * z)
        this.x = x / l
        this.y = y / l
        this.z = z / l
    }
}

/**
 * One playable 3D object: its signed-distance shape, how it may be turned (upright objects only
 * spin around y), a light tint for its material and its ornaments. [tier] 0 = smooth and easy,
 * 2 = bumpy or long.
 */
class SolidDef(
    val id: String,
    val name: String,
    val category: SolidCategory,
    val tier: Int,
    val upright: Boolean,
    val tint: Int,
    val sdf: Sdf3,
    val decor: List<Decor> = emptyList(),
)

/**
 * The object's surface as a radius per direction: every ray from the centre meets the surface
 * once (the outermost hit), sampled on a [RES]-per-face cube grid and read back bilinearly. That
 * makes any object a closed surface the cube-sphere grid can cover.
 */
class SolidShape(val def: SolidDef) {
    private val stride = RES + 1
    private val r = FloatArray(6 * stride * stride)

    /** Surface area in object units² (sets the world scale). */
    val area: Float
    val maxR: Float
    val minR: Float

    init {
        val dir = FloatArray(3)
        var hi = 0f
        var lo = Float.MAX_VALUE
        for (f in 0 until 6) {
            for (l in 0..RES) {
                for (k in 0..RES) {
                    CubeGrid.dir(f, k.toFloat(), l.toFloat(), RES, dir)
                    val rr = trace(dir[0], dir[1], dir[2])
                    r[(f * stride + l) * stride + k] = rr
                    hi = max(hi, rr)
                    lo = min(lo, rr)
                }
            }
        }
        maxR = hi
        minR = lo
        var a = 0.0
        val p = FloatArray(12)
        for (f in 0 until 6) {
            for (l in 0 until RES) {
                for (k in 0 until RES) {
                    point(f, k, l, p, 0)
                    point(f, k + 1, l, p, 3)
                    point(f, k, l + 1, p, 6)
                    point(f, k + 1, l + 1, p, 9)
                    a += triArea(p, 0, 3, 6) + triArea(p, 3, 9, 6)
                }
            }
        }
        area = a.toFloat()
    }

    private fun point(f: Int, k: Int, l: Int, out: FloatArray, o: Int) {
        val d = FloatArray(3)
        CubeGrid.dir(f, k.toFloat(), l.toFloat(), RES, d)
        val rr = r[(f * stride + l) * stride + k]
        out[o] = d[0] * rr; out[o + 1] = d[1] * rr; out[o + 2] = d[2] * rr
    }

    private fun triArea(p: FloatArray, a: Int, b: Int, c: Int): Double {
        val ux = p[b] - p[a]; val uy = p[b + 1] - p[a + 1]; val uz = p[b + 2] - p[a + 2]
        val vx = p[c] - p[a]; val vy = p[c + 1] - p[a + 1]; val vz = p[c + 2] - p[a + 2]
        val cx = uy * vz - uz * vy
        val cy = uz * vx - ux * vz
        val cz = ux * vy - uy * vx
        return 0.5 * sqrt((cx * cx + cy * cy + cz * cz).toDouble())
    }

    /** Distance from the centre to the outermost surface along a unit direction. */
    private fun trace(dx: Float, dy: Float, dz: Float): Float {
        val s = def.sdf
        var t = START
        var d = s.d(dx * t, dy * t, dz * t)
        var guard = 0
        while (d > 0.0015f && guard++ < 400) {
            t -= max(d * 0.7f, 0.002f)
            if (t <= 0.05f) return 0.05f
            d = s.d(dx * t, dy * t, dz * t)
        }
        var inner = t - 0.03f
        var outer = t + 0.03f
        repeat(14) {
            val m = (inner + outer) * 0.5f
            if (s.d(dx * m, dy * m, dz * m) > 0f) outer = m else inner = m
        }
        return (inner + outer) * 0.5f
    }

    /** Object-space radius along a unit direction; [scratch] holds 3 floats (no allocation). */
    fun radius(x: Float, y: Float, z: Float, scratch: FloatArray): Float {
        CubeGrid.coords(x, y, z, RES, scratch)
        return sample(scratch[0].toInt(), scratch[1], scratch[2])
    }

    fun sample(f: Int, u: Float, v: Float): Float {
        val k0 = u.toInt().coerceIn(0, RES - 1)
        val l0 = v.toInt().coerceIn(0, RES - 1)
        val fu = u - k0
        val fv = v - l0
        val o = (f * stride + l0) * stride + k0
        val a = r[o] + (r[o + 1] - r[o]) * fu
        val b = r[o + stride] + (r[o + stride + 1] - r[o + stride]) * fu
        return a + (b - a) * fv
    }

    companion object {
        const val RES = 40
        private const val START = 2.4f
    }
}
