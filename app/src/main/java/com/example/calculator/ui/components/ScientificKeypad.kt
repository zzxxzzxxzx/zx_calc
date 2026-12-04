package com.example.calculator.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.model.AngleMode
import com.example.ui.theme.LocalCalculatorColors

@Composable
fun ScientificKeypad(
    angleMode: AngleMode,
    isInverseTrig: Boolean,
    hasMemory: Boolean,
    onToggleAngleMode: () -> Unit,
    onToggleInverseTrig: () -> Unit,
    onParenthesis: () -> Unit,
    onToggleSign: () -> Unit,
    onFunction: (String) -> Unit,
    onMemoryAdd: () -> Unit,
    onMemorySubtract: () -> Unit,
    onMemoryRecall: () -> Unit,
    onMemoryClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalculatorColors.current
    val spacing = 8.dp

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing, Alignment.Bottom)
    ) {
        val rowModifier = Modifier
            .fillMaxWidth()
            .weight(1f, fill = false)
            .heightIn(min = 44.dp, max = 56.dp)

        // Row 1: DEG/RAD, INV, ( ), ±, MC
        Row(
            modifier = rowModifier,
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            CalculatorButton(
                text = angleMode.name,
                backgroundColor = colors.operatorKeyBg,
                textColor = colors.operatorKeyText,
                onClick = onToggleAngleMode,
                modifier = Modifier.weight(1f),
                fontSize = 13.sp,
                isCompact = true,
                contentDesc = "Toggle Angle Mode ${angleMode.name}",
                testTag = "btn_toggle_angle"
            )
            CalculatorButton(
                text = "INV",
                backgroundColor = if (isInverseTrig) colors.equalsKeyBg else colors.scientificKeyBg,
                textColor = if (isInverseTrig) colors.equalsKeyText else colors.scientificKeyText,
                onClick = onToggleInverseTrig,
                modifier = Modifier.weight(1f),
                fontSize = 13.sp,
                isCompact = true,
                contentDesc = "Inverse Trigonometry",
                testTag = "btn_toggle_inv"
            )
            CalculatorButton(
                text = "( )",
                backgroundColor = colors.scientificKeyBg,
                textColor = colors.scientificKeyText,
                onClick = onParenthesis,
                modifier = Modifier.weight(1f),
                fontSize = 14.sp,
                isCompact = true,
                contentDesc = "Parentheses",
                testTag = "btn_parenthesis"
            )
            CalculatorButton(
                text = "±",
                backgroundColor = colors.scientificKeyBg,
                textColor = colors.scientificKeyText,
                onClick = onToggleSign,
                modifier = Modifier.weight(1f),
                fontSize = 16.sp,
                isCompact = true,
                contentDesc = "Toggle Sign",
                testTag = "btn_plus_minus"
            )
            CalculatorButton(
                text = "MC",
                backgroundColor = colors.scientificKeyBg,
                textColor = if (hasMemory) colors.accent else colors.displaySecondaryText,
                onClick = onMemoryClear,
                modifier = Modifier.weight(1f),
                fontSize = 13.sp,
                isCompact = true,
                contentDesc = "Memory Clear",
                testTag = "btn_mc"
            )
        }

        // Row 2: sin/asin, cos/acos, tan/atan, MR, M+
        Row(
            modifier = rowModifier,
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            CalculatorButton(
                text = if (isInverseTrig) "sin⁻¹" else "sin",
                backgroundColor = colors.scientificKeyBg,
                textColor = colors.scientificKeyText,
                onClick = { onFunction(if (isInverseTrig) "asin" else "sin") },
                modifier = Modifier.weight(1f),
                fontSize = 14.sp,
                isCompact = true,
                contentDesc = if (isInverseTrig) "Inverse sine" else "Sine",
                testTag = if (isInverseTrig) "btn_asin" else "btn_sin"
            )
            CalculatorButton(
                text = if (isInverseTrig) "cos⁻¹" else "cos",
                backgroundColor = colors.scientificKeyBg,
                textColor = colors.scientificKeyText,
                onClick = { onFunction(if (isInverseTrig) "acos" else "cos") },
                modifier = Modifier.weight(1f),
                fontSize = 14.sp,
                isCompact = true,
                contentDesc = if (isInverseTrig) "Inverse cosine" else "Cosine",
                testTag = if (isInverseTrig) "btn_acos" else "btn_cos"
            )
            CalculatorButton(
                text = if (isInverseTrig) "tan⁻¹" else "tan",
                backgroundColor = colors.scientificKeyBg,
                textColor = colors.scientificKeyText,
                onClick = { onFunction(if (isInverseTrig) "atan" else "tan") },
                modifier = Modifier.weight(1f),
                fontSize = 14.sp,
                isCompact = true,
                contentDesc = if (isInverseTrig) "Inverse tangent" else "Tangent",
                testTag = if (isInverseTrig) "btn_atan" else "btn_tan"
            )
            CalculatorButton(
                text = "MR",
                backgroundColor = colors.scientificKeyBg,
                textColor = if (hasMemory) colors.accent else colors.displaySecondaryText,
                onClick = onMemoryRecall,
                modifier = Modifier.weight(1f),
                fontSize = 13.sp,
                isCompact = true,
                contentDesc = "Memory Recall",
                testTag = "btn_mr"
            )
            CalculatorButton(
                text = "M+",
                backgroundColor = colors.scientificKeyBg,
                textColor = colors.scientificKeyText,
                onClick = onMemoryAdd,
                modifier = Modifier.weight(1f),
                fontSize = 13.sp,
                isCompact = true,
                contentDesc = "Memory Add",
                testTag = "btn_m_plus"
            )
        }

        // Row 3: ln, log, √, x², M-
        Row(
            modifier = rowModifier,
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            CalculatorButton(
                text = "ln",
                backgroundColor = colors.scientificKeyBg,
                textColor = colors.scientificKeyText,
                onClick = { onFunction("ln") },
                modifier = Modifier.weight(1f),
                fontSize = 14.sp,
                isCompact = true,
                contentDesc = "Natural logarithm"
            )
            CalculatorButton(
                text = "log",
                backgroundColor = colors.scientificKeyBg,
                textColor = colors.scientificKeyText,
                onClick = { onFunction("log") },
                modifier = Modifier.weight(1f),
                fontSize = 14.sp,
                isCompact = true,
                contentDesc = "Logarithm base 10"
            )
            CalculatorButton(
                text = "√",
                backgroundColor = colors.scientificKeyBg,
                textColor = colors.scientificKeyText,
                onClick = { onFunction("√") },
                modifier = Modifier.weight(1f),
                fontSize = 16.sp,
                isCompact = true,
                contentDesc = "Square root"
            )
            CalculatorButton(
                text = "x²",
                backgroundColor = colors.scientificKeyBg,
                textColor = colors.scientificKeyText,
                onClick = { onFunction("x²") },
                modifier = Modifier.weight(1f),
                fontSize = 14.sp,
                isCompact = true,
                contentDesc = "Squared"
            )
            CalculatorButton(
                text = "M−",
                backgroundColor = colors.scientificKeyBg,
                textColor = colors.scientificKeyText,
                onClick = onMemorySubtract,
                modifier = Modifier.weight(1f),
                fontSize = 13.sp,
                isCompact = true,
                contentDesc = "Memory Subtract",
                testTag = "btn_m_minus"
            )
        }

        // Row 4: π, e, 1/x, xʸ, n!
        Row(
            modifier = rowModifier,
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            CalculatorButton(
                text = "π",
                backgroundColor = colors.scientificKeyBg,
                textColor = colors.scientificKeyText,
                onClick = { onFunction("π") },
                modifier = Modifier.weight(1f),
                fontSize = 16.sp,
                isCompact = true,
                contentDesc = "Pi"
            )
            CalculatorButton(
                text = "e",
                backgroundColor = colors.scientificKeyBg,
                textColor = colors.scientificKeyText,
                onClick = { onFunction("e") },
                modifier = Modifier.weight(1f),
                fontSize = 16.sp,
                isCompact = true,
                contentDesc = "Euler's number e"
            )
            CalculatorButton(
                text = "1/x",
                backgroundColor = colors.scientificKeyBg,
                textColor = colors.scientificKeyText,
                onClick = { onFunction("1/x") },
                modifier = Modifier.weight(1f),
                fontSize = 14.sp,
                isCompact = true,
                contentDesc = "Reciprocal 1 over x"
            )
            CalculatorButton(
                text = "xʸ",
                backgroundColor = colors.scientificKeyBg,
                textColor = colors.scientificKeyText,
                onClick = { onFunction("xʸ") },
                modifier = Modifier.weight(1f),
                fontSize = 14.sp,
                isCompact = true,
                contentDesc = "Power x to the y"
            )
            CalculatorButton(
                text = "n!",
                backgroundColor = colors.scientificKeyBg,
                textColor = colors.scientificKeyText,
                onClick = { onFunction("!") },
                modifier = Modifier.weight(1f),
                fontSize = 14.sp,
                isCompact = true,
                contentDesc = "Factorial"
            )
        }
    }
}
