package com.ngstudio.landrush.paperclash.io3d.game

import android.opengl.GLES30
import com.ngstudio.landrush.paperclash.io3d.engine.core.Rng
import com.ngstudio.landrush.paperclash.io3d.engine.surface.CubeGrid
import com.ngstudio.landrush.paperclash.io3d.engine.surface.Planet
import com.ngstudio.landrush.paperclash.io3d.engine.surface.SolidLibrary
import com.ngstudio.landrush.paperclash.io3d.engine.surface.SolidVariant
import com.ngstudio.landrush.paperclash.io3d.engine.world.Player
import com.ngstudio.landrush.paperclash.io3d.engine.world.World
import com.ngstudio.landrush.paperclash.io3d.gl.PlanetBoard
import com.ngstudio.landrush.paperclash.io3d.gl.PlanetGeometry
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Store preview: the selected plane circles a small puffy planet in the equipped theme, drawing
 * its ribbon over a cap of land in its colour and pattern, while the camera turns slowly.
 */
class PreviewScene(c: GameController, @Volatile var look: PlayerLook) : Scene(c) {
    private lateinit var world: World
    private lateinit var player: Player
    private var board: PlanetBoard? = null
    private var geometry: PlanetGeometry? = null
    private lateinit var theme: Theme

    /** Store: a theme to try on (null = the equipped one). */
    var themeOverride: String? = null
    private var shownTheme: String? = null
    private var clock = 0f
    private var shownStyle = -1
    private val headX = FloatArray(16)
    private val headY = FloatArray(16)
    private val headZ = FloatArray(16)
    private val colors = IntArray(16)
    private val accents = IntArray(16)
    private val ribbons = IntArray(16)
    private val p = FloatArray(3)
    private val nrm = FloatArray(3)
    private val right = FloatArray(3)
    private val upv = FloatArray(3)

    override fun prepare() {
        if (::world.isInitialized) return
        val planet = Planet(SolidLibrary.byId("sphere"), SolidLibrary.shape("sphere"), CubeGrid.of(14), SolidVariant(), 1, 4, 7)
        world = World(planet, Rng(3))
        player = Player(1, look.name, look.style, true)
        world.addPlayer(player)
        // a cap of land around the top-front of the planet
        world.spawnAt(player, planet.grid.cellOf(0f, 0.55f, 1f), 5)
        theme = Themes.forLevel(c.settings.theme, 1)
        shownTheme = theme.id
        geometry = PlanetGeometry(planet)
    }

    override fun create() {
        prepare()
        board?.release()
        val b = PlanetBoard(world, theme, geometry ?: PlanetGeometry(world.planet))
        b.create(c.atlas.grain)
        board = b
        c.particles.ground = b
        shownStyle = -1
    }

