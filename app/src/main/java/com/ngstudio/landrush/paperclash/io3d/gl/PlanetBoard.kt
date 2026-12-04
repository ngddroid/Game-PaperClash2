package com.ngstudio.landrush.paperclash.io3d.gl

import android.opengl.GLES30
import com.ngstudio.landrush.paperclash.io3d.engine.world.World
import com.ngstudio.landrush.paperclash.io3d.game.Palette
import com.ngstudio.landrush.paperclash.io3d.game.Theme
import java.nio.ByteBuffer
import java.nio.FloatBuffer
import java.nio.ShortBuffer
import kotlin.math.max
import kotlin.math.sqrt

/** Radius of the surface something rests on (particles), for a world point. */
fun interface GroundHeight {
    /** Distance from the object's centre to the surface top along the unit direction (x, y, z). */
    fun at(x: Float, y: Float, z: Float): Float
}

/**
 * Everything drawn for one [World] on a 3D object: the themed sky, the object (lit with the
 * theme's material), its ornaments, the paint (a GPU-baked smooth field per cube-face tile, drawn
 * as contact shadow + side + glossy top lifted off the surface) and the raised ribbons.
 * Created and used on the GL thread; the CPU geometry comes from a worker ([PlanetGeometry]).
 */
class PlanetBoard(val world: World, val theme: Theme, val geo: PlanetGeometry) : GroundHeight {
    private val tile = geo.tile
    private val atlasW = geo.atlasW
    private val atlasH = geo.atlasH
    private val fieldW = atlasW * RES
    private val fieldH = atlasH * RES

    private lateinit var pr: BoardPrograms

    private var meshVao = 0
    private var meshVbo = 0
    private var meshIbo = 0
    private var meshIndices = 0
    private var decorVao = 0
    private var decorVbo = 0
    private var decorVerts = 0
    private var ndcVao = 0
    private var ndcVbo = 0
    private var skyVao = 0
    private var ribbonVao = 0
    private var ribbonVbo = 0

    private var ownerTex = 0
    private var stampTex = 0
    private var fieldTex = 0
    private var idsTex = 0
    private var fbo = 0
    var bakeOk = false
        private set

    private val ownerBuf: ByteBuffer = Gl.bytes(tile * tile)
    private val stampBuf: ShortBuffer = Gl.shorts(tile * tile)

    /** Per-player colours (index = player id), floats rgb. */
    private val top = FloatArray(16 * 3)
    private val side = FloatArray(16 * 3)
    private val acc = FloatArray(16 * 3)
    private val pat = FloatArray(16 * 2)

    // capture waves: id, centre (x, y, z, age), strength
    private val waveId = IntArray(8)
    private val wave = FloatArray(8 * 4)
    private val waveStr = FloatArray(8)
    private var waveCount = 0

    private val ribbonData = FloatArray(MAX_RIBBON_VERTS * RIBBON_STRIDE)
    private val ribbonBuf: FloatBuffer = Gl.floats(MAX_RIBBON_VERTS * RIBBON_STRIDE)
    private val ribbonStart = IntArray(16)
    private val ribbonCount = IntArray(16)
    private val pts = FloatArray(4096 * 3)

    var showShadows = true
    private var grain = 0
    private val scratch = FloatArray(3)

    /** Light direction (unit, world) and colour, set by the scene each frame (camera-relative key light). */
    val light = floatArrayOf(-0.4f, 0.5f, 0.75f)
    private val lightCol = FloatArray(3)

    fun create(grain: Int) {
        this.grain = grain
        pr = BoardPrograms.get()
        lightCol[0] = Palette.r(theme.light); lightCol[1] = Palette.g(theme.light); lightCol[2] = Palette.b(theme.light)

        ndcVao = Gl.genVao(); ndcVbo = Gl.genBuffer()
        val q = Gl.floats(8)
        q.put(floatArrayOf(-1f, -1f, 1f, -1f, -1f, 1f, 1f, 1f)).position(0)
        GLES30.glBindVertexArray(ndcVao)
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, ndcVbo)
        GLES30.glBufferData(GLES30.GL_ARRAY_BUFFER, 32, q, GLES30.GL_STATIC_DRAW)
        GLES30.glEnableVertexAttribArray(0)
        GLES30.glVertexAttribPointer(0, 2, GLES30.GL_FLOAT, false, 8, 0)
        GLES30.glBindVertexArray(0)
        skyVao = Gl.genVao()

