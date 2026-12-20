package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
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
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.calculator.model.AppColorTheme
import com.example.calculator.model.DarkModeOption

val ZxShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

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

    val targetScheme = remember(colorTheme, isDark, isAmoled, context) {
        if (colorTheme == AppColorTheme.DYNAMIC_MATERIAL && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val dyn = if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            if (isAmoled) {
                dyn.copy(
                    background = Color(0xFF000000),
                    surface = Color(0xFF000000),
                    surfaceContainerLowest = Color(0xFF000000),
                    surfaceContainerLow = Color(0xFF0A0D12),
                    surfaceContainer = Color(0xFF11161E),
                    surfaceContainerHigh = Color(0xFF1B222E),
                    surfaceContainerHighest = Color(0xFF252E3D),
                    onBackground = Color(0xFFFFFFFF),
                    onSurface = Color(0xFFFFFFFF),
                    onSurfaceVariant = Color(0xFFC2CEE0),
                    outlineVariant = Color(0xFF334155)
                )
            } else {
                dyn
            }
        } else {
            buildM3ColorScheme(colorTheme, isDark, isAmoled)
        }
    }

    // Full-palette liquid color morph for seamless 120Hz Material 3 theme transitions
    val spec = ZxMotion.colorSpring
    val animPrimary by animateColorAsState(targetScheme.primary, spec, label = "m3_primary")
    val animOnPrimary by animateColorAsState(targetScheme.onPrimary, spec, label = "m3_on_primary")
    val animPrimaryContainer by animateColorAsState(targetScheme.primaryContainer, spec, label = "m3_primary_c")
    val animOnPrimaryContainer by animateColorAsState(targetScheme.onPrimaryContainer, spec, label = "m3_on_primary_c")
    val animSecondary by animateColorAsState(targetScheme.secondary, spec, label = "m3_secondary")
    val animSecondaryContainer by animateColorAsState(targetScheme.secondaryContainer, spec, label = "m3_secondary_c")
    val animOnSecondaryContainer by animateColorAsState(targetScheme.onSecondaryContainer, spec, label = "m3_on_secondary_c")
    val animTertiary by animateColorAsState(targetScheme.tertiary, spec, label = "m3_tertiary")
    val animTertiaryContainer by animateColorAsState(targetScheme.tertiaryContainer, spec, label = "m3_tertiary_c")
    val animOnTertiaryContainer by animateColorAsState(targetScheme.onTertiaryContainer, spec, label = "m3_on_tertiary_c")
    val animBackground by animateColorAsState(targetScheme.background, spec, label = "m3_bg")
    val animSurface by animateColorAsState(targetScheme.surface, spec, label = "m3_surface")
    val animSurfLowest by animateColorAsState(targetScheme.surfaceContainerLowest, spec, label = "m3_surf_lowest")
    val animSurfLow by animateColorAsState(targetScheme.surfaceContainerLow, spec, label = "m3_surf_low")
    val animSurf by animateColorAsState(targetScheme.surfaceContainer, spec, label = "m3_surf")
    val animSurfHigh by animateColorAsState(targetScheme.surfaceContainerHigh, spec, label = "m3_surf_high")
    val animSurfHighest by animateColorAsState(targetScheme.surfaceContainerHighest, spec, label = "m3_surf_highest")
    val animOnSurface by animateColorAsState(targetScheme.onSurface, spec, label = "m3_on_surface")
    val animOnSurfaceVariant by animateColorAsState(targetScheme.onSurfaceVariant, spec, label = "m3_on_surface_v")
    val animOutlineVariant by animateColorAsState(targetScheme.outlineVariant, spec, label = "m3_outline_v")

    val colorScheme = remember(
        targetScheme,
        animPrimary, animOnPrimary, animPrimaryContainer, animOnPrimaryContainer,
        animSecondary, animSecondaryContainer, animOnSecondaryContainer,
        animTertiary, animTertiaryContainer, animOnTertiaryContainer,
        animBackground, animSurface, animSurfLowest, animSurfLow, animSurf,
        animSurfHigh, animSurfHighest, animOnSurface, animOnSurfaceVariant, animOutlineVariant
    ) {
        targetScheme.copy(
            primary = animPrimary,
            onPrimary = animOnPrimary,
            primaryContainer = animPrimaryContainer,
            onPrimaryContainer = animOnPrimaryContainer,
            secondary = animSecondary,
            secondaryContainer = animSecondaryContainer,
            onSecondaryContainer = animOnSecondaryContainer,
            tertiary = animTertiary,
            tertiaryContainer = animTertiaryContainer,
            onTertiaryContainer = animOnTertiaryContainer,
            background = animBackground,
            onBackground = animOnSurface,
            surface = animSurface,
            onSurface = animOnSurface,
            surfaceVariant = animSurfHigh,
            onSurfaceVariant = animOnSurfaceVariant,
            surfaceTint = animPrimary,
            surfaceContainerLowest = animSurfLowest,
            surfaceContainerLow = animSurfLow,
            surfaceContainer = animSurf,
            surfaceContainerHigh = animSurfHigh,
            surfaceContainerHighest = animSurfHighest,
            outlineVariant = animOutlineVariant
        )
    }

    val calcColors = remember(colorTheme, colorScheme, isDark, isAmoled) {
        buildCalculatorColors(
            theme = colorTheme,
            colorScheme = colorScheme,
            isDark = isDark,
            isAmoled = isAmoled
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
            shapes = ZxShapes,
            content = content
        )
    }
}
