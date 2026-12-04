package com.example.calculator.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.model.AppMode
import com.example.calculator.model.AppScreen
import com.example.calculator.model.CalculatorUiState
import com.example.calculator.ui.components.CalculatorButton
import com.example.calculator.ui.components.CalculatorDisplay
import com.example.calculator.ui.components.ScientificKeypad
import com.example.calculator.ui.screens.HistoryScreen
import com.example.calculator.ui.screens.SettingsScreen
import com.example.calculator.viewmodel.CalculatorViewModel
import com.example.ui.theme.LocalCalculatorColors
import com.example.ui.theme.Outfit

@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel,
    uiState: CalculatorUiState,
    modifier: Modifier = Modifier
) {
    AnimatedContent(
        targetState = uiState.activeScreen,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "active_screen_transition",
        modifier = modifier.fillMaxSize()
    ) { screen ->
        when (screen) {
            AppScreen.HISTORY -> {
                HistoryScreen(
                    historyList = uiState.history,
                    onSelectHistoryItem = { item, useRes -> viewModel.onHistoryItemClick(item, useRes, replaceExpression = false) },
                    onReplaceHistoryItem = { item, useRes -> viewModel.onHistoryItemClick(item, useRes, replaceExpression = true) },
                    onTogglePin = viewModel::togglePinHistoryItem,
                    onUpdateNote = viewModel::updateHistoryNote,
                    onClearUnpinnedHistory = viewModel::onClearUnpinnedHistory,
                    onClearHistory = viewModel::onClearHistory,
                    onBack = { viewModel.navigateTo(AppScreen.MAIN) }
                )
            }
            AppScreen.SETTINGS -> {
                SettingsScreen(
                    selectedDarkMode = uiState.darkMode,
                    selectedTheme = uiState.colorTheme,
                    angleMode = uiState.angleMode,
                    hapticEnabled = uiState.hapticEnabled,
                    historyCount = uiState.history.size,
                    onSelectDarkMode = viewModel::setDarkMode,
                    onSelectTheme = viewModel::setColorTheme,
                    onSelectAngleMode = viewModel::setAngleMode,
                    onToggleHaptic = viewModel::setHapticEnabled,
                    onOpenHistory = { viewModel.navigateTo(AppScreen.HISTORY) },
                    onClearHistory = viewModel::onClearHistory,
                    onBack = { viewModel.navigateTo(AppScreen.MAIN) }
                )
            }
            AppScreen.MAIN -> {
                MainCalculatorScaffold(
                    viewModel = viewModel,
                    uiState = uiState
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainCalculatorScaffold(
    viewModel: CalculatorViewModel,
    uiState: CalculatorUiState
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
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = colors.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxSize()
                    .padding(top = 8.dp, bottom = 10.dp)
            ) {
                val showCalculatorDisplay = uiState.appMode == AppMode.CALCULATOR || uiState.appMode == AppMode.SCIENTIFIC
                val isScientific = uiState.appMode == AppMode.SCIENTIFIC

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colors.accent,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "Z",
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontFamily = Outfit,
                                fontSize = 25.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ZX CALC",
                            color = colors.displayText,
                            fontFamily = Outfit,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.1.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = when (uiState.appMode) {
                                AppMode.CALCULATOR -> "EVERYDAY MATH"
                                AppMode.SCIENTIFIC -> "SCIENTIFIC STUDIO"
                                AppMode.CONVERTER -> "UNIT CONVERSION"
                                AppMode.PROGRAMMER -> "PROGRAMMER"
                                AppMode.TOOLS -> "QUICK TOOLS"
                            },
                            color = colors.displaySecondaryText,
                            fontFamily = Outfit,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.2.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = colors.surfaceContainer,
                        border = BorderStroke(1.dp, colors.divider)
                    ) {
                        Box(
                            modifier = Modifier.size(42.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            IconButton(
                                onClick = { viewModel.navigateTo(AppScreen.HISTORY) },
                                modifier = Modifier.testTag("btn_open_history")
                            ) {
                                if (uiState.history.isNotEmpty()) {
                                    BadgedBox(
                                        badge = { Badge(containerColor = colors.accent) }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.History,
                                            contentDescription = "Calculation history",
                                            tint = colors.displaySecondaryText,
                                            modifier = Modifier.size(21.dp)
                                        )
                                    }
                                } else {
                                    Icon(
                                        imageVector = Icons.Outlined.History,
                                        contentDescription = "Calculation history",
                                        tint = colors.displaySecondaryText,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                            }
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = colors.surfaceContainer,
                        border = BorderStroke(1.dp, colors.divider)
                    ) {
                        Box(
                            modifier = Modifier.size(42.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            IconButton(
                                onClick = { viewModel.navigateTo(AppScreen.SETTINGS) },
                                modifier = Modifier.testTag("btn_open_settings")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Settings,
                                    contentDescription = "Settings",
                                    tint = colors.displaySecondaryText,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }
                    }
                }

                if (showCalculatorDisplay) {
                    CalculatorDisplay(
                        expression = uiState.expression,
                        previewResult = uiState.previewResult,
                        evaluatedResult = uiState.evaluatedResult,
                        isError = uiState.isError,
                        errorMessage = uiState.errorMessage,
                        angleMode = uiState.angleMode,
                        showAngleBadge = isScientific,
                        memoryValue = uiState.memoryValue,
                        isCompact = isScientific,
                        lastAnswer = uiState.lastAnswer,
                        onInsertAns = viewModel::onInsertAns,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(if (isScientific) 0.23f else 0.31f)
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .clip(RoundedCornerShape(28.dp))
                            .background(colors.surfaceContainer)
                            .border(
                                width = 1.dp,
                                color = colors.divider.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(28.dp)
                            )
                    )
                }

                val tabs = listOf(
                    AppMode.CALCULATOR to "Calculator",
                    AppMode.SCIENTIFIC to "Scientific",
                    AppMode.CONVERTER to "Converter",
                    AppMode.PROGRAMMER to "Programmer",
                    AppMode.TOOLS to "Tools"
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 5.dp)
                        .testTag("mode_tab_row"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tabs.forEach { (mode, label) ->
                        val selected = uiState.appMode == mode
                        Surface(
                            onClick = { viewModel.setAppMode(mode) },
                            shape = RoundedCornerShape(15.dp),
                            color = if (selected) colors.accent else colors.surfaceContainer,
                            border = if (selected) null else BorderStroke(1.dp, colors.divider.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("tab_${mode.name.lowercase()}")
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontFamily = Outfit,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else colors.displaySecondaryText,
                                    fontSize = 13.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                when (uiState.appMode) {
                    AppMode.CALCULATOR -> {
                        MainKeypad(
                            onDigit = viewModel::onDigit,
                            onOperator = viewModel::onOperator,
                            onPercent = { viewModel.onFunction("%") },
                            onBackspace = viewModel::onBackspace,
                            onClear = viewModel::onClear,
                            onEquals = viewModel::onEquals,
                            isCompact = false,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.69f)
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }

                    AppMode.SCIENTIFIC -> {
                        BoxWithConstraints(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.76f)
                        ) {
                            val needsScroll = maxHeight < 470.dp
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .then(
                                        if (needsScroll) {
                                            Modifier.verticalScroll(rememberScrollState())
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ScientificKeypad(
                                    angleMode = uiState.angleMode,
                                    isInverseTrig = uiState.isInverseTrig,
                                    hasMemory = uiState.memoryValue != null,
                                    onToggleAngleMode = viewModel::onToggleAngleMode,
                                    onToggleInverseTrig = viewModel::onToggleInverseTrig,
                                    onParenthesis = viewModel::onParenthesis,
                                    onToggleSign = viewModel::onToggleSign,
                                    onFunction = viewModel::onFunction,
                                    onMemoryAdd = viewModel::onMemoryAdd,
                                    onMemorySubtract = viewModel::onMemorySubtract,
                                    onMemoryRecall = viewModel::onMemoryRecall,
                                    onMemoryClear = viewModel::onMemoryClear,
                                    modifier = if (needsScroll) {
                                        Modifier.fillMaxWidth()
                                    } else {
                                        Modifier
                                            .fillMaxWidth()
                                            .weight(0.42f)
                                    }
                                )

                                MainKeypad(
                                    onDigit = viewModel::onDigit,
                                    onOperator = viewModel::onOperator,
                                    onPercent = { viewModel.onFunction("%") },
                                    onBackspace = viewModel::onBackspace,
                                    onClear = viewModel::onClear,
                                    onEquals = viewModel::onEquals,
                                    isCompact = true,
                                    modifier = if (needsScroll) {
                                        Modifier.fillMaxWidth()
                                    } else {
                                        Modifier
                                            .fillMaxWidth()
                                            .weight(0.58f)
                                    }
                                )
                            }
                        }
                    }

                    AppMode.CONVERTER -> {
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
                            onRefreshCurrency = viewModel::refreshCurrencyRates,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                    }

                    AppMode.PROGRAMMER -> {
                        ProgrammerScreen(
                            state = uiState.programmerState,
                            onSelectBase = viewModel::selectProgrammerBase,
                            onDigit = viewModel::onProgrammerDigit,
                            onOperator = viewModel::onProgrammerOperator,
                            onNot = viewModel::onProgrammerNot,
                            onToggleSign = viewModel::onProgrammerToggleSign,
                            onBackspace = viewModel::onProgrammerBackspace,
                            onClear = viewModel::onProgrammerClear,
                            onEquals = viewModel::onProgrammerEquals,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                    }

                    AppMode.TOOLS -> {
                        PracticalToolsScreen(
                            state = uiState.practicalToolsState,
                            onSelectTab = viewModel::selectPracticalToolTab,
                            onPriceChange = viewModel::setToolsPriceInput,
                            onDiscountChange = viewModel::setToolsDiscountPercent,
                            onExtraDiscountChange = viewModel::setToolsExtraDiscountPercent,
                            onVatChange = viewModel::setToolsVatPercent,
                            onVatInclusiveChange = viewModel::setToolsVatInclusive,
                            onBillChange = viewModel::setToolsBillInput,
                            onTipChange = viewModel::setToolsTipPercent,
                            onPeopleChange = viewModel::setToolsPeopleCount,
                            onStartDateChange = viewModel::setToolsStartDate,
                            onEndDateChange = viewModel::setToolsEndDate,
                            onSwapDates = viewModel::swapToolsDates,
                            onDateOffsetInputChange = viewModel::setToolsDateOffsetInput,
                            onSendToCalculator = viewModel::sendToolsValueToCalculator,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MainKeypad(
    onDigit: (String) -> Unit,
    onOperator: (String) -> Unit,
    onPercent: () -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onEquals: () -> Unit,
    isCompact: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalculatorColors.current
    val spacing = if (isCompact) 8.dp else 10.dp
    val numberFontSize = if (isCompact) 20.sp else 26.sp
    val operatorFontSize = if (isCompact) 22.sp else 28.sp
    val actionFontSize = if (isCompact) 16.sp else 19.sp

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(spacing, Alignment.Bottom)
    ) {
        val rowModifier = Modifier
            .fillMaxWidth()
            .weight(1f, fill = false)
            .heightIn(min = if (isCompact) 44.dp else 56.dp, max = if (isCompact) 62.dp else 84.dp)

        // Row 1: AC, DEL, %, ÷
        Row(
            modifier = rowModifier,
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            CalculatorButton(
                text = "AC",
                backgroundColor = colors.actionKeyBg,
                textColor = colors.actionKeyText,
                onClick = onClear,
                fontSize = actionFontSize,
                fontWeight = FontWeight.SemiBold,
                isCompact = isCompact,
                contentDesc = "All Clear",
                testTag = "btn_clear",
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "DEL",
                backgroundColor = colors.actionKeyBg,
                textColor = colors.actionKeyText,
                onClick = onBackspace,
                fontSize = actionFontSize,
                fontWeight = FontWeight.SemiBold,
                isCompact = isCompact,
                contentDesc = "Delete",
                testTag = "btn_backspace",
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "%",
                backgroundColor = colors.actionKeyBg,
                textColor = colors.actionKeyText,
                onClick = onPercent,
                fontSize = actionFontSize,
                fontWeight = FontWeight.SemiBold,
                isCompact = isCompact,
                contentDesc = "Percent",
                testTag = "btn_percent",
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "÷",
                backgroundColor = colors.operatorKeyBg,
                textColor = colors.operatorKeyText,
                onClick = { onOperator("÷") },
                fontSize = operatorFontSize,
                fontWeight = FontWeight.Medium,
                isCompact = isCompact,
                contentDesc = "Divide",
                testTag = "btn_divide",
                modifier = Modifier.weight(1f)
            )
        }

        // Row 2: 7, 8, 9, ×
        Row(
            modifier = rowModifier,
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            CalculatorButton(
                text = "7",
                backgroundColor = colors.numKeyBg,
                textColor = colors.numKeyText,
                onClick = { onDigit("7") },
                fontSize = numberFontSize,
                isCompact = isCompact,
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "8",
                backgroundColor = colors.numKeyBg,
                textColor = colors.numKeyText,
                onClick = { onDigit("8") },
                fontSize = numberFontSize,
                isCompact = isCompact,
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "9",
                backgroundColor = colors.numKeyBg,
                textColor = colors.numKeyText,
                onClick = { onDigit("9") },
                fontSize = numberFontSize,
                isCompact = isCompact,
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "×",
                backgroundColor = colors.operatorKeyBg,
                textColor = colors.operatorKeyText,
                onClick = { onOperator("×") },
                fontSize = operatorFontSize,
                fontWeight = FontWeight.Medium,
                isCompact = isCompact,
                contentDesc = "Multiply",
                testTag = "btn_multiply",
                modifier = Modifier.weight(1f)
            )
        }

        // Row 3: 4, 5, 6, −
        Row(
            modifier = rowModifier,
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            CalculatorButton(
                text = "4",
                backgroundColor = colors.numKeyBg,
                textColor = colors.numKeyText,
                onClick = { onDigit("4") },
                fontSize = numberFontSize,
                isCompact = isCompact,
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "5",
                backgroundColor = colors.numKeyBg,
                textColor = colors.numKeyText,
                onClick = { onDigit("5") },
                fontSize = numberFontSize,
                isCompact = isCompact,
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "6",
                backgroundColor = colors.numKeyBg,
                textColor = colors.numKeyText,
                onClick = { onDigit("6") },
                fontSize = numberFontSize,
                isCompact = isCompact,
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "−",
                backgroundColor = colors.operatorKeyBg,
                textColor = colors.operatorKeyText,
                onClick = { onOperator("-") },
                fontSize = operatorFontSize,
                fontWeight = FontWeight.Medium,
                isCompact = isCompact,
                contentDesc = "Subtract",
                testTag = "btn_minus",
                modifier = Modifier.weight(1f)
            )
        }

        // Row 4: 1, 2, 3, +
        Row(
            modifier = rowModifier,
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            CalculatorButton(
                text = "1",
                backgroundColor = colors.numKeyBg,
                textColor = colors.numKeyText,
                onClick = { onDigit("1") },
                fontSize = numberFontSize,
                isCompact = isCompact,
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "2",
                backgroundColor = colors.numKeyBg,
                textColor = colors.numKeyText,
                onClick = { onDigit("2") },
                fontSize = numberFontSize,
                isCompact = isCompact,
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "3",
                backgroundColor = colors.numKeyBg,
                textColor = colors.numKeyText,
                onClick = { onDigit("3") },
                fontSize = numberFontSize,
                isCompact = isCompact,
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "+",
                backgroundColor = colors.operatorKeyBg,
                textColor = colors.operatorKeyText,
                onClick = { onOperator("+") },
                fontSize = operatorFontSize,
                fontWeight = FontWeight.Medium,
                isCompact = isCompact,
                contentDesc = "Add",
                testTag = "btn_plus",
                modifier = Modifier.weight(1f)
            )
        }

        // Row 5: 0 (wide), ., =
        Row(
            modifier = rowModifier,
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            CalculatorButton(
                text = "0",
                backgroundColor = colors.numKeyBg,
                textColor = colors.numKeyText,
                onClick = { onDigit("0") },
                fontSize = numberFontSize,
                isCompact = isCompact,
                modifier = Modifier.weight(2f)
            )
            CalculatorButton(
                text = ".",
                backgroundColor = colors.numKeyBg,
                textColor = colors.numKeyText,
                onClick = { onDigit(".") },
                fontSize = numberFontSize,
                isCompact = isCompact,
                contentDesc = "Decimal point",
                testTag = "btn_decimal",
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "=",
                backgroundColor = colors.equalsKeyBg,
                textColor = colors.equalsKeyText,
                onClick = onEquals,
                fontSize = operatorFontSize,
                fontWeight = FontWeight.SemiBold,
                isCompact = isCompact,
                contentDesc = "Equals",
                testTag = "btn_equals",
                modifier = Modifier.weight(1f)
            )
        }
    }
}
