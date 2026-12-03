package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.calculator.model.AppColorTheme

@Immutable
data class CalculatorColors(
    val background: Color,
    val surface: Color,
    val surfaceContainerLow: Color,
    val surfaceContainer: Color,
    val surfaceContainerHigh: Color,
    val surfaceVariant: Color,
    val displayText: Color,
    val displaySecondaryText: Color,
    val displayResult: Color,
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
    val divider: Color,
    val isDark: Boolean,
    val isAmoled: Boolean
)

val LocalCalculatorColors = staticCompositionLocalOf<CalculatorColors> {
    error("No CalculatorColors provided")
}

val LocalHapticEnabled = staticCompositionLocalOf { true }

private data class ThemePaletteSeed(
    val primaryLight: Color,
    val primaryDark: Color,
    val primaryContainerLight: Color,
    val onPrimaryContainerLight: Color,
    val primaryContainerDark: Color,
    val onPrimaryContainerDark: Color,
    val secondaryContainerLight: Color,
    val onSecondaryContainerLight: Color,
    val secondaryContainerDark: Color,
    val onSecondaryContainerDark: Color,
    val darkBackground: Color,
    val darkSurfaceLow: Color,
    val darkSurface: Color,
    val darkSurfaceHigh: Color,
    val darkNumKey: Color,
    val darkScientificKey: Color,
    val lightBackground: Color,
    val lightSurface: Color,
    val lightSurfaceHigh: Color,
    val lightNumKey: Color,
    val lightScientificKey: Color
)

