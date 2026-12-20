package com.example.calculator.ui.screens

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BrightnessAuto
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Contrast
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.calculator.model.AngleMode
import com.example.calculator.model.AppColorTheme
import com.example.calculator.model.DarkModeOption
import com.example.calculator.ui.components.AmbientM3HeroCard
import com.example.calculator.ui.components.BouncyIconButton
import com.example.calculator.ui.components.StaggeredEntrance
import com.example.ui.theme.LocalCalculatorColors
import com.example.ui.theme.Outfit
import com.example.ui.theme.ZxMotion

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    selectedDarkMode: DarkModeOption,
    selectedTheme: AppColorTheme,
    angleMode: AngleMode,
    hapticEnabled: Boolean,
    historyCount: Int,
    onSelectDarkMode: (DarkModeOption) -> Unit,
    onSelectTheme: (AppColorTheme) -> Unit,
    onSelectAngleMode: (AngleMode) -> Unit,
    onToggleHaptic: (Boolean) -> Unit,
    onOpenHistory: () -> Unit,
    onClearHistory: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val colors = LocalCalculatorColors.current
    val scheme = MaterialTheme.colorScheme
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    var showClearDialog by remember { mutableStateOf(false) }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            shape = RoundedCornerShape(28.dp),
            icon = {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = null,
                    tint = scheme.error
                )
            },
            title = {
                Text(
                    text = "Clear history?",
                    fontFamily = Outfit,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "This will permanently delete all $historyCount saved calculations.",
                    fontFamily = Outfit
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearHistory()
                        showClearDialog = false
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = scheme.error)
                ) {
                    Text("Clear all", fontFamily = Outfit, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancel", fontFamily = Outfit)
                }
            },
            containerColor = scheme.surfaceContainerHigh
        )
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection)
            .testTag("settings_screen"),
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = colors.background,
        topBar = {
            LargeTopAppBar(
                title = {
                    Text(
                        text = "Settings",
                        fontFamily = Outfit,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    BouncyIconButton(
                        onClick = onBack,
                        containerColor = scheme.surfaceContainerHigh,
                        contentColor = scheme.onSurface,
                        size = 40.dp,
                        testTag = "btn_back_settings",
                        modifier = Modifier.padding(start = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = colors.background,
                    scrolledContainerColor = scheme.surfaceContainerLow,
                    titleContentColor = scheme.onSurface
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 0. Live Animated Mini-Calculator Theme Preview Card
                item {
                    StaggeredEntrance(index = 0, delayPerItemMs = 25) {
                        LiveThemePreviewCard(
                            themeTitle = selectedTheme.title,
                            darkModeLabel = selectedDarkMode.shortName
                        )
                    }
                }

                // 1. Appearance Group
                item {
                    StaggeredEntrance(index = 1, delayPerItemMs = 25) {
                        SettingsGroupCard(title = "Appearance") {
                            ListItem(
                                leadingContent = {
                                    SettingIconBadge(Icons.Outlined.DarkMode)
                                },
                                headlineContent = {
                                    Text(
                                        text = "Display mode",
                                        fontFamily = Outfit,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                },
                                supportingContent = {
                                    Text(
                                        text = selectedDarkMode.displayName,
                                        fontFamily = Outfit,
                                        color = scheme.onSurfaceVariant
                                    )
                                },
                                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                            )

                            SingleChoiceSegmentedButtonRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                val options = DarkModeOption.entries
                                options.forEachIndexed { index, option ->
                                    val selected = selectedDarkMode == option
                                    val icon = when (option) {
                                        DarkModeOption.SYSTEM -> Icons.Outlined.BrightnessAuto
                                        DarkModeOption.LIGHT -> Icons.Outlined.LightMode
                                        DarkModeOption.DARK -> Icons.Outlined.DarkMode
                                        DarkModeOption.AMOLED -> Icons.Outlined.Contrast
                                    }
                                    SegmentedButton(
                                        selected = selected,
                                        onClick = { onSelectDarkMode(option) },
                                        shape = SegmentedButtonDefaults.itemShape(
                                            index = index,
                                            count = options.size
                                        ),
                                        colors = SegmentedButtonDefaults.colors(
                                            activeContainerColor = scheme.primaryContainer,
                                            activeContentColor = scheme.onPrimaryContainer,
                                            inactiveContainerColor = scheme.surfaceContainerHigh.copy(alpha = 0.5f),
                                            inactiveContentColor = scheme.onSurfaceVariant
                                        ),
                                        icon = {},
                                        modifier = Modifier.testTag("dark_mode_${option.shortName}")
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = null,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Text(
                                                text = option.shortName,
                                                fontFamily = Outfit,
                                                fontSize = 10.sp,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Clip
                                            )
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }

                // 2. Theme & Color Group (Tri-Tone Pixel-Style Circular Swatches)
                item {
                    StaggeredEntrance(index = 2, delayPerItemMs = 25) {
                        SettingsGroupCard(title = "Theme & Color") {
                            ListItem(
                                leadingContent = {
                                    SettingIconBadge(Icons.Outlined.Palette)
                                },
                                headlineContent = {
                                    Text(
                                        text = "Accent palette",
                                        fontFamily = Outfit,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                },
                                supportingContent = {
                                    Text(
                                        text = selectedTheme.title,
                                        fontFamily = Outfit,
                                        color = scheme.onSurfaceVariant
                                    )
                                },
                                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                            )

                            val availableThemes = AppColorTheme.entries.filter { theme ->
                                theme != AppColorTheme.DYNAMIC_MATERIAL || Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                            }

                            FlowRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                maxItemsInEachRow = 3
                            ) {
                                availableThemes.forEach { theme ->
                                    AccentSwatchItem(
                                        theme = theme,
                                        isSelected = selectedTheme == theme,
                                        onClick = { onSelectTheme(theme) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }
                }

                // 3. Calculator Preferences Group
                item {
                    StaggeredEntrance(index = 3, delayPerItemMs = 25) {
                        SettingsGroupCard(title = "Calculator Preferences") {
                            ListItem(
                                leadingContent = {
                                    SettingIconBadge(Icons.Outlined.Calculate)
                                },
                                headlineContent = {
                                    Text(
                                        text = "Angle unit",
                                        fontFamily = Outfit,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                },
                                supportingContent = {
                                    Text(
                                        text = if (angleMode == AngleMode.DEG) "Degrees (360°)" else "Radians (2π)",
                                        fontFamily = Outfit,
                                        color = scheme.onSurfaceVariant
                                    )
                                },
                                trailingContent = {
                                    SingleChoiceSegmentedButtonRow {
                                        val modes = AngleMode.entries
                                        modes.forEachIndexed { index, mode ->
                                            SegmentedButton(
                                                selected = angleMode == mode,
                                                onClick = { onSelectAngleMode(mode) },
                                                shape = SegmentedButtonDefaults.itemShape(
                                                    index = index,
                                                    count = modes.size
                                                ),
                                                colors = SegmentedButtonDefaults.colors(
                                                    activeContainerColor = scheme.primaryContainer,
                                                    activeContentColor = scheme.onPrimaryContainer
                                                ),
                                                modifier = Modifier.testTag("settings_angle_${mode.name}")
                                            ) {
                                                Text(
                                                    text = mode.name,
                                                    fontFamily = Outfit,
                                                    fontSize = 12.sp,
                                                    fontWeight = if (angleMode == mode) FontWeight.Bold else FontWeight.Medium
                                                )
                                            }
                                        }
                                    }
                                },
                                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                            )

                            HorizontalDivider(
                                color = scheme.outlineVariant.copy(alpha = 0.4f),
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )

                            ListItem(
                                modifier = Modifier
                                    .clickable { onToggleHaptic(!hapticEnabled) }
                                    .testTag("settings_haptic_row"),
                                leadingContent = {
                                    SettingIconBadge(Icons.Outlined.Vibration)
                                },
                                headlineContent = {
                                    Text(
                                        text = "Haptic feedback",
                                        fontFamily = Outfit,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                },
                                supportingContent = {
                                    Text(
                                        text = "Crisp vibration on keypad presses",
                                        fontFamily = Outfit,
                                        color = scheme.onSurfaceVariant
                                    )
                                },
                                trailingContent = {
                                    Switch(
                                        checked = hapticEnabled,
                                        onCheckedChange = onToggleHaptic,
                                        thumbContent = if (hapticEnabled) {
                                            {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(SwitchDefaults.IconSize)
                                                )
                                            }
                                        } else null,
                                        modifier = Modifier.testTag("switch_haptic")
                                    )
                                },
                                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                            )
                        }
                    }
                }

                // 4. History Group
                item {
                    StaggeredEntrance(index = 4, delayPerItemMs = 25) {
                        SettingsGroupCard(title = "History") {
                            ListItem(
                                modifier = Modifier
                                    .clickable { onOpenHistory() }
                                    .testTag("settings_view_history"),
                                leadingContent = {
                                    SettingIconBadge(Icons.Outlined.History)
                                },
                                headlineContent = {
                                    Text(
                                        text = "View calculation history",
                                        fontFamily = Outfit,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                },
                                supportingContent = {
                                    Text(
                                        text = if (historyCount == 0) "No saved calculations" else "$historyCount saved calculations",
                                        fontFamily = Outfit,
                                        color = scheme.onSurfaceVariant
                                    )
                                },
                                trailingContent = {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = scheme.onSurfaceVariant
                                    )
                                },
                                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                            )

                            HorizontalDivider(
                                color = scheme.outlineVariant.copy(alpha = 0.4f),
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )

                            ListItem(
                                modifier = Modifier
                                    .clickable(enabled = historyCount > 0) { showClearDialog = true }
                                    .testTag("settings_clear_history"),
                                leadingContent = {
                                    Surface(
                                        shape = CircleShape,
                                        color = if (historyCount > 0) scheme.errorContainer else scheme.surfaceContainerHigh,
                                        modifier = Modifier.size(38.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Outlined.DeleteOutline,
                                                contentDescription = null,
                                                tint = if (historyCount > 0) scheme.onErrorContainer else scheme.onSurfaceVariant,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                },
                                headlineContent = {
                                    Text(
                                        text = "Clear history",
                                        fontFamily = Outfit,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (historyCount > 0) scheme.onSurface else scheme.onSurfaceVariant
                                    )
                                },
                                supportingContent = {
                                    Text(
                                        text = "Remove all past expressions and results",
                                        fontFamily = Outfit,
                                        color = scheme.onSurfaceVariant
                                    )
                                },
                                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                            )
                        }
                    }
                }

                // 5. About ZX Calc
                item {
                    StaggeredEntrance(index = 5, delayPerItemMs = 25) {
                        SettingsGroupCard(title = "About ZX Calc") {
                            ListItem(
                                leadingContent = {
                                    SettingIconBadge(Icons.Outlined.Info)
                                },
                                headlineContent = {
                                    Text(
                                        text = "ZX Calc",
                                        fontFamily = Outfit,
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                supportingContent = {
                                    Text(
                                        text = "Version ${BuildConfig.VERSION_NAME}",
                                        fontFamily = Outfit,
                                        color = scheme.onSurfaceVariant
                                    )
                                },
                                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = scheme.primaryContainer
                                ) {
                                    Text(
                                        text = "Material 3 Expressive",
                                        fontFamily = Outfit,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = scheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = scheme.tertiaryContainer
                                ) {
                                    Text(
                                        text = "120Hz Motion",
                                        fontFamily = Outfit,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = scheme.onTertiaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun LiveThemePreviewCard(
    themeTitle: String,
    darkModeLabel: String
) {
    val colors = LocalCalculatorColors.current
    val scheme = MaterialTheme.colorScheme

    AmbientM3HeroCard(
        shape = RoundedCornerShape(28.dp),
        containerColor = scheme.surfaceContainerLow,
        borderColor = scheme.outlineVariant.copy(alpha = 0.45f),
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = scheme.primaryContainer
                ) {
                    Text(
                        text = "LIVE PREVIEW",
                        fontFamily = Outfit,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onPrimaryContainer,
                        letterSpacing = 0.8.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "$themeTitle • $darkModeLabel",
                    fontFamily = Outfit,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = scheme.onSurfaceVariant
                )
            }

            // Mini calculator screen + pill key row
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "128 × 4",
                    fontFamily = Outfit,
                    fontSize = 18.sp,
                    color = scheme.onSurfaceVariant
                )
                Text(
                    text = "= 512",
                    fontFamily = Outfit,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = scheme.primary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PreviewMiniKey("7", colors.numKeyBg, colors.numKeyText, Modifier.weight(1f))
                PreviewMiniKey("AC", colors.actionKeyBg, colors.actionKeyText, Modifier.weight(1f))
                PreviewMiniKey("+", colors.operatorKeyBg, colors.operatorKeyText, Modifier.weight(1f))
                PreviewMiniKey("=", colors.equalsKeyBg, colors.equalsKeyText, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun PreviewMiniKey(
    label: String,
    bg: Color,
    fg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = bg,
        tonalElevation = 1.dp,
        modifier = modifier.height(36.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontFamily = Outfit,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = fg
            )
        }
    }
}

@Composable
private fun SettingsGroupCard(
    title: String,
    content: @Composable () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            color = scheme.primary,
            fontFamily = Outfit,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.2.sp,
            modifier = Modifier.padding(start = 12.dp)
        )
        ElevatedCard(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.elevatedCardColors(containerColor = scheme.surfaceContainerLow),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 0.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                content()
            }
        }
    }
}

@Composable
private fun SettingIconBadge(icon: androidx.compose.ui.graphics.vector.ImageVector) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = CircleShape,
        color = scheme.secondaryContainer,
        modifier = Modifier.size(38.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = scheme.onSecondaryContainer,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun AccentSwatchItem(
    theme: AppColorTheme,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val isDark = LocalCalculatorColors.current.isDark
    val primaryColor = if (theme == AppColorTheme.DYNAMIC_MATERIAL) scheme.primary else Color(theme.primaryHex)
    val secondaryColor = if (theme == AppColorTheme.DYNAMIC_MATERIAL) scheme.secondaryContainer else Color(theme.secondaryHex)
    val surfaceColor = if (isDark) Color(theme.surfaceDarkHex) else Color(theme.surfaceLightHex)

    val cardScale by animateFloatAsState(
        targetValue = if (isSelected) 1.05f else 1f,
        animationSpec = ZxMotion.bouncySpring(),
        label = "swatch_scale_${theme.name}"
    )
    val cardBg by animateColorAsState(
        targetValue = if (isSelected) scheme.primaryContainer.copy(alpha = 0.45f) else scheme.surfaceContainerHigh.copy(alpha = 0.65f),
        animationSpec = ZxMotion.colorSpring,
        label = "swatch_bg_${theme.name}"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) scheme.primary else Color.Transparent,
        animationSpec = ZxMotion.colorSpring,
        label = "swatch_border_${theme.name}"
    )

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = cardBg,
        border = BorderStroke(if (isSelected) 1.8.dp else 0.dp, borderColor),
        modifier = modifier
            .graphicsLayer {
                scaleX = cardScale
                scaleY = cardScale
            }
            .testTag("theme_card_${theme.name}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Pixel-style tri-tone circle swatch
            Box(
                modifier = Modifier.size(38.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                ) {
                    val w = size.width
                    val h = size.height
                    // Top half: Primary
                    drawArc(
                        color = primaryColor,
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = true,
                        size = Size(w, h)
                    )
                    // Bottom-left quadrant: Secondary
                    drawArc(
                        color = secondaryColor,
                        startAngle = 90f,
                        sweepAngle = 90f,
                        useCenter = true,
                        size = Size(w, h)
                    )
                    // Bottom-right quadrant: Surface tone
                    drawArc(
                        color = surfaceColor,
                        startAngle = 0f,
                        sweepAngle = 90f,
                        useCenter = true,
                        size = Size(w, h)
                    )
                }

                androidx.compose.animation.AnimatedVisibility(
                    visible = isSelected,
                    enter = scaleIn(ZxMotion.playfulSpring()) + fadeIn(),
                    exit = scaleOut() + fadeOut()
                ) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.45f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Selected",
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }

                if (!isSelected && theme == AppColorTheme.DYNAMIC_MATERIAL) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.35f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }

            Text(
                text = theme.title,
                color = scheme.onSurface,
                fontFamily = Outfit,
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
