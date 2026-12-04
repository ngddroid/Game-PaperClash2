package com.ngstudio.landrush.paperclash.io3d.engine.level

import com.ngstudio.landrush.paperclash.io3d.engine.ai.Archetype
import com.ngstudio.landrush.paperclash.io3d.engine.ai.BotProfile
import com.ngstudio.landrush.paperclash.io3d.engine.core.MathX
import com.ngstudio.landrush.paperclash.io3d.engine.core.Rng
import com.ngstudio.landrush.paperclash.io3d.engine.surface.CubeGrid
import com.ngstudio.landrush.paperclash.io3d.engine.surface.Planet
import com.ngstudio.landrush.paperclash.io3d.engine.surface.SolidCategory
import com.ngstudio.landrush.paperclash.io3d.engine.surface.SolidLibrary
import com.ngstudio.landrush.paperclash.io3d.engine.surface.SolidVariant
import com.ngstudio.landrush.paperclash.io3d.engine.world.PickupType
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * The Shape Journey, the game's main mode: every one of the 100 objects is a map. Rounds have no
 * timer; the land you gain in each round adds up on that shape, and at 100% it is conquered and
 * the next shape opens. Shapes go from soft and easy (a puffy cube) to spiky and crowded.
 *
 * Specs are deterministic per (shape, round number), so a round can be replayed in tests.
 */
object Journey {
    private const val SALT = 0x10A2E7L

    /** Shape ids in journey order: the easy tiers first, categories taking turns. */
    val order: List<String> by lazy { buildOrder() }

    val count: Int get() = order.size

    fun index(id: String): Int = order.indexOf(id)

    fun shapeAt(k: Int) = SolidLibrary.byId(order[k.coerceIn(0, order.size - 1)])

    private fun buildOrder(): List<String> {
        val out = ArrayList<String>()
        out += "cube"
        for (tier in 0..2) {
            val lanes = SolidCategory.entries.map { c -> ArrayDeque(SolidLibrary.all.filter { it.category == c && it.tier == tier && it.id !in out }) }
            while (lanes.any { it.isNotEmpty() }) {
                for (lane in lanes) {
                    val s = lane.removeFirstOrNull() ?: continue
                    out += s.id
                }
            }
        }
        return out
    }

    /** 0.04 on the first shape to about 0.85 on the final shape. */
    fun difficulty(k: Int): Float = 0.04f + 0.81f * (k / (count - 1).toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f).pow(1.15f)

    /** Coins for conquering shape [k]; later shapes pay more. */
    fun reward(k: Int): Int = 300 + k * 40

    fun spec(k: Int, round: Int): LevelSpec {
        val shape = shapeAt(k)
        val d = difficulty(k)
        val rng = Rng(SALT * 1_000_003L + k * 7919L + round * 104_729L)
        val rivalCount = when {
            k < 2 -> 2
            k < 6 -> 3
            else -> (2.5f + 5.5f * d).roundToInt().coerceIn(3, 8)
        }
        val used = HashSet<String>()
        val styles = (1..45).toMutableList()
        rng.shuffle(styles)
        val rivals = List(rivalCount) { i ->
            val profile = when {
                k < 3 -> BotProfile.rival(0.05f, Archetype.PASSIVE, mercy = true).copy(speedMul = 0.82f)
                k < 8 -> BotProfile.rival(0.1f, if (i % 2 == 0) Archetype.TIMID else Archetype.BUILDER, mercy = true)
                    .copy(speedMul = 0.86f, chase = 0.03f)
                else -> {
                    val rd = MathX.clamp(d + rng.range(-0.08f, 0.08f), 0f, 1f)
                    val r = rng.nextFloat()
                    val arch = when {
                        r < 0.3f - 0.1f * d -> Archetype.TIMID
                        r < 0.55f -> Archetype.BUILDER
                        r < 0.82f -> Archetype.HUNTER
                        else -> Archetype.TRICKSTER
                    }
                    BotProfile.rival(rd, arch)
                }
            }
            RivalSpec(RivalNames.pick(rng, used), styles[i % styles.size], profile)
        }
        val yaw = rng.range(0f, 360f)
        val variant = if (shape.upright) {
            SolidVariant(yaw, rng.range(-10f, 10f), rng.range(-6f, 6f), rng.nextInt())
        } else {
            SolidVariant(yaw, rng.range(-70f, 70f), rng.range(-45f, 45f), rng.nextInt())
        }
        val powerUps = when {
            k < 3 -> emptyList()
            k < 12 -> listOf(PickupType.SPEED, PickupType.SHIELD)
            else -> listOf(PickupType.SPEED, PickupType.SHIELD, PickupType.BOMB, PickupType.FREEZE)
        }
        return LevelSpec(
            number = k + 1,
            world = k / 10 + 1,
            theme = 0,
            lap = 0,
            shapeId = shape.id,
            variant = variant,
            targetArea = ((1150f + 450f * d) * (rivalCount + 1)).toInt().coerceIn(3000, 14000),
            startRadius = 4,
            rivals = rivals,
            goal = Goal(Mode.CONQUER, 100f, 100f, 100f),
            timeLimit = 0f,
            powerUps = powerUps,
            powerUpEvery = MathX.clamp(15f - 5f * d, 9f, 15f),
            firstPowerUpAt = rng.range(6f, 10f),
            maxPowerUps = 2,
            rivalsUsePowerUps = k >= 20,
            hazards = if (k >= 30 && rng.chance(0.25f + 0.4f * d)) 1 else 0,
            hazardSpeed = 2.6f + d,
            starTokens = 0,
            difficulty = d,
            seed = rng.nextLong(),
            hints = if (k == 0 && round == 0) Hints.STEER or Hints.LEAVE or Hints.CLOSE else 0,
            inkEnabled = k >= 5,
        )
    }

    fun planet(spec: LevelSpec): Planet =
        Planet(SolidLibrary.byId(spec.shapeId), SolidLibrary.shape(spec.shapeId), CubeGrid.of(CubeGrid.sizeFor(spec.targetArea)),
            spec.variant, spec.playerCount, spec.startRadius + 1, spec.seed)
}