private fun seedForTheme(theme: AppColorTheme): ThemePaletteSeed {
    return when (theme) {
        AppColorTheme.ELECTRIC_BLUE, AppColorTheme.DYNAMIC_MATERIAL -> ThemePaletteSeed(
            primaryLight = Color(0xFF1A68F0),
            primaryDark = Color(0xFF1E6BFF),
            primaryContainerLight = Color(0xFFD6E4FF),
            onPrimaryContainerLight = Color(0xFF0A43B5),
            primaryContainerDark = Color(0xFF2B3B4E),
            onPrimaryContainerDark = Color(0xFF4C8DFF),
            secondaryContainerLight = Color(0xFFDDE6F2),
            onSecondaryContainerLight = Color(0xFF132238),
            secondaryContainerDark = Color(0xFFB7C8DC),
            onSecondaryContainerDark = Color(0xFF101926),
            darkBackground = Color(0xFF141D26),
            darkSurfaceLow = Color(0xFF19232E),
            darkSurface = Color(0xFF1E2936),
            darkSurfaceHigh = Color(0xFF273445),
            darkNumKey = Color(0xFF12161C),
            darkScientificKey = Color(0xFF1E2936),
            lightBackground = Color(0xFFF5F8FC),
            lightSurface = Color(0xFFECF1F8),
            lightSurfaceHigh = Color(0xFFE1E8F2),
            lightNumKey = Color(0xFFFFFFFF),
            lightScientificKey = Color(0xFFE7EEF7)
        )
        AppColorTheme.CYBER_CYAN -> ThemePaletteSeed(
            primaryLight = Color(0xFF00838F),
            primaryDark = Color(0xFF00ACC1),
            primaryContainerLight = Color(0xFFCFF4F8),
            onPrimaryContainerLight = Color(0xFF005B66),
            primaryContainerDark = Color(0xFF1C353D),
            onPrimaryContainerDark = Color(0xFF4DD0E1),
            secondaryContainerLight = Color(0xFFD4ECEF),
            onSecondaryContainerLight = Color(0xFF0E2A2E),
            secondaryContainerDark = Color(0xFFA9CFD6),
            onSecondaryContainerDark = Color(0xFF0B1F24),
            darkBackground = Color(0xFF111B1E),
            darkSurfaceLow = Color(0xFF162226),
            darkSurface = Color(0xFF1B2A2F),
            darkSurfaceHigh = Color(0xFF24363C),
            darkNumKey = Color(0xFF101517),
            darkScientificKey = Color(0xFF1A282D),
            lightBackground = Color(0xFFF4FAFB),
            lightSurface = Color(0xFFEAF3F5),
            lightSurfaceHigh = Color(0xFFDCE9EC),
            lightNumKey = Color(0xFFFFFFFF),
            lightScientificKey = Color(0xFFE3EFF2)
        )
        AppColorTheme.OCEAN_AZURE -> ThemePaletteSeed(
            primaryLight = Color(0xFF3949AB),
            primaryDark = Color(0xFF4F6BFF),
            primaryContainerLight = Color(0xFFDCE1FA),
            onPrimaryContainerLight = Color(0xFF253282),
            primaryContainerDark = Color(0xFF293252),
            onPrimaryContainerDark = Color(0xFF7B91FF),
            secondaryContainerLight = Color(0xFFDFE3F5),
            onSecondaryContainerLight = Color(0xFF161D3D),
            secondaryContainerDark = Color(0xFFB8C2E6),
            onSecondaryContainerDark = Color(0xFF11162E),
            darkBackground = Color(0xFF131724),
            darkSurfaceLow = Color(0xFF181E2E),
            darkSurface = Color(0xFF1E2538),
            darkSurfaceHigh = Color(0xFF263047),
            darkNumKey = Color(0xFF11141D),
            darkScientificKey = Color(0xFF1E2436),
            lightBackground = Color(0xFFF5F6FC),
            lightSurface = Color(0xFFECEEF8),
            lightSurfaceHigh = Color(0xFFE0E4F2),
            lightNumKey = Color(0xFFFFFFFF),
            lightScientificKey = Color(0xFFE6E9F6)
        )
        AppColorTheme.EMERALD_MINT -> ThemePaletteSeed(
            primaryLight = Color(0xFF0D8A4E),
            primaryDark = Color(0xFF10B981),
            primaryContainerLight = Color(0xFFD1F2E2),
            onPrimaryContainerLight = Color(0xFF065F36),
            primaryContainerDark = Color(0xFF1B382D),
            onPrimaryContainerDark = Color(0xFF34D399),
            secondaryContainerLight = Color(0xFFD6EDE2),
            onSecondaryContainerLight = Color(0xFF0F2D1F),
            secondaryContainerDark = Color(0xFFAAD3C2),
            onSecondaryContainerDark = Color(0xFF0C2218),
            darkBackground = Color(0xFF111B16),
            darkSurfaceLow = Color(0xFF16221C),
            darkSurface = Color(0xFF1C2B24),
            darkSurfaceHigh = Color(0xFF24372E),
            darkNumKey = Color(0xFF101613),
            darkScientificKey = Color(0xFF1B2922),
            lightBackground = Color(0xFFF4FAF7),
            lightSurface = Color(0xFFEAF4EF),
            lightSurfaceHigh = Color(0xFFDCECE4),
            lightNumKey = Color(0xFFFFFFFF),
            lightScientificKey = Color(0xFFE3F1EA)
        )
        AppColorTheme.VIVID_VIOLET -> ThemePaletteSeed(
            primaryLight = Color(0xFF673AB7),
            primaryDark = Color(0xFF8B5CF6),
            primaryContainerLight = Color(0xFFE6DCFA),
            onPrimaryContainerLight = Color(0xFF47248A),
            primaryContainerDark = Color(0xFF31284A),
            onPrimaryContainerDark = Color(0xFFA78BFA),
            secondaryContainerLight = Color(0xFFE7E0F5),
            onSecondaryContainerLight = Color(0xFF22163B),
            secondaryContainerDark = Color(0xFFC5B8E6),
            onSecondaryContainerDark = Color(0xFF1B1230),
            darkBackground = Color(0xFF161321),
            darkSurfaceLow = Color(0xFF1C182A),
            darkSurface = Color(0xFF231E34),
            darkSurfaceHigh = Color(0xFF2D2742),
            darkNumKey = Color(0xFF13111B),
            darkScientificKey = Color(0xFF221D32),
            lightBackground = Color(0xFFF7F5FC),
            lightSurface = Color(0xFFEFECF8),
            lightSurfaceHigh = Color(0xFFE5E0F2),
            lightNumKey = Color(0xFFFFFFFF),
            lightScientificKey = Color(0xFFEAE5F6)
        )
        AppColorTheme.SOLAR_AMBER -> ThemePaletteSeed(
            primaryLight = Color(0xFFC77700),
            primaryDark = Color(0xFFF59E0B),
            primaryContainerLight = Color(0xFFFCE8C3),
            onPrimaryContainerLight = Color(0xFF854D00),
            primaryContainerDark = Color(0xFF3D301C),
            onPrimaryContainerDark = Color(0xFFFBBF24),
            secondaryContainerLight = Color(0xFFF5EAD6),
            onSecondaryContainerLight = Color(0xFF332510),
            secondaryContainerDark = Color(0xFFDCC9A9),
            onSecondaryContainerDark = Color(0xFF261C0C),
            darkBackground = Color(0xFF1A1611),
            darkSurfaceLow = Color(0xFF221D16),
            darkSurface = Color(0xFF2A241B),
            darkSurfaceHigh = Color(0xFF362E23),
            darkNumKey = Color(0xFF15130F),
            darkScientificKey = Color(0xFF28221A),
            lightBackground = Color(0xFFFCF9F4),
            lightSurface = Color(0xFFF5EFE6),
            lightSurfaceHigh = Color(0xFFECE3D6),
            lightNumKey = Color(0xFFFFFFFF),
            lightScientificKey = Color(0xFFF2ECE2)
        )
        AppColorTheme.SUNSET_CORAL -> ThemePaletteSeed(
            primaryLight = Color(0xFFD84315),
            primaryDark = Color(0xFFFF6E40),
            primaryContainerLight = Color(0xFFFCDFD5),
            onPrimaryContainerLight = Color(0xFF912909),
            primaryContainerDark = Color(0xFF422720),
            onPrimaryContainerDark = Color(0xFFFF8A65),
            secondaryContainerLight = Color(0xFFF5E2DC),
            onSecondaryContainerLight = Color(0xFF381A12),
            secondaryContainerDark = Color(0xFFE0BCB2),
            onSecondaryContainerDark = Color(0xFF2B130C),
            darkBackground = Color(0xFF1C1412),
            darkSurfaceLow = Color(0xFF241A17),
            darkSurface = Color(0xFF2D201C),
            darkSurfaceHigh = Color(0xFF392924),
            darkNumKey = Color(0xFF161110),
            darkScientificKey = Color(0xFF2B1F1B),
            lightBackground = Color(0xFFFCF6F4),
            lightSurface = Color(0xFFF6ECE8),
            lightSurfaceHigh = Color(0xFFEDE0DB),
            lightNumKey = Color(0xFFFFFFFF),
            lightScientificKey = Color(0xFFF2E7E3)
        )
        AppColorTheme.CRIMSON_BLAZE -> ThemePaletteSeed(
            primaryLight = Color(0xFFD81B60),
            primaryDark = Color(0xFFF43F5E),
            primaryContainerLight = Color(0xFFFCD9E5),
            onPrimaryContainerLight = Color(0xFF8C0D3B),
            primaryContainerDark = Color(0xFF42212B),
            onPrimaryContainerDark = Color(0xFFFB7185),
            secondaryContainerLight = Color(0xFFF4DFE6),
            onSecondaryContainerLight = Color(0xFF38121E),
            secondaryContainerDark = Color(0xFFE0B4C2),
            onSecondaryContainerDark = Color(0xFF2B0E17),
            darkBackground = Color(0xFF1C1216),
            darkSurfaceLow = Color(0xFF24181D),
            darkSurface = Color(0xFF2D1E24),
            darkSurfaceHigh = Color(0xFF38262E),
            darkNumKey = Color(0xFF161013),
            darkScientificKey = Color(0xFF2A1D22),
            lightBackground = Color(0xFFFCF5F7),
            lightSurface = Color(0xFFF6EAEE),
            lightSurfaceHigh = Color(0xFFEDDCE2),
            lightNumKey = Color(0xFFFFFFFF),
            lightScientificKey = Color(0xFFF2E4E9)
        )
    }
}

