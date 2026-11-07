package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.calculator.model.AppColorTheme

@Immutable
data class CalculatorColors(
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val displayBg: Color,
    val displayText: Color,
    val displayPreview: Color,
    val numKeyBg: Color,
    val numKeyText: Color,
    val operatorKeyBg: Color,
    val operatorKeyText: Color,
    val actionKeyBg: Color,
    val actionKeyText: Color,
    val equalsKeyBg: Color,
    val equalsKeyText: Color,
    val scientificKeyBg: Color,
    val scientificKeyText: Color,
    val accent: Color,
    val accentGlow: Color,
    val isDark: Boolean
)

val LocalCalculatorColors = staticCompositionLocalOf<CalculatorColors> {
    error("No CalculatorColors provided")
}

fun getCalculatorColors(
    theme: AppColorTheme,
    isDark: Boolean,
    isAmoled: Boolean
): CalculatorColors {
    val accentColor = Color(theme.primaryHex)
    val secondaryColor = Color(theme.secondaryHex)

    return if (isDark) {
        val bg = if (isAmoled) Color(0xFF000000) else Color(theme.surfaceDarkHex)
        val surf = if (isAmoled) Color(0xFF0A0A0A) else Color(theme.surfaceDarkHex).copy(alpha = 0.85f)
        val dispBg = if (isAmoled) Color(0xFF000000) else Color(0x22FFFFFF)

        CalculatorColors(
            background = bg,
            surface = surf,
            surfaceVariant = if (isAmoled) Color(0xFF141414) else Color(0xFF1E2638),
            displayBg = dispBg,
            displayText = Color(0xFFF1F5F9),
            displayPreview = accentColor.copy(alpha = 0.85f),
            numKeyBg = if (isAmoled) Color(0xFF121212) else Color(0xFF1B2333),
            numKeyText = Color(0xFFF8FAFC),
            operatorKeyBg = accentColor.copy(alpha = 0.18f),
            operatorKeyText = accentColor,
            actionKeyBg = if (isAmoled) Color(0xFF1C1C1E) else Color(0xFF28334A),
            actionKeyText = secondaryColor,
            equalsKeyBg = accentColor,
            equalsKeyText = Color(0xFF0F172A),
            scientificKeyBg = if (isAmoled) Color(0xFF101010) else Color(0xFF161E2E),
            scientificKeyText = Color(0xFF94A3B8),
            accent = accentColor,
            accentGlow = accentColor.copy(alpha = 0.35f),
            isDark = true
        )
    } else {
        val bg = Color(0xFFF8FAFC)
        val surf = Color(0xFFFFFFFF)

        CalculatorColors(
            background = bg,
            surface = surf,
            surfaceVariant = Color(0xFFEDF2F7),
            displayBg = Color(theme.surfaceLightHex).copy(alpha = 0.6f),
            displayText = Color(0xFF0F172A),
            displayPreview = accentColor,
            numKeyBg = Color(0xFFFFFFFF),
            numKeyText = Color(0xFF1E293B),
            operatorKeyBg = accentColor.copy(alpha = 0.15f),
            operatorKeyText = accentColor,
            actionKeyBg = Color(0xFFE2E8F0),
            actionKeyText = Color(0xFF334155),
            equalsKeyBg = accentColor,
            equalsKeyText = Color(0xFFFFFFFF),
            scientificKeyBg = Color(0xFFF1F5F9),
            scientificKeyText = Color(0xFF475569),
            accent = accentColor,
            accentGlow = accentColor.copy(alpha = 0.25f),
            isDark = false
        )
    }
}