        uploadMesh()
        uploadDecor()
        createTerritory()

        ribbonVao = Gl.genVao()
        ribbonVbo = Gl.genBuffer()
        GLES30.glBindVertexArray(ribbonVao)
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, ribbonVbo)
        GLES30.glBufferData(GLES30.GL_ARRAY_BUFFER, ribbonData.size * 4, null, GLES30.GL_DYNAMIC_DRAW)
        GLES30.glEnableVertexAttribArray(0)
        GLES30.glVertexAttribPointer(0, 3, GLES30.GL_FLOAT, false, RIBBON_STRIDE * 4, 0)
        GLES30.glEnableVertexAttribArray(1)
        GLES30.glVertexAttribPointer(1, 2, GLES30.GL_FLOAT, false, RIBBON_STRIDE * 4, 12)
        GLES30.glBindVertexArray(0)
        Gl.check("planet.create")
    }

    private fun uploadMesh() {
        val md = geo.mesh
        val mi = geo.meshIndex
        meshIndices = mi.size
        val fb = Gl.floats(md.size)
        fb.put(md).position(0)
        val ib = Gl.shorts(mi.size)
        ib.put(mi).position(0)
        meshVao = Gl.genVao()
        meshVbo = Gl.genBuffer()
        meshIbo = Gl.genBuffer()
        GLES30.glBindVertexArray(meshVao)
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, meshVbo)
        GLES30.glBufferData(GLES30.GL_ARRAY_BUFFER, md.size * 4, fb, GLES30.GL_STATIC_DRAW)
        GLES30.glEnableVertexAttribArray(0)
        GLES30.glVertexAttribPointer(0, 3, GLES30.GL_FLOAT, false, 32, 0)
        GLES30.glEnableVertexAttribArray(1)
        GLES30.glVertexAttribPointer(1, 3, GLES30.GL_FLOAT, false, 32, 12)
        GLES30.glEnableVertexAttribArray(2)
        GLES30.glVertexAttribPointer(2, 2, GLES30.GL_FLOAT, false, 32, 24)
        GLES30.glBindBuffer(GLES30.GL_ELEMENT_ARRAY_BUFFER, meshIbo)
        GLES30.glBufferData(GLES30.GL_ELEMENT_ARRAY_BUFFER, mi.size * 2, ib, GLES30.GL_STATIC_DRAW)
        GLES30.glBindVertexArray(0)
        GLES30.glBindBuffer(GLES30.GL_ELEMENT_ARRAY_BUFFER, 0)
    }

    private fun uploadDecor() {
        val d = geo.decor
        decorVerts = d.size / 9
        if (decorVerts == 0) return
        val fb = Gl.floats(d.size)
        fb.put(d).position(0)
        decorVao = Gl.genVao()
        decorVbo = Gl.genBuffer()
        GLES30.glBindVertexArray(decorVao)
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, decorVbo)
        GLES30.glBufferData(GLES30.GL_ARRAY_BUFFER, d.size * 4, fb, GLES30.GL_STATIC_DRAW)
        GLES30.glEnableVertexAttribArray(0)
        GLES30.glVertexAttribPointer(0, 3, GLES30.GL_FLOAT, false, 36, 0)
        GLES30.glEnableVertexAttribArray(1)
        GLES30.glVertexAttribPointer(1, 3, GLES30.GL_FLOAT, false, 36, 12)
        GLES30.glEnableVertexAttribArray(2)
        GLES30.glVertexAttribPointer(2, 3, GLES30.GL_FLOAT, false, 36, 24)
        GLES30.glBindVertexArray(0)
    }

    // ------------------------------------------------------------------ surface queries

    /** Surface radius along a unit direction. */
    fun radius(x: Float, y: Float, z: Float): Float = world.planet.radiusAt(x, y, z, scratch)

    /** Top of the paint along a unit direction (where planes' shadows and confetti rest). */
    fun groundR(x: Float, y: Float, z: Float): Float = radius(x, y, z) + LAND_H

    override fun at(x: Float, y: Float, z: Float): Float {
        val l = sqrt(x * x + y * y + z * z)
        if (l < 1e-5f) return 0f
        return groundR(x / l, y / l, z / l)
    }

    /** World point [lift] above the surface along a unit direction. */
    fun point(x: Float, y: Float, z: Float, lift: Float, out: FloatArray, o: Int = 0) {
        val r = radius(x, y, z) + lift
        out[o] = x * r; out[o + 1] = y * r; out[o + 2] = z * r
    }

    fun normal(x: Float, y: Float, z: Float, out: FloatArray) = geo.normalAt(x, y, z, out)

    // ------------------------------------------------------------------ territory

    private fun createTerritory() {
        ownerTex = Gl.genTexture()
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, ownerTex)
        Gl.params(linear = false, repeat = false)
        GLES30.glTexStorage2D(GLES30.GL_TEXTURE_2D, 1, GLES30.GL_R8UI, atlasW, atlasH)
        stampTex = Gl.genTexture()
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, stampTex)
        Gl.params(linear = false, repeat = false)
        GLES30.glTexStorage2D(GLES30.GL_TEXTURE_2D, 1, GLES30.GL_R16UI, atlasW, atlasH)
        fieldTex = Gl.genTexture()
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, fieldTex)
        Gl.params(linear = true, repeat = false)
        GLES30.glTexStorage2D(GLES30.GL_TEXTURE_2D, 1, GLES30.GL_RGBA8, fieldW, fieldH)
        idsTex = Gl.genTexture()
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, idsTex)
        Gl.params(linear = false, repeat = false)
        GLES30.glTexStorage2D(GLES30.GL_TEXTURE_2D, 1, GLES30.GL_RG8UI, fieldW, fieldH)

        val f = IntArray(1)
        GLES30.glGenFramebuffers(1, f, 0)
        fbo = f[0]
        GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, fbo)
        GLES30.glFramebufferTexture2D(GLES30.GL_FRAMEBUFFER, GLES30.GL_COLOR_ATTACHMENT0, GLES30.GL_TEXTURE_2D, fieldTex, 0)
        GLES30.glFramebufferTexture2D(GLES30.GL_FRAMEBUFFER, GLES30.GL_COLOR_ATTACHMENT1, GLES30.GL_TEXTURE_2D, idsTex, 0)
        GLES30.glDrawBuffers(2, intArrayOf(GLES30.GL_COLOR_ATTACHMENT0, GLES30.GL_COLOR_ATTACHMENT1), 0)
        bakeOk = GLES30.glCheckFramebufferStatus(GLES30.GL_FRAMEBUFFER) == GLES30.GL_FRAMEBUFFER_COMPLETE
        if (!bakeOk) android.util.Log.e("PaperGL", "territory FBO incomplete")
        GLES30.glClearBufferfv(GLES30.GL_COLOR, 0, floatArrayOf(0f, 0.5f, 0f, 0f), 0)
        GLES30.glClearBufferuiv(GLES30.GL_COLOR, 1, intArrayOf(0, 0, 0, 0), 0)
        GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, 0)
        world.markAllDirty()
    }

    /** Uploads the face tiles that changed (plus their neighbours' borders) and re-bakes them. */
    fun sync(viewW: Int, viewH: Int) {
        if (!world.hasDirty()) return
        val dirty = world.dirtyFaces
        world.clearDirty()
        var tiles = dirty
        for (f in 0 until 6) if (dirty and (1 shl f) != 0) tiles = tiles or (63 and (1 shl (f xor 1)).inv())
        val owner = world.owner
        val stamp = world.stamp
        val map = geo.tileMap
        GLES30.glPixelStorei(GLES30.GL_UNPACK_ALIGNMENT, 1)
        for (f in 0 until 6) {
            if (tiles and (1 shl f) == 0) continue
            ownerBuf.clear()
            stampBuf.clear()
            val o = f * tile * tile
            for (k in 0 until tile * tile) {
                val c = map[o + k]
                ownerBuf.put(owner[c].toByte())
                stampBuf.put((stamp[c] and 0xFFFF).toShort())
            }
            ownerBuf.position(0)
            stampBuf.position(0)
            val x0 = (f % 3) * tile
            val y0 = (f / 3) * tile
            GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, ownerTex)
            GLES30.glTexSubImage2D(GLES30.GL_TEXTURE_2D, 0, x0, y0, tile, tile, GLES30.GL_RED_INTEGER, GLES30.GL_UNSIGNED_BYTE, ownerBuf)
            GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, stampTex)
            GLES30.glTexSubImage2D(GLES30.GL_TEXTURE_2D, 0, x0, y0, tile, tile, GLES30.GL_RED_INTEGER, GLES30.GL_UNSIGNED_SHORT, stampBuf)
        }
        if (!bakeOk) return
        GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, fbo)
        GLES30.glViewport(0, 0, fieldW, fieldH)
        GLES30.glDisable(GLES30.GL_BLEND)
        GLES30.glDisable(GLES30.GL_DEPTH_TEST)
        GLES30.glDisable(GLES30.GL_CULL_FACE)
        GLES30.glEnable(GLES30.GL_SCISSOR_TEST)
        val b = pr.bake
        b.use()
        GLES30.glActiveTexture(GLES30.GL_TEXTURE0)
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, ownerTex)
        GLES30.glUniform1i(b.u("uOwner"), 0)
        GLES30.glUniform1f(b.u("uRes"), RES.toFloat())
        GLES30.glUniform1i(b.u("uTile"), tile)
        GLES30.glBindVertexArray(ndcVao)
        val t = tile * RES
        for (f in 0 until 6) {
            if (tiles and (1 shl f) == 0) continue
            GLES30.glScissor((f % 3) * t, (f / 3) * t, t, t)
            GLES30.glDrawArrays(GLES30.GL_TRIANGLE_STRIP, 0, 4)
        }
        GLES30.glBindVertexArray(0)
        GLES30.glDisable(GLES30.GL_SCISSOR_TEST)
        GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, 0)
        GLES30.glViewport(0, 0, viewW, viewH)
        GLES30.glEnable(GLES30.GL_BLEND)
        Gl.check("planet.bake")
    }

    /** Sets a player's land look: colour, side shade, pattern and its strength. */
    fun setOwnerLook(id: Int, color: Int, accent: Int, pattern: Int, strength: Float) {
        top[id * 3] = Palette.r(color); top[id * 3 + 1] = Palette.g(color); top[id * 3 + 2] = Palette.b(color)
        val sd = Palette.shade(color, 0.7f)
        side[id * 3] = Palette.r(sd); side[id * 3 + 1] = Palette.g(sd); side[id * 3 + 2] = Palette.b(sd)
        acc[id * 3] = Palette.r(accent); acc[id * 3 + 1] = Palette.g(accent); acc[id * 3 + 2] = Palette.b(accent)
        pat[id * 2] = pattern.toFloat()
        pat[id * 2 + 1] = strength
    }

    /** Starts the capture wave for a capture serial at the unit direction (x, y, z). */
    fun addWave(serial: Int, x: Float, y: Float, z: Float, strength: Float) {
        if (waveCount == 8) {
            for (k in 1 until 8) {
                waveId[k - 1] = waveId[k]
                waveStr[k - 1] = waveStr[k]
                for (c in 0..3) wave[(k - 1) * 4 + c] = wave[k * 4 + c]
            }
            waveCount = 7
        }
        point(x, y, z, 0f, scratch)
        waveId[waveCount] = serial and 0xFFFF
        wave[waveCount * 4] = scratch[0]
        wave[waveCount * 4 + 1] = scratch[1]
        wave[waveCount * 4 + 2] = scratch[2]
        wave[waveCount * 4 + 3] = 0f
        waveStr[waveCount] = strength
        waveCount++
    }

    fun updateWaves(dt: Float) {
        var k = 0
        while (k < waveCount) {
            wave[k * 4 + 3] += dt
            if (wave[k * 4 + 3] > WAVE_LIFE) {
                for (j in k + 1 until waveCount) {
                    waveId[j - 1] = waveId[j]
                    waveStr[j - 1] = waveStr[j]
                    for (c in 0..3) wave[(j - 1) * 4 + c] = wave[j * 4 + c]
                }
                waveCount--
            } else k++
        }
    }

    // ------------------------------------------------------------------ drawing

    /**
     * The themed sky behind everything. [scrollX]/[scrollY] slide the decor as the camera turns.
     * Drawn after the object with the depth test on, so only the pixels it leaves free are shaded.
     */
    fun drawSky(time: Float, scrollX: Float, scrollY: Float, aspect: Float) {
        GLES30.glEnable(GLES30.GL_DEPTH_TEST)
        GLES30.glDepthFunc(GLES30.GL_LEQUAL)
        GLES30.glDepthMask(false)
        GLES30.glDisable(GLES30.GL_BLEND)
        val s = pr.sky
        s.use()
        uniform3(s, "uTop", theme.skyTop)
        uniform3(s, "uBottom", theme.skyBottom)
        uniform3(s, "uDecor", theme.decorColor)
        GLES30.glUniform1i(s.u("uKind"), theme.decor.ordinal)
        GLES30.glUniform1f(s.u("uTime"), time)
        GLES30.glUniform2f(s.u("uScroll"), scrollX, scrollY)
        GLES30.glUniform1f(s.u("uAspect"), aspect)
        GLES30.glBindVertexArray(skyVao)
        GLES30.glDrawArrays(GLES30.GL_TRIANGLES, 0, 3)
        GLES30.glBindVertexArray(0)
        GLES30.glDepthMask(true)
        GLES30.glEnable(GLES30.GL_BLEND)
    }

    /** The object and its ornaments (opaque, depth-written, back faces culled). */
    fun drawObject(vp: FloatArray, eye: FloatArray) {
        GLES30.glEnable(GLES30.GL_DEPTH_TEST)
        GLES30.glDepthFunc(GLES30.GL_LEQUAL)
        GLES30.glDepthMask(true)
        GLES30.glDisable(GLES30.GL_BLEND)
        GLES30.glEnable(GLES30.GL_CULL_FACE)
        GLES30.glCullFace(GLES30.GL_BACK)
        val o = pr.obj
        o.use()
        GLES30.glUniformMatrix4fv(o.u("uVP"), 1, false, vp, 0)
        GLES30.glUniform1f(o.u("uLift"), 0f)
        uniform3(o, "uBase", theme.base)
        uniform3(o, "uShade", theme.shadow)
        GLES30.glUniform3fv(o.u("uLightCol"), 1, lightCol, 0)
        val tint = world.planet.solid.tint
        val k = TINT_MIX
        GLES30.glUniform3f(o.u("uTint"), 1f - k + k * Palette.r(tint), 1f - k + k * Palette.g(tint), 1f - k + k * Palette.b(tint))
        GLES30.glUniform3fv(o.u("uLight"), 1, light, 0)
        GLES30.glUniform3f(o.u("uEye"), eye[0], eye[1], eye[2])
        GLES30.glUniform1i(o.u("uMat"), theme.material.ordinal)
        GLES30.glUniform2f(o.u("uCells"), atlasW.toFloat(), atlasH.toFloat())
        GLES30.glActiveTexture(GLES30.GL_TEXTURE1)
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, grain)
        GLES30.glUniform1i(o.u("uGrain"), 1)
        GLES30.glActiveTexture(GLES30.GL_TEXTURE0)
        GLES30.glBindVertexArray(meshVao)
        GLES30.glDrawElements(GLES30.GL_TRIANGLES, meshIndices, GLES30.GL_UNSIGNED_SHORT, 0)
        GLES30.glDisable(GLES30.GL_CULL_FACE)
        if (decorVerts > 0) {
            val d = pr.decor
            d.use()
            GLES30.glUniformMatrix4fv(d.u("uVP"), 1, false, vp, 0)
            GLES30.glUniform3fv(d.u("uLight"), 1, light, 0)
            GLES30.glUniform3fv(d.u("uLightCol"), 1, lightCol, 0)
            GLES30.glUniform3f(d.u("uEye"), eye[0], eye[1], eye[2])
            GLES30.glBindVertexArray(decorVao)
            GLES30.glDrawArrays(GLES30.GL_TRIANGLES, 0, decorVerts)
        }
        GLES30.glBindVertexArray(0)
        GLES30.glEnable(GLES30.GL_BLEND)
    }

    /** The paint: contact shadow, side and glossy top, lifted off the surface (depth-tested). */
    fun drawTerritory(vp: FloatArray, eye: FloatArray) {
        if (!bakeOk) return
        GLES30.glEnable(GLES30.GL_DEPTH_TEST)
        GLES30.glDepthMask(false)
        GLES30.glEnable(GLES30.GL_CULL_FACE)
        GLES30.glCullFace(GLES30.GL_BACK)
        val p = pr.territory
        p.use()
        GLES30.glUniformMatrix4fv(p.u("uVP"), 1, false, vp, 0)
        GLES30.glUniform2f(p.u("uCells"), atlasW.toFloat(), atlasH.toFloat())
        GLES30.glUniform2f(p.u("uFieldSize"), fieldW.toFloat(), fieldH.toFloat())
        GLES30.glUniform3fv(p.u("uLight"), 1, light, 0)
        GLES30.glUniform3fv(p.u("uLightCol"), 1, lightCol, 0)
        GLES30.glUniform3f(p.u("uEye"), eye[0], eye[1], eye[2])
        GLES30.glUniform1f(p.u("uGloss"), theme.gloss)
        GLES30.glActiveTexture(GLES30.GL_TEXTURE0)
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, fieldTex)
        GLES30.glUniform1i(p.u("uField"), 0)
        GLES30.glActiveTexture(GLES30.GL_TEXTURE1)
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, idsTex)
        GLES30.glUniform1i(p.u("uIds"), 1)
        GLES30.glActiveTexture(GLES30.GL_TEXTURE2)
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, stampTex)
        GLES30.glUniform1i(p.u("uStamp"), 2)
        GLES30.glActiveTexture(GLES30.GL_TEXTURE3)
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, grain)
        GLES30.glUniform1i(p.u("uGrain"), 3)
        GLES30.glUniform3fv(p.u("uTop"), 16, top, 0)
        GLES30.glUniform3fv(p.u("uSide"), 16, side, 0)
        GLES30.glUniform3fv(p.u("uAcc"), 16, acc, 0)
        GLES30.glUniform2fv(p.u("uPat"), 16, pat, 0)
        GLES30.glUniform1i(p.u("uWaveCount"), waveCount)
        if (waveCount > 0) {
            GLES30.glUniform1uiv(p.u("uWaveId"), 8, waveId, 0)
            GLES30.glUniform4fv(p.u("uWave"), 8, wave, 0)
            GLES30.glUniform1fv(p.u("uWaveStr"), 8, waveStr, 0)
        }
        GLES30.glBindVertexArray(meshVao)
        // side + contact shadow in one pass, then the glossy top
        GLES30.glUniform1f(p.u("uSoft"), if (showShadows) 0.16f else 0f)
        GLES30.glUniform1i(p.u("uMode"), 1)
        GLES30.glUniform1f(p.u("uLift"), 0.05f)
        GLES30.glDrawElements(GLES30.GL_TRIANGLES, meshIndices, GLES30.GL_UNSIGNED_SHORT, 0)
        GLES30.glUniform1f(p.u("uSoft"), 0f)
        GLES30.glUniform1i(p.u("uMode"), 2)
        GLES30.glUniform1f(p.u("uLift"), LAND_H)
        GLES30.glDrawElements(GLES30.GL_TRIANGLES, meshIndices, GLES30.GL_UNSIGNED_SHORT, 0)
        GLES30.glBindVertexArray(0)
        GLES30.glActiveTexture(GLES30.GL_TEXTURE0)
        GLES30.glDisable(GLES30.GL_CULL_FACE)
        GLES30.glDepthMask(true)
    }

    /**
     * Builds and draws every ribbon: a raised strip (contact shadow, darker side, top) along the
     * path each plane flew outside its land. [headX]/[headY]/[headZ] are the interpolated plane
     * directions (by id), [colors]/[accents]/[styles] the look per id.
     */
    fun drawRibbons(
        vp: FloatArray, headX: FloatArray, headY: FloatArray, headZ: FloatArray,
        colors: IntArray, accents: IntArray, styles: IntArray, time: Float,
    ) {
        var total = 0
        for (p in world.players) {
            ribbonCount[p.id] = 0
            if (!p.alive || p.trailPoints.size < 3) continue
            val start = total
            val made = buildStrip(p.trailPoints.data, p.trailPoints.size, headX[p.id], headY[p.id], headZ[p.id], total)
            if (made > 0) {
                ribbonStart[p.id] = start
                ribbonCount[p.id] = made
                total += made
            }
        }
        if (total == 0) return
        ribbonBuf.position(0)
        ribbonBuf.put(ribbonData, 0, total * RIBBON_STRIDE)
        ribbonBuf.position(0)
        GLES30.glBindVertexArray(ribbonVao)
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, ribbonVbo)
        GLES30.glBufferSubData(GLES30.GL_ARRAY_BUFFER, 0, total * RIBBON_STRIDE * 4, ribbonBuf)
        GLES30.glEnable(GLES30.GL_DEPTH_TEST)
        GLES30.glDepthMask(false)
        val p = pr.ribbon
        p.use()
        GLES30.glUniformMatrix4fv(p.u("uVP"), 1, false, vp, 0)
        GLES30.glUniform1f(p.u("uTime"), time)
        GLES30.glUniform1f(p.u("uAlpha"), 1f)
        GLES30.glUniform1i(p.u("uShadow"), 1)
        GLES30.glUniform1f(p.u("uLift"), LAND_H + 0.02f)
        for (pl in world.players) {
            if (ribbonCount[pl.id] == 0) continue
            GLES30.glDrawArrays(GLES30.GL_TRIANGLE_STRIP, ribbonStart[pl.id], ribbonCount[pl.id])
        }
        GLES30.glUniform1i(p.u("uShadow"), 2)
        GLES30.glUniform1f(p.u("uLift"), LAND_H + 0.06f)
        for (pl in world.players) {
            if (ribbonCount[pl.id] == 0) continue
            val c = colors[pl.id]
            GLES30.glUniform3f(p.u("uCol"), Palette.r(c), Palette.g(c), Palette.b(c))
            GLES30.glDrawArrays(GLES30.GL_TRIANGLE_STRIP, ribbonStart[pl.id], ribbonCount[pl.id])
        }
        GLES30.glUniform1i(p.u("uShadow"), 0)
        GLES30.glUniform1f(p.u("uLift"), LAND_H + RIBBON_H)
        for (pl in world.players) {
            if (ribbonCount[pl.id] == 0) continue
            val c = colors[pl.id]
            val c2 = accents[pl.id]
            GLES30.glUniform3f(p.u("uCol"), Palette.r(c), Palette.g(c), Palette.b(c))
            GLES30.glUniform3f(p.u("uCol2"), Palette.r(c2), Palette.g(c2), Palette.b(c2))
            GLES30.glUniform1i(p.u("uStyle"), styles[pl.id])
            GLES30.glDrawArrays(GLES30.GL_TRIANGLE_STRIP, ribbonStart[pl.id], ribbonCount[pl.id])
        }
        GLES30.glBindVertexArray(0)
        GLES30.glDepthMask(true)
    }

    /** Triangle strip along the path (+ head) on the surface; returns the vertex count. */
    private fun buildStrip(src: FloatArray, srcSize: Int, hx: Float, hy: Float, hz: Float, startVertex: Int): Int {
        var np = 0
        var i = 0
        var lx = Float.NaN
        var ly = 0f
        var lz = 0f
        while (i <= srcSize && np < pts.size / 3 - 1) {
            val x = if (i < srcSize) src[i] else hx
            val y = if (i < srcSize) src[i + 1] else hy
            val z = if (i < srcSize) src[i + 2] else hz
            if (lx.isNaN() || (x - lx) * (x - lx) + (y - ly) * (y - ly) + (z - lz) * (z - lz) > 1e-7f) {
                point(x, y, z, 0f, pts, np * 3)
                np++
                lx = x; ly = y; lz = z
            }
            i += 3
        }
        if (np < 2) return 0
        if (startVertex + np * 2 > MAX_RIBBON_VERTS) return 0
        var o = startVertex * RIBBON_STRIDE
        var along = 0f
        val half = RIBBON_HALF
        for (k in 0 until np) {
            val x = pts[k * 3]
            val y = pts[k * 3 + 1]
            val z = pts[k * 3 + 2]
            val a = max(0, k - 1)
            val b = minOf(np - 1, k + 1)
            var tx = pts[b * 3] - pts[a * 3]
            var ty = pts[b * 3 + 1] - pts[a * 3 + 1]
            var tz = pts[b * 3 + 2] - pts[a * 3 + 2]
            if (k > 0) {
                val dx = x - pts[(k - 1) * 3]
                val dy = y - pts[(k - 1) * 3 + 1]
                val dz = z - pts[(k - 1) * 3 + 2]
                along += sqrt(dx * dx + dy * dy + dz * dz)
            }
            val rl = 1f / max(1e-5f, sqrt(x * x + y * y + z * z))
            val nx = x * rl
            val ny = y * rl
            val nz = z * rl
            // side = n × t
            var sx = ny * tz - nz * ty
            var sy = nz * tx - nx * tz
            var sz = nx * ty - ny * tx
            val sl = sqrt(sx * sx + sy * sy + sz * sz)
            if (sl < 1e-6f) {
                sx = 0f; sy = 0f; sz = 0f
            } else {
                sx = sx / sl * half; sy = sy / sl * half; sz = sz / sl * half
            }
            ribbonData[o] = x + sx; ribbonData[o + 1] = y + sy; ribbonData[o + 2] = z + sz
            ribbonData[o + 3] = along; ribbonData[o + 4] = 1f
            ribbonData[o + 5] = x - sx; ribbonData[o + 6] = y - sy; ribbonData[o + 7] = z - sz
            ribbonData[o + 8] = along; ribbonData[o + 9] = -1f
            o += RIBBON_STRIDE * 2
            tx = 0f; ty = 0f; tz = 0f
        }
        return np * 2
    }

    private fun uniform3(p: GlProgram, name: String, c: Int) =
        GLES30.glUniform3f(p.u(name), Palette.r(c), Palette.g(c), Palette.b(c))

    fun release() {
        listOf(meshVbo, meshIbo, decorVbo, ndcVbo, ribbonVbo).forEach { if (it != 0) Gl.deleteBuffer(it) }
        listOf(meshVao, decorVao, ndcVao, skyVao, ribbonVao).forEach { if (it != 0) Gl.deleteVao(it) }
        listOf(ownerTex, stampTex, fieldTex, idsTex).forEach { Gl.deleteTexture(it) }
        if (fbo != 0) GLES30.glDeleteFramebuffers(1, intArrayOf(fbo), 0)
    }

    companion object {
        const val RES = 4
        /** Thickness of the land paint above the surface. */
        const val LAND_H = 0.42f
        const val RIBBON_HALF = 0.42f
        /** Ribbon top above the land top. */
        const val RIBBON_H = 0.16f
        const val WAVE_LIFE = 1.5f
        /** How strongly an object's own tint colours the theme material. */
        const val TINT_MIX = 0.55f
        private const val RIBBON_STRIDE = 5
        private const val MAX_RIBBON_VERTS = 24000
    }
}

