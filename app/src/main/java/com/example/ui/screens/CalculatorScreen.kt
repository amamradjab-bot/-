package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.i18n.LocalAppStrings
import com.example.ui.CalculatorEngine
import com.example.ui.CalculatorOperator
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.AlertCrimsonContainer
import com.example.ui.theme.IndigoMutedText
import com.example.ui.theme.LunarText
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MidnightSurfaceHigh
import com.example.ui.theme.MidnightSurfaceVariant
import com.example.ui.theme.OnSunrise
import com.example.ui.theme.SunriseAmber
import java.math.BigDecimal

@Composable
fun CalculatorScreen(modifier: Modifier = Modifier) {
    val strings = LocalAppStrings.current
    var display by remember { mutableStateOf("0") }
    var accumulator by remember { mutableStateOf<BigDecimal?>(null) }
    var pendingOperator by remember { mutableStateOf<CalculatorOperator?>(null) }
    var waitingForOperand by remember { mutableStateOf(false) }
    var expression by remember { mutableStateOf("") }
    var hasError by remember { mutableStateOf(false) }

    fun reset() {
        display = "0"
        accumulator = null
        pendingOperator = null
        waitingForOperand = false
        expression = ""
        hasError = false
    }

    fun calculateResult(): Boolean {
        val left = accumulator
        val operator = pendingOperator
        val right = display.toBigDecimalOrNull()
        if (left == null || operator == null || right == null) return false

        val result = CalculatorEngine.calculate(left, right, operator)
        if (result == null) {
            display = if (strings.language.name == "AR") "خطأ" else "Error"
            accumulator = null
            pendingOperator = null
            waitingForOperand = true
            expression = ""
            hasError = true
            return false
        }

        display = CalculatorEngine.format(result)
        accumulator = result
        waitingForOperand = true
        return true
    }

    fun inputDigit(digit: String) {
        if (hasError) reset()
        if (waitingForOperand) {
            display = digit
            waitingForOperand = false
        } else if (display == "0") {
            display = digit
        } else if (display.replace("-", "").replace(".", "").length < 16) {
            display += digit
        }
    }

    fun chooseOperator(operator: CalculatorOperator) {
        if (hasError) reset()
        val current = display.toBigDecimalOrNull() ?: return

        if (pendingOperator != null && !waitingForOperand) {
            if (!calculateResult()) return
        } else {
            accumulator = current
        }

        pendingOperator = operator
        waitingForOperand = true
        expression = "${CalculatorEngine.format(accumulator ?: current)} ${operator.symbol}"
    }

    fun equals() {
        if (hasError) reset()
        val operator = pendingOperator ?: return
        val left = accumulator
        val right = display.toBigDecimalOrNull()
        if (left == null || right == null) return

        val fullExpression = "${CalculatorEngine.format(left)} ${operator.symbol} ${CalculatorEngine.format(right)}"
        if (calculateResult()) {
            expression = "$fullExpression ="
            pendingOperator = null
            accumulator = null
        }
    }

    fun toggleSign() {
        if (hasError || display == "0" || display == "Error" || display == "خطأ") return
        display = if (display.startsWith("-")) display.drop(1) else "-$display"
    }

    fun percent() {
        val value = display.toBigDecimalOrNull() ?: return
        display = CalculatorEngine.format(value.divide(BigDecimal(100)))
    }

    fun inputDecimal() {
        if (hasError) reset()
        if (waitingForOperand) {
            display = "0."
            waitingForOperand = false
        } else if (!display.contains(".")) {
            display += "."
        }
    }

    fun backspace() {
        if (hasError) reset()
        if (waitingForOperand) return
        display = if (display.length <= 1 || (display.length == 2 && display.startsWith("-"))) {
            "0"
        } else {
            display.dropLast(1)
        }
    }

    fun keyLabelColor(label: String): androidx.compose.ui.graphics.Color {
        return if (label in listOf("+", "-", "×", "÷", "=")) OnSunrise else LunarText
    }

    fun keyContainerColor(label: String): androidx.compose.ui.graphics.Color {
        return when (label) {
            "AC", "±", "%", "⌫" -> MidnightSurfaceHigh
            "+", "-", "×", "÷", "=" -> SunriseAmber
            else -> MidnightSurfaceVariant
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MidnightBg),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = strings.calculatorTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = LunarText
            )

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                shape = RoundedCornerShape(24.dp),
                color = MidnightSurface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.Bottom,
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = expression,
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = IndigoMutedText,
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = display,
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 42.sp
                        ),
                        color = if (hasError) AlertCrimson else LunarText,
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            val keys = listOf(
                listOf("AC", "±", "%", "÷"),
                listOf("7", "8", "9", "×"),
                listOf("4", "5", "6", "-"),
                listOf("1", "2", "3", "+"),
                listOf("⌫", "0", ".", "=")
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                keys.forEach { row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        row.forEach { label ->
                            Button(
                                onClick = {
                                    when (label) {
                                        "AC" -> reset()
                                        "±" -> toggleSign()
                                        "%" -> percent()
                                        "÷" -> chooseOperator(CalculatorOperator.DIVIDE)
                                        "×" -> chooseOperator(CalculatorOperator.MULTIPLY)
                                        "-" -> chooseOperator(CalculatorOperator.SUBTRACT)
                                        "+" -> chooseOperator(CalculatorOperator.ADD)
                                        "=" -> equals()
                                        "." -> inputDecimal()
                                        "⌫" -> backspace()
                                        else -> inputDigit(label)
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize(),
                                shape = RoundedCornerShape(18.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = keyContainerColor(label),
                                    contentColor = keyLabelColor(label)
                                ),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 22.sp
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
