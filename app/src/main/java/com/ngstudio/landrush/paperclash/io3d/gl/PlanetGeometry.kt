package com.ngstudio.landrush.paperclash.io3d.gl

import com.ngstudio.landrush.paperclash.io3d.engine.surface.CubeGrid
import com.ngstudio.landrush.paperclash.io3d.engine.surface.DecorKind
import com.ngstudio.landrush.paperclash.io3d.engine.surface.Planet
import com.ngstudio.landrush.paperclash.io3d.game.Palette
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * The CPU half of a [PlanetBoard], built on a worker thread (no GL calls):
 * - the object's surface mesh (6 faces of [MESH]² quads, smooth normals that agree across face
 *   seams, uvs into the paint atlas);
 * - the padded paint-atlas layout: each cube face is a tile carrying [PAD] cells of its
 *   neighbours, so the smoothing bake is seamless;
 * - the ornaments (eyes, beaks, stems, rings) as one coloured mesh.
 */
class PlanetGeometry(val planet: Planet) {
    val grid: CubeGrid = planet.grid
    val n = grid.n

    /** Tile edge in cells (face + padding on both sides) and the atlas size in cells. */
    val tile = n + 2 * PAD
    val atlasW = 3 * tile
    val atlasH = 2 * tile

    /** Cell shown at every atlas texel of every tile: [face·tile² + b·tile + a]. */
    val tileMap = IntArray(6 * tile * tile)

    /** Surface mesh: x, y, z, nx, ny, nz, u, v per vertex, and its triangles. */
    val mesh: FloatArray
    val meshIndex: ShortArray

    /** Ornaments: x, y, z, nx, ny, nz, r, g, b per vertex (triangle list). */
    val decor: FloatArray

    private val tmp = FloatArray(3)
    private val scratch = FloatArray(3)

    // ornament build buffer (declared before init, which uses it)
    private var dv = FloatArray(4096)
    private var dn = 0

    init {
        val d = FloatArray(3)
        for (f in 0 until 6) {
            for (b in 0 until tile) {
                for (a in 0 until tile) {
                    val i = a - PAD
                    val j = b - PAD
                    tileMap[(f * tile + b) * tile + a] = if (i in 0 until n && j in 0 until n) {
                        f * n * n + j * n + i
                    } else {
                        grid.dirAt(f, i + 0.5f, j + 0.5f, d)
                        grid.cellOf(d[0], d[1], d[2])
                    }
                }
            }
        }

        val stride = MESH + 1
        mesh = FloatArray(6 * stride * stride * 8)
        var o = 0
        val nrm = FloatArray(3)
        for (f in 0 until 6) {
            val tx = f % 3
            val ty = f / 3
            for (l in 0..MESH) {
                for (k in 0..MESH) {
                    CubeGrid.dir(f, k.toFloat(), l.toFloat(), MESH, d)
                    val r = planet.radiusAt(d[0], d[1], d[2], scratch)
                    normalAt(d[0], d[1], d[2], nrm)
                    mesh[o++] = d[0] * r
                    mesh[o++] = d[1] * r
                    mesh[o++] = d[2] * r
                    mesh[o++] = nrm[0]
                    mesh[o++] = nrm[1]
                    mesh[o++] = nrm[2]
                    val u = k.toFloat() / MESH * n
                    val v = l.toFloat() / MESH * n
                    mesh[o++] = (tx * tile + PAD + u) / atlasW
                    mesh[o++] = (ty * tile + PAD + v) / atlasH
                }
            }
        }
        meshIndex = ShortArray(6 * MESH * MESH * 6)
        var q = 0
        for (f in 0 until 6) {
            val base = f * stride * stride
            for (l in 0 until MESH) {
                for (k in 0 until MESH) {
                    val v00 = base + l * stride + k
                    val v10 = v00 + 1
                    val v01 = v00 + stride
                    val v11 = v01 + 1
                    // cross(U, V) = N on every face, so this winding faces outward
                    meshIndex[q++] = v00.toShort(); meshIndex[q++] = v10.toShort(); meshIndex[q++] = v11.toShort()
                    meshIndex[q++] = v00.toShort(); meshIndex[q++] = v11.toShort(); meshIndex[q++] = v01.toShort()
                }
            }
        }
        decor = buildDecor()
    }