/** Board shader programs, compiled once per GL context and shared by every board. */
class BoardPrograms private constructor() {
    val sky = GlProgram(Shaders.SKY_VS, Shaders.SKY_FS, "sky")
    val obj = GlProgram(Shaders.SURF_VS, Shaders.OBJECT_FS, "object")
    val territory = GlProgram(Shaders.SURF_VS, Shaders.TERRITORY_FS, "territory")
    val bake = GlProgram(Shaders.BAKE_VS, Shaders.BAKE_FS, "bake")
    val decor = GlProgram(Shaders.DECOR_VS, Shaders.DECOR_FS, "decor")
    val ribbon = GlProgram(Shaders.RIBBON_VS, Shaders.RIBBON_FS, "ribbon")

    companion object {
        private var current: BoardPrograms? = null

        /** GL thread: the programs for the current context. */
        fun get(): BoardPrograms = current ?: BoardPrograms().also { current = it }

        /** A new GL context was created: the old programs died with the old one. */
        fun contextLost() {
            current = null
        }

        /**
         * Compiles every board program and draws once with each into a tiny offscreen target, so
         * drivers that compile lazily do it now (during the splash, on the GL thread) and not on
         * the first frame of Home or a level.
         */
        fun prewarm() {
            val p = get()
            val ids = IntArray(3)
            GLES30.glGenFramebuffers(1, ids, 0)
            GLES30.glGenRenderbuffers(1, ids, 1)
            GLES30.glBindRenderbuffer(GLES30.GL_RENDERBUFFER, ids[1])
            GLES30.glRenderbufferStorage(GLES30.GL_RENDERBUFFER, GLES30.GL_RGBA8, 4, 4)
            GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, ids[0])
            GLES30.glFramebufferRenderbuffer(GLES30.GL_FRAMEBUFFER, GLES30.GL_COLOR_ATTACHMENT0, GLES30.GL_RENDERBUFFER, ids[1])
            GLES30.glViewport(0, 0, 4, 4)
            val vao = Gl.genVao()
            GLES30.glBindVertexArray(vao)
            for (prog in listOf(p.sky, p.obj, p.territory, p.decor, p.ribbon)) {
                prog.use()
                GLES30.glDrawArrays(GLES30.GL_TRIANGLES, 0, 3)
            }
            GLES30.glBindVertexArray(0)
            Gl.deleteVao(vao)
            GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, 0)
            GLES30.glDeleteRenderbuffers(1, ids, 1)
            GLES30.glDeleteFramebuffers(1, ids, 0)
            GLES30.glFinish()
        }
    }
}
