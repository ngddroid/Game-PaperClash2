package com.ngstudio.landrush.paperclash.io3d.gl

import android.opengl.Matrix
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

/**
 * Perspective camera set from an eye, a target and an up vector (scenes drive it with their own
 * rigs: riding above a plane on a 3D object, or orbiting the whole object). Adds a decaying shake.
 */
class Camera {
    val view = FloatArray(16)
    val proj = FloatArray(16)
    val vp = FloatArray(16)

    var aspect = 0.5f
    var fovY = 42f

    val eye = FloatArray(3)
    val target = FloatArray(3)
    val up = floatArrayOf(0f, 1f, 0f)

    private var shake = 0f
    private var shakeTime = 0f
    private var clock = 0f

    /** Distance at which [cellsAcross] world units fill the screen width at the target. */
    fun distForWidth(cellsAcross: Float): Float {
        val halfV = tan(Math.toRadians(fovY / 2.0)).toFloat()
        return cellsAcross / (2f * halfV * aspect)
    }

    /** Distance at which a sphere of [radius] fits the screen, keeping [margin] (0..1) of it free. */
    fun distToFitSphere(radius: Float, margin: Float = 0.1f): Float {
        val halfV = Math.toRadians(fovY / 2.0)
        val halfH = kotlin.math.atan(tan(halfV) * aspect)
        val half = minOf(halfV, halfH) * (1f - margin)
        return (radius / sin(half)).toFloat()
    }

    fun shake(amount: Float, time: Float) {
        if (amount > shake) shake = amount
        if (time > shakeTime) shakeTime = time
    }

    /** Advances the shake clock; call once per frame before [lookAt]. */
    fun tick(dt: Float) {
        clock += dt
        if (shakeTime > 0f) {
            shakeTime -= dt
            if (shakeTime <= 0f) shake = 0f
        }
    }

    fun lookAt(ex: Float, ey: Float, ez: Float, tx: Float, ty: Float, tz: Float, ux: Float, uy: Float, uz: Float) {
        var sx = 0f
        var sy = 0f
        var sz = 0f
        if (shake > 0f) {
            sx = (sin(clock * 61.0) * shake).toFloat()
            sy = (cos(clock * 47.0) * shake).toFloat()
            sz = (sin(clock * 53.0 + 1.0) * shake).toFloat()
        }
        eye[0] = ex + sx; eye[1] = ey + sy; eye[2] = ez + sz
        target[0] = tx + sx; target[1] = ty + sy; target[2] = tz + sz
        up[0] = ux; up[1] = uy; up[2] = uz
        val dx = tx - ex
        val dy = ty - ey
        val dz = tz - ez
        val dist = sqrt(dx * dx + dy * dy + dz * dz)
        Matrix.perspectiveM(proj, 0, fovY, aspect, max(0.3f, dist * 0.12f), dist * 3f + 120f)
        Matrix.setLookAtM(view, 0, eye[0], eye[1], eye[2], target[0], target[1], target[2], ux, uy, uz)
        Matrix.multiplyMM(vp, 0, proj, 0, view, 0)
    }

    private val vin = FloatArray(4)
    private val vout = FloatArray(4)

    /** Projects a world point to normalized screen (0..1, y down); returns false if behind. */
    fun project(wx: Float, wy: Float, wz: Float, out: FloatArray): Boolean {
        vin[0] = wx; vin[1] = wy; vin[2] = wz; vin[3] = 1f
        Matrix.multiplyMV(vout, 0, vp, 0, vin, 0)
        if (vout[3] <= 0f) return false
        out[0] = (vout[0] / vout[3]) * 0.5f + 0.5f
        out[1] = 1f - ((vout[1] / vout[3]) * 0.5f + 0.5f)
        return true
    }

    /** Camera right and up vectors in world space (for billboards and screen-relative steering). */
    fun billboardAxes(right: FloatArray, up: FloatArray) {
        right[0] = view[0]; right[1] = view[4]; right[2] = view[8]
        up[0] = view[1]; up[1] = view[5]; up[2] = view[9]
    }

    companion object {
        const val DEG = (180.0 / PI).toFloat()
    }
}
