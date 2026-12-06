package com.znraznra.candy

import com.znraznra.candy.ui.components.CandyFlavor
import com.znraznra.candy.ui.components.SpecialPower
import com.znraznra.candy.ui.game.CandyItem
import com.znraznra.candy.ui.game.GameEngine
import com.znraznra.candy.ui.game.GameMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GameEngineTest {

    @Test
    fun startsWith6x6BoardAndSingleEmptySlot() {
        val engine = GameEngine()
        engine.startNewSession(GameMode.CLASSIC, preferredGridSize = 6)

        assertEquals(6, engine.rows)
        assertEquals(6, engine.cols)
        assertEquals(3, engine.linesToGo)
        assertEquals(80, engine.timeLeftSeconds)

        var nullCount = 0
        for (r in 0 until engine.rows) {
            for (c in 0 until engine.cols) {
                if (engine.grid[r][c] == null) nullCount++
            }
        }
        assertEquals(1, nullCount)
        assertNull(engine.grid[engine.emptyRow][engine.emptyCol])
    }

    @Test
    fun slidesSegmentIntoEmptySlotAndMatchesFullLineWithWildcard() {
        val engine = GameEngine()
        engine.startNewSession(GameMode.CLASSIC, preferredGridSize = 6)

        // Construct a deterministic test board where sliding row 0 left into (0, 5) completes row 0
        for (r in 0 until 6) {
            for (c in 0 until 6) {
                val flavor = if ((r + c) % 2 == 0) CandyFlavor.CHERRY_BEAN else CandyFlavor.LEMON_DROP
                engine.grid[r][c] = CandyItem(id = (r * 6 + c + 1).toLong(), flavor = flavor)
            }
        }
        // Place empty slot at (0, 4) and 5 matching candies + 1 Rainbow Wildcard in row 0 / col 5?
        // Easier: empty slot at (0, 0), and (1, 0) has the 6th matching candy while row 0 cols 1..5 match!
        engine.grid[0][0] = CandyItem(id = 100L, flavor = CandyFlavor.TANGERINE_DROP)
        for (c in 1..4) {
            engine.grid[0][c] = CandyItem(id = (200 + c).toLong(), flavor = CandyFlavor.GRAPE_CLUSTER)
        }
        engine.grid[0][5] = CandyItem(
            id = 205L,
            flavor = CandyFlavor.CHERRY_BEAN,
            power = SpecialPower.RAINBOW_TRUFFLE
        )
        // Put the 6th Grape candy at (1, 0) and empty slot at (0, 0) by shifting:
        // Actually set (0, 0) = null (emptyRow=0, emptyCol=0 via reflection or slide to (0,0) first)
        val curEmptyR = engine.emptyRow
        val curEmptyC = engine.emptyCol
        if (curEmptyC != 0) engine.tapCandy(curEmptyR, 0)
        if (engine.emptyRow != 0) engine.tapCandy(0, 0)

        // Now empty slot is guaranteed at (0, 0). Reset row 0 cols 1..5 and (1, 0) cleanly:
        for (c in 1..4) {
            engine.grid[0][c] = CandyItem(id = (300 + c).toLong(), flavor = CandyFlavor.GRAPE_CLUSTER)
        }
        engine.grid[0][5] = CandyItem(
            id = 305L,
            flavor = CandyFlavor.CHERRY_BEAN,
            power = SpecialPower.RAINBOW_TRUFFLE
        )
        engine.grid[1][0] = CandyItem(id = 306L, flavor = CandyFlavor.GRAPE_CLUSTER)

        val beforeToGo = engine.linesToGo
        val outcome = engine.tapCandy(1, 0)

        assertNotNull(outcome)
        assertTrue(outcome!!.didSlide)
        assertTrue(outcome.linesCleared >= 1)
        assertTrue(engine.linesToGo < beforeToGo)
        assertEquals(1, engine.emptyRow)
        assertEquals(0, engine.emptyCol)
        assertNull(engine.grid[1][0])
    }

    @Test
    fun licoriceBlocksLineMatchingUntilCleared() {
        val engine = GameEngine()
        engine.startNewSession(GameMode.CLASSIC, preferredGridSize = 6)

        // Move empty slot to (1, 0)
        if (engine.emptyCol != 0) engine.tapCandy(engine.emptyRow, 0)
        if (engine.emptyRow != 1) engine.tapCandy(1, 0)

        // Fill row 0 with 5 Cherry Beans and 1 Black Licorice at (0, 5)
        for (c in 0..4) {
            engine.grid[0][c] = CandyItem(id = (400 + c).toLong(), flavor = CandyFlavor.CHERRY_BEAN)
        }
        engine.grid[0][5] = CandyItem(id = 405L, flavor = CandyFlavor.LICORICE_COIL)

        // Slide unrelated cell (1, 1) -> empty moves to (1, 1); row 0 still has Black Licorice so must NOT match
        val outcome = engine.tapCandy(1, 1)
        assertNotNull(outcome)
        assertTrue(outcome!!.didSlide)
        assertEquals(0, outcome.linesCleared)
    }

    @Test
    fun timerTicksDownInClassicModeUntilGameOver() {
        val engine = GameEngine()
        engine.startNewSession(GameMode.CLASSIC, preferredGridSize = 6)

        val startTime = engine.timeLeftSeconds
        assertFalse(engine.tickTimerSecond())
        assertEquals(startTime - 1, engine.timeLeftSeconds)

        repeat(startTime - 2) {
            assertFalse(engine.tickTimerSecond())
        }
        assertTrue(engine.tickTimerSecond())
        assertTrue(engine.isGameOver)
    }
}
