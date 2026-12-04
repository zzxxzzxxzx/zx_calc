package com.example.calculator.ui.screens

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.calculator.model.AngleMode
import com.example.calculator.model.AppColorTheme
import com.example.calculator.model.DarkModeOption
import com.example.ui.theme.LocalCalculatorColors
import com.example.ui.theme.Outfit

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
    var showClearDialog by remember { mutableStateOf(false) }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = null,
                    tint = colors.accent
                )
            },
            title = {
                Text(
                    text = "Clear history?",
                    fontFamily = Outfit,
                    fontWeight = FontWeight.SemiBold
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
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Clear all", fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancel")
                }
            },
            containerColor = colors.surfaceContainer
        )
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("settings_screen"),
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = colors.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Settings",
                        fontFamily = Outfit,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("btn_back_settings")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.background,
                    titleContentColor = colors.displayText,
                    navigationIconContentColor = colors.displayText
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
                    .widthIn(max = 600.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                // 1. Appearance
                item {
                    SectionHeader(title = "Appearance")
                    ListItem(
                        leadingContent = {
                            Icon(
                                imageVector = Icons.Outlined.DarkMode,
                                contentDescription = null,
                                tint = colors.accent
                            )
                        },
                        headlineContent = {
                            Text(
                                text = "Display mode",
                                fontFamily = Outfit,
                                fontWeight = FontWeight.Medium
                            )
                        },
                        supportingContent = {
                            Text(
                                text = selectedDarkMode.displayName,
                                fontFamily = Outfit,
                                color = colors.displaySecondaryText
                            )
                        },
                        colors = ListItemDefaults.colors(containerColor = colors.background)
                    )

                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                    ) {
                        val options = DarkModeOption.values()
                        options.forEachIndexed { index, option ->
                            SegmentedButton(
                                selected = selectedDarkMode == option,
                                onClick = { onSelectDarkMode(option) },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = options.size
                                ),
                                modifier = Modifier.testTag("dark_mode_${option.shortName}")
                            ) {
                                Text(
                                    text = option.shortName,
                                    fontFamily = Outfit,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = colors.divider)
                }

                // 2. Theme and Color
                item {
                    SectionHeader(title = "Theme and Color")
                    ListItem(
                        leadingContent = {
                            Icon(
                                imageVector = Icons.Outlined.Palette,
                                contentDescription = null,
                                tint = colors.accent
                            )
                        },
                        headlineContent = {
                            Text(
                                text = "Accent color",
                                fontFamily = Outfit,
                                fontWeight = FontWeight.Medium
                            )
                        },
                        supportingContent = {
                            Text(
                                text = selectedTheme.title,
                                fontFamily = Outfit,
                                color = colors.displaySecondaryText
                            )
                        },
                        colors = ListItemDefaults.colors(containerColor = colors.background)
                    )

                    val availableThemes = AppColorTheme.values().filter { theme ->
                        theme != AppColorTheme.DYNAMIC_MATERIAL || Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                    }

                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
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

                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(color = colors.divider)
                }

                // 3. Calculator Preferences & Angle Mode & Haptic Feedback
                item {
                    SectionHeader(title = "Calculator Preferences")

                    // Angle Mode
                    ListItem(
                        leadingContent = {
                            Icon(
                                imageVector = Icons.Outlined.Calculate,
                                contentDescription = null,
                                tint = colors.accent
                            )
                        },
                        headlineContent = {
                            Text(
                                text = "Angle unit",
                                fontFamily = Outfit,
                                fontWeight = FontWeight.Medium
                            )
                        },
                        supportingContent = {
                            Text(
                                text = if (angleMode == AngleMode.DEG) "Degrees (360°)" else "Radians (2π)",
                                fontFamily = Outfit,
                                color = colors.displaySecondaryText
                            )
                        },
                        trailingContent = {
                            SingleChoiceSegmentedButtonRow {
                                val modes = AngleMode.values()
                                modes.forEachIndexed { index, mode ->
                                    SegmentedButton(
                                        selected = angleMode == mode,
                                        onClick = { onSelectAngleMode(mode) },
                                        shape = SegmentedButtonDefaults.itemShape(
                                            index = index,
                                            count = modes.size
                                        ),
                                        modifier = Modifier.testTag("settings_angle_${mode.name}")
                                    ) {
                                        Text(
                                            text = mode.name,
                                            fontFamily = Outfit,
                                            fontSize = 12.sp,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        },
                        colors = ListItemDefaults.colors(containerColor = colors.background)
                    )

                    // Haptic Feedback
                    ListItem(
                        modifier = Modifier
                            .clickable { onToggleHaptic(!hapticEnabled) }
                            .testTag("settings_haptic_row"),
                        leadingContent = {
                            Icon(
                                imageVector = Icons.Outlined.Vibration,
                                contentDescription = null,
                                tint = colors.accent
                            )
                        },
                        headlineContent = {
                            Text(
                                text = "Haptic feedback",
                                fontFamily = Outfit,
                                fontWeight = FontWeight.Medium
                            )
                        },
                        supportingContent = {
                            Text(
                                text = "Vibrate gently on keypad taps",
                                fontFamily = Outfit,
                                color = colors.displaySecondaryText
                            )
                        },
                        trailingContent = {
                            Switch(
                                checked = hapticEnabled,
                                onCheckedChange = onToggleHaptic,
                                modifier = Modifier.testTag("switch_haptic")
                            )
                        },
                        colors = ListItemDefaults.colors(containerColor = colors.background)
                    )

                    HorizontalDivider(color = colors.divider)
                }

                // 4. History
                item {
                    SectionHeader(title = "History")

                    ListItem(
                        modifier = Modifier
                            .clickable { onOpenHistory() }
                            .testTag("settings_view_history"),
                        leadingContent = {
                            Icon(
                                imageVector = Icons.Outlined.History,
                                contentDescription = null,
                                tint = colors.accent
                            )
                        },
                        headlineContent = {
                            Text(
                                text = "View calculation history",
                                fontFamily = Outfit,
                                fontWeight = FontWeight.Medium
                            )
                        },
                        supportingContent = {
                            Text(
                                text = if (historyCount == 0) "No saved calculations" else "$historyCount saved calculations",
                                fontFamily = Outfit,
                                color = colors.displaySecondaryText
                            )
                        },
                        colors = ListItemDefaults.colors(containerColor = colors.background)
                    )

                    ListItem(
                        modifier = Modifier
                            .clickable(enabled = historyCount > 0) { showClearDialog = true }
                            .testTag("settings_clear_history"),
                        leadingContent = {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = null,
                                tint = if (historyCount > 0) MaterialTheme.colorScheme.error else colors.displaySecondaryText
                            )
                        },
                        headlineContent = {
                            Text(
                                text = "Clear history",
                                fontFamily = Outfit,
                                fontWeight = FontWeight.Medium,
                                color = if (historyCount > 0) colors.displayText else colors.displaySecondaryText
                            )
                        },
                        supportingContent = {
                            Text(
                                text = "Remove all past expressions and results",
                                fontFamily = Outfit,
                                color = colors.displaySecondaryText
                            )
                        },
                        colors = ListItemDefaults.colors(containerColor = colors.background)
                    )

                    HorizontalDivider(color = colors.divider)
                }

                // 5. About ZX Calc
                item {
                    SectionHeader(title = "About ZX Calc")

                    ListItem(
                        leadingContent = {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                tint = colors.accent
                            )
                        },
                        headlineContent = {
                            Text(
                                text = "ZX Calc",
                                fontFamily = Outfit,
                                fontWeight = FontWeight.Medium
                            )
                        },
                        supportingContent = {
                            Text(
                                text = "Version ${BuildConfig.VERSION_NAME} • Material 3",
                                fontFamily = Outfit,
                                color = colors.displaySecondaryText
                            )
                        },
                        colors = ListItemDefaults.colors(containerColor = colors.background)
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    val colors = LocalCalculatorColors.current
    Text(
        text = title,
        color = colors.accent,
        fontFamily = Outfit,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 6.dp)
    )
}

@Composable
private fun AccentSwatchItem(
    theme: AppColorTheme,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalculatorColors.current
    val swatchColor = Color(theme.primaryHex)

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) colors.surfaceContainerHigh else colors.surfaceContainer,
        border = if (isSelected) BorderStroke(1.5.dp, colors.accent) else null,
        modifier = modifier.testTag("theme_card_${theme.name}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(if (theme == AppColorTheme.DYNAMIC_MATERIAL) MaterialTheme.colorScheme.primary else swatchColor)
                    .then(
                        if (isSelected) {
                            Modifier.border(2.dp, colors.displayText, CircleShape)
                        } else {
                            Modifier
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Selected",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                } else if (theme == AppColorTheme.DYNAMIC_MATERIAL) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Text(
                text = theme.title,
                color = colors.displayText,
                fontFamily = Outfit,
                fontSize = 12.sp,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
