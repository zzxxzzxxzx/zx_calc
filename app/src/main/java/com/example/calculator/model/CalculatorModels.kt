package com.example.calculator.model

enum class AppScreen {
    MAIN,
    HISTORY,
    SETTINGS
}

enum class DarkModeOption(val displayName: String, val shortName: String) {
    SYSTEM("System default", "Auto"),
    LIGHT("Light mode", "Light"),
    DARK("Dark mode", "Dark"),
    AMOLED("AMOLED black", "AMOLED")
}

enum class AppColorTheme(
    val title: String,
    val primaryHex: Long,
    val secondaryHex: Long,
    val surfaceDarkHex: Long,
    val surfaceLightHex: Long
) {
    ELECTRIC_BLUE(
        title = "Electric Blue",
        primaryHex = 0xFF1E6BFF,
        secondaryHex = 0xFF4C8DFF,
        surfaceDarkHex = 0xFF141D26,
        surfaceLightHex = 0xFFE8F0FE
    ),
    CYBER_CYAN(
        title = "Cyan Wave",
        primaryHex = 0xFF00ACC1,
        secondaryHex = 0xFF26C6DA,
        surfaceDarkHex = 0xFF121D22,
        surfaceLightHex = 0xFFE0F7FA
    ),
    OCEAN_AZURE(
        title = "Indigo Blue",
        primaryHex = 0xFF3F51B5,
        secondaryHex = 0xFF5C6BC0,
        surfaceDarkHex = 0xFF141826,
        surfaceLightHex = 0xFFE8EAF6
    ),
    EMERALD_MINT(
        title = "Emerald",
        primaryHex = 0xFF0F9D58,
        secondaryHex = 0xFF34A853,
        surfaceDarkHex = 0xFF111C16,
        surfaceLightHex = 0xFFE6F4EA
    ),
    VIVID_VIOLET(
        title = "Violet",
        primaryHex = 0xFF7C4DFF,
        secondaryHex = 0xFF9575CD,
        surfaceDarkHex = 0xFF181424,
        surfaceLightHex = 0xFFEDE7F6
    ),
    SOLAR_AMBER(
        title = "Amber",
        primaryHex = 0xFFE68A00,
        secondaryHex = 0xFFF59E0B,
        surfaceDarkHex = 0xFF1E1912,
        surfaceLightHex = 0xFFFEF3C7
    ),
    SUNSET_CORAL(
        title = "Coral",
        primaryHex = 0xFFE65100,
        secondaryHex = 0xFFFF7043,
        surfaceDarkHex = 0xFF1F1613,
        surfaceLightHex = 0xFFFBE9E7
    ),
    CRIMSON_BLAZE(
        title = "Crimson",
        primaryHex = 0xFFE11D48,
        secondaryHex = 0xFFF43F5E,
        surfaceDarkHex = 0xFF1F1317,
        surfaceLightHex = 0xFFFFE4E6
    ),
    DYNAMIC_MATERIAL(
        title = "Dynamic M3",
        primaryHex = 0xFF1E6BFF,
        secondaryHex = 0xFF5E81AC,
        surfaceDarkHex = 0xFF141B24,
        surfaceLightHex = 0xFFEBF2FA
    )
}

enum class AngleMode {
    DEG,
    RAD
}

enum class NumberRadix(val label: String, val base: Int) {
    HEX("HEX", 16),
    DEC("DEC", 10),
    OCT("OCT", 8),
    BIN("BIN", 2)
}

enum class BitWidth(val bits: Int, val label: String) {
    BYTE(8, "8-bit"),
    WORD(16, "16-bit"),
    DWORD(32, "32-bit"),
    QWORD(64, "64-bit")
}

enum class EverydaySubMode(val label: String) {
    VAT("VAT 7%"),
    DISCOUNT("Discount"),
    SPLIT("Bill Split"),
    LOAN("Loan"),
    DATE("Date Diff")
}

data class HistoryItem(
    val id: String = java.util.UUID.randomUUID().toString(),
    val expression: String,
    val result: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isPinned: Boolean = false,
    val note: String = ""
)

data class ProgrammerState(
    val rawValue: Long = 0L,
    val inputText: String = "0",
    val radix: NumberRadix = NumberRadix.DEC,
    val bitWidth: BitWidth = BitWidth.QWORD,
    val pendingOperator: String? = null,
    val storedOperand: Long? = null,
    val resetOnNextDigit: Boolean = false
)

private fun todayIso(): String {
    return java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
}

data class EverydayState(
    val subMode: EverydaySubMode = EverydaySubMode.VAT,
    // VAT (no hardcoded sample values; empty by default)
    val vatAmount: String = "",
    val vatRate: String = "",
    val vatInclusive: Boolean = false,
    // Discount
    val discountPrice: String = "",
    val discountPercent: String = "",
    // Bill Split
    val splitTotal: String = "",
    val splitPeople: String = "",
    val splitTipPercent: String = "",
    // Loan / Installment
    val loanPrincipal: String = "",
    val loanAnnualRate: String = "",
    val loanMonths: String = "",
    // Date Diff (defaults dynamically to today)
    val startDateIso: String = todayIso(),
    val endDateIso: String = todayIso()
)

data class CalculatorUiState(
    val expression: String = "",
    val cursorPosition: Int = 0,
    val previewResult: String? = null,
    val evaluatedResult: String? = null,
    val isError: Boolean = false,
    val errorMessage: String? = null,
    val angleMode: AngleMode = AngleMode.DEG,
    val isScientificOpen: Boolean = false,
    val isInverseTrig: Boolean = false,
    val memoryValue: Double? = null,
    val history: List<HistoryItem> = emptyList(),
    val historyQuery: String = "",
    val darkMode: DarkModeOption = DarkModeOption.SYSTEM,
    val colorTheme: AppColorTheme = AppColorTheme.ELECTRIC_BLUE,
    val hapticEnabled: Boolean = true,
    val activeScreen: AppScreen = AppScreen.MAIN,
    val isHistoryOpen: Boolean = false,
    val isThemePickerOpen: Boolean = false,
    val infoMessage: String? = null,
    val appMode: AppMode = AppMode.CALCULATOR,
    val converterState: ConverterState = ConverterState(),
    val programmerState: ProgrammerState = ProgrammerState(),
    val everydayState: EverydayState = EverydayState()
)
