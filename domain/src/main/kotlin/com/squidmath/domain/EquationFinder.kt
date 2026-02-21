package com.squidmath.domain

class EquationFinder(private val validator: EquationValidator = EquationValidator()) {
    fun find(grid: List<MutableList<BoardCell?>>): List<EquationMatch> {
        val size = grid.size
        val matches = mutableListOf<EquationMatch>()
        fun collect(line: List<Position>) {
            for (len in 3..7) {
                if (line.size < len) continue
                for (start in 0..line.size - len) {
                    val window = line.subList(start, start + len)
                    val symbols = window.mapNotNull { grid[it.row][it.col]?.symbol }
                    if (symbols.size != len) continue
                    if (symbols.count { it is CellSymbol.Equals } != 1) continue
                    if (validator.isValid(symbols)) matches += EquationMatch(window.toSet(), symbols)
                }
            }
        }
        repeat(size) { r -> collect(List(size) { c -> Position(r, c) }) }
        repeat(size) { c -> collect(List(size) { r -> Position(r, c) }) }
        return matches
    }
}
