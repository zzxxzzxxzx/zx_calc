package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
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
    val baseColorScheme = if (colorTheme == AppColorTheme.DYNAMIC_MATERIAL && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val dyn = if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        if (isAmoled) {
            dyn.copy(
                background = Color(0xFF000000),
                surface = Color(0xFF000000),
                surfaceContainerLowest = Color(0xFF000000),
                surfaceContainerLow = Color(0xFF0A0D12),
                surfaceContainer = Color(0xFF11151C),
                surfaceContainerHigh = Color(0xFF1A202B)
            )
        } else {
            dyn
        }
    } else {
        buildM3ColorScheme(colorTheme, isDark, isAmoled)
    }

    val calcColors = buildCalculatorColors(
        theme = colorTheme,
        colorScheme = baseColorScheme,
        isDark = isDark,
        isAmoled = isAmoled
    )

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
            colorScheme = baseColorScheme,
            typography = Typography,
            content = content
        )
    }
}
