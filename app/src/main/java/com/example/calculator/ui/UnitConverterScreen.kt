package com.example.calculator.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.view.HapticFeedbackConstants
import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.engine.UnitConverterEngine
import com.example.calculator.model.ConversionCategory
import com.example.calculator.model.ConverterState
import com.example.calculator.model.UnitDefinition
import com.example.calculator.ui.components.CalculatorButton
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalCalculatorColors
import com.example.ui.theme.Outfit

@Composable
fun UnitConverterScreen(
    state: ConverterState,
    hasCalculatorValue: Boolean,
    onSelectCategory: (ConversionCategory) -> Unit,
    onSelectFromUnit: (UnitDefinition) -> Unit,
    onSelectToUnit: (UnitDefinition) -> Unit,
    onSwapUnits: () -> Unit,
    onDigit: (String) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onToggleSign: () -> Unit,
    onSendToCalculator: () -> Unit,
    onUseCalculatorValue: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalculatorColors.current
    val context = LocalContext.current
    val view = LocalView.current
    val categoryScrollState = rememberScrollState()

    var swapRotation by remember { mutableFloatStateOf(0f) }
    val animatedRotation by animateFloatAsState(
        targetValue = swapRotation,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 600f),
        label = "swap_rotation"
    )

    val copyToClipboard = { textToCopy: String ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Converted Value", textToCopy)
        clipboard.setPrimaryClip(clip)
        view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
        Toast.makeText(context, "Copied $textToCopy to clipboard", Toast.LENGTH_SHORT).show()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Upper Content: Categories + Conversion Cards
        Column(modifier = Modifier.fillMaxWidth()) {
            // Horizontal Categories Scroll Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(categoryScrollState)
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ConversionCategory.values().forEach { cat ->
                    val isSelected = cat == state.category
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectCategory(cat) },
                        label = {
                            Text(
                                text = cat.displayName,
                                fontFamily = Outfit,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = cat.icon,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.accent.copy(alpha = 0.2f),
                            selectedLabelColor = colors.accent,
                            selectedLeadingIconColor = colors.accent,
                            containerColor = colors.surfaceVariant,
                            labelColor = colors.displayText.copy(alpha = 0.7f),
                            iconColor = colors.displayText.copy(alpha = 0.7f)
                        ),
                        border = if (isSelected) {
                            androidx.compose.foundation.BorderStroke(1.5.dp, colors.accent)
                        } else null,
                        modifier = Modifier.testTag("chip_cat_${cat.name}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Dual Conversion Cards with Interlocking Swap Button
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // "FROM" Card
                    ConversionUnitCard(
                        title = "FROM",
                        currentUnit = state.fromUnit,
                        units = state.category.units,
                        value = state.inputValue,
                        isResult = false,
                        onSelectUnit = onSelectFromUnit,
                        onCopy = { copyToClipboard(state.inputValue) }
                    )

                    // "TO" Card
                    ConversionUnitCard(
                        title = "TO",
                        currentUnit = state.toUnit,
                        units = state.category.units,
                        value = state.convertedValue,
                        isResult = true,
                        onSelectUnit = onSelectToUnit,
                        onCopy = { copyToClipboard(state.convertedValue) }
                    )
                }

                // Center Circular Swap Button
                Surface(
                    onClick = {
                        swapRotation += 180f
                        onSwapUnits()
                    },
                    shape = CircleShape,
                    color = colors.accent,
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .size(42.dp)
                        .testTag("btn_swap_units")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.SwapVert,
                            contentDescription = "Swap units",
                            tint = colors.equalsKeyText,
                            modifier = Modifier
                                .size(24.dp)
                                .rotate(animatedRotation)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Formula and Transfer Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Formula breakdown badge
                Text(
                    text = UnitConverterEngine.getConversionFormula(state.fromUnit, state.toUnit),
                    color = colors.displayText.copy(alpha = 0.55f),
                    fontFamily = JetBrainsMono,
                    fontSize = 11.sp,
                    maxLines = 1
                )

                // Transfer Actions
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (hasCalculatorValue) {
                        AssistChip(
                            onClick = onUseCalculatorValue,
                            label = {
                                Text(
                                    text = "Load Calc",
                                    fontFamily = Outfit,
                                    fontSize = 11.sp
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Calculate,
                                    contentDescription = null,
                                    modifier = Modifier.size(13.dp)
                                )
                            },
                            colors = AssistChipDefaults.assistChipColors(
                                labelColor = colors.accent,
                                leadingIconContentColor = colors.accent
                            ),
                            border = null
                        )
                    }

                    AssistChip(
                        onClick = onSendToCalculator,
                        label = {
                            Text(
                                text = "To Calc",
                                fontFamily = Outfit,
                                fontSize = 11.sp
                            )
                        },
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(13.dp)
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = colors.accent.copy(alpha = 0.15f),
                            labelColor = colors.accent,
                            trailingIconContentColor = colors.accent
                        ),
                        border = null,
                        modifier = Modifier.testTag("btn_send_to_calc")
                    )
                }
            }
        }

        // Lower Content: Dedicated Numeric Keypad for Conversion
        ConverterKeypad(
            onDigit = onDigit,
            onBackspace = onBackspace,
            onClear = onClear,
            onToggleSign = onToggleSign,
            onSendToCalculator = onSendToCalculator,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp)
        )
    }
}

