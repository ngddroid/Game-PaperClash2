package com.ngstudio.landrush.paperclash.io3d.game

import android.graphics.Bitmap
import android.opengl.GLES30
import com.ngstudio.landrush.paperclash.io3d.audio.Sfx
import com.ngstudio.landrush.paperclash.io3d.engine.ai.Archetype
import com.ngstudio.landrush.paperclash.io3d.engine.ai.BotProfile
import com.ngstudio.landrush.paperclash.io3d.engine.game.Boosters
import com.ngstudio.landrush.paperclash.io3d.engine.game.GameSession
import com.ngstudio.landrush.paperclash.io3d.engine.game.SessionEvent
import com.ngstudio.landrush.paperclash.io3d.engine.level.Goal
import com.ngstudio.landrush.paperclash.io3d.engine.level.Journey
import com.ngstudio.landrush.paperclash.io3d.engine.level.LevelGenerator
import com.ngstudio.landrush.paperclash.io3d.engine.level.LevelSpec
import com.ngstudio.landrush.paperclash.io3d.engine.level.Mode
import com.ngstudio.landrush.paperclash.io3d.engine.level.RivalSpec
import com.ngstudio.landrush.paperclash.io3d.engine.surface.Planet
import com.ngstudio.landrush.paperclash.io3d.engine.world.PickupType
import com.ngstudio.landrush.paperclash.io3d.engine.world.Player
import com.ngstudio.landrush.paperclash.io3d.gl.Camera
import com.ngstudio.landrush.paperclash.io3d.gl.Labels
import com.ngstudio.landrush.paperclash.io3d.gl.PlanetBoard
import com.ngstudio.landrush.paperclash.io3d.gl.PlanetGeometry
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan
import kotlin.random.Random

/**
 * A level on screen, played on a 3D object: runs the [GameSession] at a fixed 60 Hz, interpolates
 * planes over the surface, drives the camera (an orbit of the whole object for the intro and the
 * result, a ride above the plane in play), turns session events into sound, haptics, confetti and
 * HUD events, and draws everything. With [showcase] it plays itself quietly as the Home background.
 */
