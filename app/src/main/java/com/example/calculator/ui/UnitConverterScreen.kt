package com.example.calculator.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.view.HapticFeedbackConstants
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.engine.UnitConverterEngine
import com.example.calculator.model.ConversionCategory
import com.example.calculator.model.ConverterState
import com.example.calculator.model.UnitDefinition
import com.example.calculator.ui.components.CalculatorButton
import com.example.ui.theme.LocalCalculatorColors
import com.example.ui.theme.LocalHapticEnabled
import com.example.ui.theme.Outfit
import com.example.ui.theme.ZxMotion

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
    onRefreshRates: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = LocalCalculatorColors.current
    val context = LocalContext.current
    val view = LocalView.current
    val hapticEnabled = LocalHapticEnabled.current
    val categoryScrollState = rememberScrollState()

    var swapRotation by remember { mutableFloatStateOf(0f) }
    val animatedRotation by animateFloatAsState(
        targetValue = swapRotation,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 700f),
        label = "swap_rotation"
    )

    val copyToClipboard = { textToCopy: String ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Converted Value", textToCopy)
        clipboard.setPrimaryClip(clip)
        if (hapticEnabled) {
            view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
        }
        Toast.makeText(context, "Copied $textToCopy", Toast.LENGTH_SHORT).show()
    }

    BoxWithConstraints(
        modifier = modifier.fillMaxSize()
    ) {
        val isCompactHeight = maxHeight < 500.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (isCompactHeight) {
                        Modifier.verticalScroll(rememberScrollState())
                    } else {
                        Modifier
                    }
                ),
            verticalArrangement = if (isCompactHeight) Arrangement.spacedBy(10.dp) else Arrangement.Top
        ) {
            // 1. Category Filter Chips (full-bleed horizontal scroll)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(categoryScrollState)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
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
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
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
                            selectedContainerColor = colors.equalsKeyBg,
                            selectedLabelColor = colors.equalsKeyText,
                            selectedLeadingIconColor = colors.equalsKeyText,
                            containerColor = colors.surfaceContainer,
                            labelColor = colors.displaySecondaryText,
                            iconColor = colors.displaySecondaryText
                        ),
                        border = null,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("chip_cat_${cat.name}")
                    )
                }
            }

            // 2. Conversion Cards + Non-Overlapping Swap Row + Formula Bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                ConversionUnitCard(
                    title = "From",
                    currentUnit = state.fromUnit,
                    units = state.category.units,
                    value = state.inputValue,
                    isInput = true,
                    onSelectUnit = onSelectFromUnit,
                    onCopy = { copyToClipboard(state.inputValue) }
                )

                // Clean inline divider + centered swap button (never overlaps card text)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HorizontalDivider(
                        color = colors.divider,
                        modifier = Modifier.weight(1f)
                    )
                    FilledTonalIconButton(
                        onClick = {
                            swapRotation += 180f
                            onSwapUnits()
                        },
                        shape = CircleShape,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = colors.operatorKeyBg,
                            contentColor = colors.operatorKeyText
                        ),
                        modifier = Modifier
                            .padding(horizontal = 12.dp)
                            .size(40.dp)
                            .testTag("btn_swap_units")
                    ) {
                        Icon(
                            imageVector = Icons.Default.SwapVert,
                            contentDescription = "Swap units",
                            modifier = Modifier
                                .size(20.dp)
                                .rotate(animatedRotation)
                        )
                    }
                    HorizontalDivider(
                        color = colors.divider,
                        modifier = Modifier.weight(1f)
                    )
                }

                ConversionUnitCard(
                    title = "To",
                    currentUnit = state.toUnit,
                    units = state.category.units,
                    value = state.convertedValue,
                    isInput = false,
                    onSelectUnit = onSelectToUnit,
                    onCopy = { copyToClipboard(state.convertedValue) }
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Conversion ratio + optional Load calc action
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 32.dp)
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val formulaText = UnitConverterEngine.getConversionFormula(
                        state.fromUnit,
                        state.toUnit,
                        state.category,
                        state.currencyRates
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = formulaText,
                            color = colors.displaySecondaryText,
                            fontFamily = Outfit,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFeatureSettings = "tnum"
                            )
                        )
                        if (state.category == ConversionCategory.CURRENCY && state.currencyLastUpdated != null) {
                            Text(
                                text = state.currencyLastUpdated,
                                color = colors.accent,
                                fontFamily = Outfit,
                                fontSize = 11.sp
                            )
                        }
                    }

                    if (state.category == ConversionCategory.CURRENCY) {
                        Spacer(modifier = Modifier.width(4.dp))
                        IconButton(
                            onClick = onRefreshRates,
                            enabled = !state.isLoadingRates,
                            modifier = Modifier.size(32.dp)
                        ) {
                            if (state.isLoadingRates) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = colors.accent
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Refresh currency rates",
                                    tint = colors.accent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    if (hasCalculatorValue) {
                        Spacer(modifier = Modifier.width(8.dp))
                        FilledTonalButton(
                            onClick = onUseCalculatorValue,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            modifier = Modifier
                                .height(32.dp)
                                .testTag("btn_load_from_calc")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Calculate,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Load calc",
                                fontFamily = Outfit,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // 3. Material 3 Numeric Converter Keypad (bounded rows so all 4 rows always display properly)
            ConverterKeypad(
                onDigit = onDigit,
                onBackspace = onBackspace,
                onClear = onClear,
                onToggleSign = onToggleSign,
                onSendToCalculator = onSendToCalculator,
                isScrollMode = isCompactHeight,
                modifier = if (isCompactHeight) {
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                } else {
                    Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                }
            )
        }
    }
}

@Composable
private fun ConversionUnitCard(
    title: String,
    currentUnit: UnitDefinition,
    units: List<UnitDefinition>,
    value: String,
    isInput: Boolean,
    onSelectUnit: (UnitDefinition) -> Unit,
    onCopy: () -> Unit
) {
    val colors = LocalCalculatorColors.current
    var isDropdownOpen by remember { mutableStateOf(false) }
    val valueScrollState = rememberScrollState()

    LaunchedEffect(value) {
        valueScrollState.scrollTo(valueScrollState.maxValue)
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isInput) colors.surfaceContainerHigh else colors.surfaceContainer,
        border = if (isInput) BorderStroke(1.5.dp, colors.accent) else null,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title.uppercase(),
                    color = if (isInput) colors.accent else colors.displaySecondaryText,
                    fontFamily = Outfit,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp
                )

                Box {
                    Surface(
                        onClick = { isDropdownOpen = true },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isInput) colors.surfaceContainer else colors.surfaceContainerHigh,
                        modifier = Modifier.testTag("btn_select_unit_${title.uppercase()}")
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
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = "Select $title unit",
                                tint = colors.displaySecondaryText,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = isDropdownOpen,
                        onDismissRequest = { isDropdownOpen = false },
                        containerColor = colors.surfaceContainerHigh
                    ) {
                        units.forEach { unit ->
                            val selected = unit == currentUnit
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "${unit.name} (${unit.symbol})",
                                        fontFamily = Outfit,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (selected) colors.accent else colors.displayText
                                    )
                                },
                                trailingIcon = if (selected) {
                                    {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = colors.accent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                } else null,
                                onClick = {
                                    onSelectUnit(unit)
                                    isDropdownOpen = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(valueScrollState),
                    contentAlignment = Alignment.CenterStart
                ) {
                    val valueSize = when {
                        value.length > 14 -> 22.sp
                        value.length > 10 -> 26.sp
                        else -> 30.sp
                    }
                    AnimatedContent(
                        targetState = value,
                        transitionSpec = { ZxMotion.numberTickerTransition(up = !isInput) },
                        label = "conv_value_${title}"
                    ) { txt ->
                        Text(
                            text = txt,
                            color = if (isInput) colors.displayText else colors.displayResult,
                            fontFamily = Outfit,
                            fontSize = valueSize,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Start,
                            maxLines = 1,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = valueSize,
                                fontFeatureSettings = "tnum"
                            ),
                            modifier = Modifier.testTag("value_${title.uppercase()}")
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(onClick = onCopy) {
                    Icon(
                        imageVector = Icons.Outlined.ContentCopy,
                        contentDescription = "Copy $title value",
                        tint = colors.displaySecondaryText,
                        modifier = Modifier.size(18.dp)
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
    isScrollMode: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalculatorColors.current
    val spacing = 10.dp

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(spacing, Alignment.Bottom)
    ) {
        val rowModifier = if (isScrollMode) {
            Modifier
                .fillMaxWidth()
                .height(54.dp)
        } else {
            Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .heightIn(min = 50.dp, max = 74.dp)
        }

        // Row 1: 7, 8, 9, DEL
        Row(
            modifier = rowModifier,
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            CalculatorButton(
                text = "7",
                backgroundColor = colors.numKeyBg,
                textColor = colors.numKeyText,
                onClick = { onDigit("7") },
                fontSize = 24.sp,
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "8",
                backgroundColor = colors.numKeyBg,
                textColor = colors.numKeyText,
                onClick = { onDigit("8") },
                fontSize = 24.sp,
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "9",
                backgroundColor = colors.numKeyBg,
                textColor = colors.numKeyText,
                onClick = { onDigit("9") },
                fontSize = 24.sp,
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "DEL",
                backgroundColor = colors.actionKeyBg,
                textColor = colors.actionKeyText,
                onClick = onBackspace,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                contentDesc = "Delete digit",
                testTag = "btn_conv_backspace",
                modifier = Modifier.weight(1f)
            )
        }

        // Row 2: 4, 5, 6, AC
        Row(
            modifier = rowModifier,
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            CalculatorButton(
                text = "4",
                backgroundColor = colors.numKeyBg,
                textColor = colors.numKeyText,
                onClick = { onDigit("4") },
                fontSize = 24.sp,
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "5",
                backgroundColor = colors.numKeyBg,
                textColor = colors.numKeyText,
                onClick = { onDigit("5") },
                fontSize = 24.sp,
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "6",
                backgroundColor = colors.numKeyBg,
                textColor = colors.numKeyText,
                onClick = { onDigit("6") },
                fontSize = 24.sp,
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "AC",
                backgroundColor = colors.actionKeyBg,
                textColor = colors.actionKeyText,
                onClick = onClear,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                contentDesc = "All Clear",
                testTag = "btn_conv_clear",
                modifier = Modifier.weight(1f)
            )
        }

        // Row 3: 1, 2, 3, ±
        Row(
            modifier = rowModifier,
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            CalculatorButton(
                text = "1",
                backgroundColor = colors.numKeyBg,
                textColor = colors.numKeyText,
                onClick = { onDigit("1") },
                fontSize = 24.sp,
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "2",
                backgroundColor = colors.numKeyBg,
                textColor = colors.numKeyText,
                onClick = { onDigit("2") },
                fontSize = 24.sp,
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "3",
                backgroundColor = colors.numKeyBg,
                textColor = colors.numKeyText,
                onClick = { onDigit("3") },
                fontSize = 24.sp,
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "±",
                backgroundColor = colors.operatorKeyBg,
                textColor = colors.operatorKeyText,
                onClick = onToggleSign,
                fontSize = 22.sp,
                contentDesc = "Toggle Sign",
                testTag = "btn_conv_sign",
                modifier = Modifier.weight(1f)
            )
        }

        // Row 4: 0 (2x), ., To Calc
        Row(
            modifier = rowModifier,
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            CalculatorButton(
                text = "0",
                backgroundColor = colors.numKeyBg,
                textColor = colors.numKeyText,
                onClick = { onDigit("0") },
                fontSize = 24.sp,
                modifier = Modifier.weight(2f)
            )
            CalculatorButton(
                text = ".",
                backgroundColor = colors.numKeyBg,
                textColor = colors.numKeyText,
                onClick = { onDigit(".") },
                fontSize = 26.sp,
                contentDesc = "Decimal point",
                testTag = "btn_conv_dot",
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "To Calc",
                backgroundColor = colors.equalsKeyBg,
                textColor = colors.equalsKeyText,
                onClick = onSendToCalculator,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                contentDesc = "Send result to calculator",
                testTag = "btn_conv_to_calc",
                modifier = Modifier.weight(1f)
            )
        }
    }
}
