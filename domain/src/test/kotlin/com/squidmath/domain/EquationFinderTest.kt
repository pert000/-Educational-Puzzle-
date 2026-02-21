package com.squidmath.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class EquationFinderTest {
    @Test
    fun `finds horizontal and vertical equations`() {
        val empty = BoardCell(CellSymbol.Number(9))
        val grid = List(8) { MutableList<BoardCell?>(8) { empty } }
        grid[0][0] = BoardCell(CellSymbol.Number(1))
        grid[0][1] = BoardCell(CellSymbol.Equals)
        grid[0][2] = BoardCell(CellSymbol.Number(1))
        grid[1][5] = BoardCell(CellSymbol.Number(2))
        grid[2][5] = BoardCell(CellSymbol.Equals)
        grid[3][5] = BoardCell(CellSymbol.Number(2))

        val matches = EquationFinder().find(grid)
        assertEquals(2, matches.size)
        assertTrue(matches.all { it.tokens.size in 3..7 })
    }
}
