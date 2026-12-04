package com.ngstudio.landrush.paperclash.io3d.engine

import com.ngstudio.landrush.paperclash.io3d.engine.level.Handcrafted
import com.ngstudio.landrush.paperclash.io3d.engine.level.LevelGenerator
import com.ngstudio.landrush.paperclash.io3d.engine.level.LevelValidator
import com.ngstudio.landrush.paperclash.io3d.engine.level.Mode
import com.ngstudio.landrush.paperclash.io3d.engine.level.Worlds
import com.ngstudio.landrush.paperclash.io3d.engine.surface.SolidLibrary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Collections
import java.util.stream.IntStream

class LevelsTest {
    @Test
    fun everyObjectIsAClosedPlayableSurface() {
        assertTrue(SolidLibrary.all.size >= 45)
        assertEquals(SolidLibrary.all.size, SolidLibrary.all.map { it.id }.toSet().size)
        val fails = ArrayList<String>()
        for (d in SolidLibrary.all) {
            val s = SolidLibrary.shape(d.id)
            if (s.minR <= 0.15f) fails += "${d.id} pinches (min ${s.minR})"
            if (s.maxR >= 2.2f) fails += "${d.id} too big (max ${s.maxR})"
            if (s.area <= 3f) fails += "${d.id} area ${s.area}"
            if (s.maxR / s.minR >= 6f) fails += "${d.id} too stretched (${s.maxR / s.minR})"
        }
        assertTrue(fails.joinToString("\n"), fails.isEmpty())
    }

    @Test
    fun scheduleNeverRepeatsAnObjectWithinEightLevels() {
        val s = LevelGenerator.schedule
        for (n in 2..Worlds.TOTAL_LEVELS) {
            for (back in 1..7) {
                if (n - back < 1) break
                assertTrue("level $n repeats ${s[n]} from ${n - back}", s[n] != s[n - back])
            }
        }
    }

    @Test
    fun specsAreDeterministic() {
        for (n in listOf(1, 5, 10, 11, 37, 50, 499, 1250, 3333, 5000)) {
            val a = LevelGenerator.spec(n)
            LevelGenerator.clearCaches()
            val b = LevelGenerator.spec(n)
            assertEquals("level $n", a, b)
            val ma = LevelGenerator.buildPlanet(a)
            val mb = LevelGenerator.buildPlanet(b)
            assertTrue("level $n board", ma.cells == mb.cells && ma.spawns.contentEquals(mb.spawns) && ma.cellR.contentEquals(mb.cellR))
        }
    }

    @Test
    fun modeCadence() {
        assertEquals(Mode.BOSS, LevelGenerator.modeFor(50))
        assertEquals(Mode.COIN_RUSH, LevelGenerator.modeFor(25))
        assertEquals(Mode.KNOCKOUT, LevelGenerator.modeFor(15))
        assertEquals(Mode.DOMINATE, LevelGenerator.modeFor(18))
        assertEquals(Mode.SURVIVE, LevelGenerator.modeFor(33))
        assertEquals(Mode.CLAIM, LevelGenerator.modeFor(11))
        assertEquals(Mode.BOSS, Handcrafted.spec(10).mode)
        assertEquals(Mode.COIN_RUSH, Handcrafted.spec(5).mode)
    }

    /** The big one: all 5,000 levels build and pass every static check. */
    @Test
    fun allFiveThousandLevelsAreValid() {
        val problems = Collections.synchronizedList(ArrayList<String>())
        IntStream.rangeClosed(1, Worlds.TOTAL_LEVELS).parallel().forEach { n ->
            val spec = LevelGenerator.spec(n)
            val prev = if (n > 1) LevelGenerator.spec(n - 1) else null
            val planet = LevelGenerator.buildPlanet(spec)
            val issues = LevelValidator.validate(spec, planet, prev)
            if (issues.isNotEmpty()) problems += "L$n (${spec.shapeId}, ${spec.mode}): ${issues.joinToString("; ")}"
        }
        val sorted = problems.sortedBy { it.substringAfter("L").substringBefore(" ").toIntOrNull() ?: 0 }
        assertTrue("${sorted.size} invalid levels:\n" + sorted.take(60).joinToString("\n"), sorted.isEmpty())
    }
}
