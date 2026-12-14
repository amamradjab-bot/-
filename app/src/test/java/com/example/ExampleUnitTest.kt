package com.example

import org.junit.Assert.*
import org.junit.Test
import com.example.ui.CalculatorEngine
import com.example.ui.CalculatorOperator
import java.math.BigDecimal

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun calculatorOperationsAreCorrect() {
    assertEquals(
      BigDecimal("4"),
      CalculatorEngine.calculate(
        BigDecimal("10"),
        BigDecimal("6"),
        CalculatorOperator.SUBTRACT
      )
    )
    assertEquals(
      BigDecimal("12"),
      CalculatorEngine.calculate(
        BigDecimal("3"),
        BigDecimal("4"),
        CalculatorOperator.MULTIPLY
      )
    )
  }

  @Test
  fun calculatorRejectsDivisionByZero() {
    assertNull(
      CalculatorEngine.calculate(
        BigDecimal("10"),
        BigDecimal.ZERO,
        CalculatorOperator.DIVIDE
      )
    )
  }
}
