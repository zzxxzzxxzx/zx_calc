package com.example.calculator.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.calculator.data.CalculatorPreferences
import com.example.calculator.data.CurrencyRepository
import com.example.calculator.data.HistoryHelper
import com.example.calculator.engine.BitwiseOp
import com.example.calculator.engine.CalculatorEngine
import com.example.calculator.engine.EvalResult
import com.example.calculator.engine.NumberBase
import com.example.calculator.engine.ProgrammerEngine
import com.example.calculator.engine.UnitConverterEngine
import com.example.calculator.model.PracticalToolTab
import kotlinx.coroutines.Dispatchers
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
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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

    init {
        val status = CurrencyRepository.loadFromCache(preferences.getCurrencyCacheJson())
        _uiState.update {
            it.copy(converterState = it.converterState.copy(currencyStatus = status))
        }
    }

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

        val openCount = current.expression.count { it == '(' }
        val closeCount = current.expression.count { it == ')' }
        val balancedExpr = if (openCount > closeCount) {
            current.expression + ")".repeat(openCount - closeCount)
        } else {
            current.expression
        }

        when (val eval = CalculatorEngine.evaluate(balancedExpr, current.angleMode)) {
            is EvalResult.Success -> {
                val newHistoryItem = HistoryItem(
                    expression = balancedExpr,
                    result = eval.formatted
                )
                val updatedHistory = HistoryHelper.normalizeHistory(listOf(newHistoryItem) + current.history)
                preferences.saveHistory(updatedHistory)
                justCalculated = true

                _uiState.update {
                    it.copy(
                        expression = balancedExpr,
                        evaluatedResult = eval.formatted,
                        lastAnswer = eval.formatted.replace(",", ""),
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


    fun onInsertAns() {
        val ans = _uiState.value.lastAnswer ?: return
        _uiState.update { current ->
            val expr = if (justCalculated) {
                justCalculated = false
                ans
            } else if (current.expression.isNotEmpty() && (current.expression.last().isDigit() || current.expression.last() == ')' || current.expression.last() == 'π' || current.expression.last() == 'e')) {
                "${current.expression}×$ans"
            } else {
                "${current.expression}$ans"
            }
            val preview = CalculatorEngine.evaluatePreview(expr, current.angleMode)
            current.copy(
                expression = expr,
                previewResult = preview,
                isError = false,
                errorMessage = null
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

    fun onHistoryItemClick(item: HistoryItem, insertResult: Boolean, replaceExpression: Boolean = false) {
        val textToInsert = if (insertResult) item.result.replace(",", "") else item.expression
        _uiState.update { current ->
            val newExpr = if (replaceExpression || justCalculated || current.expression.isEmpty()) {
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
                evaluatedResult = if (replaceExpression) null else current.evaluatedResult,
                activeScreen = AppScreen.MAIN,
                isHistoryOpen = false,
                infoMessage = if (replaceExpression) "Replaced from history" else "Inserted from history"
            )
        }
    }

    fun togglePinHistoryItem(id: String) {
        _uiState.update { current ->
            var nowPinned = false
            val updated = current.history.map { item ->
                if (item.id == id) {
                    nowPinned = !item.isPinned
                    item.copy(isPinned = nowPinned)
                } else {
                    item
                }
            }
            val normalized = HistoryHelper.normalizeHistory(updated)
            preferences.saveHistory(normalized)
            current.copy(
                history = normalized,
                infoMessage = if (nowPinned) "Pinned to top" else "Unpinned"
            )
        }
    }

    fun updateHistoryNote(id: String, note: String) {
        val cleanNote = note.trim().take(120)
        _uiState.update { current ->
            val updated = current.history.map { item ->
                if (item.id == id) item.copy(note = cleanNote) else item
            }
            val normalized = HistoryHelper.normalizeHistory(updated)
            preferences.saveHistory(normalized)
            current.copy(
                history = normalized,
                infoMessage = if (cleanNote.isEmpty()) "Note removed" else "Note saved"
            )
        }
    }

    fun onClearUnpinnedHistory() {
        _uiState.update { current ->
            val keptPinned = HistoryHelper.normalizeHistory(current.history.filter { it.isPinned })
            if (keptPinned.isEmpty()) {
                preferences.clearHistory()
            } else {
                preferences.saveHistory(keptPinned)
            }
            current.copy(
                history = keptPinned,
                infoMessage = if (keptPinned.isEmpty()) "History cleared" else "Cleared unpinned history"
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
        if (category == ConversionCategory.CURRENCY) {
            refreshCurrencyRates()
        }
    }

    fun refreshCurrencyRates() {
        if (_uiState.value.converterState.isRefreshingRates) return
        _uiState.update {
            it.copy(converterState = it.converterState.copy(isRefreshingRates = true))
        }
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                CurrencyRepository.fetchLiveRates()
            }
            if (result.success) {
                preferences.saveCurrencyCacheJson(CurrencyRepository.exportCacheJson())
            }
            _uiState.update { current ->
                val conv = current.converterState
                val converted = UnitConverterEngine.convert(conv.inputValue, conv.fromUnit, conv.toUnit)
                current.copy(
                    converterState = conv.copy(
                        convertedValue = converted,
                        currencyStatus = result.statusLabel,
                        isRefreshingRates = false
                    )
                )
            }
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

    // --- Programmer Mode Actions ---

    fun selectProgrammerBase(base: NumberBase) {
        _uiState.update { current ->
            val prog = current.programmerState
            val formatted = ProgrammerEngine.formatRaw(prog.currentValue, base)
            current.copy(
                programmerState = prog.copy(
                    activeBase = base,
                    inputText = formatted,
                    errorMessage = null
                )
            )
        }
    }

    fun onProgrammerDigit(digit: String) {
        if (digit.isEmpty()) return
        val ch = digit[0]
        _uiState.update { current ->
            val prog = current.programmerState
            if (!ProgrammerEngine.isValidDigitForBase(ch, prog.activeBase)) return@update current

            val newInput = if (prog.resetOnNextDigit || prog.inputText == "0") {
                ch.uppercaseChar().toString()
            } else {
                prog.inputText + ch.uppercaseChar()
            }
            val parsed = ProgrammerEngine.parse(newInput, prog.activeBase) ?: return@update current
            current.copy(
                programmerState = prog.copy(
                    inputText = newInput,
                    currentValue = parsed,
                    resetOnNextDigit = false,
                    errorMessage = null
                )
            )
        }
    }

    fun onProgrammerBackspace() {
        _uiState.update { current ->
            val prog = current.programmerState
            if (prog.resetOnNextDigit) {
                return@update current.copy(
                    programmerState = prog.copy(
                        inputText = "0",
                        currentValue = 0L,
                        resetOnNextDigit = false,
                        errorMessage = null
                    )
                )
            }
            val newInput = if (prog.inputText.length <= 1 || (prog.inputText.length == 2 && prog.inputText.startsWith("-"))) {
                "0"
            } else {
                prog.inputText.dropLast(1)
            }
            val parsed = ProgrammerEngine.parse(newInput, prog.activeBase) ?: 0L
            current.copy(
                programmerState = prog.copy(
                    inputText = newInput,
                    currentValue = parsed,
                    errorMessage = null
                )
            )
        }
    }

    fun onProgrammerClear() {
        _uiState.update {
            it.copy(
                programmerState = it.programmerState.copy(
                    inputText = "0",
                    currentValue = 0L,
                    pendingOperand = null,
                    pendingOp = null,
                    resetOnNextDigit = false,
                    errorMessage = null
                )
            )
        }
    }

    fun onProgrammerNot() {
        _uiState.update { current ->
            val prog = current.programmerState
            val res = ProgrammerEngine.bitwiseNot(prog.currentValue)
            current.copy(
                programmerState = prog.copy(
                    currentValue = res,
                    inputText = ProgrammerEngine.formatRaw(res, prog.activeBase),
                    resetOnNextDigit = true,
                    errorMessage = null
                )
            )
        }
    }

    fun onProgrammerToggleSign() {
        _uiState.update { current ->
            val prog = current.programmerState
            val res = -prog.currentValue
            current.copy(
                programmerState = prog.copy(
                    currentValue = res,
                    inputText = ProgrammerEngine.formatRaw(res, prog.activeBase),
                    errorMessage = null
                )
            )
        }
    }

    fun onProgrammerOperator(op: BitwiseOp) {
        _uiState.update { current ->
            val prog = current.programmerState
            val baseVal = if (prog.pendingOperand != null && prog.pendingOp != null && !prog.resetOnNextDigit) {
                val computed = ProgrammerEngine.applyOp(prog.pendingOperand, prog.currentValue, prog.pendingOp)
                if (computed == null) {
                    return@update current.copy(
                        programmerState = prog.copy(errorMessage = "Cannot divide by zero")
                    )
                }
                computed
            } else {
                prog.currentValue
            }
            current.copy(
                programmerState = prog.copy(
                    currentValue = baseVal,
                    inputText = ProgrammerEngine.formatRaw(baseVal, prog.activeBase),
                    pendingOperand = baseVal,
                    pendingOp = op,
                    resetOnNextDigit = true,
                    errorMessage = null
                )
            )
        }
    }

    fun onProgrammerEquals() {
        _uiState.update { current ->
            val prog = current.programmerState
            val lhs = prog.pendingOperand ?: return@update current
            val op = prog.pendingOp ?: return@update current
            val res = ProgrammerEngine.applyOp(lhs, prog.currentValue, op)
                ?: return@update current.copy(
                    programmerState = prog.copy(errorMessage = "Cannot divide by zero")
                )
            current.copy(
                programmerState = prog.copy(
                    currentValue = res,
                    inputText = ProgrammerEngine.formatRaw(res, prog.activeBase),
                    pendingOperand = null,
                    pendingOp = null,
                    resetOnNextDigit = true,
                    errorMessage = null
                )
            )
        }
    }

    // --- Practical Tools Actions ---

    fun selectPracticalToolTab(tab: PracticalToolTab) {
        _uiState.update {
            it.copy(practicalToolsState = it.practicalToolsState.copy(activeTab = tab))
        }
    }

    fun setToolsPriceInput(value: String) {
        val cleaned = value.filter { it.isDigit() || it == '.' }.take(12)
        _uiState.update {
            it.copy(practicalToolsState = it.practicalToolsState.copy(priceInput = cleaned))
        }
    }

    fun setToolsDiscountPercent(percent: Double) {
        _uiState.update {
            it.copy(practicalToolsState = it.practicalToolsState.copy(discountPercent = percent.coerceIn(0.0, 100.0)))
        }
    }

    fun setToolsExtraDiscountPercent(percent: Double) {
        _uiState.update {
            it.copy(practicalToolsState = it.practicalToolsState.copy(extraDiscountPercent = percent.coerceIn(0.0, 100.0)))
        }
    }

    fun setToolsVatPercent(percent: Double) {
        _uiState.update {
            it.copy(practicalToolsState = it.practicalToolsState.copy(vatPercent = percent.coerceAtLeast(0.0)))
        }
    }

    fun setToolsVatInclusive(inclusive: Boolean) {
        _uiState.update {
            it.copy(practicalToolsState = it.practicalToolsState.copy(isVatInclusive = inclusive))
        }
    }

    fun setToolsBillInput(value: String) {
        val cleaned = value.filter { it.isDigit() || it == '.' }.take(12)
        _uiState.update {
            it.copy(practicalToolsState = it.practicalToolsState.copy(billInput = cleaned))
        }
    }

    fun setToolsTipPercent(percent: Double) {
        _uiState.update {
            it.copy(practicalToolsState = it.practicalToolsState.copy(tipPercent = percent.coerceAtLeast(0.0)))
        }
    }

    fun setToolsPeopleCount(count: Int) {
        _uiState.update {
            it.copy(practicalToolsState = it.practicalToolsState.copy(peopleCount = count.coerceIn(1, 99)))
        }
    }

    fun setToolsStartDate(millisUtc: Long) {
        val normalized = com.example.calculator.engine.PracticalToolsEngine.normalizeUtcDateMillis(millisUtc)
        _uiState.update {
            it.copy(practicalToolsState = it.practicalToolsState.copy(startDateMillisUtc = normalized))
        }
    }

    fun setToolsEndDate(millisUtc: Long) {
        val normalized = com.example.calculator.engine.PracticalToolsEngine.normalizeUtcDateMillis(millisUtc)
        _uiState.update {
            it.copy(practicalToolsState = it.practicalToolsState.copy(endDateMillisUtc = normalized))
        }
    }

    fun swapToolsDates() {
        _uiState.update { current ->
            val tools = current.practicalToolsState
            current.copy(
                practicalToolsState = tools.copy(
                    startDateMillisUtc = tools.endDateMillisUtc,
                    endDateMillisUtc = tools.startDateMillisUtc
                )
            )
        }
    }

    fun setToolsDateOffsetInput(value: String) {
        val filtered = buildString {
            value.forEachIndexed { index, ch ->
                if (ch == '-' && index == 0) append(ch)
                else if (ch.isDigit()) append(ch)
            }
        }.take(6)
        _uiState.update {
            it.copy(practicalToolsState = it.practicalToolsState.copy(dateOffsetDaysInput = filtered))
        }
    }

    fun sendToolsValueToCalculator(value: Double) {
        val formatted = CalculatorEngine.formatNumber(value).replace(",", "")
        justCalculated = false
        _uiState.update {
            it.copy(
                expression = formatted,
                previewResult = null,
                evaluatedResult = null,
                appMode = AppMode.CALCULATOR,
                infoMessage = "Sent to calculator"
            )
        }
    }
}
