package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.calculator.model.AppColorTheme
import com.example.calculator.model.DarkModeOption

@Composable
private fun animateColor(target: Color, label: String): Color {
    val animated by animateColorAsState(
        targetValue = target,
        animationSpec = ZxMotion.colorSpring,
        label = label
    )
    return animated
}

@Composable
private fun ColorScheme.animated(): ColorScheme {
    return copy(
        primary = animateColor(primary, "m3_primary"),
        onPrimary = animateColor(onPrimary, "m3_onPrimary"),
        primaryContainer = animateColor(primaryContainer, "m3_primaryContainer"),
        onPrimaryContainer = animateColor(onPrimaryContainer, "m3_onPrimaryContainer"),
        secondary = animateColor(secondary, "m3_secondary"),
        onSecondary = animateColor(onSecondary, "m3_onSecondary"),
        secondaryContainer = animateColor(secondaryContainer, "m3_secondaryContainer"),
        onSecondaryContainer = animateColor(onSecondaryContainer, "m3_onSecondaryContainer"),
        background = animateColor(background, "m3_background"),
        onBackground = animateColor(onBackground, "m3_onBackground"),
        surface = animateColor(surface, "m3_surface"),
        onSurface = animateColor(onSurface, "m3_onSurface"),
        surfaceVariant = animateColor(surfaceVariant, "m3_surfaceVariant"),
        onSurfaceVariant = animateColor(onSurfaceVariant, "m3_onSurfaceVariant"),
        surfaceContainerLowest = animateColor(surfaceContainerLowest, "m3_scLowest"),
        surfaceContainerLow = animateColor(surfaceContainerLow, "m3_scLow"),
        surfaceContainer = animateColor(surfaceContainer, "m3_sc"),
        surfaceContainerHigh = animateColor(surfaceContainerHigh, "m3_scHigh"),
        surfaceContainerHighest = animateColor(surfaceContainerHighest, "m3_scHighest"),
        outline = animateColor(outline, "m3_outline"),
        outlineVariant = animateColor(outlineVariant, "m3_outlineVariant")
    )
}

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

    val animatedColorScheme = baseColorScheme.animated()
    val rawCalcColors = buildCalculatorColors(
        theme = colorTheme,
        colorScheme = baseColorScheme,
        isDark = isDark,
        isAmoled = isAmoled
    )

    val animatedCalcColors = rawCalcColors.copy(
        background = animateColor(rawCalcColors.background, "calc_bg"),
        surface = animateColor(rawCalcColors.surface, "calc_surf"),
        surfaceContainerLow = animateColor(rawCalcColors.surfaceContainerLow, "calc_sclow"),
        surfaceContainer = animateColor(rawCalcColors.surfaceContainer, "calc_sc"),
        surfaceContainerHigh = animateColor(rawCalcColors.surfaceContainerHigh, "calc_schigh"),
        surfaceVariant = animateColor(rawCalcColors.surfaceVariant, "calc_svar"),
        numKeyBg = animateColor(rawCalcColors.numKeyBg, "calc_num_bg"),
        numKeyText = animateColor(rawCalcColors.numKeyText, "calc_num_txt"),
        actionKeyBg = animateColor(rawCalcColors.actionKeyBg, "calc_act_bg"),
        actionKeyText = animateColor(rawCalcColors.actionKeyText, "calc_act_txt"),
        operatorKeyBg = animateColor(rawCalcColors.operatorKeyBg, "calc_op_bg"),
        operatorKeyText = animateColor(rawCalcColors.operatorKeyText, "calc_op_txt"),
        equalsKeyBg = animateColor(rawCalcColors.equalsKeyBg, "calc_eq_bg"),
        equalsKeyText = animateColor(rawCalcColors.equalsKeyText, "calc_eq_txt"),
        scientificKeyBg = animateColor(rawCalcColors.scientificKeyBg, "calc_sci_bg"),
        scientificKeyText = animateColor(rawCalcColors.scientificKeyText, "calc_sci_txt"),
        displayText = animateColor(rawCalcColors.displayText, "calc_disp_txt"),
        displaySecondaryText = animateColor(rawCalcColors.displaySecondaryText, "calc_disp_sec"),
        displayResult = animateColor(rawCalcColors.displayResult, "calc_disp_res"),
        accent = animateColor(rawCalcColors.accent, "calc_accent"),
        divider = animateColor(rawCalcColors.divider, "calc_divider")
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
        LocalCalculatorColors provides animatedCalcColors,
        LocalHapticEnabled provides hapticEnabled
    ) {
        MaterialTheme(
            colorScheme = animatedColorScheme,
            typography = Typography,
            content = content
        )
    }
}
