package com.example.calculator.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.model.CalculatorUiState
import com.example.calculator.ui.components.CalculatorButton
import com.example.calculator.ui.components.CalculatorDisplay
import com.example.calculator.ui.components.ScientificKeypad
import com.example.calculator.ui.sheets.HistoryBottomSheet
import com.example.calculator.ui.sheets.ThemeSelectorSheet
import com.example.calculator.viewmodel.CalculatorViewModel
import com.example.ui.theme.LocalCalculatorColors
import com.example.ui.theme.Outfit

@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel,
    uiState: CalculatorUiState,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalculatorColors.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.infoMessage) {
        val msg = uiState.infoMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearInfoMessage()
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
        containerColor = colors.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CalculatorTopBar(
                appMode = uiState.appMode,
                isScientificOpen = uiState.isScientificOpen,
                historyCount = uiState.history.size,
                onSelectMode = viewModel::setAppMode,
                onToggleScientific = viewModel::onToggleScientific,
                onOpenHistory = { viewModel.setHistoryOpen(true) },
                onOpenThemePicker = { viewModel.setThemePickerOpen(true) }
            )
        }
    ) { innerPadding ->
        if (uiState.appMode == com.example.calculator.model.AppMode.CONVERTER) {
            UnitConverterScreen(
                state = uiState.converterState,
                hasCalculatorValue = uiState.evaluatedResult != null || uiState.expression.isNotEmpty(),
                onSelectCategory = viewModel::selectConversionCategory,
                onSelectFromUnit = viewModel::selectFromUnit,
                onSelectToUnit = viewModel::selectToUnit,
                onSwapUnits = viewModel::swapConversionUnits,
                onDigit = viewModel::onConverterDigit,
                onBackspace = viewModel::onConverterBackspace,
                onClear = viewModel::onConverterClear,
                onToggleSign = viewModel::onConverterToggleSign,
                onSendToCalculator = viewModel::sendConverterResultToCalculator,
                onUseCalculatorValue = viewModel::useCalculatorValueInConverter,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Calculator Display (Expression + Live Preview + Badges)
                CalculatorDisplay(
                    expression = uiState.expression,
                    previewResult = uiState.previewResult,
                    evaluatedResult = uiState.evaluatedResult,
                    isError = uiState.isError,
                    errorMessage = uiState.errorMessage,
                    angleMode = uiState.angleMode,
                    memoryValue = uiState.memoryValue,
                    onBackspace = viewModel::onBackspace,
                    onClear = viewModel::onClear,
                    modifier = Modifier.weight(1f)
                )

                // Collapsible Scientific Pad
                AnimatedVisibility(
                    visible = uiState.isScientificOpen,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    ScientificKeypad(
                        angleMode = uiState.angleMode,
                        onToggleAngleMode = viewModel::onToggleAngleMode,
                        onFunction = viewModel::onFunction,
                        onMemoryAdd = viewModel::onMemoryAdd,
                        onMemoryRecall = viewModel::onMemoryRecall,
                        onMemoryClear = viewModel::onMemoryClear
                    )
                }

                // Main Standard Keypad
                MainKeypad(
                    onDigit = viewModel::onDigit,
                    onOperator = viewModel::onOperator,
                    onParenthesis = viewModel::onParenthesis,
                    onPercent = { viewModel.onFunction("%") },
                    onToggleSign = viewModel::onToggleSign,
                    onClear = viewModel::onClear,
                    onEquals = viewModel::onEquals,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }

    // Theme Selector Bottom Sheet
    if (uiState.isThemePickerOpen) {
        ThemeSelectorSheet(
            selectedDarkMode = uiState.darkMode,
            selectedTheme = uiState.colorTheme,
            onSelectDarkMode = viewModel::setDarkMode,
            onSelectTheme = viewModel::setColorTheme,
            onDismiss = { viewModel.setThemePickerOpen(false) }
        )
    }

    // History Bottom Sheet
    if (uiState.isHistoryOpen) {
        HistoryBottomSheet(
            historyList = uiState.history,
            onSelectHistoryItem = viewModel::onHistoryItemClick,
            onClearHistory = viewModel::onClearHistory,
            onDismiss = { viewModel.setHistoryOpen(false) }
        )
    }
}

@Composable
private fun CalculatorTopBar(
    appMode: com.example.calculator.model.AppMode,
    isScientificOpen: Boolean,
    historyCount: Int,
    onSelectMode: (com.example.calculator.model.AppMode) -> Unit,
    onToggleScientific: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenThemePicker: () -> Unit
) {
    val colors = LocalCalculatorColors.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // App Title & Brand Dot
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(colors.accent)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "zx_calc",
                color = colors.displayText,
                fontFamily = Outfit,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
        }

        // Mode Switcher Pill (Calc | Unit)
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = colors.surfaceVariant,
            modifier = Modifier.testTag("mode_switcher_pill")
        ) {
            Row(
                modifier = Modifier.padding(3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = { onSelectMode(com.example.calculator.model.AppMode.CALCULATOR) },
                    shape = RoundedCornerShape(13.dp),
                    color = if (appMode == com.example.calculator.model.AppMode.CALCULATOR) colors.accent.copy(alpha = 0.25f) else Color.Transparent,
                    modifier = Modifier.testTag("tab_mode_calculator")
                ) {
                    Text(
                        text = "Calc",
                        color = if (appMode == com.example.calculator.model.AppMode.CALCULATOR) colors.accent else colors.displayText.copy(alpha = 0.65f),
                        fontFamily = Outfit,
                        fontSize = 12.sp,
                        fontWeight = if (appMode == com.example.calculator.model.AppMode.CALCULATOR) FontWeight.Bold else FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Surface(
                    onClick = { onSelectMode(com.example.calculator.model.AppMode.CONVERTER) },
                    shape = RoundedCornerShape(13.dp),
                    color = if (appMode == com.example.calculator.model.AppMode.CONVERTER) colors.accent.copy(alpha = 0.25f) else Color.Transparent,
                    modifier = Modifier.testTag("tab_mode_converter")
                ) {
                    Text(
                        text = "Units",
                        color = if (appMode == com.example.calculator.model.AppMode.CONVERTER) colors.accent else colors.displayText.copy(alpha = 0.65f),
                        fontFamily = Outfit,
                        fontSize = 12.sp,
                        fontWeight = if (appMode == com.example.calculator.model.AppMode.CONVERTER) FontWeight.Bold else FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Action Buttons: Scientific Toggle, History, Themes
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            if (appMode == com.example.calculator.model.AppMode.CALCULATOR) {
                // Scientific Toggle Pill
                Surface(
                    onClick = onToggleScientific,
                    shape = RoundedCornerShape(12.dp),
                    color = if (isScientificOpen) colors.accent.copy(alpha = 0.2f) else colors.surfaceVariant,
                    modifier = Modifier.testTag("btn_toggle_scientific")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Functions,
                            contentDescription = "Scientific Functions",
                            tint = if (isScientificOpen) colors.accent else colors.displayText.copy(alpha = 0.7f),
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "SCI",
                            color = if (isScientificOpen) colors.accent else colors.displayText.copy(alpha = 0.8f),
                            fontFamily = Outfit,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // History Button with Badge
                IconButton(
                    onClick = onOpenHistory,
                    modifier = Modifier
                        .size(34.dp)
                        .testTag("btn_open_history")
                ) {
                    if (historyCount > 0) {
                        BadgedBox(
                            badge = {
                                Badge(
                                    containerColor = colors.accent,
                                    contentColor = colors.equalsKeyText
                                ) {
                                    Text(
                                        text = if (historyCount > 9) "9+" else "$historyCount",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = "History",
                                tint = colors.displayText.copy(alpha = 0.85f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    } else {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = "History",
                            tint = colors.displayText.copy(alpha = 0.85f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Theme Switcher Button with Accent Preview Dot
            IconButton(
                onClick = onOpenThemePicker,
                modifier = Modifier.testTag("btn_open_theme_picker")
            ) {
                Box(contentAlignment = Alignment.TopEnd) {
                    Icon(
                        imageVector = Icons.Default.Palette,
                        contentDescription = "Change Theme",
                        tint = colors.displayText.copy(alpha = 0.85f),
                        modifier = Modifier.size(22.dp)
                    )
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(colors.accent)
                    )
                }
            }
        }
    }
}

@Composable
private fun MainKeypad(
    onDigit: (String) -> Unit,
    onOperator: (String) -> Unit,
    onParenthesis: () -> Unit,
    onPercent: () -> Unit,
    onToggleSign: () -> Unit,
    onClear: () -> Unit,
    onEquals: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalculatorColors.current

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // Row 1: AC, ( ), %, ÷
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            CalculatorButton(
                text = "AC",
                backgroundColor = colors.actionKeyBg,
                textColor = colors.actionKeyText,
                onClick = onClear,
                modifier = Modifier.weight(1f),
                testTag = "btn_clear"
            )
            CalculatorButton(
                text = "( )",
                backgroundColor = colors.actionKeyBg,
                textColor = colors.actionKeyText,
                onClick = onParenthesis,
                modifier = Modifier.weight(1f),
                testTag = "btn_parenthesis"
            )
            CalculatorButton(
                text = "%",
                backgroundColor = colors.actionKeyBg,
                textColor = colors.actionKeyText,
                onClick = onPercent,
                modifier = Modifier.weight(1f),
                testTag = "btn_percent"
            )
            CalculatorButton(
                text = "÷",
                backgroundColor = colors.operatorKeyBg,
                textColor = colors.operatorKeyText,
                onClick = { onOperator("÷") },
                modifier = Modifier.weight(1f),
                fontSize = 28.sp,
                testTag = "btn_divide"
            )
        }

        // Row 2: 7, 8, 9, ×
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
                text = "×",
                backgroundColor = colors.operatorKeyBg,
                textColor = colors.operatorKeyText,
                onClick = { onOperator("×") },
                modifier = Modifier.weight(1f),
                fontSize = 28.sp,
                testTag = "btn_multiply"
            )
        }

        // Row 3: 4, 5, 6, -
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
                text = "−",
                backgroundColor = colors.operatorKeyBg,
                textColor = colors.operatorKeyText,
                onClick = { onOperator("-") },
                modifier = Modifier.weight(1f),
                fontSize = 28.sp,
                testTag = "btn_minus"
            )
        }

        // Row 4: 1, 2, 3, +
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
                text = "+",
                backgroundColor = colors.operatorKeyBg,
                textColor = colors.operatorKeyText,
                onClick = { onOperator("+") },
                modifier = Modifier.weight(1f),
                fontSize = 28.sp,
                testTag = "btn_plus"
            )
        }

        // Row 5: ±, 0, ., =
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            CalculatorButton(
                text = "±",
                backgroundColor = colors.actionKeyBg,
                textColor = colors.actionKeyText,
                onClick = onToggleSign,
                modifier = Modifier.weight(1f),
                fontSize = 22.sp,
                testTag = "btn_plus_minus"
            )
            CalculatorButton(
                text = "0",
                backgroundColor = colors.numKeyBg,
                textColor = colors.numKeyText,
                onClick = { onDigit("0") },
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = ".",
                backgroundColor = colors.numKeyBg,
                textColor = colors.numKeyText,
                onClick = { onDigit(".") },
                modifier = Modifier.weight(1f),
                fontSize = 26.sp,
                testTag = "btn_decimal"
            )
            CalculatorButton(
                text = "=",
                backgroundColor = colors.equalsKeyBg,
                textColor = colors.equalsKeyText,
                onClick = onEquals,
                modifier = Modifier.weight(1f),
                fontSize = 28.sp,
                isHighlighted = true,
                testTag = "btn_equals"
            )
        }
    }
}
