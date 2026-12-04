package com.ngstudio.landrush.paperclash.io3d.engine.surface

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan
import kotlin.math.floor
import kotlin.math.sqrt
import kotlin.math.tan

/**
 * An equiangular cube-sphere: the unit sphere split into 6 faces of n×n cells of nearly equal size.
 * Cell index = face·n² + row·n + col. Each cell knows its centre direction and its 4 neighbours,
 * found with direction maths, so face seams and the 8 cube corners need no special cases.
 *
 * Face frames (normal N, column axis U, row axis V): a face point is normalize(N + a·U + b·V)
 * with a = tan(u·π/4), b = tan(v·π/4) and u, v in [-1, 1].
 */
class CubeGrid(val n: Int) {
    val cells = 6 * n * n
    private val nn = n * n

    /** Centre direction of every cell (unit vectors). */
    val cx = FloatArray(cells)
    val cy = FloatArray(cells)
    val cz = FloatArray(cells)

    /** Neighbours: [c·4 + k] for k = +col, -col, +row, -row. */
    val nbr = IntArray(cells * 4)

    private val tmp = FloatArray(3)

    init {
        for (f in 0 until 6) {
            for (j in 0 until n) {
                for (i in 0 until n) {
                    val c = f * nn + j * n + i
                    dirAt(f, i + 0.5f, j + 0.5f, tmp)
                    cx[c] = tmp[0]; cy[c] = tmp[1]; cz[c] = tmp[2]
                }
            }
        }
        for (f in 0 until 6) {
            for (j in 0 until n) {
                for (i in 0 until n) {
                    val c = f * nn + j * n + i
                    nbr[c * 4] = if (i + 1 < n) c + 1 else across(f, i + 1.5f, j + 0.5f)
                    nbr[c * 4 + 1] = if (i > 0) c - 1 else across(f, i - 0.5f, j + 0.5f)
                    nbr[c * 4 + 2] = if (j + 1 < n) c + n else across(f, i + 0.5f, j + 1.5f)
                    nbr[c * 4 + 3] = if (j > 0) c - n else across(f, i + 0.5f, j - 0.5f)
                }
            }
        }
    }

    private fun across(f: Int, u: Float, v: Float): Int {
        dirAt(f, u, v, tmp)
        return cellOf(tmp[0], tmp[1], tmp[2])
    }

    fun face(c: Int) = c / nn
    fun col(c: Int) = c % n
    fun row(c: Int) = (c / n) % n

    fun isNeighbour(a: Int, b: Int): Boolean {
        val o = a * 4
        return nbr[o] == b || nbr[o + 1] == b || nbr[o + 2] == b || nbr[o + 3] == b
    }

    /**
     * Direction for face [f] at cell coordinates ([u], [v]) (0..n across the face; values outside
     * extrapolate onto the neighbouring faces' directions).
     */
    fun dirAt(f: Int, u: Float, v: Float, out: FloatArray) = dir(f, u, v, n, out)

    /** The cell a direction points into (the direction need not be normalised). */
    fun cellOf(x: Float, y: Float, z: Float): Int {
        val f = faceOf(x, y, z)
        val o = f * 9
        val dn = x * FRAME[o] + y * FRAME[o + 1] + z * FRAME[o + 2]
        val a = (x * FRAME[o + 3] + y * FRAME[o + 4] + z * FRAME[o + 5]) / dn
        val b = (x * FRAME[o + 6] + y * FRAME[o + 7] + z * FRAME[o + 8]) / dn
        val i = floor((atan(a) / QUARTER_PI + 1f) * 0.5f * n).toInt().coerceIn(0, n - 1)
        val j = floor((atan(b) / QUARTER_PI + 1f) * 0.5f * n).toInt().coerceIn(0, n - 1)
        return f * nn + j * n + i
    }

    /**
     * Face and continuous face coordinates of a direction, in [res] units per face edge
     * (out[0] = face, out[1] = u, out[2] = v, each u, v in 0..res).
     */
    fun faceCoords(x: Float, y: Float, z: Float, res: Int, out: FloatArray) = coords(x, y, z, res, out)

    companion object {
        private const val QUARTER_PI = (PI / 4).toFloat()

        /** Per face: N (3), U (3), V (3). */
        val FRAME = floatArrayOf(
            1f, 0f, 0f, 0f, 0f, -1f, 0f, 1f, 0f, // +X
            -1f, 0f, 0f, 0f, 0f, 1f, 0f, 1f, 0f, // -X
            0f, 1f, 0f, 1f, 0f, 0f, 0f, 0f, -1f, // +Y
            0f, -1f, 0f, 1f, 0f, 0f, 0f, 0f, 1f, // -Y
            0f, 0f, 1f, 1f, 0f, 0f, 0f, 1f, 0f, // +Z
            0f, 0f, -1f, -1f, 0f, 0f, 0f, 1f, 0f, // -Z
        )

        /** Direction on face [f] at coordinates ([u], [v]) measured in [res] units per face edge. */
        fun dir(f: Int, u: Float, v: Float, res: Int, out: FloatArray) {
            val a = tan((u / res * 2f - 1f) * QUARTER_PI)
            val b = tan((v / res * 2f - 1f) * QUARTER_PI)
            val o = f * 9
            val x = FRAME[o] + a * FRAME[o + 3] + b * FRAME[o + 6]
            val y = FRAME[o + 1] + a * FRAME[o + 4] + b * FRAME[o + 7]
            val z = FRAME[o + 2] + a * FRAME[o + 5] + b * FRAME[o + 8]
            val inv = 1f / sqrt(x * x + y * y + z * z)
            out[0] = x * inv; out[1] = y * inv; out[2] = z * inv
        }

        /** Face and coordinates (0..[res]) of a direction; see [CubeGrid.faceCoords]. */
        fun coords(x: Float, y: Float, z: Float, res: Int, out: FloatArray) {
            val f = faceOf(x, y, z)
            val o = f * 9
            val dn = x * FRAME[o] + y * FRAME[o + 1] + z * FRAME[o + 2]
            val a = (x * FRAME[o + 3] + y * FRAME[o + 4] + z * FRAME[o + 5]) / dn
            val b = (x * FRAME[o + 6] + y * FRAME[o + 7] + z * FRAME[o + 8]) / dn
            out[0] = f.toFloat()
            out[1] = ((atan(a) / QUARTER_PI + 1f) * 0.5f * res).coerceIn(0f, res.toFloat())
            out[2] = ((atan(b) / QUARTER_PI + 1f) * 0.5f * res).coerceIn(0f, res.toFloat())
        }

        fun faceOf(x: Float, y: Float, z: Float): Int {
            val ax = abs(x)
            val ay = abs(y)
            val az = abs(z)
            return if (ax >= ay && ax >= az) (if (x > 0f) 0 else 1)
            else if (ay >= az) (if (y > 0f) 2 else 3)
            else (if (z > 0f) 4 else 5)
        }

        private val cache = HashMap<Int, CubeGrid>()

        /** The shared (immutable) grid with [n] cells per face edge. */
        fun of(n: Int): CubeGrid {
            synchronized(cache) { cache[n]?.let { return it } }
            val g = CubeGrid(n)
            synchronized(cache) { return cache.getOrPut(n) { g } }
        }

        /** Cells per face edge for a board of about [cells] cells. */
        fun sizeFor(cells: Int): Int = sqrt(cells / 6.0).toInt().coerceIn(12, 72)
    }
}
