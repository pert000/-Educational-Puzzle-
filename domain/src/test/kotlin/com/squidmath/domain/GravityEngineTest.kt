package com.squidmath.domain

import kotlin.test.Test
import kotlin.test.assertNotNull

class GravityEngineTest {
    @Test
    fun `gravity collapses and refills nulls`() {
        val board = BoardManager(size = 4, seed = 1L, difficulty = Difficulty.EASY)
        board.generate(emptySet())
        board.grid[3][0] = null
        board.grid[2][0] = null
        board.applyGravityAndRefill()
        repeat(4) { r -> assertNotNull(board.grid[r][0]) }
    }
}
