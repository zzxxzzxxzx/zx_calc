package com.example.calculator.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.calculator.data.CalculatorPreferences
import com.example.calculator.engine.CalculatorEngine
import com.example.calculator.engine.EvalResult
import com.example.calculator.engine.UnitConverterEngine
import com.example.calculator.model.AngleMode
import com.example.calculator.model.AppColorTheme
import com.example.calculator.model.AppMode
import com.example.calculator.model.AppScreen
import com.example.calculator.model.CalculatorUiState
import com.example.calculator.model.ConversionCategory
import com.example.calculator.model.DarkModeOption
import com.example.calculator.model.HistoryItem
import com.example.calculator.model.UnitDefinition
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class CalculatorViewModel(application: Application) : AndroidViewModel(application) {

    private val preferences = CalculatorPreferences(application)

    private val _uiState = MutableStateFlow(
        CalculatorUiState(
            darkMode = preferences.getDarkMode(),
            colorTheme = preferences.getColorTheme(),
            angleMode = preferences.getAngleMode(),
            hapticEnabled = preferences.getHapticEnabled(),
            memoryValue = preferences.getMemoryValue(),
            history = preferences.getHistory()
        )
    )
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    private var justCalculated = false

    fun onDigit(digit: String) {
        _uiState.update { current ->
            val newExpr = if (justCalculated) {
                justCalculated = false
                digit
            } else {
                if (current.expression == "0" && digit != ".") {
                    digit
                } else if (digit == ".") {
                    if (canAddDecimal(current.expression)) current.expression + digit else current.expression
                } else {
                    current.expression + digit
                }
            }

            val preview = CalculatorEngine.evaluatePreview(newExpr, current.angleMode)
            current.copy(
                expression = newExpr,
                previewResult = preview,
                isError = false,
                errorMessage = null
            )
        }
    }

    private fun canAddDecimal(expr: String): Boolean {
        if (expr.isEmpty()) return true
        val lastOpIndex = expr.lastIndexOfAny(charArrayOf('+', '-', '×', '÷', '*', '/', '(', '^', '%'))
        val currentNumber = if (lastOpIndex == -1) expr else expr.substring(lastOpIndex + 1)
        return !currentNumber.contains(".")
    }

    fun onOperator(op: String) {
        _uiState.update { current ->
            val expr = current.expression
            val baseExpr = if (justCalculated && current.evaluatedResult != null) {
                justCalculated = false
                // Remove commas from evaluated result to continue calculation
                current.evaluatedResult.replace(",", "")
            } else {
                justCalculated = false
                expr
            }

            if (baseExpr.isEmpty()) {
                if (op == "-") {
                    return@update current.copy(expression = "-", isError = false)
                }
                return@update current
            }

            val lastChar = baseExpr.last()
            val newExpr = if (isOperator(lastChar)) {
                // Replace trailing operator with the new one
                baseExpr.dropLast(1) + op
            } else {
                baseExpr + op
            }

            val preview = CalculatorEngine.evaluatePreview(newExpr, current.angleMode)
            current.copy(
                expression = newExpr,
                previewResult = preview,
                isError = false,
                errorMessage = null
            )
        }
    }

    private fun isOperator(c: Char): Boolean {
        return c == '+' || c == '-' || c == '×' || c == '÷' || c == '*' || c == '/' || c == '^'
    }

    fun onParenthesis() {
        _uiState.update { current ->
            val expr = if (justCalculated) {
                justCalculated = false
                ""
            } else current.expression

            val openCount = expr.count { it == '(' }
            val closeCount = expr.count { it == ')' }

            val newExpr = if (expr.isEmpty() || isOperator(expr.last()) || expr.last() == '(') {
                "$expr("
            } else if (openCount > closeCount && (expr.last().isDigit() || expr.last() == ')' || expr.last() == 'π' || expr.last() == 'e')) {
                "$expr)"
            } else {
                "$expr×("
            }

            val preview = CalculatorEngine.evaluatePreview(newExpr, current.angleMode)
            current.copy(
                expression = newExpr,
                previewResult = preview,
                isError = false,
                errorMessage = null
            )
        }
    }

    fun onFunction(func: String) {
        _uiState.update { current ->
            val expr = if (justCalculated) {
                justCalculated = false
                ""
            } else current.expression

            val newExpr = when (func) {
                "π" -> if (expr.isNotEmpty() && (expr.last().isDigit() || expr.last() == ')')) "$expr×π" else "${expr}π"
                "e" -> if (expr.isNotEmpty() && (expr.last().isDigit() || expr.last() == ')')) "$expr×e" else "${expr}e"
                "x²" -> "$expr^2"
                "xʸ", "^" -> "$expr^"
                "!" -> "$expr!"
                "%" -> if (expr.isNotEmpty() && !isOperator(expr.last())) "$expr%" else expr
                "1/x" -> if (expr.isEmpty()) "1/(" else "1/($expr)"
                else -> {
                    // e.g. sin, cos, tan, ln, log, √
                    val fnSymbol = if (func == "√") "√(" else "$func("
                    if (expr.isNotEmpty() && (expr.last().isDigit() || expr.last() == ')')) {
                        "$expr×$fnSymbol"
                    } else {
                        "$expr$fnSymbol"
                    }
                }
            }

            val preview = CalculatorEngine.evaluatePreview(newExpr, current.angleMode)
            current.copy(
                expression = newExpr,
                previewResult = preview,
                isError = false,
                errorMessage = null
            )
        }
    }

    fun onToggleSign() {
        _uiState.update { current ->
            if (current.expression.isEmpty()) return@update current
            val toggled = CalculatorEngine.toggleSign(current.expression)
            val preview = CalculatorEngine.evaluatePreview(toggled, current.angleMode)
            current.copy(
                expression = toggled,
                previewResult = preview,
                isError = false,
                errorMessage = null
            )
        }
    }

    fun onEquals() {
        val current = _uiState.value
        if (current.expression.isEmpty()) return

        when (val eval = CalculatorEngine.evaluate(current.expression, current.angleMode)) {
            is EvalResult.Success -> {
                val newHistoryItem = HistoryItem(
                    expression = current.expression,
                    result = eval.formatted
                )
                val updatedHistory = listOf(newHistoryItem) + current.history
                preferences.saveHistory(updatedHistory)
                justCalculated = true

                _uiState.update {
                    it.copy(
                        evaluatedResult = eval.formatted,
                        previewResult = null,
                        isError = false,
                        errorMessage = null,
                        history = updatedHistory
                    )
                }
            }
            is EvalResult.Error -> {
                _uiState.update {
                    it.copy(
                        isError = true,
                        errorMessage = eval.message
                    )
                }
            }
        }
    }

    fun onClear() {
        justCalculated = false
        _uiState.update {
            it.copy(
                expression = "",
                previewResult = null,
                evaluatedResult = null,
                isError = false,
                errorMessage = null
            )
        }
    }

    fun onBackspace() {
        justCalculated = false
        _uiState.update { current ->
            if (current.expression.isEmpty()) return@update current

            // Check if trailing is a function token like "sin(", "cos(", "tan(", "ln(", "log(", "√("
            var expr = current.expression
            val funcSuffixes = listOf("asin(", "acos(", "atan(", "sin(", "cos(", "tan(", "log(", "ln(", "√(", "(-")
            var matched = false
            for (suffix in funcSuffixes) {
                if (expr.endsWith(suffix)) {
                    expr = expr.dropLast(suffix.length)
                    matched = true
                    break
                }
            }
            if (!matched) {
                expr = expr.dropLast(1)
            }

            val preview = CalculatorEngine.evaluatePreview(expr, current.angleMode)
            current.copy(
                expression = expr,
                previewResult = preview,
                evaluatedResult = null,
                isError = false,
                errorMessage = null
            )
        }
    }

    fun onToggleAngleMode() {
        val next = if (_uiState.value.angleMode == AngleMode.DEG) AngleMode.RAD else AngleMode.DEG
        setAngleMode(next)
    }

    fun setAngleMode(mode: AngleMode) {
        preferences.setAngleMode(mode)
        _uiState.update { current ->
            val preview = CalculatorEngine.evaluatePreview(current.expression, mode)
            current.copy(
                angleMode = mode,
                previewResult = preview
            )
        }
    }

    fun onToggleInverseTrig() {
        _uiState.update { it.copy(isInverseTrig = !it.isInverseTrig) }
    }

    fun onToggleScientific() {
        _uiState.update { current ->
            val nextMode = if (current.appMode == AppMode.SCIENTIFIC) AppMode.CALCULATOR else AppMode.SCIENTIFIC
            current.copy(
                isScientificOpen = nextMode == AppMode.SCIENTIFIC,
                appMode = nextMode
            )
        }
    }

    fun onMemoryAdd() {
        val current = _uiState.value
        val valueToAdd = getCurrentValueOrEvaluate() ?: return
        val currentMem = current.memoryValue ?: 0.0
        val newMem = currentMem + valueToAdd
        preferences.setMemoryValue(newMem)
        _uiState.update {
            it.copy(memoryValue = newMem, infoMessage = "M+ (${CalculatorEngine.formatNumber(newMem)})")
        }
    }

    fun onMemorySubtract() {
        val current = _uiState.value
        val valueToSub = getCurrentValueOrEvaluate() ?: return
        val currentMem = current.memoryValue ?: 0.0
        val newMem = currentMem - valueToSub
        preferences.setMemoryValue(newMem)
        _uiState.update {
            it.copy(memoryValue = newMem, infoMessage = "M- (${CalculatorEngine.formatNumber(newMem)})")
        }
    }

    fun onMemoryRecall() {
        val mem = _uiState.value.memoryValue ?: return
        val formatted = CalculatorEngine.formatNumber(mem).replace(",", "")
        _uiState.update { current ->
            val expr = if (justCalculated) {
                justCalculated = false
                formatted
            } else if (current.expression.isNotEmpty() && (current.expression.last().isDigit() || current.expression.last() == ')')) {
                "${current.expression}×$formatted"
            } else {
                "${current.expression}$formatted"
            }
            val preview = CalculatorEngine.evaluatePreview(expr, current.angleMode)
            current.copy(
                expression = expr,
                previewResult = preview,
                infoMessage = "MR: $formatted"
            )
        }
    }

    fun onMemoryClear() {
        preferences.setMemoryValue(null)
        _uiState.update {
            it.copy(memoryValue = null, infoMessage = "Memory Cleared")
        }
    }

    private fun getCurrentValueOrEvaluate(): Double? {
        val current = _uiState.value
        if (current.evaluatedResult != null) {
            return current.evaluatedResult.replace(",", "").toDoubleOrNull()
        }
        if (current.expression.isNotEmpty()) {
            when (val eval = CalculatorEngine.evaluate(current.expression, current.angleMode)) {
                is EvalResult.Success -> return eval.value
                else -> {}
            }
        }
        return null
    }

    fun onHistoryItemClick(item: HistoryItem, insertResult: Boolean) {
        val textToInsert = if (insertResult) item.result.replace(",", "") else item.expression
        _uiState.update { current ->
            val newExpr = if (justCalculated || current.expression.isEmpty()) {
                justCalculated = false
                textToInsert
            } else if (isOperator(current.expression.last()) || current.expression.last() == '(') {
                "${current.expression}$textToInsert"
            } else {
                "${current.expression}×$textToInsert"
            }
            val preview = CalculatorEngine.evaluatePreview(newExpr, current.angleMode)
            current.copy(
                expression = newExpr,
                previewResult = preview,
                activeScreen = AppScreen.MAIN,
                isHistoryOpen = false,
                infoMessage = "Inserted from history"
            )
        }
    }

    fun onClearHistory() {
        preferences.clearHistory()
        _uiState.update {
            it.copy(history = emptyList(), infoMessage = "History cleared")
        }
    }

    fun setDarkMode(option: DarkModeOption) {
        preferences.setDarkMode(option)
        _uiState.update { it.copy(darkMode = option) }
    }

    fun setColorTheme(theme: AppColorTheme) {
        preferences.setColorTheme(theme)
        _uiState.update { it.copy(colorTheme = theme) }
    }

    fun setHapticEnabled(enabled: Boolean) {
        preferences.setHapticEnabled(enabled)
        _uiState.update { it.copy(hapticEnabled = enabled) }
    }

    fun navigateTo(screen: AppScreen) {
        _uiState.update {
            it.copy(
                activeScreen = screen,
                isHistoryOpen = screen == AppScreen.HISTORY,
                isThemePickerOpen = screen == AppScreen.SETTINGS
            )
        }
    }

    fun setHistoryOpen(open: Boolean) {
        navigateTo(if (open) AppScreen.HISTORY else AppScreen.MAIN)
    }

    fun setThemePickerOpen(open: Boolean) {
        navigateTo(if (open) AppScreen.SETTINGS else AppScreen.MAIN)
    }

    fun clearInfoMessage() {
        _uiState.update { it.copy(infoMessage = null) }
    }

    // --- Unit Converter Actions ---

    fun setAppMode(mode: AppMode) {
        _uiState.update {
            it.copy(
                appMode = mode,
                isScientificOpen = mode == AppMode.SCIENTIFIC
            )
        }
    }

    fun selectConversionCategory(category: ConversionCategory) {
        _uiState.update { current ->
            val fromUnit = category.units[0]
            val toUnit = if (category.units.size > 1) category.units[1] else category.units[0]
            val converted = UnitConverterEngine.convert(current.converterState.inputValue, fromUnit, toUnit)
            current.copy(
                converterState = current.converterState.copy(
                    category = category,
                    fromUnit = fromUnit,
                    toUnit = toUnit,
                    convertedValue = converted
                )
            )
        }
    }

    fun selectFromUnit(unit: UnitDefinition) {
        _uiState.update { current ->
            val converted = UnitConverterEngine.convert(current.converterState.inputValue, unit, current.converterState.toUnit)
            current.copy(
                converterState = current.converterState.copy(
                    fromUnit = unit,
                    convertedValue = converted
                )
            )
        }
    }

    fun selectToUnit(unit: UnitDefinition) {
        _uiState.update { current ->
            val converted = UnitConverterEngine.convert(current.converterState.inputValue, current.converterState.fromUnit, unit)
            current.copy(
                converterState = current.converterState.copy(
                    toUnit = unit,
                    convertedValue = converted
                )
            )
        }
    }

    fun swapConversionUnits() {
        _uiState.update { current ->
            val oldFrom = current.converterState.fromUnit
            val oldTo = current.converterState.toUnit
            val converted = UnitConverterEngine.convert(current.converterState.inputValue, oldTo, oldFrom)
            current.copy(
                converterState = current.converterState.copy(
                    fromUnit = oldTo,
                    toUnit = oldFrom,
                    convertedValue = converted
                )
            )
        }
    }

    fun onConverterDigit(digit: String) {
        _uiState.update { current ->
            val currentVal = current.converterState.inputValue
            val newVal = when {
                currentVal == "0" && digit != "." -> digit
                digit == "." && currentVal.contains(".") -> currentVal
                currentVal.length >= 15 -> currentVal
                else -> currentVal + digit
            }
            val converted = UnitConverterEngine.convert(newVal, current.converterState.fromUnit, current.converterState.toUnit)
            current.copy(
                converterState = current.converterState.copy(
                    inputValue = newVal,
                    convertedValue = converted
                )
            )
        }
    }

    fun onConverterBackspace() {
        _uiState.update { current ->
            val currentVal = current.converterState.inputValue
            val newVal = if (currentVal.length <= 1 || (currentVal.length == 2 && currentVal.startsWith("-"))) {
                "0"
            } else {
                currentVal.dropLast(1)
            }
            val converted = UnitConverterEngine.convert(newVal, current.converterState.fromUnit, current.converterState.toUnit)
            current.copy(
                converterState = current.converterState.copy(
                    inputValue = newVal,
                    convertedValue = converted
                )
            )
        }
    }

    fun onConverterClear() {
        _uiState.update { current ->
            current.copy(
                converterState = current.converterState.copy(
                    inputValue = "0",
                    convertedValue = "0"
                )
            )
        }
    }

    fun onConverterToggleSign() {
        _uiState.update { current ->
            val currentVal = current.converterState.inputValue
            val newVal = if (currentVal == "0") {
                "-"
            } else if (currentVal.startsWith("-")) {
                currentVal.drop(1)
            } else {
                "-$currentVal"
            }
            val converted = UnitConverterEngine.convert(newVal, current.converterState.fromUnit, current.converterState.toUnit)
            current.copy(
                converterState = current.converterState.copy(
                    inputValue = newVal,
                    convertedValue = converted
                )
            )
        }
    }

    fun sendConverterResultToCalculator() {
        val converted = _uiState.value.converterState.convertedValue.replace(",", "")
        _uiState.update { current ->
            current.copy(
                expression = converted,
                previewResult = null,
                evaluatedResult = null,
                appMode = AppMode.CALCULATOR,
                infoMessage = "Sent to calculator"
            )
        }
    }

    fun useCalculatorValueInConverter() {
        val calcValue = _uiState.value.evaluatedResult?.replace(",", "")
            ?: _uiState.value.expression.replace(",", "")
        if (calcValue.toDoubleOrNull() != null) {
            _uiState.update { current ->
                val converted = UnitConverterEngine.convert(
                    calcValue,
                    current.converterState.fromUnit,
                    current.converterState.toUnit
                )
                current.copy(
                    converterState = current.converterState.copy(
                        inputValue = calcValue,
                        convertedValue = converted
                    ),
                    infoMessage = "Loaded from calculator"
                )
            }
        }
    }
}
