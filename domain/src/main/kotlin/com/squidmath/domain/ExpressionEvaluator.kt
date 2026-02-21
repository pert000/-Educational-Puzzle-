package com.squidmath.domain

class ExpressionEvaluator {
    fun evaluate(tokens: List<CellSymbol>): Int? {
        if (tokens.isEmpty() || tokens.first() !is CellSymbol.Number || tokens.last() !is CellSymbol.Number) return null
        val values = mutableListOf<Int>()
        val ops = mutableListOf<OperatorKind>()
        tokens.forEachIndexed { idx, symbol ->
            if (idx % 2 == 0) {
                if (symbol !is CellSymbol.Number) return null
                values += symbol.value
            } else {
                if (symbol !is CellSymbol.Operator) return null
                ops += symbol.kind
            }
        }
        if (values.size != ops.size + 1) return null

        val reducedValues = mutableListOf(values.first())
        val reducedOps = mutableListOf<OperatorKind>()
        ops.forEachIndexed { i, op ->
            val right = values[i + 1]
            if (op == OperatorKind.TIMES) {
                reducedValues[reducedValues.lastIndex] *= right
            } else {
                reducedOps += op
                reducedValues += right
            }
        }

        var result = reducedValues.first()
        reducedOps.forEachIndexed { i, op ->
            result = if (op == OperatorKind.PLUS) result + reducedValues[i + 1] else result - reducedValues[i + 1]
        }
        return result
    }
}
