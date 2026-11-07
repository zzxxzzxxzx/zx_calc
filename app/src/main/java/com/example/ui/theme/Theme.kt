package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.example.calculator.model.AppColorTheme
import com.example.calculator.model.DarkModeOption

@Composable
fun ZxCalcTheme(
    darkMode: DarkModeOption = DarkModeOption.SYSTEM,
    colorTheme: AppColorTheme = AppColorTheme.CYBER_CYAN,
    content: @Composable () -> Unit
) {
    val systemInDark = isSystemInDarkTheme()
    val isDark = when (darkMode) {
        DarkModeOption.SYSTEM -> systemInDark
        DarkModeOption.LIGHT -> false
        DarkModeOption.DARK -> true
        DarkModeOption.AMOLED -> true
    }
    val isAmoled = darkMode == DarkModeOption.AMOLED

    val context = LocalContext.current
    val calcColors = if (colorTheme == AppColorTheme.DYNAMIC_MATERIAL && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val dynScheme = if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        val bg = if (isAmoled) Color(0xFF000000) else dynScheme.background
        CalculatorColors(
            background = bg,
            surface = if (isAmoled) Color(0xFF0D0D0D) else dynScheme.surface,
            surfaceVariant = dynScheme.surfaceVariant,
            displayBg = if (isAmoled) Color(0xFF000000) else dynScheme.surfaceContainerHigh,
            displayText = dynScheme.onBackground,
            displayPreview = dynScheme.primary,
            numKeyBg = if (isAmoled) Color(0xFF141414) else dynScheme.surfaceContainer,
            numKeyText = dynScheme.onSurface,
            operatorKeyBg = dynScheme.primaryContainer.copy(alpha = 0.7f),
            operatorKeyText = dynScheme.primary,
            actionKeyBg = dynScheme.secondaryContainer.copy(alpha = 0.7f),
            actionKeyText = dynScheme.onSecondaryContainer,
            equalsKeyBg = dynScheme.primary,
            equalsKeyText = dynScheme.onPrimary,
            scientificKeyBg = dynScheme.surfaceContainerLow,
            scientificKeyText = dynScheme.onSurfaceVariant,
            accent = dynScheme.primary,
            accentGlow = dynScheme.primary.copy(alpha = 0.3f),
            isDark = isDark
        )
    } else {
        getCalculatorColors(colorTheme, isDark, isAmoled)
    }

    val m3ColorScheme = if (isDark) {
        darkColorScheme(
            primary = calcColors.accent,
            secondary = calcColors.operatorKeyText,
            background = calcColors.background,
            surface = calcColors.surface,
            onPrimary = calcColors.equalsKeyText,
            onSecondary = Color.White,
            onBackground = calcColors.displayText,
            onSurface = calcColors.displayText
        )
    } else {
        lightColorScheme(
            primary = calcColors.accent,
            secondary = calcColors.operatorKeyText,
            background = calcColors.background,
            surface = calcColors.surface,
            onPrimary = calcColors.equalsKeyText,
            onSecondary = Color.White,
            onBackground = calcColors.displayText,
            onSurface = calcColors.displayText
        )
    }

    CompositionLocalProvider(LocalCalculatorColors provides calcColors) {
        MaterialTheme(
            colorScheme = m3ColorScheme,
            typography = Typography,
            content = content
        )
    }
}
