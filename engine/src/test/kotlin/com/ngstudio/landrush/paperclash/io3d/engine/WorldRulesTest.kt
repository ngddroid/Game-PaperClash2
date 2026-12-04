package com.ngstudio.landrush.paperclash.io3d.engine

import com.ngstudio.landrush.paperclash.io3d.engine.core.Rng
import com.ngstudio.landrush.paperclash.io3d.engine.surface.CubeGrid
import com.ngstudio.landrush.paperclash.io3d.engine.surface.Planet
import com.ngstudio.landrush.paperclash.io3d.engine.surface.SolidLibrary
import com.ngstudio.landrush.paperclash.io3d.engine.surface.SolidVariant
import com.ngstudio.landrush.paperclash.io3d.engine.world.Cause
import com.ngstudio.landrush.paperclash.io3d.engine.world.Player
import com.ngstudio.landrush.paperclash.io3d.engine.world.World
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WorldRulesTest {
    private val n = 24
    private val face = 4 // +Z: inside one face the cells form a plain n×n grid

    private fun planet(id: String = "sphere") = Planet(SolidLibrary.byId(id), SolidLibrary.shape(id), CubeGrid.of(n), SolidVariant(), 2, 3, 7)

    private fun cell(i: Int, j: Int) = face * n * n + j * n + i

    /** Cells walked in a straight line on the face from (x0, y0) to (x1, y1), excluding the start. */
    private fun line(x0: Int, y0: Int, x1: Int, y1: Int): List<Int> {
        val out = ArrayList<Int>()
        var x = x0
        var y = y0
        while (x != x1 || y != y1) {
            if (x != x1) x += if (x1 > x) 1 else -1 else y += if (y1 > y) 1 else -1
            out += cell(x, y)
        }
        return out
    }

    private fun walk(world: World, p: Player, vararg corners: Int) {
        val g = world.grid
        var cx = g.col(p.cell)
        var cy = g.row(p.cell)
        var k = 0
        while (k < corners.size) {
            world.walkForTest(p, line(cx, cy, corners[k], corners[k + 1]).toIntArray())
            cx = corners[k]
            cy = corners[k + 1]
            k += 2
        }
    }

    @Test
    fun gridIsASoundClosedSurface() {
        for (size in listOf(12, 21, 33, 48)) {
            val g = CubeGrid(size)
            for (c in 0 until g.cells) {
                assertEquals("centre of $c maps back", c, g.cellOf(g.cx[c], g.cy[c], g.cz[c]))
                val seen = HashSet<Int>()
                for (k in 0..3) {
                    val m = g.nbr[c * 4 + k]
                    assertTrue("$c neighbour $m distinct", m != c && seen.add(m))
                    assertTrue("$c ↔ $m symmetric (n=$size)", g.isNeighbour(m, c))
                }
            }
            // everything reachable
            val seen = BooleanArray(g.cells)
            val q = ArrayDeque<Int>()
            q.add(0)
            seen[0] = true
            var count = 1
            while (q.isNotEmpty()) {
                val c = q.removeFirst()
                for (k in 0..3) {
                    val m = g.nbr[c * 4 + k]
                    if (!seen[m]) {
                        seen[m] = true
                        count++
                        q.add(m)
                    }
                }
            }
            assertEquals(g.cells, count)
        }
    }

    @Test
    fun spawnClaimsARoundDisc() {
        val world = World(planet(), Rng(1))
        val p = Player(1, "me", 0, true)
        world.addPlayer(p)
        world.spawnAt(p, cell(12, 12), 3)
        assertTrue(p.alive)
        assertEquals(cell(12, 12), p.cell)
        assertTrue("disc size ${world.counts[1]}", world.counts[1] in 25..45)
        for (j in 11..13) for (i in 11..13) assertEquals(1, world.owner[cell(i, j)])
    }

    @Test
    fun closingALoopPaintsTheInsideOnly() {
        val world = World(planet(), Rng(2))
        val p = Player(1, "me", 0, true)
        world.addPlayer(p)
        world.spawnAt(p, cell(8, 8), 2)
        walk(world, p, 8, 18, 18, 18, 18, 8, 9, 8)
        assertFalse("ribbon closed", p.hasTrail)
        for (j in 10..17) for (i in 10..17) assertEquals("inside $i,$j", 1, world.owner[cell(i, j)])
        // the rest of the object stays free: the other side of the loop is the big side
        assertEquals(0, world.owner[(5 * n * n) + n * n / 2])
        assertTrue(world.percent(1) < 15f)
    }

    @Test
    fun crossingARibbonPopsItsOwner() {
        val world = World(planet(), Rng(3))
        val me = Player(1, "me", 0, true)
        val rival = Player(2, "rival", 1, false)
        world.addPlayer(me)
        world.addPlayer(rival)
        world.spawnAt(me, cell(4, 12), 2)
        world.spawnAt(rival, cell(19, 4), 2)
        walk(world, rival, 19, 14, 12, 14)
        assertTrue(rival.hasTrail)
        walk(world, me, 9, 12, 15, 12, 15, 16)
        assertFalse(rival.alive)
        assertEquals(Cause.SNIPPED, rival.deathCause)
        assertEquals(0, world.counts[2])
        assertTrue("the snipper takes the land", world.counts[1] > 30)
    }

    @Test
    fun crossingYourOwnRibbonIsSafe() {
        val world = World(planet(), Rng(4))
        val p = Player(1, "me", 0, true)
        world.addPlayer(p)
        world.spawnAt(p, cell(4, 4), 2)
        walk(world, p, 4, 12, 10, 12, 10, 9, 2, 9)
        assertTrue(p.alive)
    }

    @Test
    fun enclosedRivalWithNoLandPops() {
        val world = World(planet(), Rng(5))
        val me = Player(1, "me", 0, true)
        val rival = Player(2, "rival", 1, false)
        world.addPlayer(me)
        world.addPlayer(rival)
        world.spawnAt(me, cell(4, 4), 2)
        world.spawnAt(rival, cell(12, 12), 1)
        walk(world, me, 4, 18, 18, 18, 18, 4, 5, 4)
        assertFalse(rival.alive)
        assertEquals(Cause.SURROUNDED, rival.deathCause)
    }

    @Test
    fun unsteeredPlanesFlyRoundEveryObjectWithoutStalling() {
        for (def in SolidLibrary.all) {
            val pl = Planet(def, SolidLibrary.shape(def.id), CubeGrid.of(21), SolidVariant(30f, 20f, 10f), 1, 3, 3)
            val world = World(pl, Rng(9))
            val p = Player(1, "me", 0, true)
            world.addPlayer(p)
            world.spawnAt(p, pl.spawns[0], pl.cells) // the whole object is home: no ribbon, no pop
            val rng = Rng(def.id.hashCode().toLong())
            var lastCell = p.cell
            var moves = 0
            for (tick in 0 until 60 * 30) {
                if (tick % 90 == 0) {
                    p.tx = rng.range(-1f, 1f); p.ty = rng.range(-1f, 1f); p.tz = rng.range(-1f, 1f)
                }
                world.tick(1f / 60f)
                assertTrue(p.alive)
                if (p.cell != lastCell) {
                    moves++
                    lastCell = p.cell
                }
            }
            // 30 s at 6.5 cells/s crosses well over 100 cells on every object
            assertTrue("${def.id}: only $moves cell changes", moves > 100)
        }
    }
}