fun buildM3ColorScheme(
    theme: AppColorTheme,
    isDark: Boolean,
    isAmoled: Boolean
): ColorScheme {
    val seed = seedForTheme(theme)
    return if (isDark) {
        val bg = if (isAmoled) Color(0xFF000000) else seed.darkBackground
        val surfLow = if (isAmoled) Color(0xFF0A0D12) else seed.darkSurfaceLow
        val surf = if (isAmoled) Color(0xFF11151C) else seed.darkSurface
        val surfHigh = if (isAmoled) Color(0xFF1A202B) else seed.darkSurfaceHigh
        darkColorScheme(
            primary = seed.primaryDark,
            onPrimary = Color.White,
            primaryContainer = if (isAmoled) Color(0xFF1B2533) else seed.primaryContainerDark,
            onPrimaryContainer = seed.onPrimaryContainerDark,
            secondary = seed.onPrimaryContainerDark,
            onSecondary = Color(0xFF0B1220),
            secondaryContainer = seed.secondaryContainerDark,
            onSecondaryContainer = seed.onSecondaryContainerDark,
            background = bg,
            onBackground = Color(0xFFF1F5F9),
            surface = bg,
            onSurface = Color(0xFFF1F5F9),
            surfaceVariant = surfHigh,
            onSurfaceVariant = Color(0xFF94A3B8),
            surfaceContainerLowest = if (isAmoled) Color(0xFF000000) else seed.darkNumKey,
            surfaceContainerLow = surfLow,
            surfaceContainer = surf,
            surfaceContainerHigh = surfHigh,
            surfaceContainerHighest = if (isAmoled) Color(0xFF222936) else seed.darkSurfaceHigh,
            outline = Color(0xFF475569),
            outlineVariant = Color(0xFF2A3646),
            error = Color(0xFFF87171),
            onError = Color(0xFF450A0A),
            errorContainer = Color(0xFF5C1D24),
            onErrorContainer = Color(0xFFFECACA)
        )
    } else {
        lightColorScheme(
            primary = seed.primaryLight,
            onPrimary = Color.White,
            primaryContainer = seed.primaryContainerLight,
            onPrimaryContainer = seed.onPrimaryContainerLight,
            secondary = seed.onPrimaryContainerLight,
            onSecondary = Color.White,
            secondaryContainer = seed.secondaryContainerLight,
            onSecondaryContainer = seed.onSecondaryContainerLight,
            background = seed.lightBackground,
            onBackground = Color(0xFF0F172A),
            surface = seed.lightBackground,
            onSurface = Color(0xFF0F172A),
            surfaceVariant = seed.lightSurfaceHigh,
            onSurfaceVariant = Color(0xFF475569),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = seed.lightSurface,
            surfaceContainer = seed.lightSurface,
            surfaceContainerHigh = seed.lightSurfaceHigh,
            surfaceContainerHighest = seed.lightSurfaceHigh,
            outline = Color(0xFF94A3B8),
            outlineVariant = Color(0xFFCBD5E1),
            error = Color(0xFFDC2626),
            onError = Color.White,
            errorContainer = Color(0xFFFEE2E2),
            onErrorContainer = Color(0xFF7F1D1D)
        )
    }
}

