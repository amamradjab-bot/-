package com.example.ui

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

enum class CalculatorOperator(val symbol: String) {
    ADD("+"),
    SUBTRACT("-"),
    MULTIPLY("×"),
    DIVIDE("÷")
}

object CalculatorEngine {
    private val decimalContext = MathContext(16, RoundingMode.HALF_UP)

    fun calculate(
        left: BigDecimal,
        right: BigDecimal,
        operator: CalculatorOperator
    ): BigDecimal? {
        return try {
            when (operator) {
                CalculatorOperator.ADD -> left.add(right)
                CalculatorOperator.SUBTRACT -> left.subtract(right)
                CalculatorOperator.MULTIPLY -> left.multiply(right)
                CalculatorOperator.DIVIDE -> {
                    if (right.compareTo(BigDecimal.ZERO) == 0) null
                    else left.divide(right, decimalContext)
                }
            }
        } catch (_: ArithmeticException) {
            null
        }
    }

    fun format(value: BigDecimal): String {
        val plain = value.stripTrailingZeros().toPlainString()
        return if (plain.length > 18) value.toEngineeringString() else plain
    }
}
