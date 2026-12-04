package com.ngstudio.landrush.paperclash.io3d.engine.surface

import com.ngstudio.landrush.paperclash.io3d.engine.core.Rng
import kotlin.math.acos
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/** How a level turns its object: yaw (around y), then a tilt; upright objects only tilt a little. */
data class SolidVariant(val yawDeg: Float = 0f, val pitchDeg: Float = 0f, val rollDeg: Float = 0f, val seed: Int = 0)

/**
 * A ready-to-play 3D board: an object ([solid]) turned by [variant], covered by a cube-sphere
 * [grid], scaled so one cell is about one world unit². Positions are unit directions from the
 * object's centre; [radiusAt] turns a direction into a surface distance (world units).
 */
class Planet(
    val solid: SolidDef,
    val shape: SolidShape,
    val grid: CubeGrid,
    val variant: SolidVariant,
    players: Int,
    startRadius: Int,
    seed: Long,
) {
    val cells = grid.cells
    val area = cells

    /** World units per object unit. */
    val scale: Float = sqrt(cells / shape.area)

    /** Object → world rotation (row-major 3×3); world → object is its transpose. */
    val rot = FloatArray(9)

    /** World radius at every cell centre. */
    val cellR = FloatArray(cells)
    val meanR: Float
    val maxR: Float

    /** Starting cells, index 0 = the player. */
    val spawns: IntArray

    private val scratch = FloatArray(3)

    init {
        buildRotation()
        var sum = 0.0
        var hi = 0f
        for (c in 0 until cells) {
            val r = radiusAt(grid.cx[c], grid.cy[c], grid.cz[c])
            cellR[c] = r
            sum += r
            hi = max(hi, r)
        }
        meanR = (sum / cells).toFloat()
        maxR = hi
        spawns = placeSpawns(players, startRadius, Rng(seed xor 0x5A17L))
    }

    private fun buildRotation() {
        val y = Math.toRadians(variant.yawDeg.toDouble())
        val p = Math.toRadians(variant.pitchDeg.toDouble())
        val r = Math.toRadians(variant.rollDeg.toDouble())
        val cy = cos(y).toFloat(); val sy = sin(y).toFloat()
        val cp = cos(p).toFloat(); val sp = sin(p).toFloat()
        val cr = cos(r).toFloat(); val sr = sin(r).toFloat()
        // R = Ry(yaw) · Rx(pitch) · Rz(roll)
        val ry = floatArrayOf(cy, 0f, sy, 0f, 1f, 0f, -sy, 0f, cy)
        val rx = floatArrayOf(1f, 0f, 0f, 0f, cp, -sp, 0f, sp, cp)
        val rz = floatArrayOf(cr, -sr, 0f, sr, cr, 0f, 0f, 0f, 1f)
        val t = mul(ry, rx)
        val m = mul(t, rz)
        System.arraycopy(m, 0, rot, 0, 9)
    }

    private fun mul(a: FloatArray, b: FloatArray): FloatArray {
        val o = FloatArray(9)
        for (i in 0..2) for (j in 0..2) o[i * 3 + j] = a[i * 3] * b[j] + a[i * 3 + 1] * b[3 + j] + a[i * 3 + 2] * b[6 + j]
        return o
    }

    /** World radius of the surface along a unit world direction. Not thread-safe (own scratch). */
    fun radiusAt(x: Float, y: Float, z: Float): Float = radiusAt(x, y, z, scratch)

    /** Thread-safe variant: the caller supplies 3 floats of scratch space. */
    fun radiusAt(x: Float, y: Float, z: Float, tmp: FloatArray): Float {
        // world → object: transpose
        val ox = rot[0] * x + rot[3] * y + rot[6] * z
        val oy = rot[1] * x + rot[4] * y + rot[7] * z
        val oz = rot[2] * x + rot[5] * y + rot[8] * z
        return shape.radius(ox, oy, oz, tmp) * scale
    }

    /** Object-space direction → world direction. */
    fun toWorld(x: Float, y: Float, z: Float, out: FloatArray, o: Int = 0) {
        out[o] = rot[0] * x + rot[1] * y + rot[2] * z
        out[o + 1] = rot[3] * x + rot[4] * y + rot[5] * z
        out[o + 2] = rot[6] * x + rot[7] * y + rot[8] * z
    }

    /** Surface distance between two unit directions (great-circle angle × mean radius). */
    fun dist(ax: Float, ay: Float, az: Float, bx: Float, by: Float, bz: Float): Float {
        val d = (ax * bx + ay * by + az * bz).coerceIn(-1f, 1f)
        return acos(d) * meanR
    }

    fun cellDist(a: Int, b: Int): Float = dist(grid.cx[a], grid.cy[a], grid.cz[a], grid.cx[b], grid.cy[b], grid.cz[b])

    /** Spread the starting cells as far apart as the object allows (farthest-point sampling). */
    private fun placeSpawns(players: Int, startRadius: Int, rng: Rng): IntArray {
        val out = IntArray(max(1, players))
        // the player starts on the side the camera sees first: +z, a little up
        out[0] = grid.cellOf(0.15f, 0.35f, 1f)
        // nearest-spawn closeness per cell as the largest dot product (cosine of the angle)
        val near = FloatArray(cells) { -2f }
        fun absorb(c: Int) {
            val x = grid.cx[c]
            val y = grid.cy[c]
            val z = grid.cz[c]
            for (k in 0 until cells) {
                val d = grid.cx[k] * x + grid.cy[k] * y + grid.cz[k] * z
                if (d > near[k]) near[k] = d
            }
        }
        absorb(out[0])
        for (i in 1 until out.size) {
            var best = 0
            var bestScore = Float.MAX_VALUE
            for (t in 0 until 400) {
                val c = rng.nextInt(cells)
                val s = near[c] + 0.05f * rng.nextFloat()
                if (s < bestScore) {
                    bestScore = s
                    best = c
                }
            }
            out[i] = best
            absorb(best)
        }
        return out
    }

    /** Cells within [radius] world units of a direction (a round disc on the surface). */
    fun disc(x: Float, y: Float, z: Float, radius: Float, out: com.ngstudio.landrush.paperclash.io3d.engine.core.IntList, mark: IntArray, gen: Int) {
        out.clear()
        val start = grid.cellOf(x, y, z)
        val limit = cos(min(3.1f, (radius + 0.5f) / meanR))
        out.add(start)
        mark[start] = gen
        var head = 0
        while (head < out.size) {
            val c = out[head++]
            for (k in 0..3) {
                val n = grid.nbr[c * 4 + k]
                if (mark[n] == gen) continue
                mark[n] = gen
                if (grid.cx[n] * x + grid.cy[n] * y + grid.cz[n] * z >= limit) out.add(n)
            }
        }
    }
}
