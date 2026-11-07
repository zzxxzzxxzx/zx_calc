package com.example.calculator.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.model.AngleMode
import com.example.ui.theme.LocalCalculatorColors

@Composable
fun ScientificKeypad(
    angleMode: AngleMode,
    onToggleAngleMode: () -> Unit,
    onFunction: (String) -> Unit,
    onMemoryAdd: () -> Unit,
    onMemoryRecall: () -> Unit,
    onMemoryClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalculatorColors.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // Row 1: Angle Mode, sin, cos, tan, ln
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            CalculatorButton(
                text = angleMode.name,
                backgroundColor = colors.accent.copy(alpha = 0.2f),
                textColor = colors.accent,
                onClick = onToggleAngleMode,
                modifier = Modifier.weight(1f),
                fontSize = 14.sp,
                testTag = "btn_toggle_angle"
            )
            CalculatorButton(
                text = "sin",
                backgroundColor = colors.scientificKeyBg,
                textColor = colors.scientificKeyText,
                onClick = { onFunction("sin") },
                modifier = Modifier.weight(1f),
                fontSize = 14.sp
            )
            CalculatorButton(
                text = "cos",
                backgroundColor = colors.scientificKeyBg,
                textColor = colors.scientificKeyText,
                onClick = { onFunction("cos") },
                modifier = Modifier.weight(1f),
                fontSize = 14.sp
            )
            CalculatorButton(
                text = "tan",
                backgroundColor = colors.scientificKeyBg,
                textColor = colors.scientificKeyText,
                onClick = { onFunction("tan") },
                modifier = Modifier.weight(1f),
                fontSize = 14.sp
            )
            CalculatorButton(
                text = "ln",
                backgroundColor = colors.scientificKeyBg,
                textColor = colors.scientificKeyText,
                onClick = { onFunction("ln") },
                modifier = Modifier.weight(1f),
                fontSize = 14.sp
            )
        }

        // Row 2: log, √, x², xʸ, !
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            CalculatorButton(
                text = "log",
                backgroundColor = colors.scientificKeyBg,
                textColor = colors.scientificKeyText,
                onClick = { onFunction("log") },
                modifier = Modifier.weight(1f),
                fontSize = 14.sp
            )
            CalculatorButton(
                text = "√",
                backgroundColor = colors.scientificKeyBg,
                textColor = colors.scientificKeyText,
                onClick = { onFunction("√") },
                modifier = Modifier.weight(1f),
                fontSize = 16.sp
            )
            CalculatorButton(
                text = "x²",
                backgroundColor = colors.scientificKeyBg,
                textColor = colors.scientificKeyText,
                onClick = { onFunction("x²") },
                modifier = Modifier.weight(1f),
                fontSize = 14.sp
            )
            CalculatorButton(
                text = "xʸ",
                backgroundColor = colors.scientificKeyBg,
                textColor = colors.scientificKeyText,
                onClick = { onFunction("xʸ") },
                modifier = Modifier.weight(1f),
                fontSize = 14.sp
            )
            CalculatorButton(
                text = "n!",
                backgroundColor = colors.scientificKeyBg,
                textColor = colors.scientificKeyText,
                onClick = { onFunction("!") },
                modifier = Modifier.weight(1f),
                fontSize = 14.sp
            )
        }

        // Row 3: π, e, 1/x, MR, M+
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            CalculatorButton(
                text = "π",
                backgroundColor = colors.scientificKeyBg,
                textColor = colors.scientificKeyText,
                onClick = { onFunction("π") },
                modifier = Modifier.weight(1f),
                fontSize = 16.sp
            )
            CalculatorButton(
                text = "e",
                backgroundColor = colors.scientificKeyBg,
                textColor = colors.scientificKeyText,
                onClick = { onFunction("e") },
                modifier = Modifier.weight(1f),
                fontSize = 16.sp
            )
            CalculatorButton(
                text = "1/x",
                backgroundColor = colors.scientificKeyBg,
                textColor = colors.scientificKeyText,
                onClick = { onFunction("1/x") },
                modifier = Modifier.weight(1f),
                fontSize = 14.sp
            )
            CalculatorButton(
                text = "MR",
                backgroundColor = colors.actionKeyBg.copy(alpha = 0.5f),
                textColor = colors.actionKeyText,
                onClick = onMemoryRecall,
                modifier = Modifier.weight(1f),
                fontSize = 13.sp
            )
            CalculatorButton(
                text = "M+",
                backgroundColor = colors.actionKeyBg.copy(alpha = 0.5f),
                textColor = colors.actionKeyText,
                onClick = onMemoryAdd,
                modifier = Modifier.weight(1f),
                fontSize = 13.sp
            )
        }
    }
}