class PlayScene(
    c: GameController,
    val level: Int,
    private val look: PlayerLook,
    private val boosters: Boosters,
    private val showcase: Boolean,
    /** Shape Journey: the shape's journey index (-1 = a level), round number and conquered % so far. */
    private val journey: Int = -1,
    private val round: Int = 0,
    private val conquerFrom: Float = 0f,
) : Scene(c) {
    private lateinit var spec: LevelSpec
    private lateinit var planet: Planet
    lateinit var session: GameSession
        private set
    private var board: PlanetBoard? = null
    private lateinit var theme: Theme
    private lateinit var geometry: PlanetGeometry

    @Volatile
    private var prepared = false

    private val colors = IntArray(16)
    /** Planes are a paler paper tone of their land colour so they stand out on it. */
    private val planeColors = IntArray(16)
    private val accents = IntArray(16)
    private val patterns = IntArray(16)
    private val ribbons = IntArray(16)
    private val models = arrayOfNulls<PlaneModel>(16)
    private val headX = FloatArray(16)
    private val headY = FloatArray(16)
    private val headZ = FloatArray(16)
    private val bank = FloatArray(16)
    private val spawnFlash = FloatArray(16)

    private var phase = Phase.INTRO
    private var phaseTime = 0f
    private var acc = 0f
    private var clock = 0f
    private var slowTime = 0f
    private var hitStop = 0f
    private var hudTimer = 0f
    private var lastCount = 4
    private var intense = false
    private var lastTick = -1
    private var built = false
    private var restarting = false
    private var firstFrame = false
    private var endedTime = 0f

    /** Screen-space steering angle from the input (radians, +y up), NaN when the finger is up. */
    @Volatile
    private var steerScreen = Float.NaN

    private val humanTrail = FloatArray(4096 * 3)
    private var humanTrailSize = 0
    private val screen = FloatArray(2)
    private val t3 = FloatArray(3)
    private val n3 = FloatArray(3)
    private val p3 = FloatArray(3)

    override fun prepare() {
        if (prepared) return
        spec = when {
            showcase -> showcaseSpec()
            journey >= 0 -> Journey.spec(journey, round)
            else -> LevelGenerator.spec(level)
        }
        planet = when {
            showcase -> LevelGenerator.buildPlanet(spec)
            journey >= 0 -> Journey.planet(spec)
            else -> LevelGenerator.planet(level)
        }
        session = GameSession(spec, planet, look.name, look.style, boosters, System.nanoTime(), conquerFrom)
        if (showcase) session.enableAutopilot(BotProfile.CASUAL.copy(caution = 1.6f))
        theme = Themes.forLevel(c.settings.theme, spec.world)
        setupLooks()
        geometry = PlanetGeometry(planet)
        prepared = true
    }

    override fun create() {
        prepare()
        if (!built) {
            built = true
            firstFrame = true
            if (showcase) {
                session.begin()
                phase = Phase.PLAYING
            } else {
                c.audio.playGame(spec.isBoss)
                if (spec.isBoss) c.audio.play(Sfx.BOSS_INTRO)
            }
        }
        board?.release()
        val b = PlanetBoard(session.world, theme, geometry)
        b.create(c.atlas.grain)
        b.showShadows = c.settings.quality > 0
        for (p in session.world.players) applyLook(b, p)
        board = b
        c.particles.ground = b
        c.labels.invalidate()
        if (firstFrame) {
            firstFrame = false
            val h = session.human
            fol[0] = h.x; fol[1] = h.y; fol[2] = h.z
            // screen-up starts as the plane's heading, so it flies "up" the screen at first
            camUp[0] = h.hx; camUp[1] = h.hy; camUp[2] = h.hz
            folDist = c.camera.distForWidth(VIEW_CELLS)
            blend = 0f
            orbit = if (showcase) 0f else -0.9f
        }
    }

    private fun showcaseSpec(): LevelSpec {
        val base = if (journey >= 0) Journey.spec(journey, 0) else LevelGenerator.spec(level.coerceIn(1, 5000))
        val rng = Random(System.nanoTime())
        val rivals = listOf(
            RivalSpec("Origami Otter", rng.nextInt(1, 45), BotProfile.rival(0.1f, Archetype.PASSIVE)),
            RivalSpec("Crayon Koala", rng.nextInt(1, 45), BotProfile.rival(0.1f, Archetype.TIMID).copy(chase = 0f)),
        )
        return base.copy(
            rivals = rivals, timeLimit = 100000f, powerUps = emptyList(), hazards = 0, starTokens = 0, hints = 0,
            goal = Goal(Mode.CLAIM, 98f, 99f, 100f), targetArea = 2600, startRadius = 4, inkEnabled = false,
        )
    }

    // ------------------------------------------------------------------ looks

    private fun setupLooks() {
        val world = session.world
        val human = Skins.get(look.style)
        val land = Palette.assignLand(human.base, world.players.size - 1)
        val rng = Random(spec.seed)
        for (p in world.players) {
            val id = p.id
            if (p.isHuman) {
                colors[id] = human.base
                accents[id] = human.accent
                patterns[id] = human.pattern
                models[id] = human.model
                ribbons[id] = look.ribbon
            } else {
                val sk = Skins.get(p.style)
                colors[id] = land[id - 1]
                accents[id] = Palette.mix(land[id - 1], 0xFFFFFFFF.toInt(), 0.7f)
                patterns[id] = if (sk.pattern >= Pattern.FOIL) Pattern.STRIPES else sk.pattern
                models[id] = if (p.isBoss) PlaneModel.JET else sk.model
                ribbons[id] = if (spec.difficulty > 0.3f) rng.nextInt(0, 4) else 0
            }
            planeColors[id] = Palette.mix(colors[id], 0xFFFFFFFF.toInt(), 0.42f)
            spawnFlash[id] = 0.8f
        }
    }

    private fun applyLook(b: PlanetBoard, p: Player) {
        val id = p.id
        val assist = c.settings.colorAssist
        var pattern = patterns[id]
        if (assist && pattern == Pattern.SOLID) pattern = ASSIST[id % ASSIST.size]
        val strength = when {
            assist -> 0.5f
            p.isHuman -> 0.3f
            else -> 0.16f
        }
        b.setOwnerLook(id, colors[id], accents[id], pattern, strength)
    }

    // ------------------------------------------------------------------ actions

    /** UI thread: the steering direction on screen (radians, x right, y up), NaN = finger up. */
    fun steer(angle: Float) {
        steerScreen = angle
    }

    fun finish() {
        if (session.finish()) handleEvents()
    }

    fun bank() {
        if (session.bank()) handleEvents()
    }

    fun ink() {
        if (session.useInk()) handleEvents()
    }

    fun revive() {
        if (session.revive()) {
            phase = Phase.PLAYING
            handleEvents()
        }
    }

    fun giveUp() {
        session.giveUp()
        handleEvents()
    }

    /** Turns the screen-space steer into a direction on the surface, using the camera's axes. */
    private fun applySteer() {
        val a = steerScreen
        if (a.isNaN()) {
            session.steering = false
            return
        }
        val cam = c.camera
        cam.billboardAxes(right, upv)
        val ca = cos(a)
        val sa = sin(a)
        var dx = right[0] * ca + upv[0] * sa
        var dy = right[1] * ca + upv[1] * sa
        var dz = right[2] * ca + upv[2] * sa
        val h = session.human
        val d = dx * h.x + dy * h.y + dz * h.z
        dx -= h.x * d; dy -= h.y * d; dz -= h.z * d
        val l = sqrt(dx * dx + dy * dy + dz * dz)
        if (l < 1e-5f) return
        session.steering = true
        session.steerX = dx / l
        session.steerY = dy / l
        session.steerZ = dz / l
    }

    // ------------------------------------------------------------------ frame

    override fun frame(dt: Float) {
        val b = board ?: return
        clock += dt
        val human = session.human
        when (phase) {
            Phase.INTRO -> {
                phaseTime += dt
                if (phaseTime > 1.6f) {
                    phase = Phase.COUNTDOWN
                    phaseTime = 0f
                }
            }
            Phase.COUNTDOWN -> {
                phaseTime += dt
                val n = 3 - phaseTime.toInt()
                if (n != lastCount && n in 1..3) {
                    lastCount = n
                    c.audio.play(Sfx.COUNTDOWN)
                    c.haptics.tick()
                }
                if (phaseTime >= 3f) {
                    phase = Phase.PLAYING
                    session.begin()
                    c.audio.play(Sfx.GO)
                    c.events.tryEmit(GameEvent.Go)
                    publishHud()
                }
            }
            else -> {}
        }

        if (human.trail.size > 0) {
            val n = min(human.trailPoints.size, humanTrail.size)
            System.arraycopy(human.trailPoints.data, 0, humanTrail, 0, n)
            humanTrailSize = n
        }

        if (!showcase) applySteer()
        if (phase == Phase.PLAYING && !paused) {
            var scale = 1f
            if (hitStop > 0f) {
                hitStop -= dt
                scale = 0f
            } else if (slowTime > 0f) {
                slowTime -= dt
                scale = 0.35f
            }
            acc += dt * scale
            val p0 = System.nanoTime()
            var steps = 0
            while (acc >= GameSession.STEP && steps < 5) {
                session.step(GameSession.STEP)
                acc -= GameSession.STEP
                steps++
                handleEvents()
                if (session.state != GameSession.State.PLAYING) break
            }
            if (steps == 5) acc = 0f
            c.prof[0] += (System.nanoTime() - p0) / 1e6f
        } else {
            handleEvents()
        }
        when (session.state) {
            GameSession.State.DOWN -> if (phase == Phase.PLAYING) phase = Phase.DOWN
            GameSession.State.ENDED -> phase = Phase.ENDED
            GameSession.State.PLAYING -> if (phase == Phase.DOWN) phase = Phase.PLAYING
            else -> {}
        }
        if (showcase && session.state != GameSession.State.PLAYING && !restarting) {
            // quietly start over on the same object
            restarting = true
            c.showShowcase(look, level)
        }

        val alpha = if (phase == Phase.PLAYING && !paused) (acc / GameSession.STEP).coerceIn(0f, 1f) else 1f
        for (p in session.world.players) {
            val id = p.id
            var x = p.prevX + (p.x - p.prevX) * alpha
            var y = p.prevY + (p.y - p.prevY) * alpha
            var z = p.prevZ + (p.z - p.prevZ) * alpha
            val l = sqrt(x * x + y * y + z * z)
            if (l > 1e-5f) {
                x /= l; y /= l; z /= l
            }
            headX[id] = x; headY[id] = y; headZ[id] = z
            val target = (p.turn * 9f).coerceIn(-38f, 38f)
            bank[id] += (target - bank[id]) * min(1f, dt * 8f)
            if (spawnFlash[id] > 0f) spawnFlash[id] -= dt
        }
        if (!showcase && phase == Phase.PLAYING && !intense && session.timeLeft < 20f && !spec.isBoss) {
            intense = true
            c.audio.setIntense(true)
        }
        if (!showcase && phase == Phase.PLAYING) {
            val sec = session.timeLeft.toInt()
            if (session.timeLeft < 10f && sec != lastTick) {
                lastTick = sec
                c.audio.play(Sfx.TIMER_TICK)
            }
        }
        if (phase == Phase.ENDED) endedTime += dt

        updateCamera(dt, b)
        c.particles.update(dt)
        val r0 = System.nanoTime()
        render(b, dt)
        if (!showcase) drawGlobe(b)
        c.prof[1] += (System.nanoTime() - r0) / 1e6f

        if (!showcase) {
            hudTimer -= dt
            if (hudTimer <= 0f) {
                hudTimer = 0.08f
                publishHud()
            }
        }
    }

    // ------------------------------------------------------------------ camera

    /** Direction the follow camera hovers over, and the surface direction that is "up" on screen. */
    private val fol = FloatArray(3)
    private val camUp = FloatArray(3)
    private var folDist = 30f
    /** 0 = whole-object orbit, 1 = riding above the plane. */
    private var blend = 0f
    private var orbit = 0f
    private val eyeA = FloatArray(3)
    private val tgtA = FloatArray(3)
    private val upA = FloatArray(3)
    private val eyeB = FloatArray(3)
    private val tgtB = FloatArray(3)
    private val upB = FloatArray(3)
    private val right = FloatArray(3)
    private val upv = FloatArray(3)

    private fun updateCamera(dt: Float, b: PlanetBoard) {
        val cam = c.camera
        val h = session.human
        val hx = headX[h.id]
        val hy = headY[h.id]
        val hz = headZ[h.id]

        // --- follow pose: slide toward the plane, keep the screen's up without spinning it
        val rate = when (phase) {
            Phase.PLAYING, Phase.DOWN -> 4.2f
            Phase.COUNTDOWN -> 3f
            else -> 2f
        }
        val k = 1f - exp(-rate * dt)
        fol[0] += (hx - fol[0]) * k
        fol[1] += (hy - fol[1]) * k
        fol[2] += (hz - fol[2]) * k
        normalize(fol)
        val ud = camUp[0] * fol[0] + camUp[1] * fol[1] + camUp[2] * fol[2]
        camUp[0] -= fol[0] * ud; camUp[1] -= fol[1] * ud; camUp[2] -= fol[2] * ud
        if (!normalize(camUp)) {
            camUp[0] = 0f; camUp[1] = 1f; camUp[2] = 0f
            val d2 = camUp[1] * fol[1]
            camUp[0] -= fol[0] * d2; camUp[1] -= fol[1] * d2; camUp[2] -= fol[2] * d2
            if (!normalize(camUp)) { camUp[0] = 1f; camUp[1] = 0f; camUp[2] = 0f }
        }
        val base = cam.distForWidth(VIEW_CELLS)
        val trailK = min(1f, h.trail.size / 60f)
        val landK = min(1f, session.percent() / 45f)
        val wantDist = base * (1f + 0.28f * trailK + 0.22f * landK)
        folDist += (wantDist - folDist) * (1f - exp(-1.6f * dt))
        b.point(fol[0], fol[1], fol[2], PlanetBoard.LAND_H, p3)
        val pitch = PITCH
        val sp = sin(pitch)
        val cp = cos(pitch)
        val look = 2.2f
        eyeB[0] = p3[0] + fol[0] * folDist * sp - camUp[0] * folDist * cp
        eyeB[1] = p3[1] + fol[1] * folDist * sp - camUp[1] * folDist * cp
        eyeB[2] = p3[2] + fol[2] * folDist * sp - camUp[2] * folDist * cp
        tgtB[0] = p3[0] + camUp[0] * look
        tgtB[1] = p3[1] + camUp[1] * look
        tgtB[2] = p3[2] + camUp[2] * look
        upB[0] = camUp[0] * sp + fol[0] * cp
        upB[1] = camUp[1] * sp + fol[1] * cp
        upB[2] = camUp[2] * sp + fol[2] * cp

        // --- overview pose: the whole object, seen from the plane's side, slowly circling
        val top: Float
        val bottom: Float
        when {
            showcase -> { top = SHOW_TOP; bottom = SHOW_BOTTOM }
            phase == Phase.ENDED -> { top = ENDED_TOP; bottom = 0.3f }
            else -> { top = INTRO_TOP; bottom = 0.06f }
        }
        orbit += dt * (if (showcase) 0.22f else if (phase == Phase.ENDED) 0.18f else 0.5f)
        if (!showcase && phase != Phase.ENDED) orbit = min(orbit, 0f)
        // view direction: tilted back from the plane like the follow camera, turned by the orbit
        val oc = cos(orbit)
        val os = sin(orbit)
        // rotate camUp around fol by the orbit angle (Rodrigues; camUp ⟂ fol)
        val ax = camUp[0] * oc + (fol[1] * camUp[2] - fol[2] * camUp[1]) * os
        val ay = camUp[1] * oc + (fol[2] * camUp[0] - fol[0] * camUp[2]) * os
        val az = camUp[2] * oc + (fol[0] * camUp[1] - fol[1] * camUp[0]) * os
        val tilt = 0.55f
        var vx = fol[0] * cos(tilt) - ax * sin(tilt)
        var vy = fol[1] * cos(tilt) - ay * sin(tilt)
        var vz = fol[2] * cos(tilt) - az * sin(tilt)
        val vl = sqrt(vx * vx + vy * vy + vz * vz)
        vx /= vl; vy /= vl; vz /= vl
        val band = (1f - top - bottom).coerceAtLeast(0.2f)
        val radius = planet.maxR + PlanetBoard.LAND_H + 1.5f
        val half = Math.toRadians(cam.fovY / 2.0).toFloat()
        val dist = radius / sin(min(half * band, atan2(tan(half) * cam.aspect, 1f) * 0.92f))
        // screen up for this view: (ax, ay, az) tilted toward the view direction
        upA[0] = ax * cos(tilt) + fol[0] * sin(tilt)
        upA[1] = ay * cos(tilt) + fol[1] * sin(tilt)
        upA[2] = az * cos(tilt) + fol[2] * sin(tilt)
        normalize(upA)
        val center = 1f - 2f * (top + band / 2f)
        val shift = -center * dist * tan(half)
        eyeA[0] = vx * dist + upA[0] * shift
        eyeA[1] = vy * dist + upA[1] * shift
        eyeA[2] = vz * dist + upA[2] * shift
        tgtA[0] = upA[0] * shift
        tgtA[1] = upA[1] * shift
        tgtA[2] = upA[2] * shift

        // --- which pose
        val want = when {
            showcase -> 0f
            phase == Phase.INTRO -> 0f
            phase == Phase.COUNTDOWN -> smooth((phaseTime / 2.4f).coerceIn(0f, 1f))
            phase == Phase.ENDED -> 1f - smooth((endedTime / 1.6f).coerceIn(0f, 1f))
            else -> 1f
        }
        blend = want
        val e = blend
        cam.tick(dt)
        val ux = upA[0] + (upB[0] - upA[0]) * e
        val uy = upA[1] + (upB[1] - upA[1]) * e
        val uz = upA[2] + (upB[2] - upA[2]) * e
        cam.lookAt(
            eyeA[0] + (eyeB[0] - eyeA[0]) * e, eyeA[1] + (eyeB[1] - eyeA[1]) * e, eyeA[2] + (eyeB[2] - eyeA[2]) * e,
            tgtA[0] + (tgtB[0] - tgtA[0]) * e, tgtA[1] + (tgtB[1] - tgtA[1]) * e, tgtA[2] + (tgtB[2] - tgtA[2]) * e,
            ux, uy, uz,
        )
        // camera-relative key light: from the upper left, a little toward the viewer
        cam.billboardAxes(right, upv)
        val bx = cam.eye[0] - cam.target[0]
        val by = cam.eye[1] - cam.target[1]
        val bz = cam.eye[2] - cam.target[2]
        val bl = sqrt(bx * bx + by * by + bz * bz)
        b.light[0] = -0.45f * right[0] + 0.62f * upv[0] + 0.62f * bx / bl
        b.light[1] = -0.45f * right[1] + 0.62f * upv[1] + 0.62f * by / bl
        b.light[2] = -0.45f * right[2] + 0.62f * upv[2] + 0.62f * bz / bl
        normalize(b.light)
    }

    private fun smooth(t: Float) = t * t * (3f - 2f * t)

    private fun normalize(v: FloatArray): Boolean {
        val l = sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2])
        if (l < 1e-6f) return false
        v[0] /= l; v[1] /= l; v[2] /= l
        return true
    }

    // ------------------------------------------------------------------ events

    /** World point [lift] above the surface along a unit direction (into [p3]). */
    private fun at(x: Float, y: Float, z: Float, lift: Float): FloatArray {
        val b = board
        if (b == null) {
            p3[0] = x; p3[1] = y; p3[2] = z
        } else {
            b.point(x, y, z, lift, p3)
        }
        return p3
    }

    private fun handleEvents() {
        val list = session.events
        if (list.isEmpty()) return
        val quiet = showcase
        for (e in list) {
            when (e) {
                is SessionEvent.Capture -> onCapture(e, quiet)
                is SessionEvent.Snip -> onSnip(e, quiet)
                is SessionEvent.HumanDown -> {
                    val h = session.human
                    val p = at(h.deathX, h.deathY, h.deathZ, PlanetBoard.LAND_H + 0.6f)
                    c.particles.burst(p[0], p[1], p[2], 70, intArrayOf(colors[h.id], Palette.mix(colors[h.id], 0xFF000000.toInt(), 0.2f), 0xFFFFFFFF.toInt()), 1.3f)
                    if (!quiet) {
                        c.audio.play(Sfx.POP_SELF)
                        c.haptics.heavy()
                        slowTime = 0.6f
                        shake(0.5f, 0.45f)
                        c.events.tryEmit(GameEvent.HumanDown(e.killerName, e.cause, e.canRevive))
                    }
                }
                is SessionEvent.Revived -> {
                    spawnFlash[session.human.id] = 1f
                    if (!quiet) {
                        c.audio.play(Sfx.PICKUP_SHIELD)
                        c.events.tryEmit(GameEvent.Revived)
                    }
                }
                is SessionEvent.StarEarned -> if (!quiet) {
                    c.audio.play(when (e.stars) { 1 -> Sfx.STAR_1; 2 -> Sfx.STAR_2; else -> Sfx.STAR_3 })
                    c.events.tryEmit(GameEvent.StarEarned(e.stars))
                }
                is SessionEvent.GoalReached -> if (!quiet) {
                    c.audio.play(Sfx.GOAL_REACHED)
                    c.haptics.click()
                    c.events.tryEmit(GameEvent.GoalReached)
                }
                is SessionEvent.Picked -> {
                    val p = at(e.x, e.y, e.z, PlanetBoard.LAND_H + 1f)
                    c.particles.sparkle(p[0], p[1], p[2], 14, 0xFFFFFFFF.toInt())
                    if (e.human && !quiet) {
                        c.audio.play(
                            when (e.type) {
                                PickupType.SPEED -> Sfx.PICKUP_SPEED
                                PickupType.SHIELD -> Sfx.PICKUP_SHIELD
                                PickupType.BOMB -> Sfx.PICKUP_BOMB
                                PickupType.FREEZE -> Sfx.PICKUP_FREEZE
                                PickupType.STAR -> Sfx.COIN
                            },
                            rate = if (e.type == PickupType.STAR) 1f + min(0.4f, session.human.stars * 0.02f) else 1f,
                        )
                        c.haptics.tick()
                        if (e.type != PickupType.STAR) c.events.tryEmit(GameEvent.Picked(e.type))
                    }
                }
                is SessionEvent.InkReady -> if (!quiet) {
                    c.audio.play(Sfx.COMBO, rate = 1.2f)
                    c.events.tryEmit(GameEvent.InkReady)
                }
                is SessionEvent.InkBurst -> {
                    val p = at(e.x, e.y, e.z, PlanetBoard.LAND_H + 0.5f)
                    c.particles.burst(p[0], p[1], p[2], 70, intArrayOf(colors[1], accents[1], 0xFFFFFFFF.toInt()), 1.4f)
                    if (!quiet) {
                        c.audio.play(Sfx.INK_BURST)
                        c.haptics.click()
                        shake(0.3f, 0.3f)
                    }
                }
                is SessionEvent.LeftLand -> if (!quiet) c.audio.play(Sfx.LEAVE_LAND)
                is SessionEvent.BossDown -> if (!quiet) {
                    c.audio.play(Sfx.REWARD_BIG)
                    c.events.tryEmit(GameEvent.BossDown)
                }
                is SessionEvent.Respawn -> spawnFlash[e.player] = 0.8f
                is SessionEvent.Ended -> if (!quiet) {
                    phase = Phase.ENDED
                    endedTime = 0f
                    c.audio.setIntense(false)
                    c.audio.play(if (e.result.won) Sfx.JINGLE_WIN else Sfx.JINGLE_LOSE)
                    c.audio.duck(2500)
                    if (e.result.won) {
                        val h = session.human
                        val p = at(h.x, h.y, h.z, PlanetBoard.LAND_H + 1f)
                        c.particles.burst(p[0], p[1], p[2], 120,
                            intArrayOf(colors[1], 0xFFFFC83D.toInt(), 0xFF4BA3FF.toInt(), 0xFFFF7AB6.toInt(), 0xFFFFFFFF.toInt()), 1.6f)
                    }
                    publishHud()
                    c.events.tryEmit(GameEvent.Ended(level, e.result, spec.shapeId, snapshot()))
                }
                is SessionEvent.PickupSpawned, is SessionEvent.TimeWarning -> {}
            }
        }
        list.clear()
    }

    private fun onCapture(e: SessionEvent.Capture, quiet: Boolean) {
        board?.addWave(e.serial, e.x, e.y, e.z, if (e.human) 1f else 0.55f)
        if (!e.human || e.gained <= 0) return
        val world = session.world
        val pct = e.gained * 100f / world.area
        val color = colors[e.player]
        // confetti along the old ribbon (directions → world points)
        val b = board
        if (b != null) {
            var i = 0
            while (i + 2 < humanTrailSize) {
                b.point(humanTrail[i], humanTrail[i + 1], humanTrail[i + 2], PlanetBoard.LAND_H + 0.2f, humanTrail, i)
                i += 3
            }
            c.particles.along(humanTrail, humanTrailSize, color, 3)
        }
        val p = at(e.x, e.y, e.z, PlanetBoard.LAND_H + 0.4f)
        c.particles.burst(p[0], p[1], p[2], (10 + pct * 4).toInt().coerceAtMost(60), intArrayOf(color, 0xFFFFFFFF.toInt()), 0.9f)
        if (quiet) return
        c.audio.play(
            when {
                pct > 6f -> Sfx.CAPTURE_L
                pct > 2f -> Sfx.CAPTURE_M
                else -> Sfx.CAPTURE_S
            },
            rate = 1f + min(0.25f, (e.combo - 1).coerceAtLeast(0) * 0.06f),
        )
        if (pct > 4f) c.haptics.click() else c.haptics.tick()
        if (pct > 5f) shake(0.18f, 0.25f)
        val q = at(e.x, e.y, e.z, PlanetBoard.LAND_H)
        if (pct >= 0.1f && c.camera.project(q[0], q[1], q[2], screen)) {
            c.events.tryEmit(GameEvent.Popup(String.format("+%.1f%%", pct), screen[0], screen[1], color, pct > 5f))
            if (e.combo >= 2) {
                c.audio.play(Sfx.COMBO)
                c.events.tryEmit(GameEvent.Popup("Combo x${e.combo}!", screen[0], screen[1] - 0.05f, 0xFFFFC83D.toInt(), true))
            }
        }
    }

    private fun onSnip(e: SessionEvent.Snip, quiet: Boolean) {
        val vColor = colors[e.victim]
        val h = session.human
        val p = at(e.x, e.y, e.z, PlanetBoard.LAND_H + 0.6f)
        if (e.killer == h.id) {
            c.particles.burst(p[0], p[1], p[2], 50, intArrayOf(vColor, 0xFFFFFFFF.toInt(), colors[h.id]), 1.3f)
            if (quiet) return
            c.audio.play(Sfx.SNIP)
            c.haptics.doubleClick()
            hitStop = 0.06f
            shake(0.28f, 0.25f)
            if (c.camera.project(p[0], p[1], p[2], screen)) {
                val name = session.world.player(e.victim).name
                c.events.tryEmit(GameEvent.Popup("Snipped $name!", screen[0], screen[1], vColor, true))
            }
        } else if (e.victim != h.id) {
            if (planet.dist(e.x, e.y, e.z, h.x, h.y, h.z) < 30f) {
                c.particles.burst(p[0], p[1], p[2], 26, intArrayOf(vColor, 0xFFFFFFFF.toInt()), 0.9f)
                if (!quiet) c.audio.play(Sfx.SNIP, 0.35f, 1.25f)
            }
        }
    }

    private fun shake(amount: Float, time: Float) {
        val k = if (c.settings.reduceMotion) 0.25f else 1f
        c.camera.shake(amount * k, time)
    }

    // ------------------------------------------------------------------ drawing

    /** Tangent basis at a unit direction: t3 = along [hx, hy, hz] (projected), n3 = across. */
    private fun tangentBasis(x: Float, y: Float, z: Float, hx: Float, hy: Float, hz: Float) {
        val d = hx * x + hy * y + hz * z
        t3[0] = hx - x * d; t3[1] = hy - y * d; t3[2] = hz - z * d
        if (!normalize(t3)) {
            t3[0] = 0f; t3[1] = 1f; t3[2] = 0f
            val d2 = y
            t3[0] -= x * d2; t3[1] -= y * d2; t3[2] -= z * d2
            if (!normalize(t3)) { t3[0] = 1f; t3[1] = 0f; t3[2] = 0f }
        }
        n3[0] = y * t3[2] - z * t3[1]
        n3[1] = z * t3[0] - x * t3[2]
        n3[2] = x * t3[1] - y * t3[0]
    }

    private val hp = FloatArray(3)
    private val nrm = FloatArray(3)

    private fun render(b: PlanetBoard, dt: Float) {
        val cam = c.camera
        val vp = cam.vp
        GLES30.glClearColor(0f, 0f, 0f, 1f)
        GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT or GLES30.GL_DEPTH_BUFFER_BIT)
        GLES30.glEnable(GLES30.GL_BLEND)
        GLES30.glBlendFunc(GLES30.GL_ONE, GLES30.GL_ONE_MINUS_SRC_ALPHA)
        b.sync(c.width, c.height)
        b.updateWaves(if (paused) 0f else dt)
        val fx = cam.target[0] - cam.eye[0]
        val fy = cam.target[1] - cam.eye[1]
        val fz = cam.target[2] - cam.eye[2]
        GLES30.glBlendFunc(GLES30.GL_SRC_ALPHA, GLES30.GL_ONE_MINUS_SRC_ALPHA)
        b.drawObject(vp, cam.eye)
        b.drawSky(clock, atan2(fx, fz) / 3.1416f, atan2(fy, sqrt(fx * fx + fz * fz)) / 3.1416f, cam.aspect)
        b.drawTerritory(vp, cam.eye)

        val world = session.world
        val atlas = c.atlas
        val tex = atlas.texture
        val batch = c.batch
        // decals on the surface: shadows, scissor paths
        GLES30.glEnable(GLES30.GL_DEPTH_TEST)
        GLES30.glDepthMask(false)
        batch.begin(vp, cam)
        val ring = atlas.sprite("ring")
        val blob = atlas.sprite("blob_shadow")
        for (hz in world.hazards) {
            var a = 0f
            val step = 1.3f / planet.meanR
            while (a < 6.2832f) {
                hz.pathPoint(a, hp)
                val p = at(hp[0], hp[1], hp[2], PlanetBoard.LAND_H + 0.04f)
                tangentBasis(hp[0], hp[1], hp[2], hz.ax, hz.ay, hz.az)
                batch.decal(tex, ring, p[0], p[1], p[2], t3[0], t3[1], t3[2], n3[0], n3[1], n3[2], 0.16f, 0.16f, 0.9f, 0.3f, 0.3f, 0.45f)
                a += step
            }
            val p = at(hz.x, hz.y, hz.z, PlanetBoard.LAND_H + 0.03f)
            tangentBasis(hz.x, hz.y, hz.z, cam.eye[0], cam.eye[1], cam.eye[2])
            batch.decal(tex, blob, p[0], p[1], p[2], t3[0], t3[1], t3[2], n3[0], n3[1], n3[2], 1.6f, 1.6f, 0f, 0f, 0f, 0.35f)
        }
        for (pk in world.pickups) {
            val alpha = if (pk.alive) min(1f, pk.age * 4f) else (1f - pk.takenAge / 0.7f).coerceIn(0f, 1f)
            val p = at(pk.x, pk.y, pk.z, PlanetBoard.LAND_H + 0.03f)
            tangentBasis(pk.x, pk.y, pk.z, upv[0], upv[1], upv[2])
            batch.decal(tex, blob, p[0], p[1], p[2], t3[0], t3[1], t3[2], n3[0], n3[1], n3[2], 0.75f, 0.75f, 0f, 0f, 0f, 0.3f * alpha)
        }
        for (p in world.players) {
            if (!p.alive) continue
            val id = p.id
            val s = 1.35f * p.scale
            tangentBasis(headX[id], headY[id], headZ[id], p.hx, p.hy, p.hz)
            // shadow falls a little away from the key light
            var sx = headX[id] - (b.light[0] * 0.7f) / planet.meanR
            var sy = headY[id] - (b.light[1] * 0.7f) / planet.meanR
            var sz = headZ[id] - (b.light[2] * 0.7f) / planet.meanR
            val sl = sqrt(sx * sx + sy * sy + sz * sz)
            sx /= sl; sy /= sl; sz /= sl
            val q = at(sx, sy, sz, PlanetBoard.LAND_H + 0.04f)
            batch.decal(tex, blob, q[0], q[1], q[2], n3[0], n3[1], n3[2], t3[0], t3[1], t3[2], s * 0.75f, s, 0f, 0f, 0f, 0.42f)
        }
        batch.end()

        b.drawRibbons(vp, headX, headY, headZ, colors, accents, ribbons, clock)

        val planes = c.planes
        planes.begin(vp, cam, atlas.grain)
        planes.setLight(b.light[0], b.light[1], b.light[2])
        // ink outline pass (sticker look): depth-tested so the object hides planes behind it
        GLES30.glDepthMask(false)
        for (p in world.players) {
            if (!p.alive) continue
            val id = p.id
            drawPlane(b, p, id, true)
        }
        GLES30.glDepthMask(true)
        for (p in world.players) {
            if (!p.alive) continue
            drawPlane(b, p, p.id, false)
        }
        planes.end()

        GLES30.glEnable(GLES30.GL_DEPTH_TEST)
        GLES30.glDepthMask(false)
        batch.begin(vp, cam)
        for (pk in world.pickups) {
            val name = when (pk.type) {
                PickupType.SPEED -> "power_speed"
                PickupType.SHIELD -> "power_shield"
                PickupType.BOMB -> "power_bomb"
                PickupType.FREEZE -> "power_freeze"
                PickupType.STAR -> "token_star"
            }
            val sp = atlas.sprite(name)
            var half = sp.cells / 2f
            var a = min(1f, pk.age * 4f)
            var lift = PlanetBoard.LAND_H + 0.95f + 0.18f * sin(clock * 3f + pk.x * 7f)
            if (!pk.alive) {
                val t = (pk.takenAge / 0.7f).coerceIn(0f, 1f)
                half *= 1f + t * 0.8f
                a = 1f - t
                lift += t * 1.5f
            }
            val rot = if (pk.type == PickupType.STAR) sin(clock * 2f + pk.y * 5f) * 0.3f else 0f
            val p = at(pk.x, pk.y, pk.z, lift)
            batch.billboard(tex, sp, p[0], p[1], p[2], half, half / sp.aspect, rot, a = a)
        }
        for (hz in world.hazards) {
            val sc = atlas.sprite("hazard_scissors")
            val half = sc.cells / 2f
            val p = at(hz.x, hz.y, hz.z, PlanetBoard.LAND_H + 0.6f)
            batch.billboard(tex, sc, p[0], p[1], p[2], half, half / sc.aspect, hz.spin, a = 1f)
        }
        // name tags
        val labels = c.labels
        val lt = labels.texture
        for (p in world.players) {
            if (!p.alive) continue
            val id = p.id
            if (!p.isHuman && planet.dist(headX[id], headY[id], headZ[id], fol[0], fol[1], fol[2]) > folDist * 1.1f && blend > 0.5f) continue
            val slot = id - 1
            labels.ensure(slot, if (p.isBoss) "♛ " + p.name else p.name, (world.percent(id) * 10f).toInt(), colors[id], p.isHuman)
            val hw = 4.0f * (if (p.isBoss) 1.15f else 1f)
            // above the plane and nudged up the screen, so the camera's top-down view never hides the plane
            val q = at(headX[id], headY[id], headZ[id], PlanetBoard.LAND_H + 2.6f * p.scale)
            val up = 2.2f * p.scale
            batch.billboard(lt, labels.u0(slot), labels.v0(slot), labels.u1(slot), labels.v1(slot),
                q[0] + upv[0] * up, q[1] + upv[1] * up, q[2] + upv[2] * up, hw, hw / Labels.ASPECT)
        }
        c.particles.draw(batch, atlas)
        batch.end()
        GLES30.glDepthMask(true)
        GLES30.glDisable(GLES30.GL_DEPTH_TEST)
    }

    private fun drawPlane(b: PlanetBoard, p: Player, id: Int, outline: Boolean) {
        val x = headX[id]
        val y = headY[id]
        val z = headZ[id]
        b.normal(x, y, z, nrm)
        // heading in the tangent plane of the surface normal
        var fx = p.hx
        var fy = p.hy
        var fz = p.hz
        val d = fx * nrm[0] + fy * nrm[1] + fz * nrm[2]
        fx -= nrm[0] * d; fy -= nrm[1] * d; fz -= nrm[2] * d
        val fl = sqrt(fx * fx + fy * fy + fz * fz)
        if (fl < 1e-5f) return
        fx /= fl; fy /= fl; fz /= fl
        val lift = PlanetBoard.LAND_H + 1.1f + 0.09f * sin(clock * 3.1f + id)
        val q = at(x, y, z, 0f)
        val px = q[0] + nrm[0] * lift
        val py = q[1] + nrm[1] * lift
        val pz = q[2] + nrm[2] * lift
        val planes = c.planes
        if (outline) {
            planes.drawOn(models[id] ?: PlaneModel.DART, px - nrm[0] * 0.04f, py - nrm[1] * 0.04f, pz - nrm[2] * 0.04f,
                fx, fy, fz, nrm[0], nrm[1], nrm[2], bank[id], -4f, 1.85f * p.scale * 1.13f, INK, INK, 0, 1f, INK)
            return
        }
        var flash = 0f
        var flashColor = 0xFFFFFFFF.toInt()
        if (p.shieldTime > 0f) {
            flash = 0.22f + 0.12f * sin(clock * 12f)
            flashColor = 0xFF8FD3FF.toInt()
        } else if (p.frozenTime > 0f) {
            flash = 0.35f
            flashColor = 0xFFBFEFFF.toInt()
        }
        if (spawnFlash[id] > 0f) flash = max(flash, spawnFlash[id].coerceIn(0f, 1f) * 0.7f)
        planes.drawOn(models[id] ?: PlaneModel.DART, px, py, pz, fx, fy, fz, nrm[0], nrm[1], nrm[2], bank[id], -4f,
            1.85f * p.scale, planeColors[id], accents[id], patterns[id], flash, flashColor)
    }

    // ------------------------------------------------------------------ mini globe and snapshots

    private val globeCam = Camera()

    /** Points [globeCam] at the whole object from direction (x, y, z), screen-up [camUp]. */
    private fun aimGlobe(x: Float, y: Float, z: Float, aspect: Float, margin: Float) {
        globeCam.aspect = aspect
        val r = planet.maxR + PlanetBoard.LAND_H + 0.5f
        val d = globeCam.distToFitSphere(r, margin)
        globeCam.lookAt(x * d, y * d, z * d, 0f, 0f, 0f, camUp[0], camUp[1], camUp[2])
    }

    /** The HUD's mini globe: the whole object, painted, turned so the player is in front. */
    private fun drawGlobe(b: PlanetBoard) {
        val rect = c.globeRect ?: return
        if (phase == Phase.ENDED || rect.width() < 8f) return
        val x0 = rect.left.toInt()
        val w = rect.width().toInt()
        val h = rect.height().toInt()
        val y0 = c.height - rect.bottom.toInt()
        val hu = session.human
        GLES30.glViewport(x0, y0, w, h)
        GLES30.glEnable(GLES30.GL_SCISSOR_TEST)
        GLES30.glScissor(x0, y0, w, h)
        GLES30.glClearColor(0.12f, 0.17f, 0.32f, 1f)
        GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT or GLES30.GL_DEPTH_BUFFER_BIT)
        aimGlobe(headX[hu.id], headY[hu.id], headZ[hu.id], w / h.toFloat().coerceAtLeast(1f), 0.06f)
        GLES30.glBlendFunc(GLES30.GL_SRC_ALPHA, GLES30.GL_ONE_MINUS_SRC_ALPHA)
        b.drawObject(globeCam.vp, globeCam.eye)
        b.drawTerritory(globeCam.vp, globeCam.eye)
        // a white dot where you are
        if (hu.alive) {
            GLES30.glDisable(GLES30.GL_DEPTH_TEST)
            val batch = c.batch
            batch.begin(globeCam.vp, globeCam)
            val ring = c.atlas.sprite("ring")
            val q = at(headX[hu.id], headY[hu.id], headZ[hu.id], PlanetBoard.LAND_H + 0.6f)
            val pulse = 1f + 0.2f * sin(clock * 6f)
            val s = planet.meanR * 0.16f * pulse
            batch.billboard(c.atlas.texture, ring, q[0], q[1], q[2], s * 1.25f, s * 1.25f, 0f, 0.12f, 0.16f, 0.3f, 1f)
            batch.billboard(c.atlas.texture, ring, q[0], q[1], q[2], s, s, 0f, 1f, 1f, 1f, 1f)
            batch.end()
        }
        GLES30.glDisable(GLES30.GL_SCISSOR_TEST)
        GLES30.glDisable(GLES30.GL_DEPTH_TEST)
        GLES30.glViewport(0, 0, c.width, c.height)
    }

    /** The painted object on a transparent background (results and the share card). */
    private fun snapshot(): Bitmap? {
        val b = board ?: return null
        val size = 420
        val ids = IntArray(3)
        GLES30.glGenFramebuffers(1, ids, 0)
        GLES30.glGenRenderbuffers(2, ids, 1)
        val fb = ids[0]
        GLES30.glBindRenderbuffer(GLES30.GL_RENDERBUFFER, ids[1])
        GLES30.glRenderbufferStorage(GLES30.GL_RENDERBUFFER, GLES30.GL_RGBA8, size, size)
        GLES30.glBindRenderbuffer(GLES30.GL_RENDERBUFFER, ids[2])
        GLES30.glRenderbufferStorage(GLES30.GL_RENDERBUFFER, GLES30.GL_DEPTH_COMPONENT24, size, size)
        GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, fb)
        GLES30.glFramebufferRenderbuffer(GLES30.GL_FRAMEBUFFER, GLES30.GL_COLOR_ATTACHMENT0, GLES30.GL_RENDERBUFFER, ids[1])
        GLES30.glFramebufferRenderbuffer(GLES30.GL_FRAMEBUFFER, GLES30.GL_DEPTH_ATTACHMENT, GLES30.GL_RENDERBUFFER, ids[2])
        var bmp: Bitmap? = null
        if (GLES30.glCheckFramebufferStatus(GLES30.GL_FRAMEBUFFER) == GLES30.GL_FRAMEBUFFER_COMPLETE) {
            GLES30.glViewport(0, 0, size, size)
            GLES30.glClearColor(0f, 0f, 0f, 0f)
            GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT or GLES30.GL_DEPTH_BUFFER_BIT)
            val h = session.human
            // the player's side, seen a little from above
            var x = h.x + camUp[0] * 0.5f
            var y = h.y + camUp[1] * 0.5f
            var z = h.z + camUp[2] * 0.5f
            val l = sqrt(x * x + y * y + z * z)
            x /= l; y /= l; z /= l
            aimGlobe(x, y, z, 1f, 0.04f)
            GLES30.glBlendFunc(GLES30.GL_SRC_ALPHA, GLES30.GL_ONE_MINUS_SRC_ALPHA)
            b.drawObject(globeCam.vp, globeCam.eye)
            b.drawTerritory(globeCam.vp, globeCam.eye)
            val buf = ByteBuffer.allocateDirect(size * size * 4).order(ByteOrder.nativeOrder())
            GLES30.glReadPixels(0, 0, size, size, GLES30.GL_RGBA, GLES30.GL_UNSIGNED_BYTE, buf)
            val px = IntArray(size * size)
            buf.position(0)
            for (row in 0 until size) {
                val dst = (size - 1 - row) * size
                for (col in 0 until size) {
                    val r = buf.get().toInt() and 0xFF
                    val g = buf.get().toInt() and 0xFF
                    val bb = buf.get().toInt() and 0xFF
                    val a = buf.get().toInt() and 0xFF
                    px[dst + col] = (a shl 24) or (r shl 16) or (g shl 8) or bb
                }
            }
            bmp = Bitmap.createBitmap(px, size, size, Bitmap.Config.ARGB_8888)
        }
        GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, 0)
        GLES30.glDeleteRenderbuffers(2, ids, 1)
        GLES30.glDeleteFramebuffers(1, ids, 0)
        GLES30.glViewport(0, 0, c.width, c.height)
        GLES30.glDisable(GLES30.GL_DEPTH_TEST)
        return bmp
    }

    // ------------------------------------------------------------------ HUD bridge

    private fun publishHud() {
        val world = session.world
        val h = session.human
        val spec = spec
        val sorted = world.players.filter { it.alive || world.counts[it.id] > 0 }.sortedByDescending { world.counts[it.id] }
        val top = ArrayList<HudPlayer>(4)
        for (p in sorted.take(3)) top += HudPlayer(p.id, p.name, colors[p.id], world.percent(p.id), p.isHuman, p.isBoss)
        if (top.none { it.human }) top += HudPlayer(h.id, h.name, colors[h.id], world.percent(h.id), true, false)

        val arrows = ArrayList<EdgeArrow>(6)
        var danger = 0f
        val cam = c.camera
        val cdx = cam.eye[0]
        val cdy = cam.eye[1]
        val cdz = cam.eye[2]
        for (p in world.players) {
            if (p.isHuman || !p.alive) continue
            if (planet.dist(p.x, p.y, p.z, h.x, h.y, h.z) > 45f && !p.isBoss) continue
            val q = at(p.x, p.y, p.z, PlanetBoard.LAND_H)
            // a rival round the far side of the object counts as off screen too
            val facing = (q[0] - 0f) * cdx + q[1] * cdy + q[2] * cdz > 0f
            if (!cam.project(q[0], q[1], q[2], screen)) continue
            val sx = screen[0]
            val sy = screen[1]
            if (facing && sx in 0.03f..0.97f && sy in 0.1f..0.9f) continue
            val ax = sx - 0.5f
            val ay = sy - 0.5f
            val ang = atan2(ay, ax)
            val k = min(0.44f / max(abs(ax), 1e-4f), 0.38f / max(abs(ay), 1e-4f))
            val ex = (0.5f + ax * k).coerceIn(0.06f, 0.94f)
            val ey = (0.5f + ay * k).coerceIn(0.13f, 0.88f)
            val near = nearRibbon(p, h)
            arrows += EdgeArrow(ex, ey, ang, colors[p.id], near < 9f, p.isBoss)
        }
        if (h.alive && h.trail.size > 0) {
            for (p in world.players) {
                if (p.isHuman || !p.alive) continue
                val d = nearRibbon(p, h)
                danger = max(danger, (1f - (d - 2f) / 8f).coerceIn(0f, 1f))
            }
            if (danger > 0.6f) c.audio.play(Sfx.DANGER)
        }
        val countdown = if (phase == Phase.COUNTDOWN) (3 - phaseTime.toInt()).coerceIn(1, 3) else 0
        c.hud.value = HudState(
            level = level,
            phase = phase,
            countdown = countdown,
            mode = spec.mode,
            goal = spec.goal.summary(),
            t1 = spec.goal.t1,
            t2 = spec.goal.t2,
            t3 = spec.goal.t3,
            goalCount = spec.goal.count,
            timeLeft = if (phase == Phase.PLAYING || phase == Phase.DOWN || phase == Phase.ENDED) session.timeLeft else spec.timeLimit,
            timeLimit = spec.timeLimit,
            percent = session.percent(),
            bestPercent = session.bestPercent,
            stars = session.stars,
            previewStars = session.previewStars(),
            snips = session.humanSnips,
            starsCollected = h.stars,
            starTokens = spec.starTokens,
            bossPopped = session.bossPopped,
            rank = session.rankOf(h),
            ink = session.ink,
            inkEnabled = spec.inkEnabled,
            canFinish = session.canFinish,
            leaders = top,
            arrows = arrows,
            danger = danger,
            speedTime = h.speedTime.coerceAtLeast(0f),
            shieldTime = h.shieldTime.coerceAtLeast(0f),
            frozen = world.players.any { !it.isHuman && it.frozenTime > 0f },
            hints = spec.hints,
            outside = h.trail.size > 0,
            captures = session.captures,
            myColor = colors[h.id],
            fps = c.fps,
            conquerFrom = conquerFrom,
            conquerTotal = session.conquerTotal,
        )
    }

    /** Distance (world units) from rival [p] to the player's ribbon or plane. */
    private fun nearRibbon(p: Player, h: Player): Float {
        var best = planet.dist(p.x, p.y, p.z, h.x, h.y, h.z)
        val g = planet.grid
        var k = 0
        while (k < h.trail.size) {
            val c = h.trail[k]
            val dx = g.cx[c] - p.x
            val dy = g.cy[c] - p.y
            val dz = g.cz[c] - p.z
            best = min(best, sqrt(dx * dx + dy * dy + dz * dz) * planet.meanR)
            k += 3
        }
        return best
    }

    override fun release() {
        board?.release()
        board = null
    }

    companion object {
        const val VIEW_CELLS = 21f
        /** Follow camera tilt above the surface (radians). */
        private const val PITCH = 1.1f
        /** Screen share kept clear above the overview (the HUD), during the intro and the result. */
        const val INTRO_TOP = 0.2f
        const val ENDED_TOP = 0.1f
        /** Home showcase band: the screen share kept clear above and below the 3D object. */
        const val SHOW_TOP = 0.25f
        const val SHOW_BOTTOM = 0.44f
        private const val INK = 0xFF1F2A4A.toInt()
        private val ASSIST = intArrayOf(Pattern.STRIPES, Pattern.DOTS, Pattern.CHECKER, Pattern.ZIGZAG, Pattern.WAVES, Pattern.GRID, Pattern.STARS, Pattern.CONFETTI)
    }
}
