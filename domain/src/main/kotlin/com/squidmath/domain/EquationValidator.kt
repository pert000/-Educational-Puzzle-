package com.squidmath.domain

class EquationValidator(private val evaluator: ExpressionEvaluator = ExpressionEvaluator()) {
    fun isValid(tokens: List<CellSymbol>): Boolean {
        if (tokens.count { it is CellSymbol.Equals } != 1) return false
        val eqIndex = tokens.indexOfFirst { it is CellSymbol.Equals }
        val left = tokens.subList(0, eqIndex)
        val right = tokens.subList(eqIndex + 1, tokens.size)
        if (left.isEmpty() || right.isEmpty()) return false
        return evaluator.evaluate(left) == evaluator.evaluate(right)
    }
}
