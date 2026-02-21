package com.squidmath.domain

class AbilityManager(var helps: Int = 3, var freezeSeconds: Int = 10) {
    fun consumeHelp(): Boolean = if (helps > 0) { helps--; true } else false
}

class EconomyManager(var coins: Int = 0) {
    fun reward(matches: List<EquationMatch>, combo: Int): Int {
        val gained = matches.sumOf { match ->
            val ops = match.tokens.count { it is CellSymbol.Operator }
            match.tokens.size * 4 + ops * 3
        } * combo
        coins += gained
        return gained
    }
}

class LevelManager {
    fun level(levelId: Int): LevelConfig {
        val objectives = setOf(Position(2, 2), Position(3, 3), Position(4, 4), Position(5, 2), Position(1, 6))
        return LevelConfig(levelId, targetEquations = 5, boardSize = 8, objectiveCells = objectives)
    }
}

data class MoveResult(
    val valid: Boolean,
    val matches: List<EquationMatch> = emptyList(),
    val clearedObjectives: Int = 0,
    val gainedCoins: Int = 0,
    val comboCount: Int = 0,
)

class GameController(
    private val boardManager: BoardManager,
    private val equationFinder: EquationFinder = EquationFinder(),
    private val economyManager: EconomyManager = EconomyManager(),
) {
    fun processSwap(a: Position, b: Position): MoveResult {
        if (!boardManager.areAdjacent(a, b)) return MoveResult(false)
        boardManager.swap(a, b)
        var matches = equationFinder.find(boardManager.grid)
        if (matches.isEmpty()) {
            boardManager.swap(a, b)
            return MoveResult(false)
        }
        var combo = 0
        var clearedObjectives = 0
        var coins = 0
        while (matches.isNotEmpty()) {
            combo++
            val union = matches.flatMap { it.positions }.toSet()
            clearedObjectives += boardManager.remove(union)
            coins += economyManager.reward(matches, combo)
            boardManager.applyGravityAndRefill()
            matches = equationFinder.find(boardManager.grid)
        }
        return MoveResult(true, clearedObjectives = clearedObjectives, gainedCoins = coins, comboCount = combo)
    }
}
