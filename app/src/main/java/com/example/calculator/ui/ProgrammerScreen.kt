package com.example.calculator.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.engine.BitwiseOp
import com.example.calculator.engine.NumberBase
import com.example.calculator.engine.ProgrammerEngine
import com.example.calculator.model.ProgrammerState
import com.example.calculator.ui.components.CalculatorButton
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalCalculatorColors
import com.example.ui.theme.Outfit

@Composable
fun ProgrammerScreen(
    state: ProgrammerState,
    onSelectBase: (NumberBase) -> Unit,
    onDigit: (String) -> Unit,
    onOperator: (BitwiseOp) -> Unit,
    onNot: () -> Unit,
    onToggleSign: () -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onEquals: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalculatorColors.current
    val context = LocalContext.current

    val copyBaseValue = { label: String, value: String ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, value))
        Toast.makeText(context, "Copied $label: $value", Toast.LENGTH_SHORT).show()
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val needsScroll = maxHeight < 520.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(if (needsScroll) Modifier.verticalScroll(rememberScrollState()) else Modifier)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Base readout cards
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = colors.surfaceContainer,
                border = BorderStroke(1.dp, colors.divider),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (state.pendingOperand != null && state.pendingOp != null) {
                        Text(
                            text = "${ProgrammerEngine.format(state.pendingOperand, state.activeBase)} ${state.pendingOp.symbol}",
                            color = colors.accent,
                            fontFamily = JetBrainsMono,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (state.errorMessage != null) {
                        Text(
                            text = state.errorMessage,
                            color = MaterialTheme.colorScheme.error,
                            fontFamily = Outfit,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    NumberBase.values().forEach { base ->
                        val isActive = state.activeBase == base
                        val formatted = ProgrammerEngine.format(state.currentValue, base)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isActive) colors.surfaceContainerHigh else colors.surfaceContainer,
                            border = if (isActive) BorderStroke(1.dp, colors.accent) else null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectBase(base) }
                                .testTag("prog_base_${base.name}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = base.label,
                                    color = if (isActive) colors.accent else colors.displaySecondaryText,
                                    fontFamily = Outfit,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.width(40.dp)
                                )
                                Text(
                                    text = formatted,
                                    color = if (isActive) colors.displayText else colors.displaySecondaryText,
                                    fontFamily = JetBrainsMono,
                                    fontSize = if (base == NumberBase.BIN) 12.sp else 14.sp,
                                    fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
                                    textAlign = TextAlign.End,
                                    maxLines = if (base == NumberBase.BIN) 2 else 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            if (isActive) copyBaseValue(base.label, formatted) else onSelectBase(base)
                                        }
                                )
                            }
                        }
                    }
                }
            }

            // Bitwise operators row
            val spacing = 6.dp
            val rowModifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 42.dp, max = 52.dp)

            Row(modifier = rowModifier, horizontalArrangement = Arrangement.spacedBy(spacing)) {
                BitwiseKey("AND", "Bitwise AND", Modifier.weight(1f)) { onOperator(BitwiseOp.AND) }
                BitwiseKey("OR", "Bitwise OR", Modifier.weight(1f)) { onOperator(BitwiseOp.OR) }
                BitwiseKey("XOR", "Bitwise XOR", Modifier.weight(1f)) { onOperator(BitwiseOp.XOR) }
                BitwiseKey("NOT", "Bitwise NOT", Modifier.weight(1f), onClick = onNot)
                BitwiseKey("<<", "Bitwise shift left", Modifier.weight(1f)) { onOperator(BitwiseOp.SHL) }
                BitwiseKey(">>", "Bitwise shift right", Modifier.weight(1f)) { onOperator(BitwiseOp.SHR) }
            }

            // Hex + Actions rows
            Row(modifier = rowModifier, horizontalArrangement = Arrangement.spacedBy(spacing)) {
                HexDigitKey("A", state.activeBase, Modifier.weight(1f), onDigit)
                HexDigitKey("B", state.activeBase, Modifier.weight(1f), onDigit)
                CalculatorButton(
                    text = "AC",
                    backgroundColor = colors.actionKeyBg,
                    textColor = colors.actionKeyText,
                    onClick = onClear,
                    modifier = Modifier.weight(1f),
                    fontSize = 14.sp,
                    contentDesc = "All Clear",
                    isCompact = true
                )
                CalculatorButton(
                    text = "DEL",
                    backgroundColor = colors.actionKeyBg,
                    textColor = colors.actionKeyText,
                    onClick = onBackspace,
                    modifier = Modifier.weight(1f),
                    fontSize = 14.sp,
                    contentDesc = "Delete digit",
                    isCompact = true
                )
                CalculatorButton(
                    text = "÷",
                    backgroundColor = colors.operatorKeyBg,
                    textColor = colors.operatorKeyText,
                    onClick = { onOperator(BitwiseOp.DIV) },
                    modifier = Modifier.weight(1f),
                    fontSize = 18.sp,
                    contentDesc = "Divide",
                    isCompact = true
                )
            }

            Row(modifier = rowModifier, horizontalArrangement = Arrangement.spacedBy(spacing)) {
                HexDigitKey("C", state.activeBase, Modifier.weight(1f), onDigit)
                HexDigitKey("7", state.activeBase, Modifier.weight(1f), onDigit)
                HexDigitKey("8", state.activeBase, Modifier.weight(1f), onDigit)
                HexDigitKey("9", state.activeBase, Modifier.weight(1f), onDigit)
                CalculatorButton(
                    text = "×",
                    backgroundColor = colors.operatorKeyBg,
                    textColor = colors.operatorKeyText,
                    onClick = { onOperator(BitwiseOp.MUL) },
                    modifier = Modifier.weight(1f),
                    fontSize = 18.sp,
                    contentDesc = "Multiply",
                    isCompact = true
                )
            }

            Row(modifier = rowModifier, horizontalArrangement = Arrangement.spacedBy(spacing)) {
                HexDigitKey("D", state.activeBase, Modifier.weight(1f), onDigit)
                HexDigitKey("4", state.activeBase, Modifier.weight(1f), onDigit)
                HexDigitKey("5", state.activeBase, Modifier.weight(1f), onDigit)
                HexDigitKey("6", state.activeBase, Modifier.weight(1f), onDigit)
                CalculatorButton(
                    text = "−",
                    backgroundColor = colors.operatorKeyBg,
                    textColor = colors.operatorKeyText,
                    onClick = { onOperator(BitwiseOp.SUB) },
                    modifier = Modifier.weight(1f),
                    fontSize = 18.sp,
                    contentDesc = "Subtract",
                    isCompact = true
                )
            }

            Row(modifier = rowModifier, horizontalArrangement = Arrangement.spacedBy(spacing)) {
                HexDigitKey("E", state.activeBase, Modifier.weight(1f), onDigit)
                HexDigitKey("1", state.activeBase, Modifier.weight(1f), onDigit)
                HexDigitKey("2", state.activeBase, Modifier.weight(1f), onDigit)
                HexDigitKey("3", state.activeBase, Modifier.weight(1f), onDigit)
                CalculatorButton(
                    text = "+",
                    backgroundColor = colors.operatorKeyBg,
                    textColor = colors.operatorKeyText,
                    onClick = { onOperator(BitwiseOp.ADD) },
                    modifier = Modifier.weight(1f),
                    fontSize = 18.sp,
                    contentDesc = "Add",
                    isCompact = true
                )
            }

            Row(modifier = rowModifier, horizontalArrangement = Arrangement.spacedBy(spacing)) {
                HexDigitKey("F", state.activeBase, Modifier.weight(1f), onDigit)
                CalculatorButton(
                    text = "±",
                    backgroundColor = colors.scientificKeyBg,
                    textColor = colors.scientificKeyText,
                    onClick = onToggleSign,
                    modifier = Modifier.weight(1f),
                    fontSize = 16.sp,
                    contentDesc = "Toggle Sign",
                    isCompact = true
                )
                HexDigitKey("0", state.activeBase, Modifier.weight(2f), onDigit)
                CalculatorButton(
                    text = "=",
                    backgroundColor = colors.equalsKeyBg,
                    textColor = colors.equalsKeyText,
                    onClick = onEquals,
                    modifier = Modifier.weight(1f),
                    fontSize = 20.sp,
                    contentDesc = "Equals",
                    isCompact = true
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
private fun BitwiseKey(
    label: String,
    contentDesc: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = LocalCalculatorColors.current
    CalculatorButton(
        text = label,
        backgroundColor = colors.scientificKeyBg,
        textColor = colors.scientificKeyText,
        onClick = onClick,
        modifier = modifier,
        fontSize = 12.sp,
        contentDesc = contentDesc,
        isCompact = true
    )
}

@Composable
private fun HexDigitKey(
    digit: String,
    activeBase: NumberBase,
    modifier: Modifier = Modifier,
    onDigit: (String) -> Unit
) {
    val colors = LocalCalculatorColors.current
    val enabled = ProgrammerEngine.isValidDigitForBase(digit[0], activeBase)
    CalculatorButton(
        text = digit,
        backgroundColor = if (enabled) colors.numKeyBg else colors.surfaceContainer,
        textColor = if (enabled) colors.numKeyText else colors.displaySecondaryText.copy(alpha = 0.35f),
        onClick = { if (enabled) onDigit(digit) },
        modifier = modifier,
        fontSize = 17.sp,
        isCompact = true
    )
}
