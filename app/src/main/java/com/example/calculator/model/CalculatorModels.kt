package com.example.calculator.model

enum class DarkModeOption(val displayName: String) {
    SYSTEM("Auto (System)"),
    LIGHT("Light"),
    DARK("Dark"),
    AMOLED("AMOLED Pitch Black")
}

enum class AppColorTheme(
    val title: String,
    val primaryHex: Long,
    val secondaryHex: Long,
    val surfaceDarkHex: Long,
    val surfaceLightHex: Long
) {
    CYBER_CYAN(
        title = "Cyber Cyan",
        primaryHex = 0xFF00E5FF,
        secondaryHex = 0xFF00B0FF,
        surfaceDarkHex = 0xFF0B1320,
        surfaceLightHex = 0xFFE0F7FA
    ),
    SUNSET_CORAL(
        title = "Sunset Coral",
        primaryHex = 0xFFFF6D00,
        secondaryHex = 0xFFFF3D00,
        surfaceDarkHex = 0xFF1C120C,
        surfaceLightHex = 0xFFFBE9E7
    ),
    EMERALD_MINT(
        title = "Emerald Mint",
        primaryHex = 0xFF00E676,
        secondaryHex = 0xFF00C853,
        surfaceDarkHex = 0xFF0A1810,
        surfaceLightHex = 0xFFE8F8F0
    ),
    VIVID_VIOLET(
        title = "Vivid Violet",
        primaryHex = 0xFFB388FF,
        secondaryHex = 0xFF7C4DFF,
        surfaceDarkHex = 0xFF140F22,
        surfaceLightHex = 0xFFEDE7F6
    ),
    SOLAR_AMBER(
        title = "Solar Amber",
        primaryHex = 0xFFFFD600,
        secondaryHex = 0xFFFFAB00,
        surfaceDarkHex = 0xFF1A170A,
        surfaceLightHex = 0xFFFFF8E1
    ),
    CRIMSON_BLAZE(
        title = "Crimson Blaze",
        primaryHex = 0xFFFF1744,
        secondaryHex = 0xFFF50057,
        surfaceDarkHex = 0xFF1A0D10,
        surfaceLightHex = 0xFFFFEBEE
    ),
    OCEAN_AZURE(
        title = "Ocean Azure",
        primaryHex = 0xFF2979FF,
        secondaryHex = 0xFF00B0FF,
        surfaceDarkHex = 0xFF0D1424,
        surfaceLightHex = 0xFFE3F2FD
    ),
    NORDIC_SLATE(
        title = "Nordic Slate",
        primaryHex = 0xFF88C0D0,
        secondaryHex = 0xFF81A1C1,
        surfaceDarkHex = 0xFF1E2430,
        surfaceLightHex = 0xFFECEFF4
    ),
    DYNAMIC_MATERIAL(
        title = "Dynamic M3",
        primaryHex = 0xFF6750A4,
        secondaryHex = 0xFF625B71,
        surfaceDarkHex = 0xFF141218,
        surfaceLightHex = 0xFFFDF7FF
    )
}

enum class AngleMode {
    DEG,
    RAD
}

data class HistoryItem(
    val id: String = java.util.UUID.randomUUID().toString(),
    val expression: String,
    val result: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class CalculatorUiState(
    val expression: String = "",
    val previewResult: String? = null,
    val evaluatedResult: String? = null,
    val isError: Boolean = false,
    val errorMessage: String? = null,
    val angleMode: AngleMode = AngleMode.DEG,
    val isScientificOpen: Boolean = false,
    val memoryValue: Double? = null,
    val history: List<HistoryItem> = emptyList(),
    val darkMode: DarkModeOption = DarkModeOption.SYSTEM,
    val colorTheme: AppColorTheme = AppColorTheme.CYBER_CYAN,
    val isHistoryOpen: Boolean = false,
    val isThemePickerOpen: Boolean = false,
    val infoMessage: String? = null,
    val appMode: AppMode = AppMode.CALCULATOR,
    val converterState: ConverterState = ConverterState()
)
