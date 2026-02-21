package com.squidmath.domain

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class EquationValidatorTest {
    private val validator = EquationValidator()

    @Test
    fun `valid simple equation`() {
        val tokens = listOf(CellSymbol.Number(1), CellSymbol.Equals, CellSymbol.Number(1))
        assertTrue(validator.isValid(tokens))
    }

    @Test
    fun `valid precedence equation`() {
        val tokens = listOf(
            CellSymbol.Number(2), CellSymbol.Operator(OperatorKind.PLUS), CellSymbol.Number(3),
            CellSymbol.Equals,
            CellSymbol.Number(1), CellSymbol.Operator(OperatorKind.PLUS), CellSymbol.Number(1), CellSymbol.Operator(OperatorKind.TIMES), CellSymbol.Number(2)
        )
        assertTrue(validator.isValid(tokens))
    }

    @Test
    fun `invalid token ordering`() {
        val tokens = listOf(CellSymbol.Operator(OperatorKind.PLUS), CellSymbol.Equals, CellSymbol.Number(2))
        assertFalse(validator.isValid(tokens))
    }
}