@Composable
private fun ConversionUnitCard(
    title: String,
    currentUnit: UnitDefinition,
    units: List<UnitDefinition>,
    value: String,
    isResult: Boolean,
    onSelectUnit: (UnitDefinition) -> Unit,
    onCopy: () -> Unit
) {
    val colors = LocalCalculatorColors.current
    var isDropdownOpen by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colors.displayBg,
        border = if (isResult) {
            androidx.compose.foundation.BorderStroke(1.dp, colors.accent.copy(alpha = 0.35f))
        } else null,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Card Header: Title + Unit Selector Menu
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    color = colors.displayText.copy(alpha = 0.5f),
                    fontFamily = Outfit,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Box {
                    Surface(
                        onClick = { isDropdownOpen = true },
                        shape = RoundedCornerShape(12.dp),
                        color = colors.surfaceVariant,
                        modifier = Modifier.testTag("btn_select_unit_$title")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${currentUnit.name} (${currentUnit.symbol})",
                                color = colors.displayText,
                                fontFamily = Outfit,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = null,
                                tint = colors.displayText.copy(alpha = 0.6f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = isDropdownOpen,
                        onDismissRequest = { isDropdownOpen = false }
                    ) {
                        units.forEach { unit ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "${unit.name} (${unit.symbol})",
                                        fontFamily = Outfit,
                                        fontWeight = if (unit == currentUnit) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                onClick = {
                                    onSelectUnit(unit)
                                    isDropdownOpen = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Card Value with Copy Icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = value,
                    color = if (isResult) colors.accent else colors.displayText,
                    fontFamily = JetBrainsMono,
                    fontSize = if (value.length > 10) 24.sp else 30.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Start,
                    maxLines = 1,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("value_$title")
                )

                IconButton(
                    onClick = onCopy,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy $title",
                        tint = colors.displayText.copy(alpha = 0.5f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ConverterKeypad(
    onDigit: (String) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onToggleSign: () -> Unit,
    onSendToCalculator: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalculatorColors.current

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // Row 1: 7, 8, 9, ⌫
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            CalculatorButton(
                text = "7",
                backgroundColor = colors.numKeyBg,
                textColor = colors.numKeyText,
                onClick = { onDigit("7") },
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "8",
                backgroundColor = colors.numKeyBg,
                textColor = colors.numKeyText,
                onClick = { onDigit("8") },
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "9",
                backgroundColor = colors.numKeyBg,
                textColor = colors.numKeyText,
                onClick = { onDigit("9") },
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "⌫",
                backgroundColor = colors.actionKeyBg,
                textColor = colors.actionKeyText,
                onClick = onBackspace,
                modifier = Modifier.weight(1f),
                testTag = "btn_conv_backspace"
            )
        }

        // Row 2: 4, 5, 6, AC
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            CalculatorButton(
                text = "4",
                backgroundColor = colors.numKeyBg,
                textColor = colors.numKeyText,
                onClick = { onDigit("4") },
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "5",
                backgroundColor = colors.numKeyBg,
                textColor = colors.numKeyText,
                onClick = { onDigit("5") },
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "6",
                backgroundColor = colors.numKeyBg,
                textColor = colors.numKeyText,
                onClick = { onDigit("6") },
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "AC",
                backgroundColor = colors.actionKeyBg,
                textColor = colors.actionKeyText,
                onClick = onClear,
                modifier = Modifier.weight(1f),
                testTag = "btn_conv_clear"
            )
        }

        // Row 3: 1, 2, 3, ±
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            CalculatorButton(
                text = "1",
                backgroundColor = colors.numKeyBg,
                textColor = colors.numKeyText,
                onClick = { onDigit("1") },
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "2",
                backgroundColor = colors.numKeyBg,
                textColor = colors.numKeyText,
                onClick = { onDigit("2") },
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "3",
                backgroundColor = colors.numKeyBg,
                textColor = colors.numKeyText,
                onClick = { onDigit("3") },
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "±",
                backgroundColor = colors.actionKeyBg,
                textColor = colors.actionKeyText,
                onClick = onToggleSign,
                modifier = Modifier.weight(1f),
                fontSize = 22.sp,
                testTag = "btn_conv_sign"
            )
        }

        // Row 4: 0, ., To Calc (=)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            CalculatorButton(
                text = "0",
                backgroundColor = colors.numKeyBg,
                textColor = colors.numKeyText,
                onClick = { onDigit("0") },
                modifier = Modifier.weight(2f)
            )
            CalculatorButton(
                text = ".",
                backgroundColor = colors.numKeyBg,
                textColor = colors.numKeyText,
                onClick = { onDigit(".") },
                modifier = Modifier.weight(1f),
                fontSize = 26.sp,
                testTag = "btn_conv_dot"
            )
            CalculatorButton(
                text = "To Calc",
                backgroundColor = colors.equalsKeyBg,
                textColor = colors.equalsKeyText,
                onClick = onSendToCalculator,
                modifier = Modifier.weight(1f),
                fontSize = 14.sp,
                isHighlighted = true,
                testTag = "btn_conv_to_calc"
            )
        }
    }
}
