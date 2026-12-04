package com.ngstudio.landrush.paperclash.io3d.engine.level

import com.ngstudio.landrush.paperclash.io3d.engine.surface.Planet
import com.ngstudio.landrush.paperclash.io3d.engine.world.World
import kotlin.math.abs

/** Static checks every level must pass (run over all 5,000 levels by the test suite). */
object LevelValidator {
    fun validate(spec: LevelSpec, planet: Planet, prev: LevelSpec?): List<String> {
        val issues = ArrayList<String>()
        val players = spec.playerCount
        if (players > World.MAX_PLAYERS) issues += "too many players ($players)"
        if (spec.rivals.isEmpty()) issues += "no rivals"
        if (planet.area < 1800) issues += "board too small (${planet.area})"
        if (planet.area < spec.targetArea * 0.7f || planet.area > spec.targetArea * 1.3f) {
            issues += "area ${planet.area} far from target ${spec.targetArea}"
        }
        if (planet.area.toFloat() / players < 900f) issues += "crowded (${planet.area / players} cells per plane)"
        if (planet.shape.minR < 0.12f) issues += "object pinches to the centre (${planet.shape.minR})"

        if (planet.spawns.size != players) {
            issues += "spawns ${planet.spawns.size} != players $players"
        } else {
            var minPair = Float.MAX_VALUE
            for (a in planet.spawns.indices) for (b in a + 1 until planet.spawns.size) {
                minPair = minOf(minPair, planet.cellDist(planet.spawns[a], planet.spawns[b]))
            }
            if (players > 1 && minPair < 2 * spec.startRadius + 4) issues += "spawns too close ($minPair)"
        }

        val g = spec.goal
        when (g.mode) {
            Mode.CLAIM, Mode.SURVIVE -> {
                if (!(g.t1 > 0f && g.t1 < g.t2 && g.t2 < g.t3 && g.t3 <= 90f)) issues += "bad thresholds $g"
                if (g.t1 > 50f) issues += "goal too high (${g.t1}%)"
            }
            Mode.COIN_RUSH -> {
                if (!(g.t1 < g.t2 && g.t2 < g.t3)) issues += "bad thresholds $g"
                if (spec.starTokens < g.t3) issues += "not enough stars (${spec.starTokens} < ${g.t3})"
            }
            Mode.KNOCKOUT -> {
                if (g.count < 1) issues += "knockout without a count"
                if (spec.rivals.size < g.count + 1) issues += "not enough rivals to snip"
            }
            Mode.DOMINATE -> if (!(g.t2 < g.t3 && g.t3 <= 90f)) issues += "bad thresholds $g"
            Mode.BOSS -> {
                if (!spec.isBoss) issues += "boss level without a boss"
                if (!(g.t2 < g.t3 && g.t3 <= 90f)) issues += "bad thresholds $g"
            }
            Mode.CONQUER -> if (spec.timeLimit > 0f) issues += "journey rounds have no timer"
        }
        if (g.mode != Mode.CONQUER && (spec.timeLimit < 60f || spec.timeLimit > 200f)) issues += "time limit ${spec.timeLimit}"
        if (prev != null) {
            val worldStart = (spec.number - 1) % Worlds.LEVELS_PER_WORLD == 0
            val afterBoss = prev.number % 50 == 0
            val jump = abs(spec.difficulty - prev.difficulty)
            if (!worldStart && !afterBoss && spec.number % 50 != 0 && spec.number > Handcrafted.COUNT + 1 && jump > 0.08f) {
                issues += "difficulty jump $jump"
            }
        }
        return issues
    }
}
