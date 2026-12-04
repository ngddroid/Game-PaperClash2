package com.ngstudio.landrush.paperclash.io3d.data

import com.ngstudio.landrush.paperclash.io3d.engine.game.EndReason
import com.ngstudio.landrush.paperclash.io3d.engine.game.SessionResult
import com.ngstudio.landrush.paperclash.io3d.engine.level.Journey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class JourneyProgressTest {
    private fun round(gained: Float) = SessionResult(
        won = false, stars = 0, percent = gained, bestPercent = gained, snips = 0, time = 60f,
        reason = EndReason.POPPED, killerName = null, starsCollected = 0, bossPopped = false, rank = 1, maxCombo = 1,
        captures = 2, cause = null, hunted = false, gained = gained,
    )

    private fun play(d: SaveData, k: Int, gained: Float) = Progress.applyJourney(d, k, Journey.spec(k, 0), round(gained), 60f)

    @Test
    fun onlyTheFirstShapeStartsOpen() {
        val d = SaveData()
        assertTrue(Progress.isShapeUnlocked(d, 0))
        assertFalse(Progress.isShapeUnlocked(d, 1))
        assertEquals(0, Progress.currentShape(d))
        assertEquals(0, Progress.shapesConquered(d))
    }

    @Test
    fun roundsAddUpUntilTheShapeIsConquered() {
        var (d, r) = play(SaveData(), 0, 40f)
        assertEquals(40f, Progress.shapePercent(d, 0), 0.01f)
        assertFalse(r.conquered)
        assertNull(r.nextShape)
        assertFalse(Progress.isShapeUnlocked(d, 1))
        val coins0 = d.coins
        val (d2, r2) = play(d, 0, 75f)
        assertEquals(100f, Progress.shapePercent(d2, 0), 0.01f)
        assertTrue(r2.conquered)
        assertEquals(1, r2.nextShape)
        assertTrue(Progress.isShapeUnlocked(d2, 1))
        assertEquals(1, Progress.currentShape(d2))
        assertTrue("conquest bonus paid", d2.coins - coins0 >= Journey.reward(0))
        assertEquals(1, d2.album[Journey.order[0]])
        assertEquals(2, Progress.roundOf(d2, 0))
        d = d2
        r = r2
    }

    @Test
    fun aRoundThatGainedNothingPaysNothing() {
        val d0 = SaveData()
        val (d, r) = play(d0, 0, 0.4f)
        assertEquals(0, r.coins)
        assertEquals(d0.coins, d.coins)
        assertEquals(1, Progress.roundOf(d, 0))
        val (_, r2) = play(d, 0, 12f)
        assertEquals(10 + 14, r2.coins)
    }

    @Test
    fun replayingAConqueredShapeChangesNothing() {
        val (d, _) = play(SaveData(), 0, 100f)
        val (again, r) = play(d, 0, 30f)
        assertFalse(r.conquered)
        assertEquals(100f, Progress.shapePercent(again, 0), 0.01f)
        assertEquals(1, Progress.journeyFrontier(again))
    }

    @Test
    fun anAdOpensOnlyThatShape() {
        val d = Progress.unlockShapeByAd(SaveData(), 7)
        assertTrue(Progress.isShapeUnlocked(d, 7))
        assertFalse(Progress.isShapeUnlocked(d, 6))
        assertFalse(Progress.isShapeUnlocked(d, 8))
        assertEquals(7, Progress.currentShape(d))
        // conquering it opens the one after it
        val (d2, r) = play(d, 7, 100f)
        assertEquals(8, r.nextShape)
        assertTrue(Progress.isShapeUnlocked(d2, 8))
    }
}
