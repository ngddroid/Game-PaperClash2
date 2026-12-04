package com.ngstudio.landrush.paperclash.io3d.engine

import com.ngstudio.landrush.paperclash.io3d.engine.ai.BotProfile
import com.ngstudio.landrush.paperclash.io3d.engine.level.Journey
import com.ngstudio.landrush.paperclash.io3d.engine.level.LevelValidator
import com.ngstudio.landrush.paperclash.io3d.engine.level.Mode
import com.ngstudio.landrush.paperclash.io3d.engine.sim.Simulator
import com.ngstudio.landrush.paperclash.io3d.engine.surface.SolidLibrary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class JourneyTest {
    @Test
    fun journeyVisitsAllShapesOnce() {
        assertEquals(505, SolidLibrary.all.size)
        assertEquals(505, Journey.order.size)
        assertEquals(Journey.order.size, Journey.order.toSet().size)
        assertEquals("cube", Journey.order[0])
        // easy first: the first ten shapes are all smooth (tier 0)
        for (k in 0 until 10) assertEquals("shape $k ${Journey.order[k]}", 0, SolidLibrary.byId(Journey.order[k]).tier)
    }

    @Test
    fun everyJourneyRoundBuildsAndValidates() {
        val problems = ArrayList<String>()
        for (k in 0 until Journey.count) {
            for (round in 0 until 3) {
                val spec = Journey.spec(k, round)
                assertEquals(Mode.CONQUER, spec.mode)
                val issues = LevelValidator.validate(spec, Journey.planet(spec), null)
                if (issues.isNotEmpty()) problems += "shape $k (${spec.shapeId}) round $round: ${issues.joinToString("; ")}"
            }
        }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }

    @Test
    fun aNewPlayerConquersTheFirstShapesInAFewRounds() {
        val report = StringBuilder()
        for (k in 0 until 4) {
            var rounds = 0
            var total = 0f
            var sumGain = 0f
            val trials = 6
            var roundsTotal = 0
            for (t in 0 until trials) {
                total = 0f
                rounds = 0
                while (total < 100f && rounds < 30) {
                    val g = Simulator.journeyRound(k, rounds, total, BotProfile.NOVICE, 9_000L + k * 101L + t * 7L + rounds)
                    sumGain += g
                    total = minOf(100f, total + g)
                    rounds++
                }
                roundsTotal += rounds
            }
            val avgRounds = roundsTotal / trials.toFloat()
            report.append("shape $k ${Journey.order[k]}: ${"%.1f".format(avgRounds)} rounds, ${"%.1f".format(sumGain / roundsTotal)}% per round\n")
            assertTrue("shape $k takes ${avgRounds} rounds\n$report", avgRounds <= 8f)
        }
        println(report)
    }
}
