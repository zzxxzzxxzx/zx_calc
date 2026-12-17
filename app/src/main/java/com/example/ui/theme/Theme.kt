package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.calculator.model.AppColorTheme
import com.example.calculator.model.DarkModeOption

@Composable
fun ZxCalcTheme(
    darkMode: DarkModeOption = DarkModeOption.SYSTEM,
    colorTheme: AppColorTheme = AppColorTheme.ELECTRIC_BLUE,
    hapticEnabled: Boolean = true,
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

    // Memoize theme schemes to eliminate allocations and redundant recompositions
    val baseColorScheme = remember(colorTheme, isDark, isAmoled, context) {
        if (colorTheme == AppColorTheme.DYNAMIC_MATERIAL && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val dyn = if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            if (isAmoled) {
                dyn.copy(
                    background = Color(0xFF000000),
                    surface = Color(0xFF000000),
                    surfaceContainerLowest = Color(0xFF000000),
                    surfaceContainerLow = Color(0xFF0B0E14),
                    surfaceContainer = Color(0xFF131820),
                    surfaceContainerHigh = Color(0xFF1E2530),
                    onBackground = Color(0xFFFFFFFF),
                    onSurface = Color(0xFFFFFFFF),
                    onSurfaceVariant = Color(0xFFCBD5E1),
                    outlineVariant = Color(0xFF3B4A5E)
                )
            } else {
                dyn
            }
        } else {
            buildM3ColorScheme(colorTheme, isDark, isAmoled)
        }
    }

    val rawCalcColors = remember(colorTheme, baseColorScheme, isDark, isAmoled) {
        buildCalculatorColors(
            theme = colorTheme,
            colorScheme = baseColorScheme,
            isDark = isDark,
            isAmoled = isAmoled
        )
    }

    // Animate only the 4 primary visual anchor colors instead of 42 tokens
    // for dramatically smoother 120Hz theme switching and lower memory/CPU usage.
    val animBackground by animateColorAsState(rawCalcColors.background, ZxMotion.colorSpring, label = "theme_bg")
    val animAccent by animateColorAsState(rawCalcColors.accent, ZxMotion.colorSpring, label = "theme_accent")
    val animEqualsBg by animateColorAsState(rawCalcColors.equalsKeyBg, ZxMotion.colorSpring, label = "theme_eq_bg")
    val animDisplayResult by animateColorAsState(rawCalcColors.displayResult, ZxMotion.colorSpring, label = "theme_res")

    val calcColors = remember(rawCalcColors, animBackground, animAccent, animEqualsBg, animDisplayResult) {
        rawCalcColors.copy(
            background = animBackground,
            accent = animAccent,
            equalsKeyBg = animEqualsBg,
            displayResult = animDisplayResult
        )
    }

    val colorScheme = remember(baseColorScheme, animBackground, animAccent) {
        baseColorScheme.copy(
            background = animBackground,
            surface = animBackground,
            primary = animAccent
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !isDark
                controller.isAppearanceLightNavigationBars = !isDark
            }
        }
    }

    CompositionLocalProvider(
        LocalCalculatorColors provides calcColors,
        LocalHapticEnabled provides hapticEnabled
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