    override fun frame(dt: Float) {
        val wanted = themeOverride ?: Themes.forLevel(c.settings.theme, 1).id
        if (wanted != shownTheme) {
            shownTheme = wanted
            theme = Themes.byId(wanted)
            create()
        }
        val b = board ?: return
        clock += dt
        val l = look
        val skin = Skins.get(l.style)
        if (shownStyle != l.style) {
            shownStyle = l.style
            b.setOwnerLook(1, skin.base, skin.accent, skin.pattern, 0.3f)
        }
        colors[1] = skin.base
        accents[1] = skin.accent
        ribbons[1] = l.ribbon

        // fly a tilted circle round the planet and fake the ribbon as the last part of it
        val a = clock * 0.75f
        val tilt = 0.55f
        fun circle(t: Float, out: FloatArray) {
            val x = cos(t)
            val z = sin(t)
            // ring around y, tilted toward the viewer
            out[0] = x
            out[1] = z * sin(tilt) + 0.25f
            out[2] = z * cos(tilt)
            val ln = sqrt(out[0] * out[0] + out[1] * out[1] + out[2] * out[2])
            out[0] /= ln; out[1] /= ln; out[2] /= ln
        }
        player.trailPoints.clear()
        for (k in 0..40) {
            circle(a - 2.4f + k * (2.4f / 40f), p)
            player.trailPoints.add(p[0], p[1], p[2])
        }
        player.trail.add(0)
        circle(a, p)
        headX[1] = p[0]; headY[1] = p[1]; headZ[1] = p[2]
        circle(a + 0.02f, nrm)
        var fx = nrm[0] - p[0]
        var fy = nrm[1] - p[1]
        var fz = nrm[2] - p[2]

        val cam = c.camera
        val r = world.planet.maxR + 2.2f
        val half = Math.toRadians(cam.fovY / 2.0).toFloat()
        // the planet fills about a third of the screen height, centred in the clear top area
        val d = r / sin(half * 0.34f)
        val ya = 0.6f + sin(clock * 0.2f) * 0.35f
        cam.tick(dt)
        var vx = sin(ya)
        var vy = 0.42f
        var vz = cos(ya)
        val vl = sqrt(vx * vx + vy * vy + vz * vz)
        vx /= vl; vy /= vl; vz /= vl
        // screen up = world up made perpendicular to the view direction
        var ux = -vx * vy
        var uy = 1f - vy * vy
        var uz = -vz * vy
        val ul = sqrt(ux * ux + uy * uy + uz * uz)
        ux /= ul; uy /= ul; uz /= ul
        val shift = -0.52f * d * kotlin.math.tan(half)
        val ex = vx * d + ux * shift
        val ey = vy * d + uy * shift
        val ez = vz * d + uz * shift
        cam.lookAt(ex, ey, ez, ux * shift, uy * shift, uz * shift, ux, uy, uz)
        cam.billboardAxes(right, upv)
        b.light[0] = -0.45f * right[0] + 0.62f * upv[0] + 0.62f * ex / d
        b.light[1] = -0.45f * right[1] + 0.62f * upv[1] + 0.62f * ey / d
        b.light[2] = -0.45f * right[2] + 0.62f * upv[2] + 0.62f * ez / d
        val ll = sqrt(b.light[0] * b.light[0] + b.light[1] * b.light[1] + b.light[2] * b.light[2])
        b.light[0] /= ll; b.light[1] /= ll; b.light[2] /= ll

        GLES30.glClearColor(0f, 0f, 0f, 1f)
        GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT or GLES30.GL_DEPTH_BUFFER_BIT)
        GLES30.glEnable(GLES30.GL_BLEND)
        GLES30.glBlendFunc(GLES30.GL_SRC_ALPHA, GLES30.GL_ONE_MINUS_SRC_ALPHA)
        b.sync(c.width, c.height)
        b.drawObject(cam.vp, cam.eye)
        b.drawSky(clock, ya * 0.3f, 0.1f, cam.aspect)
        b.drawTerritory(cam.vp, cam.eye)
        b.drawRibbons(cam.vp, headX, headY, headZ, colors, accents, ribbons, clock)

        b.normal(p[0], p[1], p[2], nrm)
        val dd = fx * nrm[0] + fy * nrm[1] + fz * nrm[2]
        fx -= nrm[0] * dd; fy -= nrm[1] * dd; fz -= nrm[2] * dd
        val fl = sqrt(fx * fx + fy * fy + fz * fz)
        fx /= fl; fy /= fl; fz /= fl
        b.point(p[0], p[1], p[2], PlanetBoard.LAND_H + 1.8f + 0.15f * sin(clock * 2.6f), p)
        val planes = c.planes
        planes.begin(cam.vp, cam, c.atlas.grain)
        planes.setLight(b.light[0], b.light[1], b.light[2])
        val ink = 0xFF1F2A4A.toInt()
        GLES30.glDepthMask(false)
        planes.drawOn(skin.model, p[0] - nrm[0] * 0.05f, p[1] - nrm[1] * 0.05f, p[2] - nrm[2] * 0.05f, fx, fy, fz, nrm[0], nrm[1], nrm[2],
            -24f, -3f, 2.6f * 1.12f, ink, ink, 0, 1f, ink)
        GLES30.glDepthMask(true)
        planes.drawOn(skin.model, p[0], p[1], p[2], fx, fy, fz, nrm[0], nrm[1], nrm[2], -24f, -3f, 2.6f,
            Palette.mix(skin.base, 0xFFFFFFFF.toInt(), 0.3f), skin.accent, skin.pattern, 0f, 0xFFFFFFFF.toInt())
        planes.end()
        player.trail.clear()
        GLES30.glDisable(GLES30.GL_DEPTH_TEST)
    }

    override fun release() {
        board?.release()
        board = null
    }
}
