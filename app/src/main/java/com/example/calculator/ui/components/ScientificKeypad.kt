package com.example.calculator.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
    val scheme = MaterialTheme.colorScheme
    val spacing = 6.dp

    val trigBg = if (isInverseTrig) scheme.tertiaryContainer else colors.scientificKeyBg
    val trigFg = if (isInverseTrig) scheme.onTertiaryContainer else colors.scientificKeyText
    val memActiveBg = if (hasMemory) scheme.secondaryContainer else colors.scientificKeyBg
    val memActiveFg = if (hasMemory) scheme.onSecondaryContainer else colors.displaySecondaryText

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = scheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.large,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(spacing, Alignment.CenterVertically)
        ) {
            val rowModifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .heightIn(min = 42.dp, max = 56.dp)

            // Row 1: DEG/RAD, INV, ( ), ±, MC
            StaggeredEntrance(index = 0, delayPerItemMs = 24, modifier = rowModifier) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing)
                ) {
                    CalculatorButton(
                        text = angleMode.name,
                        backgroundColor = colors.operatorKeyBg,
                        textColor = colors.operatorKeyText,
                        onClick = onToggleAngleMode,
                        modifier = Modifier.weight(1f),
                        fontSize = 12.sp,
                        isCompact = true,
                        animateTextChange = true,
                        contentDesc = "Toggle Angle Mode ${angleMode.name}",
                        testTag = "btn_toggle_angle"
                    )
                    CalculatorButton(
                        text = "INV",
                        backgroundColor = if (isInverseTrig) scheme.tertiary else colors.scientificKeyBg,
                        textColor = if (isInverseTrig) scheme.onTertiary else colors.scientificKeyText,
                        onClick = onToggleInverseTrig,
                        modifier = Modifier.weight(1f),
                        fontSize = 12.sp,
                        isCompact = true,
                        isActive = isInverseTrig,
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
                        backgroundColor = memActiveBg,
                        textColor = memActiveFg,
                        onClick = onMemoryClear,
                        modifier = Modifier.weight(1f),
                        fontSize = 12.sp,
                        isCompact = true,
                        isActive = hasMemory,
                        contentDesc = "Memory Clear",
                        testTag = "btn_mc"
                    )
                }
            }

            // Row 2: sin/asin, cos/acos, tan/atan, MR, M+
            StaggeredEntrance(index = 1, delayPerItemMs = 24, modifier = rowModifier) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing)
                ) {
                    CalculatorButton(
                        text = if (isInverseTrig) "sin⁻¹" else "sin",
                        backgroundColor = trigBg,
                        textColor = trigFg,
                        onClick = { onFunction(if (isInverseTrig) "asin" else "sin") },
                        modifier = Modifier.weight(1f),
                        fontSize = 13.sp,
                        isCompact = true,
                        animateTextChange = true,
                        testTag = if (isInverseTrig) "btn_asin" else "btn_sin"
                    )
                    CalculatorButton(
                        text = if (isInverseTrig) "cos⁻¹" else "cos",
                        backgroundColor = trigBg,
                        textColor = trigFg,
                        onClick = { onFunction(if (isInverseTrig) "acos" else "cos") },
                        modifier = Modifier.weight(1f),
                        fontSize = 13.sp,
                        isCompact = true,
                        animateTextChange = true,
                        testTag = if (isInverseTrig) "btn_acos" else "btn_cos"
                    )
                    CalculatorButton(
                        text = if (isInverseTrig) "tan⁻¹" else "tan",
                        backgroundColor = trigBg,
                        textColor = trigFg,
                        onClick = { onFunction(if (isInverseTrig) "atan" else "tan") },
                        modifier = Modifier.weight(1f),
                        fontSize = 13.sp,
                        isCompact = true,
                        animateTextChange = true,
                        testTag = if (isInverseTrig) "btn_atan" else "btn_tan"
                    )
                    CalculatorButton(
                        text = "MR",
                        backgroundColor = memActiveBg,
                        textColor = memActiveFg,
                        onClick = onMemoryRecall,
                        modifier = Modifier.weight(1f),
                        fontSize = 12.sp,
                        isCompact = true,
                        isActive = hasMemory,
                        contentDesc = "Memory Recall",
                        testTag = "btn_mr"
                    )
                    CalculatorButton(
                        text = "M+",
                        backgroundColor = colors.scientificKeyBg,
                        textColor = colors.scientificKeyText,
                        onClick = onMemoryAdd,
                        modifier = Modifier.weight(1f),
                        fontSize = 12.sp,
                        isCompact = true,
                        contentDesc = "Memory Add",
                        testTag = "btn_m_plus"
                    )
                }
            }

            // Row 3: ln, log, √, x², M-
            StaggeredEntrance(index = 2, delayPerItemMs = 24, modifier = rowModifier) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing)
                ) {
                    CalculatorButton(
                        text = "ln",
                        backgroundColor = colors.scientificKeyBg,
                        textColor = colors.scientificKeyText,
                        onClick = { onFunction("ln") },
                        modifier = Modifier.weight(1f),
                        fontSize = 13.sp,
                        isCompact = true
                    )
                    CalculatorButton(
                        text = "log",
                        backgroundColor = colors.scientificKeyBg,
                        textColor = colors.scientificKeyText,
                        onClick = { onFunction("log") },
                        modifier = Modifier.weight(1f),
                        fontSize = 13.sp,
                        isCompact = true
                    )
                    CalculatorButton(
                        text = "√",
                        backgroundColor = colors.scientificKeyBg,
                        textColor = colors.scientificKeyText,
                        onClick = { onFunction("√") },
                        modifier = Modifier.weight(1f),
                        fontSize = 16.sp,
                        isCompact = true
                    )
                    CalculatorButton(
                        text = "x²",
                        backgroundColor = colors.scientificKeyBg,
                        textColor = colors.scientificKeyText,
                        onClick = { onFunction("x²") },
                        modifier = Modifier.weight(1f),
                        fontSize = 13.sp,
                        isCompact = true
                    )
                    CalculatorButton(
                        text = "M−",
                        backgroundColor = colors.scientificKeyBg,
                        textColor = colors.scientificKeyText,
                        onClick = onMemorySubtract,
                        modifier = Modifier.weight(1f),
                        fontSize = 12.sp,
                        isCompact = true,
                        contentDesc = "Memory Subtract",
                        testTag = "btn_m_minus"
                    )
                }
            }

            // Row 4: π, e, 1/x, xʸ, n!
            StaggeredEntrance(index = 3, delayPerItemMs = 24, modifier = rowModifier) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing)
                ) {
                    CalculatorButton(
                        text = "π",
                        backgroundColor = colors.scientificKeyBg,
                        textColor = colors.scientificKeyText,
                        onClick = { onFunction("π") },
                        modifier = Modifier.weight(1f),
                        fontSize = 15.sp,
                        isCompact = true
                    )
                    CalculatorButton(
                        text = "e",
                        backgroundColor = colors.scientificKeyBg,
                        textColor = colors.scientificKeyText,
                        onClick = { onFunction("e") },
                        modifier = Modifier.weight(1f),
                        fontSize = 15.sp,
                        isCompact = true
                    )
                    CalculatorButton(
                        text = "1/x",
                        backgroundColor = colors.scientificKeyBg,
                        textColor = colors.scientificKeyText,
                        onClick = { onFunction("1/x") },
                        modifier = Modifier.weight(1f),
                        fontSize = 13.sp,
                        isCompact = true
                    )
                    CalculatorButton(
                        text = "xʸ",
                        backgroundColor = colors.scientificKeyBg,
                        textColor = colors.scientificKeyText,
                        onClick = { onFunction("xʸ") },
                        modifier = Modifier.weight(1f),
                        fontSize = 13.sp,
                        isCompact = true
                    )
                    CalculatorButton(
                        text = "n!",
                        backgroundColor = colors.scientificKeyBg,
                        textColor = colors.scientificKeyText,
                        onClick = { onFunction("!") },
                        modifier = Modifier.weight(1f),
                        fontSize = 13.sp,
                        isCompact = true
                    )
                }
            }
        }
    }
}
