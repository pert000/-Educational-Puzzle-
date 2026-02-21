package com.squidmath.domain

import kotlin.random.Random

class BoardManager(
    private val size: Int = 8,
    seed: Long = 0L,
    private val difficulty: Difficulty,
    private val moveFinder: MoveFinder = MoveFinder(),
) {
    private val rng = Random(seed)
    var grid: List<MutableList<BoardCell?>> = List(size) { MutableList(size) { null } }
        private set

    fun generate(objectives: Set<Position>) {
        repeat(100) {
            grid = List(size) { r ->
                MutableList(size) { c ->
                    BoardCell(CellSymbol.random(rng, difficulty), objective = objectives.contains(Position(r, c)))
                }
            }
            if (moveFinder.findAnyValidSwap(grid) != null) return
        }
        injectSimplePattern()
    }

    private fun injectSimplePattern() {
        val row = size / 2
        grid[row][0] = BoardCell(CellSymbol.Number(1))
        grid[row][1] = BoardCell(CellSymbol.Equals)
        grid[row][2] = BoardCell(CellSymbol.Number(1))
    }

    fun areAdjacent(a: Position, b: Position): Boolean = kotlin.math.abs(a.row - b.row) + kotlin.math.abs(a.col - b.col) == 1

    fun swap(a: Position, b: Position) {
        val tmp = grid[a.row][a.col]
        grid[a.row][a.col] = grid[b.row][b.col]
        grid[b.row][b.col] = tmp
    }

    fun remove(positions: Set<Position>): Int {
        var clearedObjectives = 0
        positions.forEach {
            val cell = grid[it.row][it.col] ?: return@forEach
            if (cell.objective && !cell.objectiveCleared) clearedObjectives++
            grid[it.row][it.col] = null
        }
        return clearedObjectives
    }

    fun applyGravityAndRefill() {
        for (col in 0 until size) {
            val kept = (size - 1 downTo 0).mapNotNull { grid[it][col] }
            var idx = size - 1
            kept.forEach { cell ->
                grid[idx][col] = cell
                idx--
            }
            while (idx >= 0) {
                grid[idx][col] = BoardCell(CellSymbol.random(rng, difficulty))
                idx--
            }
        }
    }
}
