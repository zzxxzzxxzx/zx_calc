package com.example.calculator.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.engine.ProgrammerEngine
import com.example.calculator.model.BitWidth
import com.example.calculator.model.NumberRadix
import com.example.calculator.model.ProgrammerState
import com.example.calculator.ui.components.CalculatorButton
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalCalculatorColors
import com.example.ui.theme.Outfit
import com.example.ui.theme.ZxMotion

@Composable
fun ProgrammerScreen(
    state: ProgrammerState,
    onSelectRadix: (NumberRadix) -> Unit,
    onSelectBitWidth: (BitWidth) -> Unit,
    onDigit: (String) -> Unit,
    onOperator: (String) -> Unit,
    onNot: () -> Unit,
    onEquals: () -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalculatorColors.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Bit width chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BitWidth.entries.forEach { bw ->
                val selected = state.bitWidth == bw
                FilterChip(
                    selected = selected,
                    onClick = { onSelectBitWidth(bw) },
                    label = {
                        Text(
                            text = bw.label,
                            fontFamily = Outfit,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colors.equalsKeyBg,
                        selectedLabelColor = colors.equalsKeyText,
                        containerColor = colors.surfaceContainer,
                        labelColor = colors.displaySecondaryText
                    ),
                    border = null,
                    shape = RoundedCornerShape(10.dp)
                )
            }
        }

        // Simultaneous radix readouts (HEX / DEC / OCT / BIN)
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = colors.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                NumberRadix.entries.forEach { radix ->
                    val selected = state.radix == radix
                    val rowBg by animateColorAsState(
                        targetValue = if (selected) colors.surfaceContainerHigh else colors.surfaceContainerLow,
                        animationSpec = ZxMotion.colorSpring,
                        label = "radix_row_bg"
                    )
                    val formatted = ProgrammerEngine.formatValue(state.rawValue, radix, state.bitWidth)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectRadix(radix) }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = if (selected) colors.accent else rowBg,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = radix.label,
                                fontFamily = Outfit,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) colors.equalsKeyText else colors.displaySecondaryText,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        AnimatedContent(
                            targetState = formatted,
                            transitionSpec = { ZxMotion.numberTickerTransition(up = true) },
                            label = "radix_value_${radix.name}",
                            modifier = Modifier.weight(1f)
                        ) { text ->
                            Text(
                                text = text,
                                fontFamily = JetBrainsMono,
                                fontSize = if (radix == NumberRadix.BIN) 13.sp else 16.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (selected) colors.displayText else colors.displaySecondaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        // Bitwise operators row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 42.dp, max = 50.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("AND", "OR", "XOR", "NOT", "<<", ">>").forEach { op ->
                val isActive = state.pendingOperator == op
                CalculatorButton(
                    text = op,
                    backgroundColor = if (isActive) colors.equalsKeyBg else colors.operatorKeyBg,
                    textColor = if (isActive) colors.equalsKeyText else colors.operatorKeyText,
                    onClick = { if (op == "NOT") onNot() else onOperator(op) },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    isCompact = true,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Hex + Decimal keypad
        val isHex = state.radix == NumberRadix.HEX
        val isOctOrAbove = state.radix.base >= 8
        val isDecOrAbove = state.radix.base >= 10
        val spacing = 6.dp
        val rowMod = Modifier
            .fillMaxWidth()
            .weight(1f, fill = false)
            .heightIn(min = 42.dp, max = 56.dp)

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(spacing, Alignment.Bottom)
        ) {
            Row(modifier = rowMod, horizontalArrangement = Arrangement.spacedBy(spacing)) {
                listOf("A", "B", "C", "D", "E", "F").forEach { hex ->
                    CalculatorButton(
                        text = hex,
                        backgroundColor = colors.actionKeyBg,
                        textColor = colors.actionKeyText,
                        enabled = isHex,
                        onClick = { onDigit(hex) },
                        fontSize = 16.sp,
                        isCompact = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Row(modifier = rowMod, horizontalArrangement = Arrangement.spacedBy(spacing)) {
                CalculatorButton("7", colors.numKeyBg, colors.numKeyText, { onDigit("7") }, enabled = isOctOrAbove, fontSize = 18.sp, isCompact = true, modifier = Modifier.weight(1f))
                CalculatorButton("8", colors.numKeyBg, colors.numKeyText, { onDigit("8") }, enabled = isDecOrAbove, fontSize = 18.sp, isCompact = true, modifier = Modifier.weight(1f))
                CalculatorButton("9", colors.numKeyBg, colors.numKeyText, { onDigit("9") }, enabled = isDecOrAbove, fontSize = 18.sp, isCompact = true, modifier = Modifier.weight(1f))
                CalculatorButton("AC", colors.actionKeyBg, colors.actionKeyText, onClear, fontSize = 15.sp, isCompact = true, modifier = Modifier.weight(1f))
                CalculatorButton("DEL", colors.actionKeyBg, colors.actionKeyText, onBackspace, fontSize = 14.sp, isCompact = true, modifier = Modifier.weight(1f))
            }
            Row(modifier = rowMod, horizontalArrangement = Arrangement.spacedBy(spacing)) {
                CalculatorButton("4", colors.numKeyBg, colors.numKeyText, { onDigit("4") }, enabled = isOctOrAbove, fontSize = 18.sp, isCompact = true, modifier = Modifier.weight(1f))
                CalculatorButton("5", colors.numKeyBg, colors.numKeyText, { onDigit("5") }, enabled = isOctOrAbove, fontSize = 18.sp, isCompact = true, modifier = Modifier.weight(1f))
                CalculatorButton("6", colors.numKeyBg, colors.numKeyText, { onDigit("6") }, enabled = isOctOrAbove, fontSize = 18.sp, isCompact = true, modifier = Modifier.weight(1f))
                CalculatorButton("×", colors.operatorKeyBg, colors.operatorKeyText, { onOperator("×") }, fontSize = 20.sp, isCompact = true, modifier = Modifier.weight(1f))
                CalculatorButton("÷", colors.operatorKeyBg, colors.operatorKeyText, { onOperator("÷") }, fontSize = 20.sp, isCompact = true, modifier = Modifier.weight(1f))
            }
            Row(modifier = rowMod, horizontalArrangement = Arrangement.spacedBy(spacing)) {
                CalculatorButton("1", colors.numKeyBg, colors.numKeyText, { onDigit("1") }, fontSize = 18.sp, isCompact = true, modifier = Modifier.weight(1f))
                CalculatorButton("2", colors.numKeyBg, colors.numKeyText, { onDigit("2") }, enabled = isOctOrAbove, fontSize = 18.sp, isCompact = true, modifier = Modifier.weight(1f))
                CalculatorButton("3", colors.numKeyBg, colors.numKeyText, { onDigit("3") }, enabled = isOctOrAbove, fontSize = 18.sp, isCompact = true, modifier = Modifier.weight(1f))
                CalculatorButton("+", colors.operatorKeyBg, colors.operatorKeyText, { onOperator("+") }, fontSize = 20.sp, isCompact = true, modifier = Modifier.weight(1f))
                CalculatorButton("−", colors.operatorKeyBg, colors.operatorKeyText, { onOperator("-") }, fontSize = 20.sp, isCompact = true, modifier = Modifier.weight(1f))
            }
            Row(modifier = rowMod, horizontalArrangement = Arrangement.spacedBy(spacing)) {
                CalculatorButton("0", colors.numKeyBg, colors.numKeyText, { onDigit("0") }, fontSize = 18.sp, isCompact = true, modifier = Modifier.weight(3f))
                CalculatorButton("=", colors.equalsKeyBg, colors.equalsKeyText, onEquals, fontSize = 22.sp, fontWeight = FontWeight.SemiBold, isCompact = true, modifier = Modifier.weight(2f))
            }
        }
    }
}
