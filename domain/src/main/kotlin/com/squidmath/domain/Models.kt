package com.squidmath.domain

import kotlin.random.Random

data class Position(val row: Int, val col: Int)

enum class Difficulty(val numbers: IntRange, val operators: List<OperatorKind>, val timeSeconds: Int) {
    EASY(1..5, listOf(OperatorKind.PLUS, OperatorKind.MINUS), 120),
    MEDIUM(1..9, listOf(OperatorKind.PLUS, OperatorKind.MINUS), 180),
    HARD(1..9, listOf(OperatorKind.PLUS, OperatorKind.MINUS, OperatorKind.TIMES), 240)
}

enum class OperatorKind(val symbol: Char) { PLUS('+'), MINUS('-'), TIMES('*') }

sealed class CellSymbol {
    data class Number(val value: Int) : CellSymbol()
    data class Operator(val kind: OperatorKind) : CellSymbol()
    data object Equals : CellSymbol()

    fun toToken(): String = when (this) {
        is Number -> value.toString()
        is Operator -> kind.symbol.toString()
        Equals -> "="
    }

    companion object {
        fun random(rng: Random, difficulty: Difficulty): CellSymbol {
            val bucket = rng.nextInt(100)
            return when {
                bucket < 62 -> Number(rng.nextInt(difficulty.numbers.first, difficulty.numbers.last + 1))
                bucket < 92 -> Operator(difficulty.operators.random(rng))
                else -> Equals
            }
        }
    }
}

data class BoardCell(
    val symbol: CellSymbol,
    val objective: Boolean = false,
    val objectiveCleared: Boolean = false,
)

data class Swap(val from: Position, val to: Position)

data class EquationMatch(val positions: Set<Position>, val tokens: List<CellSymbol>)

data class LevelConfig(
    val levelId: Int,
    val targetEquations: Int = 5,
    val boardSize: Int = 8,
    val objectiveCells: Set<Position>,
)