fun buildCalculatorColors(
    theme: AppColorTheme,
    colorScheme: ColorScheme,
    isDark: Boolean,
    isAmoled: Boolean
): CalculatorColors {
    val seed = seedForTheme(theme)
    val isDynamic = theme == AppColorTheme.DYNAMIC_MATERIAL

    return if (isDark) {
        CalculatorColors(
            background = if (isAmoled) Color(0xFF000000) else colorScheme.background,
            surface = if (isAmoled) Color(0xFF0A0D12) else colorScheme.surfaceContainerLow,
            surfaceContainerLow = if (isAmoled) Color(0xFF0D1117) else colorScheme.surfaceContainerLow,
            surfaceContainer = if (isAmoled) Color(0xFF141820) else colorScheme.surfaceContainer,
            surfaceContainerHigh = if (isAmoled) Color(0xFF1D232E) else colorScheme.surfaceContainerHigh,
            surfaceVariant = if (isAmoled) Color(0xFF1B212C) else colorScheme.surfaceVariant,
            displayText = colorScheme.onBackground,
            displaySecondaryText = colorScheme.onSurfaceVariant,
            displayResult = colorScheme.primary,
            numKeyBg = if (isAmoled) Color(0xFF14181F) else if (isDynamic) colorScheme.surfaceContainerHigh else seed.darkNumKey,
            numKeyText = colorScheme.onSurface,
            operatorKeyBg = colorScheme.primaryContainer,
            operatorKeyText = colorScheme.onPrimaryContainer,
            actionKeyBg = colorScheme.secondaryContainer,
            actionKeyText = colorScheme.onSecondaryContainer,
            equalsKeyBg = colorScheme.primary,
            equalsKeyText = colorScheme.onPrimary,
            scientificKeyBg = if (isAmoled) Color(0xFF191F29) else if (isDynamic) colorScheme.surfaceContainer else seed.darkScientificKey,
            scientificKeyText = colorScheme.onSurface,
            accent = colorScheme.primary,
            divider = colorScheme.outlineVariant,
            isDark = true,
            isAmoled = isAmoled
        )
    } else {
        CalculatorColors(
            background = colorScheme.background,
            surface = colorScheme.surfaceContainerLow,
            surfaceContainerLow = colorScheme.surfaceContainerLow,
            surfaceContainer = colorScheme.surfaceContainer,
            surfaceContainerHigh = colorScheme.surfaceContainerHigh,
            surfaceVariant = colorScheme.surfaceVariant,
            displayText = colorScheme.onBackground,
            displaySecondaryText = colorScheme.onSurfaceVariant,
            displayResult = colorScheme.primary,
            numKeyBg = if (isDynamic) colorScheme.surfaceContainerLowest else seed.lightNumKey,
            numKeyText = colorScheme.onSurface,
            operatorKeyBg = colorScheme.primaryContainer,
            operatorKeyText = colorScheme.onPrimaryContainer,
            actionKeyBg = colorScheme.secondaryContainer,
            actionKeyText = colorScheme.onSecondaryContainer,
            equalsKeyBg = colorScheme.primary,
            equalsKeyText = colorScheme.onPrimary,
            scientificKeyBg = if (isDynamic) colorScheme.surfaceContainerHigh else seed.lightScientificKey,
            scientificKeyText = colorScheme.onSurface,
            accent = colorScheme.primary,
            divider = colorScheme.outlineVariant,
            isDark = false,
            isAmoled = false
        )
    }
}
