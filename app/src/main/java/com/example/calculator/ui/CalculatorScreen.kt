package com.example.calculator.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.model.AppMode
import com.example.calculator.model.AppScreen
import com.example.calculator.model.CalculatorUiState
import com.example.calculator.ui.components.CalculatorButton
import com.example.calculator.ui.components.CalculatorDisplay
import com.example.calculator.ui.components.ScientificKeypad
import com.example.calculator.ui.screens.EverydayScreen
import com.example.calculator.ui.screens.HistoryScreen
import com.example.calculator.ui.screens.ProgrammerScreen
import com.example.calculator.ui.screens.SettingsScreen
import com.example.calculator.viewmodel.CalculatorViewModel
import com.example.ui.theme.LocalCalculatorColors
import com.example.ui.theme.Outfit
import com.example.ui.theme.ZxMotion

@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel,
    uiState: CalculatorUiState,
    modifier: Modifier = Modifier
) {
    AnimatedContent(
        targetState = uiState.activeScreen,
        transitionSpec = {
            val forward = targetState != AppScreen.MAIN
            ZxMotion.screenTransition(forward = forward)
        },
        label = "active_screen_transition",
        modifier = modifier.fillMaxSize()
    ) { screen ->
        when (screen) {
            AppScreen.HISTORY -> {
                HistoryScreen(
                    historyList = uiState.history,
                    searchQuery = uiState.historyQuery,
                    onSearchQueryChange = viewModel::setHistoryQuery,
                    onSelectHistoryItem = viewModel::onHistoryItemClick,
                    onTogglePin = viewModel::togglePinHistory,
                    onUpdateNote = viewModel::updateHistoryNote,
                    onDeleteItem = viewModel::deleteHistoryItem,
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
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "ZX CALC",
                        color = colors.displayText,
                        fontFamily = Outfit,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.6.sp
                    )
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.navigateTo(AppScreen.HISTORY) },
                        modifier = Modifier.testTag("btn_open_history")
                    ) {
                        if (uiState.history.isNotEmpty()) {
                            BadgedBox(
                                badge = {
                                    Badge(containerColor = colors.accent) {
                                        Text(
                                            text = uiState.history.size.coerceAtMost(99).toString(),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.History,
                                    contentDescription = "Calculation history",
                                    tint = colors.displaySecondaryText,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.History,
                                contentDescription = "Calculation history",
                                tint = colors.displaySecondaryText,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = { viewModel.navigateTo(AppScreen.SETTINGS) },
                        modifier = Modifier.testTag("btn_open_settings")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = "Settings",
                            tint = colors.displaySecondaryText,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.background,
                    titleContentColor = colors.displayText
                )
            )
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            val isWideScreen = maxWidth >= 600.dp
            val isCalcOrSci = uiState.appMode == AppMode.CALCULATOR || uiState.appMode == AppMode.SCIENTIFIC

            Column(
                modifier = Modifier
                    .widthIn(max = if (isWideScreen) 920.dp else 560.dp)
                    .fillMaxSize()
            ) {
                AnimatedVisibility(
                    visible = isCalcOrSci,
                    enter = scaleIn(initialScale = 0.96f, animationSpec = ZxMotion.defaultSpatialSpring()),
                    exit = scaleOut(targetScale = 0.96f, animationSpec = ZxMotion.fastSpatialSpring())
                ) {
                    CalculatorDisplay(
                        expression = uiState.expression,
                        previewResult = uiState.previewResult,
                        evaluatedResult = uiState.evaluatedResult,
                        isError = uiState.isError,
                        errorMessage = uiState.errorMessage,
                        angleMode = uiState.angleMode,
                        showAngleBadge = uiState.appMode == AppMode.SCIENTIFIC || isWideScreen,
                        memoryValue = uiState.memoryValue,
                        cursorPosition = uiState.cursorPosition,
                        onCursorChange = viewModel::setCursorPosition,
                        onPaste = viewModel::pasteExpression,
                        isCompact = uiState.appMode == AppMode.SCIENTIFIC || isWideScreen,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(
                                min = if (isWideScreen) 108.dp else 130.dp,
                                max = if (uiState.appMode == AppMode.SCIENTIFIC || isWideScreen) 156.dp else 230.dp
                            )
                    )
                }

                // 5-Mode Expressive Scrollable Material 3 Tab Bar
                val tabs = listOf(
                    AppMode.CALCULATOR to "Calculator",
                    AppMode.SCIENTIFIC to "Scientific",
                    AppMode.CONVERTER to "Converter",
                    AppMode.PROGRAMMER to "Programmer",
                    AppMode.EVERYDAY to "Everyday"
                )
                val selectedTabIndex = tabs.indexOfFirst { it.first == uiState.appMode }.coerceAtLeast(0)

                PrimaryScrollableTabRow(
                    selectedTabIndex = selectedTabIndex,
                    edgePadding = 12.dp,
                    containerColor = colors.background,
                    contentColor = colors.displayText,
                    indicator = {
                        TabRowDefaults.PrimaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(selectedTabIndex, matchContentSize = true),
                            width = Dp.Unspecified,
                            height = 3.dp,
                            color = colors.accent
                        )
                    },
                    divider = {
                        HorizontalDivider(color = colors.divider)
                    },
                    modifier = Modifier.testTag("mode_tab_row")
                ) {
                    tabs.forEach { (mode, label) ->
                        val selected = uiState.appMode == mode
                        Tab(
                            selected = selected,
                            onClick = { viewModel.setAppMode(mode) },
                            selectedContentColor = colors.displayText,
                            unselectedContentColor = colors.displaySecondaryText,
                            text = {
                                Text(
                                    text = label,
                                    fontFamily = Outfit,
                                    fontSize = 14.sp,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                    maxLines = 1
                                )
                            },
                            modifier = Modifier.testTag("tab_${mode.name.lowercase()}")
                        )
                    }
                }

                AnimatedContent(
                    targetState = uiState.appMode,
                    transitionSpec = {
                        val dir = if (targetState.ordinal >= initialState.ordinal) 1 else -1
                        ZxMotion.modeTransition(direction = dir)
                    },
                    label = "app_mode_transition",
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) { mode ->
                    when (mode) {
                        AppMode.CALCULATOR -> {
                            if (isWideScreen) {
                                // Landscape / Tablet: show Scientific + Main keypad side-by-side automatically!
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 16.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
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
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                    )
                                    MainKeypad(
                                        onDigit = viewModel::onDigit,
                                        onOperator = viewModel::onOperator,
                                        onPercent = { viewModel.onFunction("%") },
                                        onBackspace = viewModel::onBackspace,
                                        onClear = viewModel::onClear,
                                        onEquals = viewModel::onEquals,
                                        isCompact = true,
                                        modifier = Modifier
                                            .weight(1.1f)
                                            .fillMaxHeight()
                                    )
                                }
                            } else {
                                MainKeypad(
                                    onDigit = viewModel::onDigit,
                                    onOperator = viewModel::onOperator,
                                    onPercent = { viewModel.onFunction("%") },
                                    onBackspace = viewModel::onBackspace,
                                    onClear = viewModel::onClear,
                                    onEquals = viewModel::onEquals,
                                    isCompact = false,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 16.dp, vertical = 14.dp)
                                )
                            }
                        }

                        AppMode.SCIENTIFIC -> {
                            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                                val needsScroll = maxHeight < 470.dp && !isWideScreen
                                if (isWideScreen) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 16.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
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
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight()
                                        )
                                        MainKeypad(
                                            onDigit = viewModel::onDigit,
                                            onOperator = viewModel::onOperator,
                                            onPercent = { viewModel.onFunction("%") },
                                            onBackspace = viewModel::onBackspace,
                                            onClear = viewModel::onClear,
                                            onEquals = viewModel::onEquals,
                                            isCompact = true,
                                            modifier = Modifier
                                                .weight(1.1f)
                                                .fillMaxHeight()
                                        )
                                    }
                                } else {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .then(
                                                if (needsScroll) Modifier.verticalScroll(rememberScrollState())
                                                else Modifier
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
                                            modifier = if (needsScroll) Modifier.fillMaxWidth()
                                            else Modifier.fillMaxWidth().weight(0.42f)
                                        )

                                        MainKeypad(
                                            onDigit = viewModel::onDigit,
                                            onOperator = viewModel::onOperator,
                                            onPercent = { viewModel.onFunction("%") },
                                            onBackspace = viewModel::onBackspace,
                                            onClear = viewModel::onClear,
                                            onEquals = viewModel::onEquals,
                                            isCompact = true,
                                            modifier = if (needsScroll) Modifier.fillMaxWidth()
                                            else Modifier.fillMaxWidth().weight(0.58f)
                                        )
                                    }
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
                                onRefreshRates = viewModel::refreshCurrencyRates,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        AppMode.PROGRAMMER -> {
                            ProgrammerScreen(
                                state = uiState.programmerState,
                                onSelectRadix = viewModel::setProgrammerRadix,
                                onSelectBitWidth = viewModel::setProgrammerBitWidth,
                                onDigit = viewModel::onProgrammerDigit,
                                onOperator = viewModel::onProgrammerOperator,
                                onNot = viewModel::onProgrammerNot,
                                onEquals = viewModel::onProgrammerEquals,
                                onBackspace = viewModel::onProgrammerBackspace,
                                onClear = viewModel::onProgrammerClear,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        AppMode.EVERYDAY -> {
                            EverydayScreen(
                                state = uiState.everydayState,
                                onSelectSubMode = viewModel::setEverydaySubMode,
                                onUpdateState = viewModel::updateEverydayState,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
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
            CalculatorButton("AC", colors.actionKeyBg, colors.actionKeyText, onClear, fontSize = actionFontSize, fontWeight = FontWeight.SemiBold, isCompact = isCompact, contentDesc = "All Clear", testTag = "btn_clear", modifier = Modifier.weight(1f))
            CalculatorButton("DEL", colors.actionKeyBg, colors.actionKeyText, onBackspace, fontSize = actionFontSize, fontWeight = FontWeight.SemiBold, isCompact = isCompact, contentDesc = "Delete", testTag = "btn_backspace", modifier = Modifier.weight(1f))
            CalculatorButton("%", colors.actionKeyBg, colors.actionKeyText, onPercent, fontSize = actionFontSize, fontWeight = FontWeight.SemiBold, isCompact = isCompact, contentDesc = "Percent", testTag = "btn_percent", modifier = Modifier.weight(1f))
            CalculatorButton("÷", colors.operatorKeyBg, colors.operatorKeyText, { onOperator("÷") }, fontSize = operatorFontSize, fontWeight = FontWeight.Medium, isCompact = isCompact, contentDesc = "Divide", testTag = "btn_divide", modifier = Modifier.weight(1f))
        }

        // Row 2: 7, 8, 9, ×
        Row(
            modifier = rowModifier,
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            CalculatorButton("7", colors.numKeyBg, colors.numKeyText, { onDigit("7") }, fontSize = numberFontSize, isCompact = isCompact, modifier = Modifier.weight(1f))
            CalculatorButton("8", colors.numKeyBg, colors.numKeyText, { onDigit("8") }, fontSize = numberFontSize, isCompact = isCompact, modifier = Modifier.weight(1f))
            CalculatorButton("9", colors.numKeyBg, colors.numKeyText, { onDigit("9") }, fontSize = numberFontSize, isCompact = isCompact, modifier = Modifier.weight(1f))
            CalculatorButton("×", colors.operatorKeyBg, colors.operatorKeyText, { onOperator("×") }, fontSize = operatorFontSize, fontWeight = FontWeight.Medium, isCompact = isCompact, contentDesc = "Multiply", testTag = "btn_multiply", modifier = Modifier.weight(1f))
        }

        // Row 3: 4, 5, 6, −
        Row(
            modifier = rowModifier,
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            CalculatorButton("4", colors.numKeyBg, colors.numKeyText, { onDigit("4") }, fontSize = numberFontSize, isCompact = isCompact, modifier = Modifier.weight(1f))
            CalculatorButton("5", colors.numKeyBg, colors.numKeyText, { onDigit("5") }, fontSize = numberFontSize, isCompact = isCompact, modifier = Modifier.weight(1f))
            CalculatorButton("6", colors.numKeyBg, colors.numKeyText, { onDigit("6") }, fontSize = numberFontSize, isCompact = isCompact, modifier = Modifier.weight(1f))
            CalculatorButton("−", colors.operatorKeyBg, colors.operatorKeyText, { onOperator("-") }, fontSize = operatorFontSize, fontWeight = FontWeight.Medium, isCompact = isCompact, contentDesc = "Subtract", testTag = "btn_minus", modifier = Modifier.weight(1f))
        }

        // Row 4: 1, 2, 3, +
        Row(
            modifier = rowModifier,
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            CalculatorButton("1", colors.numKeyBg, colors.numKeyText, { onDigit("1") }, fontSize = numberFontSize, isCompact = isCompact, modifier = Modifier.weight(1f))
            CalculatorButton("2", colors.numKeyBg, colors.numKeyText, { onDigit("2") }, fontSize = numberFontSize, isCompact = isCompact, modifier = Modifier.weight(1f))
            CalculatorButton("3", colors.numKeyBg, colors.numKeyText, { onDigit("3") }, fontSize = numberFontSize, isCompact = isCompact, modifier = Modifier.weight(1f))
            CalculatorButton("+", colors.operatorKeyBg, colors.operatorKeyText, { onOperator("+") }, fontSize = operatorFontSize, fontWeight = FontWeight.Medium, isCompact = isCompact, contentDesc = "Add", testTag = "btn_plus", modifier = Modifier.weight(1f))
        }

        // Row 5: 0 (wide), ., =
        Row(
            modifier = rowModifier,
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            CalculatorButton("0", colors.numKeyBg, colors.numKeyText, { onDigit("0") }, fontSize = numberFontSize, isCompact = isCompact, modifier = Modifier.weight(2f))
            CalculatorButton(".", colors.numKeyBg, colors.numKeyText, { onDigit(".") }, fontSize = numberFontSize, isCompact = isCompact, contentDesc = "Decimal point", testTag = "btn_decimal", modifier = Modifier.weight(1f))
            CalculatorButton("=", colors.equalsKeyBg, colors.equalsKeyText, onEquals, fontSize = operatorFontSize, fontWeight = FontWeight.SemiBold, isCompact = isCompact, contentDesc = "Equals", testTag = "btn_equals", modifier = Modifier.weight(1f))
        }
    }
}