    /** World surface point along a unit direction. */
    fun surface(x: Float, y: Float, z: Float, out: FloatArray, o: Int = 0) {
        val r = planet.radiusAt(x, y, z, scratch)
        out[o] = x * r; out[o + 1] = y * r; out[o + 2] = z * r
    }

    /** Smooth outward surface normal along a unit direction (same answer from any face). */
    fun normalAt(x: Float, y: Float, z: Float, out: FloatArray) {
        // any tangent basis gives the same normal
        var ax = 0f
        var ay = 1f
        var az = 0f
        if (abs(y) > 0.9f) {
            ax = 1f; ay = 0f
        }
        var t1x = ay * z - az * y
        var t1y = az * x - ax * z
        var t1z = ax * y - ay * x
        val l1 = sqrt(t1x * t1x + t1y * t1y + t1z * t1z)
        t1x /= l1; t1y /= l1; t1z /= l1
        val t2x = y * t1z - z * t1y
        val t2y = z * t1x - x * t1z
        val t2z = x * t1y - y * t1x
        val e = 0.012f
        val p = FloatArray(12)
        surfDir(x + t1x * e, y + t1y * e, z + t1z * e, p, 0)
        surfDir(x - t1x * e, y - t1y * e, z - t1z * e, p, 3)
        surfDir(x + t2x * e, y + t2y * e, z + t2z * e, p, 6)
        surfDir(x - t2x * e, y - t2y * e, z - t2z * e, p, 9)
        val ux = p[0] - p[3]; val uy = p[1] - p[4]; val uz = p[2] - p[5]
        val vx = p[6] - p[9]; val vy = p[7] - p[10]; val vz = p[8] - p[11]
        var nx = uy * vz - uz * vy
        var ny = uz * vx - ux * vz
        var nz = ux * vy - uy * vx
        if (nx * x + ny * y + nz * z < 0f) {
            nx = -nx; ny = -ny; nz = -nz
        }
        val l = sqrt(nx * nx + ny * ny + nz * nz)
        if (l < 1e-8f) {
            out[0] = x; out[1] = y; out[2] = z
        } else {
            out[0] = nx / l; out[1] = ny / l; out[2] = nz / l
        }
    }

    private fun surfDir(x: Float, y: Float, z: Float, out: FloatArray, o: Int) {
        val l = sqrt(x * x + y * y + z * z)
        surface(x / l, y / l, z / l, out, o)
    }

    // ------------------------------------------------------------------ ornaments

    private fun put(x: Float, y: Float, z: Float, nx: Float, ny: Float, nz: Float, c: Int) {
        if (dn + 9 > dv.size) dv = dv.copyOf(dv.size * 2)
        dv[dn++] = x; dv[dn++] = y; dv[dn++] = z
        dv[dn++] = nx; dv[dn++] = ny; dv[dn++] = nz
        dv[dn++] = Palette.r(c); dv[dn++] = Palette.g(c); dv[dn++] = Palette.b(c)
    }

