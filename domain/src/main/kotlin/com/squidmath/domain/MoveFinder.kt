package com.squidmath.domain

class MoveFinder(
    private val equationFinder: EquationFinder = EquationFinder(),
) {
    fun findAnyValidSwap(grid: List<MutableList<BoardCell?>>): Swap? {
        val size = grid.size
        val dirs = listOf(0 to 1, 1 to 0)
        for (r in 0 until size) for (c in 0 until size) {
            for ((dr, dc) in dirs) {
                val nr = r + dr
                val nc = c + dc
                if (nr !in 0 until size || nc !in 0 until size) continue
                swap(grid, Position(r, c), Position(nr, nc))
                val valid = equationFinder.find(grid).isNotEmpty()
                swap(grid, Position(r, c), Position(nr, nc))
                if (valid) return Swap(Position(r, c), Position(nr, nc))
            }
        }
        return null
    }

    private fun swap(grid: List<MutableList<BoardCell?>>, a: Position, b: Position) {
        val t = grid[a.row][a.col]
        grid[a.row][a.col] = grid[b.row][b.col]
        grid[b.row][b.col] = t
    }
}
