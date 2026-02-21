package com.squidmath.domain

import kotlin.test.Test
import kotlin.test.assertNotNull

class MoveFinderTest {
    @Test
    fun `generated board has at least one valid move`() {
        val board = BoardManager(size = 8, seed = 42L, difficulty = Difficulty.MEDIUM)
        board.generate(emptySet())
        val move = MoveFinder().findAnyValidSwap(board.grid)
        assertNotNull(move)
    }
}