    private fun buildDecor(): FloatArray {
        val s = planet.scale
        val w = FloatArray(3)
        val foot = FloatArray(3)
        val nrm = FloatArray(3)
        for (dec in planet.solid.decor) {
            planet.toWorld(dec.x, dec.y, dec.z, w)
            val size = dec.size * s
            when (dec.kind) {
                DecorKind.RING -> ring(w[0], w[1], w[2], dec.extent * s, size, dec.color)
                else -> {
                    surface(w[0], w[1], w[2], foot)
                    normalAt(w[0], w[1], w[2], nrm)
                    when (dec.kind) {
                        DecorKind.EYE -> {
                            val cx = foot[0] + nrm[0] * size * 0.35f
                            val cy = foot[1] + nrm[1] * size * 0.35f
                            val cz = foot[2] + nrm[2] * size * 0.35f
                            ellipsoid(cx, cy, cz, nrm, size, size, size * 0.8f, 0xFFFFFFFF.toInt())
                            ellipsoid(cx + nrm[0] * size * 0.55f, cy + nrm[1] * size * 0.55f, cz + nrm[2] * size * 0.55f, nrm,
                                size * 0.55f, size * 0.55f, size * 0.45f, dec.color)
                            ellipsoid(cx + nrm[0] * size * 0.9f, cy + nrm[1] * size * 0.9f, cz + nrm[2] * size * 0.9f, nrm,
                                size * 0.16f, size * 0.16f, size * 0.12f, 0xFFFFFFFF.toInt())
                        }
                        DecorKind.BALL -> {
                            val lift = size * 0.6f + dec.extent * s
                            ellipsoid(foot[0] + nrm[0] * lift, foot[1] + nrm[1] * lift, foot[2] + nrm[2] * lift, nrm, size, size, size, dec.color)
                        }
                        DecorKind.PIP -> ellipsoid(foot[0], foot[1], foot[2], nrm, size, size, size * 0.35f, dec.color)
                        DecorKind.CONE -> cone(foot, nrm, dec.extent * s, size, dec.color)
                        DecorKind.RING -> {}
                    }
                }
            }
        }
        val out = dv.copyOf(dn)
        dv = FloatArray(0)
        return out
    }

    /** Basis (t1, t2) perpendicular to unit [a]. */
    private fun basis(ax: Float, ay: Float, az: Float, out: FloatArray) {
        var bx = 0f
        var by = 1f
        var bz = 0f
        if (abs(ay) > 0.9f) {
            bx = 1f; by = 0f
        }
        var t1x = by * az - bz * ay
        var t1y = bz * ax - bx * az
        var t1z = bx * ay - by * ax
        val l = sqrt(t1x * t1x + t1y * t1y + t1z * t1z)
        t1x /= l; t1y /= l; t1z /= l
        out[0] = t1x; out[1] = t1y; out[2] = t1z
        out[3] = ay * t1z - az * t1y
        out[4] = az * t1x - ax * t1z
        out[5] = ax * t1y - ay * t1x
    }

    /** An ellipsoid with radii (r1, r2) across and [rn] along the normal [nrm]. */
    private fun ellipsoid(cx: Float, cy: Float, cz: Float, nrm: FloatArray, r1: Float, r2: Float, rn: Float, c: Int) {
        val b = FloatArray(6)
        basis(nrm[0], nrm[1], nrm[2], b)
        val seg = 12
        val rings = 8
        fun pt(i: Int, j: Int, out: FloatArray) {
            val th = PI * j / rings
            val ph = 2 * PI * i / seg
            val st = sin(th).toFloat()
            val ct = cos(th).toFloat()
            val cp = cos(ph).toFloat()
            val sp = sin(ph).toFloat()
            // local (x across, y across, z along normal)
            val lx = st * cp
            val ly = st * sp
            val lz = ct
            out[0] = cx + b[0] * lx * r1 + b[3] * ly * r2 + nrm[0] * lz * rn
            out[1] = cy + b[1] * lx * r1 + b[4] * ly * r2 + nrm[1] * lz * rn
            out[2] = cz + b[2] * lx * r1 + b[5] * ly * r2 + nrm[2] * lz * rn
            // ellipsoid normal ~ local/(r²)
            val nx = lx / r1
            val ny = ly / r2
            val nz = lz / rn
            val wx = b[0] * nx + b[3] * ny + nrm[0] * nz
            val wy = b[1] * nx + b[4] * ny + nrm[1] * nz
            val wz = b[2] * nx + b[5] * ny + nrm[2] * nz
            val l = max(1e-6f, sqrt(wx * wx + wy * wy + wz * wz))
            out[3] = wx / l; out[4] = wy / l; out[5] = wz / l
        }
        val p = Array(4) { FloatArray(6) }
        for (j in 0 until rings) {
            for (i in 0 until seg) {
                pt(i, j, p[0]); pt(i + 1, j, p[1]); pt(i + 1, j + 1, p[2]); pt(i, j + 1, p[3])
                tri(p[0], p[2], p[1], c)
                tri(p[0], p[3], p[2], c)
            }
        }
    }

