package com.example.calculator.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material.icons.outlined.BrightnessAuto
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Contrast
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Functions
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.model.AppMode
import com.example.calculator.model.AppScreen
import com.example.calculator.model.CalculatorUiState
import com.example.calculator.model.DarkModeOption
import com.example.calculator.ui.components.BouncyIconButton
import com.example.calculator.ui.components.CalculatorButton
import com.example.calculator.ui.components.CalculatorDisplay
import com.example.calculator.ui.components.ScientificKeypad
import com.example.calculator.ui.components.StaggeredEntrance
import com.example.calculator.ui.screens.EverydayScreen
import com.example.calculator.ui.screens.HistoryScreen
import com.example.calculator.ui.screens.ProgrammerScreen
import com.example.calculator.ui.screens.SettingsScreen
import com.example.calculator.viewmodel.CalculatorViewModel
import com.example.ui.theme.LocalCalculatorColors
import com.example.ui.theme.Outfit
import com.example.ui.theme.ZxMotion

private data class NavDestination(
    val mode: AppMode,
    val label: String,
    val fullTitle: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val ZX_DESTINATIONS = listOf(
    NavDestination(AppMode.CALCULATOR, "Calc", "Calculator", Icons.Filled.Calculate, Icons.Outlined.Calculate, "tab_calculator"),
    NavDestination(AppMode.SCIENTIFIC, "Sci", "Scientific", Icons.Filled.Functions, Icons.Outlined.Functions, "tab_scientific"),
    NavDestination(AppMode.CONVERTER, "Convert", "Converter", Icons.Filled.SwapHoriz, Icons.Outlined.SwapHoriz, "tab_converter"),
    NavDestination(AppMode.PROGRAMMER, "Prog", "Programmer", Icons.Filled.Code, Icons.Outlined.Code, "tab_programmer"),
    NavDestination(AppMode.EVERYDAY, "Tools", "Everyday", Icons.Filled.Widgets, Icons.Outlined.Widgets, "tab_everyday")
)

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
    val scheme = MaterialTheme.colorScheme
    val snackbarHostState = remember { SnackbarHostState() }
    var settingsRotation by remember { mutableFloatStateOf(0f) }
    val animSettingsRot by animateFloatAsState(
        targetValue = settingsRotation,
        animationSpec = ZxMotion.bouncySpring(),
        label = "settings_icon_spin"
    )

    LaunchedEffect(uiState.infoMessage) {
        val msg = uiState.infoMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearInfoMessage()
        }
    }

    val currentDest = remember(uiState.appMode) {
        ZX_DESTINATIONS.firstOrNull { it.mode == uiState.appMode } ?: ZX_DESTINATIONS.first()
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = colors.background,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(20.dp),
                        containerColor = scheme.inverseSurface,
                        contentColor = scheme.inverseOnSurface
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = scheme.inversePrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = data.visuals.message,
                                fontFamily = Outfit,
                                fontWeight = FontWeight.Medium,
                                color = scheme.inverseOnSurface
                            )
                        }
                    }
                }
            },
            topBar = {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = scheme.primaryContainer,
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Calculate,
                                        contentDescription = null,
                                        tint = scheme.onPrimaryContainer,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = "ZX CALC",
                                    color = scheme.onSurface,
                                    fontFamily = Outfit,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp,
                                    lineHeight = 20.sp
                                )
                                AnimatedContent(
                                    targetState = currentDest.fullTitle,
                                    transitionSpec = { ZxMotion.flipTransition() },
                                    label = "topbar_mode_subtitle"
                                ) { modeTitle ->
                                    Text(
                                        text = modeTitle,
                                        color = scheme.primary,
                                        fontFamily = Outfit,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        lineHeight = 13.sp
                                    )
                                }
                            }
                        }
                    },
                    actions = {
                        // Quick Dark / Light / AMOLED / Auto cycle button
                        BouncyIconButton(
                            onClick = {
                                val next = when (uiState.darkMode) {
                                    DarkModeOption.SYSTEM -> DarkModeOption.LIGHT
                                    DarkModeOption.LIGHT -> DarkModeOption.DARK
                                    DarkModeOption.DARK -> DarkModeOption.AMOLED
                                    DarkModeOption.AMOLED -> DarkModeOption.SYSTEM
                                }
                                viewModel.setDarkMode(next)
                            },
                            containerColor = scheme.surfaceContainerHigh,
                            contentColor = scheme.onSurfaceVariant,
                            size = 38.dp,
                            testTag = "btn_cycle_dark_mode",
                            modifier = Modifier.padding(end = 6.dp)
                        ) {
                            AnimatedContent(
                                targetState = uiState.darkMode,
                                transitionSpec = { ZxMotion.iconMorphTransition() },
                                label = "dark_mode_icon_morph"
                            ) { mode ->
                                val icon = when (mode) {
                                    DarkModeOption.SYSTEM -> Icons.Outlined.BrightnessAuto
                                    DarkModeOption.LIGHT -> Icons.Outlined.LightMode
                                    DarkModeOption.DARK -> Icons.Outlined.DarkMode
                                    DarkModeOption.AMOLED -> Icons.Outlined.Contrast
                                }
                                Icon(
                                    imageVector = icon,
                                    contentDescription = "Cycle display mode: ${mode.displayName}",
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        // History button with animated M3 Badge
                        BadgedBox(
                            modifier = Modifier.padding(end = 6.dp),
                            badge = {
                                androidx.compose.animation.AnimatedVisibility(
                                    visible = uiState.history.isNotEmpty(),
                                    enter = scaleIn(ZxMotion.bouncySpring()) + fadeIn(),
                                    exit = scaleOut(ZxMotion.fastSpatialSpring()) + fadeOut()
                                ) {
                                    Badge(
                                        containerColor = scheme.primary,
                                        contentColor = scheme.onPrimary
                                    ) {
                                        Text(
                                            text = if (uiState.history.size > 99) "99+" else uiState.history.size.toString(),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        ) {
                            BouncyIconButton(
                                onClick = { viewModel.navigateTo(AppScreen.HISTORY) },
                                containerColor = scheme.surfaceContainerHigh,
                                contentColor = scheme.onSurfaceVariant,
                                size = 38.dp,
                                testTag = "btn_open_history"
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.History,
                                    contentDescription = "Calculation history",
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        // Settings button with bouncy spin
                        BouncyIconButton(
                            onClick = {
                                settingsRotation += 60f
                                viewModel.navigateTo(AppScreen.SETTINGS)
                            },
                            containerColor = scheme.surfaceContainerHigh,
                            contentColor = scheme.onSurfaceVariant,
                            size = 38.dp,
                            testTag = "btn_open_settings",
                            modifier = Modifier.padding(end = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = "Settings",
                                modifier = Modifier
                                    .size(20.dp)
                                    .rotate(animSettingsRot)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = colors.background,
                        titleContentColor = scheme.onSurface
                    )
                )
            },
            bottomBar = {
                if (!isWideScreen) {
                    NavigationBar(
                        containerColor = scheme.surfaceContainerLow,
                        tonalElevation = 3.dp,
                        modifier = Modifier.testTag("mode_tab_row")
                    ) {
                        ZX_DESTINATIONS.forEach { dest ->
                            val selected = uiState.appMode == dest.mode
                            val iconScale by animateFloatAsState(
                                targetValue = if (selected) 1.12f else 1f,
                                animationSpec = ZxMotion.bouncySpring(),
                                label = "nav_icon_scale_${dest.mode.name}"
                            )
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.setAppMode(dest.mode) },
                                icon = {
                                    AnimatedContent(
                                        targetState = selected,
                                        transitionSpec = { ZxMotion.iconMorphTransition() },
                                        label = "nav_icon_${dest.mode.name}"
                                    ) { isSel ->
                                        Icon(
                                            imageVector = if (isSel) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.fullTitle,
                                            modifier = Modifier.graphicsLayer {
                                                scaleX = iconScale
                                                scaleY = iconScale
                                            }
                                        )
                                    }
                                },
                                label = {
                                    Text(
                                        text = dest.label,
                                        fontFamily = Outfit,
                                        fontSize = 11.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Clip
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = scheme.onSecondaryContainer,
                                    selectedTextColor = scheme.onSurface,
                                    indicatorColor = scheme.secondaryContainer,
                                    unselectedIconColor = scheme.onSurfaceVariant,
                                    unselectedTextColor = scheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isWideScreen) {
                    NavigationRail(
                        containerColor = scheme.surfaceContainerLow,
                        modifier = Modifier
                            .fillMaxHeight()
                            .testTag("mode_tab_row")
                    ) {
                        Spacer(modifier = Modifier.size(8.dp))
                        ZX_DESTINATIONS.forEach { dest ->
                            val selected = uiState.appMode == dest.mode
                            val iconScale by animateFloatAsState(
                                targetValue = if (selected) 1.12f else 1f,
                                animationSpec = ZxMotion.bouncySpring(),
                                label = "rail_icon_scale_${dest.mode.name}"
                            )
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.setAppMode(dest.mode) },
                                icon = {
                                    AnimatedContent(
                                        targetState = selected,
                                        transitionSpec = { ZxMotion.iconMorphTransition() },
                                        label = "rail_icon_${dest.mode.name}"
                                    ) { isSel ->
                                        Icon(
                                            imageVector = if (isSel) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.fullTitle,
                                            modifier = Modifier.graphicsLayer {
                                                scaleX = iconScale
                                                scaleY = iconScale
                                            }
                                        )
                                    }
                                },
                                label = {
                                    Text(
                                        text = dest.label,
                                        fontFamily = Outfit,
                                        fontSize = 11.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = scheme.onSecondaryContainer,
                                    selectedTextColor = scheme.onSurface,
                                    indicatorColor = scheme.secondaryContainer,
                                    unselectedIconColor = scheme.onSurfaceVariant,
                                    unselectedTextColor = scheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val isCalcOrSci = uiState.appMode == AppMode.CALCULATOR || uiState.appMode == AppMode.SCIENTIFIC
                    val targetDisplayMaxHeight = when {
                        isWideScreen -> 144.dp
                        uiState.appMode == AppMode.SCIENTIFIC -> 142.dp
                        else -> 210.dp
                    }
                    val animDisplayMaxHeight by animateDpAsState(
                        targetValue = targetDisplayMaxHeight,
                        animationSpec = ZxMotion.defaultSpatialSpring(),
                        label = "display_max_height"
                    )

                    Column(
                        modifier = Modifier
                            .widthIn(max = if (isWideScreen) 940.dp else 560.dp)
                            .fillMaxSize()
                    ) {
                        AnimatedVisibility(
                            visible = isCalcOrSci,
                            enter = expandVertically(ZxMotion.defaultSpatialSpring()) +
                                fadeIn() +
                                scaleIn(initialScale = 0.95f, animationSpec = ZxMotion.defaultSpatialSpring()),
                            exit = shrinkVertically(ZxMotion.fastSpatialSpring()) +
                                fadeOut() +
                                scaleOut(targetScale = 0.95f, animationSpec = ZxMotion.fastSpatialSpring())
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
                                onToggleAngleMode = viewModel::onToggleAngleMode,
                                onMemoryRecall = viewModel::onMemoryRecall,
                                isCompact = uiState.appMode == AppMode.SCIENTIFIC || isWideScreen,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(
                                        min = if (isWideScreen || uiState.appMode == AppMode.SCIENTIFIC) 104.dp else 132.dp,
                                        max = animDisplayMaxHeight
                                    )
                            )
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
                                        Row(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(horizontal = 14.dp, vertical = 8.dp),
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
                                                .padding(horizontal = 14.dp, vertical = 10.dp)
                                        )
                                    }
                                }

                                AppMode.SCIENTIFIC -> {
                                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                                        val needsScroll = maxHeight < 430.dp && !isWideScreen
                                        if (isWideScreen) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(horizontal = 14.dp, vertical = 8.dp),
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
                                                    .padding(horizontal = 14.dp, vertical = 6.dp),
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
                                                    else Modifier.fillMaxWidth().weight(0.44f)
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
                                                    else Modifier.fillMaxWidth().weight(0.56f)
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
    val spacing = if (isCompact) 7.dp else 10.dp
    val numberFontSize = if (isCompact) 20.sp else 26.sp
    val operatorFontSize = if (isCompact) 22.sp else 28.sp
    val actionFontSize = if (isCompact) 15.sp else 18.sp

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(spacing, Alignment.Bottom)
    ) {
        val rowModifier = Modifier
            .fillMaxWidth()
            .weight(1f, fill = false)
            .heightIn(min = if (isCompact) 42.dp else 56.dp, max = if (isCompact) 62.dp else 82.dp)

        // Row 1: AC, DEL, %, ÷
        StaggeredEntrance(index = 0, delayPerItemMs = 22, modifier = rowModifier) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(spacing)
            ) {
                CalculatorButton("AC", colors.actionKeyBg, colors.actionKeyText, onClear, fontSize = actionFontSize, fontWeight = FontWeight.Bold, isCompact = isCompact, contentDesc = "All Clear", testTag = "btn_clear", modifier = Modifier.weight(1f))
                CalculatorButton("DEL", colors.actionKeyBg, colors.actionKeyText, onBackspace, fontSize = actionFontSize, fontWeight = FontWeight.Bold, isCompact = isCompact, contentDesc = "Delete", testTag = "btn_backspace", modifier = Modifier.weight(1f))
                CalculatorButton("%", colors.actionKeyBg, colors.actionKeyText, onPercent, fontSize = actionFontSize, fontWeight = FontWeight.Bold, isCompact = isCompact, contentDesc = "Percent", testTag = "btn_percent", modifier = Modifier.weight(1f))
                CalculatorButton("÷", colors.operatorKeyBg, colors.operatorKeyText, { onOperator("÷") }, fontSize = operatorFontSize, fontWeight = FontWeight.SemiBold, isCompact = isCompact, contentDesc = "Divide", testTag = "btn_divide", modifier = Modifier.weight(1f))
            }
        }

        // Row 2: 7, 8, 9, ×
        StaggeredEntrance(index = 1, delayPerItemMs = 22, modifier = rowModifier) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(spacing)
            ) {
                CalculatorButton("7", colors.numKeyBg, colors.numKeyText, { onDigit("7") }, fontSize = numberFontSize, isCompact = isCompact, tonalElevation = 1.dp, modifier = Modifier.weight(1f))
                CalculatorButton("8", colors.numKeyBg, colors.numKeyText, { onDigit("8") }, fontSize = numberFontSize, isCompact = isCompact, tonalElevation = 1.dp, modifier = Modifier.weight(1f))
                CalculatorButton("9", colors.numKeyBg, colors.numKeyText, { onDigit("9") }, fontSize = numberFontSize, isCompact = isCompact, tonalElevation = 1.dp, modifier = Modifier.weight(1f))
                CalculatorButton("×", colors.operatorKeyBg, colors.operatorKeyText, { onOperator("×") }, fontSize = operatorFontSize, fontWeight = FontWeight.SemiBold, isCompact = isCompact, contentDesc = "Multiply", testTag = "btn_multiply", modifier = Modifier.weight(1f))
            }
        }

        // Row 3: 4, 5, 6, −
        StaggeredEntrance(index = 2, delayPerItemMs = 22, modifier = rowModifier) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(spacing)
            ) {
                CalculatorButton("4", colors.numKeyBg, colors.numKeyText, { onDigit("4") }, fontSize = numberFontSize, isCompact = isCompact, tonalElevation = 1.dp, modifier = Modifier.weight(1f))
                CalculatorButton("5", colors.numKeyBg, colors.numKeyText, { onDigit("5") }, fontSize = numberFontSize, isCompact = isCompact, tonalElevation = 1.dp, modifier = Modifier.weight(1f))
                CalculatorButton("6", colors.numKeyBg, colors.numKeyText, { onDigit("6") }, fontSize = numberFontSize, isCompact = isCompact, tonalElevation = 1.dp, modifier = Modifier.weight(1f))
                CalculatorButton("−", colors.operatorKeyBg, colors.operatorKeyText, { onOperator("-") }, fontSize = operatorFontSize, fontWeight = FontWeight.SemiBold, isCompact = isCompact, contentDesc = "Subtract", testTag = "btn_minus", modifier = Modifier.weight(1f))
            }
        }

        // Row 4: 1, 2, 3, +
        StaggeredEntrance(index = 3, delayPerItemMs = 22, modifier = rowModifier) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(spacing)
            ) {
                CalculatorButton("1", colors.numKeyBg, colors.numKeyText, { onDigit("1") }, fontSize = numberFontSize, isCompact = isCompact, tonalElevation = 1.dp, modifier = Modifier.weight(1f))
                CalculatorButton("2", colors.numKeyBg, colors.numKeyText, { onDigit("2") }, fontSize = numberFontSize, isCompact = isCompact, tonalElevation = 1.dp, modifier = Modifier.weight(1f))
                CalculatorButton("3", colors.numKeyBg, colors.numKeyText, { onDigit("3") }, fontSize = numberFontSize, isCompact = isCompact, tonalElevation = 1.dp, modifier = Modifier.weight(1f))
                CalculatorButton("+", colors.operatorKeyBg, colors.operatorKeyText, { onOperator("+") }, fontSize = operatorFontSize, fontWeight = FontWeight.SemiBold, isCompact = isCompact, contentDesc = "Add", testTag = "btn_plus", modifier = Modifier.weight(1f))
            }
        }

        // Row 5: 0 (wide), ., =
        StaggeredEntrance(index = 4, delayPerItemMs = 22, modifier = rowModifier) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(spacing)
            ) {
                CalculatorButton("0", colors.numKeyBg, colors.numKeyText, { onDigit("0") }, fontSize = numberFontSize, isCompact = isCompact, tonalElevation = 1.dp, modifier = Modifier.weight(2f))
                CalculatorButton(".", colors.numKeyBg, colors.numKeyText, { onDigit(".") }, fontSize = numberFontSize, isCompact = isCompact, tonalElevation = 1.dp, contentDesc = "Decimal point", testTag = "btn_decimal", modifier = Modifier.weight(1f))
                CalculatorButton("=", colors.equalsKeyBg, colors.equalsKeyText, onEquals, fontSize = operatorFontSize, fontWeight = FontWeight.Bold, isCompact = isCompact, tonalElevation = 4.dp, contentDesc = "Equals", testTag = "btn_equals", modifier = Modifier.weight(1f))
            }
        }
    }
}