    private fun tri(a: FloatArray, b: FloatArray, c: FloatArray, col: Int) {
        put(a[0], a[1], a[2], a[3], a[4], a[5], col)
        put(b[0], b[1], b[2], b[3], b[4], b[5], col)
        put(c[0], c[1], c[2], c[3], c[4], c[5], col)
    }

    /** A cone standing on the surface at [foot], pointing along [nrm]. */
    private fun cone(foot: FloatArray, nrm: FloatArray, len: Float, radius: Float, c: Int) {
        val b = FloatArray(6)
        basis(nrm[0], nrm[1], nrm[2], b)
        val seg = 14
        val sink = radius * 0.5f
        val bx = foot[0] - nrm[0] * sink
        val by = foot[1] - nrm[1] * sink
        val bz = foot[2] - nrm[2] * sink
        val tip = floatArrayOf(foot[0] + nrm[0] * len, foot[1] + nrm[1] * len, foot[2] + nrm[2] * len, nrm[0], nrm[1], nrm[2])
        val a = FloatArray(6)
        val e = FloatArray(6)
        for (i in 0 until seg) {
            for ((arr, k) in listOf(a to i, e to i + 1)) {
                val ph = 2 * PI * k / seg
                val cp = cos(ph).toFloat()
                val sp = sin(ph).toFloat()
                val dx = b[0] * cp + b[3] * sp
                val dy = b[1] * cp + b[4] * sp
                val dz = b[2] * cp + b[5] * sp
                arr[0] = bx + dx * radius; arr[1] = by + dy * radius; arr[2] = bz + dz * radius
                val k2 = radius / max(0.01f, len)
                val nx = dx + nrm[0] * k2
                val ny = dy + nrm[1] * k2
                val nz = dz + nrm[2] * k2
                val l = sqrt(nx * nx + ny * ny + nz * nz)
                arr[3] = nx / l; arr[4] = ny / l; arr[5] = nz / l
            }
            tri(a, e, tip, c)
        }
    }

    /** A flat torus around the object, perpendicular to unit axis (ax, ay, az). */
    private fun ring(ax: Float, ay: Float, az: Float, radius: Float, width: Float, c: Int) {
        val b = FloatArray(6)
        basis(ax, ay, az, b)
        val seg = 64
        val tube = 8
        val thick = width * 0.35f
        fun pt(i: Int, j: Int, out: FloatArray) {
            val ph = 2 * PI * i / seg
            val th = 2 * PI * j / tube
            val cp = cos(ph).toFloat(); val sp = sin(ph).toFloat()
            val ct = cos(th).toFloat(); val st = sin(th).toFloat()
            val rx = b[0] * cp + b[3] * sp
            val ry = b[1] * cp + b[4] * sp
            val rz = b[2] * cp + b[5] * sp
            val rr = radius + ct * width
            out[0] = rx * rr + ax * st * thick
            out[1] = ry * rr + ay * st * thick
            out[2] = rz * rr + az * st * thick
            val nx = rx * ct / width + ax * st / thick
            val ny = ry * ct / width + ay * st / thick
            val nz = rz * ct / width + az * st / thick
            val l = sqrt(nx * nx + ny * ny + nz * nz)
            out[3] = nx / l; out[4] = ny / l; out[5] = nz / l
        }
        val p = Array(4) { FloatArray(6) }
        for (i in 0 until seg) {
            for (j in 0 until tube) {
                pt(i, j, p[0]); pt(i + 1, j, p[1]); pt(i + 1, j + 1, p[2]); pt(i, j + 1, p[3])
                tri(p[0], p[1], p[2], c)
                tri(p[0], p[2], p[3], c)
            }
        }
    }

    companion object {
        /** Quads per face edge of the surface mesh (smooth silhouette whatever the cell count). */
        const val MESH = 48
        /** Neighbour cells copied around each face tile (the bake kernel reaches 2). */
        const val PAD = 2
    }
}
