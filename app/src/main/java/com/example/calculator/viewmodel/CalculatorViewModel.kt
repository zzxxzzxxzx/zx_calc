package com.example.calculator.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.calculator.data.CalculatorPreferences
import com.example.calculator.data.CurrencyRateRepository
import com.example.calculator.engine.CalculatorEngine
import com.example.calculator.engine.EvalResult
import com.example.calculator.engine.ProgrammerEngine
import com.example.calculator.engine.UnitConverterEngine
import com.example.calculator.model.AngleMode
import com.example.calculator.model.AppColorTheme
import com.example.calculator.model.AppMode
import com.example.calculator.model.AppScreen
import com.example.calculator.model.BitWidth
import com.example.calculator.model.CalculatorUiState
import com.example.calculator.model.ConversionCategory
import com.example.calculator.model.DarkModeOption
import com.example.calculator.model.EverydaySubMode
import com.example.calculator.model.HistoryItem
import com.example.calculator.model.NumberRadix
import com.example.calculator.model.UnitDefinition
import com.example.calculator.system.ZxCalcWidgetProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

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
        viewModelScope.launch {
            val snap = preferences.loadInitialSnapshot()
            _uiState.update { current ->
                val updatedRates = snap.currencyRates ?: current.converterState.currencyRates
                current.copy(
                    darkMode = snap.darkMode,
                    colorTheme = snap.colorTheme,
                    angleMode = snap.angleMode,
                    hapticEnabled = snap.hapticEnabled,
                    memoryValue = snap.memoryValue,
                    history = if (snap.history.isNotEmpty()) snap.history else current.history,
                    converterState = current.converterState.copy(
                        currencyRates = updatedRates,
                        currencyLastUpdated = snap.currencyUpdated ?: current.converterState.currencyLastUpdated
                    )
                )
            }
        }
    }

    // --- Cursor-Aware Editing Helpers ---

    fun setCursorPosition(pos: Int) {
        _uiState.update { current ->
            current.copy(cursorPosition = pos.coerceIn(0, current.expression.length))
        }
    }

    private fun insertAtCursor(expr: String, cursor: Int, text: String): Pair<String, Int> {
        val safeCursor = cursor.coerceIn(0, expr.length)
        val newExpr = expr.substring(0, safeCursor) + text + expr.substring(safeCursor)
        return newExpr to (safeCursor + text.length)
    }

    fun pasteExpression(raw: String) {
        val sanitized = raw
            .replace(",", "")
            .replace("*", "×")
            .replace("/", "÷")
            .replace("−", "-")
            .filter { it.isDigit() || it in ".+-×÷^()%πe√!sincostalg " }
            .replace(" ", "")
            .trim()
        if (sanitized.isEmpty()) return
        justCalculated = false
        _uiState.update { current ->
            val (newExpr, newCursor) = insertAtCursor(current.expression, current.cursorPosition, sanitized)
            val preview = CalculatorEngine.evaluatePreview(newExpr, current.angleMode)
            current.copy(
                expression = newExpr,
                cursorPosition = newCursor,
                previewResult = preview,
                evaluatedResult = null,
                isError = false,
                errorMessage = null,
                infoMessage = "Pasted"
            )
        }
    }

    fun onDigit(digit: String) {
        _uiState.update { current ->
            val (newExpr, newCursor) = if (justCalculated) {
                justCalculated = false
                digit to digit.length
            } else {
                val cursor = current.cursorPosition.coerceIn(0, current.expression.length)
                if (current.expression == "0" && digit != ".") {
                    digit to digit.length
                } else if (digit == ".") {
                    if (canAddDecimalAt(current.expression, cursor)) {
                        insertAtCursor(current.expression, cursor, digit)
                    } else {
                        current.expression to cursor
                    }
                } else {
                    insertAtCursor(current.expression, cursor, digit)
                }
            }

            val preview = CalculatorEngine.evaluatePreview(newExpr, current.angleMode)
            current.copy(
                expression = newExpr,
                cursorPosition = newCursor,
                previewResult = preview,
                isError = false,
                errorMessage = null
            )
        }
    }

    private fun canAddDecimalAt(expr: String, cursor: Int): Boolean {
        if (expr.isEmpty()) return true
        val safeCursor = cursor.coerceIn(0, expr.length)
        val opChars = charArrayOf('+', '-', '×', '÷', '*', '/', '(', ')', '^', '%')
        val start = expr.substring(0, safeCursor).lastIndexOfAny(opChars) + 1
        val endRel = expr.substring(safeCursor).indexOfAny(opChars)
        val end = if (endRel == -1) expr.length else safeCursor + endRel
        val currentNumber = expr.substring(start, end)
        return !currentNumber.contains(".")
    }

    fun onOperator(op: String) {
        _uiState.update { current ->
            val (baseExpr, baseCursor) = if (justCalculated && current.evaluatedResult != null) {
                justCalculated = false
                val res = current.evaluatedResult.replace(",", "")
                res to res.length
            } else {
                justCalculated = false
                current.expression to current.cursorPosition.coerceIn(0, current.expression.length)
            }

            if (baseExpr.isEmpty()) {
                if (op == "-") {
                    return@update current.copy(expression = "-", cursorPosition = 1, isError = false)
                }
                return@update current
            }

            val (newExpr, newCursor) = if (baseCursor > 0 && isOperator(baseExpr[baseCursor - 1])) {
                val replaced = baseExpr.substring(0, baseCursor - 1) + op + baseExpr.substring(baseCursor)
                replaced to baseCursor
            } else {
                insertAtCursor(baseExpr, baseCursor, op)
            }

            val preview = CalculatorEngine.evaluatePreview(newExpr, current.angleMode)
            current.copy(
                expression = newExpr,
                cursorPosition = newCursor,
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
            val (expr, cursor) = if (justCalculated) {
                justCalculated = false
                "" to 0
            } else {
                current.expression to current.cursorPosition.coerceIn(0, current.expression.length)
            }

            val before = expr.substring(0, cursor)
            val openCount = before.count { it == '(' }
            val closeCount = before.count { it == ')' }
            val prevChar = before.lastOrNull()

            val token = if (prevChar == null || isOperator(prevChar) || prevChar == '(') {
                "("
            } else if (openCount > closeCount && (prevChar.isDigit() || prevChar == ')' || prevChar == 'π' || prevChar == 'e')) {
                ")"
            } else {
                "×("
            }

            val (newExpr, newCursor) = insertAtCursor(expr, cursor, token)
            val preview = CalculatorEngine.evaluatePreview(newExpr, current.angleMode)
            current.copy(
                expression = newExpr,
                cursorPosition = newCursor,
                previewResult = preview,
                isError = false,
                errorMessage = null
            )
        }
    }

    fun onFunction(func: String) {
        _uiState.update { current ->
            val (expr, cursor) = if (justCalculated) {
                justCalculated = false
                "" to 0
            } else {
                current.expression to current.cursorPosition.coerceIn(0, current.expression.length)
            }

            val prevChar = if (cursor > 0) expr[cursor - 1] else null
            val needsMul = prevChar != null && (prevChar.isDigit() || prevChar == ')')

            val (newExpr, newCursor) = when (func) {
                "π" -> insertAtCursor(expr, cursor, if (needsMul) "×π" else "π")
                "e" -> insertAtCursor(expr, cursor, if (needsMul) "×e" else "e")
                "x²" -> insertAtCursor(expr, cursor, "^2")
                "xʸ", "^" -> insertAtCursor(expr, cursor, "^")
                "!" -> insertAtCursor(expr, cursor, "!")
                "%" -> if (prevChar != null && !isOperator(prevChar)) insertAtCursor(expr, cursor, "%") else expr to cursor
                "1/x" -> if (expr.isEmpty()) "1/(" to 3 else "1/($expr)" to expr.length + 4
                else -> {
                    val fnSymbol = if (func == "√") "√(" else "$func("
                    insertAtCursor(expr, cursor, if (needsMul) "×$fnSymbol" else fnSymbol)
                }
            }

            val preview = CalculatorEngine.evaluatePreview(newExpr, current.angleMode)
            current.copy(
                expression = newExpr,
                cursorPosition = newCursor,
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
                cursorPosition = toggled.length,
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
                preferences.saveWidgetLastCalculation(current.expression, eval.formatted)
                runCatching { ZxCalcWidgetProvider.refreshAllWidgets(getApplication()) }
                justCalculated = true

                _uiState.update {
                    it.copy(
                        evaluatedResult = eval.formatted,
                        previewResult = null,
                        cursorPosition = it.expression.length,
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
                cursorPosition = 0,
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
            val cursor = current.cursorPosition.coerceIn(0, current.expression.length)
            if (current.expression.isEmpty() || cursor == 0) return@update current

            val before = current.expression.substring(0, cursor)
            val after = current.expression.substring(cursor)
            val funcSuffixes = listOf("asin(", "acos(", "atan(", "sin(", "cos(", "tan(", "log(", "ln(", "√(", "(-")
            val matchedSuffix = funcSuffixes.firstOrNull { before.endsWith(it) }
            val newBefore = if (matchedSuffix != null) {
                before.dropLast(matchedSuffix.length)
            } else {
                before.dropLast(1)
            }
            val newExpr = newBefore + after
            val preview = CalculatorEngine.evaluatePreview(newExpr, current.angleMode)
            current.copy(
                expression = newExpr,
                cursorPosition = newBefore.length,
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

    // --- Memory ---

    fun onMemoryAdd() {
        val current = _uiState.value
        val valueToAdd = getCurrentValueOrEvaluate() ?: return
        val newMem = (current.memoryValue ?: 0.0) + valueToAdd
        preferences.setMemoryValue(newMem)
        _uiState.update {
            it.copy(memoryValue = newMem, infoMessage = "M+ (${CalculatorEngine.formatNumber(newMem)})")
        }
    }

    fun onMemorySubtract() {
        val current = _uiState.value
        val valueToSub = getCurrentValueOrEvaluate() ?: return
        val newMem = (current.memoryValue ?: 0.0) - valueToSub
        preferences.setMemoryValue(newMem)
        _uiState.update {
            it.copy(memoryValue = newMem, infoMessage = "M- (${CalculatorEngine.formatNumber(newMem)})")
        }
    }

    fun onMemoryRecall() {
        val mem = _uiState.value.memoryValue ?: return
        val formatted = CalculatorEngine.formatNumber(mem).replace(",", "")
        _uiState.update { current ->
            val (expr, newCursor) = if (justCalculated) {
                justCalculated = false
                formatted to formatted.length
            } else {
                val cursor = current.cursorPosition.coerceIn(0, current.expression.length)
                val prev = if (cursor > 0) current.expression[cursor - 1] else null
                val token = if (prev != null && (prev.isDigit() || prev == ')')) "×$formatted" else formatted
                insertAtCursor(current.expression, cursor, token)
            }
            val preview = CalculatorEngine.evaluatePreview(expr, current.angleMode)
            current.copy(
                expression = expr,
                cursorPosition = newCursor,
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

    // --- History (Search, Pin, Note, Single Delete) ---

    fun setHistoryQuery(query: String) {
        _uiState.update { it.copy(historyQuery = query) }
    }

    fun togglePinHistory(itemId: String) {
        _uiState.update { current ->
            val updated = current.history.map {
                if (it.id == itemId) it.copy(isPinned = !it.isPinned) else it
            }
            preferences.saveHistory(updated)
            current.copy(history = updated)
        }
    }

    fun updateHistoryNote(itemId: String, note: String) {
        _uiState.update { current ->
            val updated = current.history.map {
                if (it.id == itemId) it.copy(note = note.trim()) else it
            }
            preferences.saveHistory(updated)
            current.copy(history = updated, infoMessage = "Note saved")
        }
    }

    fun deleteHistoryItem(itemId: String) {
        _uiState.update { current ->
            val updated = current.history.filterNot { it.id == itemId }
            preferences.saveHistory(updated)
            current.copy(history = updated)
        }
    }

    fun onHistoryItemClick(item: HistoryItem, insertResult: Boolean) {
        val textToInsert = if (insertResult) item.result.replace(",", "") else item.expression
        _uiState.update { current ->
            val (newExpr, newCursor) = if (justCalculated || current.expression.isEmpty()) {
                justCalculated = false
                textToInsert to textToInsert.length
            } else {
                val cursor = current.cursorPosition.coerceIn(0, current.expression.length)
                val prev = if (cursor > 0) current.expression[cursor - 1] else null
                val token = if (prev == null || isOperator(prev) || prev == '(') textToInsert else "×$textToInsert"
                insertAtCursor(current.expression, cursor, token)
            }
            val preview = CalculatorEngine.evaluatePreview(newExpr, current.angleMode)
            current.copy(
                expression = newExpr,
                cursorPosition = newCursor,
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
            it.copy(history = emptyList(), historyQuery = "", infoMessage = "History cleared")
        }
    }

    // --- Settings & Navigation ---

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

    // --- App Mode & Unit Converter ---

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
            val converted = UnitConverterEngine.convert(
                current.converterState.inputValue,
                fromUnit,
                toUnit,
                category,
                current.converterState.currencyRates
            )
            current.copy(
                converterState = current.converterState.copy(
                    category = category,
                    fromUnit = fromUnit,
                    toUnit = toUnit,
                    convertedValue = converted
                )
            )
        }
        if (category == ConversionCategory.CURRENCY && _uiState.value.converterState.currencyLastUpdated == null) {
            refreshCurrencyRates()
        }
    }

    fun refreshCurrencyRates() {
        if (_uiState.value.converterState.isLoadingRates) return
        _uiState.update {
            it.copy(converterState = it.converterState.copy(isLoadingRates = true))
        }
        viewModelScope.launch {
            val result = CurrencyRateRepository.fetchLatestRates()
            result.onSuccess { payload ->
                preferences.saveCurrencyRates(payload.rates, payload.updatedLabel)
                _uiState.update { current ->
                    val cs = current.converterState
                    val converted = UnitConverterEngine.convert(
                        cs.inputValue,
                        cs.fromUnit,
                        cs.toUnit,
                        cs.category,
                        payload.rates
                    )
                    current.copy(
                        converterState = cs.copy(
                            currencyRates = payload.rates,
                            currencyLastUpdated = payload.updatedLabel,
                            convertedValue = converted,
                            isLoadingRates = false
                        ),
                        infoMessage = "Currency rates updated"
                    )
                }
            }.onFailure {
                _uiState.update { current ->
                    current.copy(
                        converterState = current.converterState.copy(isLoadingRates = false),
                        infoMessage = "Offline: using cached rates"
                    )
                }
            }
        }
    }

    fun selectFromUnit(unit: UnitDefinition) {
        _uiState.update { current ->
            val cs = current.converterState
            val converted = UnitConverterEngine.convert(cs.inputValue, unit, cs.toUnit, cs.category, cs.currencyRates)
            current.copy(converterState = cs.copy(fromUnit = unit, convertedValue = converted))
        }
    }

    fun selectToUnit(unit: UnitDefinition) {
        _uiState.update { current ->
            val cs = current.converterState
            val converted = UnitConverterEngine.convert(cs.inputValue, cs.fromUnit, unit, cs.category, cs.currencyRates)
            current.copy(converterState = cs.copy(toUnit = unit, convertedValue = converted))
        }
    }

    fun swapConversionUnits() {
        _uiState.update { current ->
            val cs = current.converterState
            val converted = UnitConverterEngine.convert(cs.inputValue, cs.toUnit, cs.fromUnit, cs.category, cs.currencyRates)
            current.copy(
                converterState = cs.copy(
                    fromUnit = cs.toUnit,
                    toUnit = cs.fromUnit,
                    convertedValue = converted
                )
            )
        }
    }

    fun onConverterDigit(digit: String) {
        _uiState.update { current ->
            val cs = current.converterState
            val newVal = when {
                cs.inputValue == "0" && digit != "." -> digit
                digit == "." && cs.inputValue.contains(".") -> cs.inputValue
                cs.inputValue.length >= 15 -> cs.inputValue
                else -> cs.inputValue + digit
            }
            val converted = UnitConverterEngine.convert(newVal, cs.fromUnit, cs.toUnit, cs.category, cs.currencyRates)
            current.copy(converterState = cs.copy(inputValue = newVal, convertedValue = converted))
        }
    }

    fun onConverterBackspace() {
        _uiState.update { current ->
            val cs = current.converterState
            val newVal = if (cs.inputValue.length <= 1 || (cs.inputValue.length == 2 && cs.inputValue.startsWith("-"))) {
                "0"
            } else {
                cs.inputValue.dropLast(1)
            }
            val converted = UnitConverterEngine.convert(newVal, cs.fromUnit, cs.toUnit, cs.category, cs.currencyRates)
            current.copy(converterState = cs.copy(inputValue = newVal, convertedValue = converted))
        }
    }

    fun onConverterClear() {
        _uiState.update { current ->
            current.copy(
                converterState = current.converterState.copy(inputValue = "0", convertedValue = "0")
            )
        }
    }

    fun onConverterToggleSign() {
        _uiState.update { current ->
            val cs = current.converterState
            val newVal = when {
                cs.inputValue == "0" -> "-"
                cs.inputValue.startsWith("-") -> cs.inputValue.drop(1)
                else -> "-${cs.inputValue}"
            }
            val converted = UnitConverterEngine.convert(newVal, cs.fromUnit, cs.toUnit, cs.category, cs.currencyRates)
            current.copy(converterState = cs.copy(inputValue = newVal, convertedValue = converted))
        }
    }

    fun sendConverterResultToCalculator() {
        val converted = _uiState.value.converterState.convertedValue.replace(",", "")
        _uiState.update { current ->
            current.copy(
                expression = converted,
                cursorPosition = converted.length,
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
                val cs = current.converterState
                val converted = UnitConverterEngine.convert(calcValue, cs.fromUnit, cs.toUnit, cs.category, cs.currencyRates)
                current.copy(
                    converterState = cs.copy(inputValue = calcValue, convertedValue = converted),
                    infoMessage = "Loaded from calculator"
                )
            }
        }
    }

    // --- Programmer Mode Actions ---

    fun setProgrammerRadix(radix: NumberRadix) {
        _uiState.update { current ->
            val ps = current.programmerState
            val formatted = ProgrammerEngine.formatRaw(ps.rawValue, radix, ps.bitWidth)
            current.copy(
                programmerState = ps.copy(
                    radix = radix,
                    inputText = formatted,
                    resetOnNextDigit = false
                )
            )
        }
    }

    fun setProgrammerBitWidth(bitWidth: BitWidth) {
        _uiState.update { current ->
            val ps = current.programmerState
            val masked = ProgrammerEngine.maskValue(ps.rawValue, bitWidth)
            val formatted = ProgrammerEngine.formatRaw(masked, ps.radix, bitWidth)
            current.copy(
                programmerState = ps.copy(
                    bitWidth = bitWidth,
                    rawValue = masked,
                    inputText = formatted
                )
            )
        }
    }

    fun onProgrammerDigit(digit: String) {
        _uiState.update { current ->
            val ps = current.programmerState
            val nextText = if (ps.resetOnNextDigit || ps.inputText == "0") {
                digit
            } else if (ps.inputText.length >= 24) {
                ps.inputText
            } else {
                ps.inputText + digit
            }
            val parsed = ProgrammerEngine.parseInput(nextText, ps.radix, ps.bitWidth)
            current.copy(
                programmerState = ps.copy(
                    inputText = nextText,
                    rawValue = parsed,
                    resetOnNextDigit = false
                )
            )
        }
    }

    fun onProgrammerOperator(op: String) {
        _uiState.update { current ->
            val ps = current.programmerState
            val result = if (ps.pendingOperator != null && ps.storedOperand != null && !ps.resetOnNextDigit) {
                ProgrammerEngine.applyBinaryOp(ps.storedOperand, ps.rawValue, ps.pendingOperator, ps.bitWidth)
            } else {
                ps.rawValue
            }
            current.copy(
                programmerState = ps.copy(
                    rawValue = result,
                    inputText = ProgrammerEngine.formatRaw(result, ps.radix, ps.bitWidth),
                    storedOperand = result,
                    pendingOperator = op,
                    resetOnNextDigit = true
                )
            )
        }
    }

    fun onProgrammerNot() {
        _uiState.update { current ->
            val ps = current.programmerState
            val inverted = ProgrammerEngine.applyNot(ps.rawValue, ps.bitWidth)
            current.copy(
                programmerState = ps.copy(
                    rawValue = inverted,
                    inputText = ProgrammerEngine.formatRaw(inverted, ps.radix, ps.bitWidth),
                    resetOnNextDigit = true
                )
            )
        }
    }

    fun onProgrammerEquals() {
        _uiState.update { current ->
            val ps = current.programmerState
            val op = ps.pendingOperator ?: return@update current
            val lhs = ps.storedOperand ?: return@update current
            val res = ProgrammerEngine.applyBinaryOp(lhs, ps.rawValue, op, ps.bitWidth)
            current.copy(
                programmerState = ps.copy(
                    rawValue = res,
                    inputText = ProgrammerEngine.formatRaw(res, ps.radix, ps.bitWidth),
                    pendingOperator = null,
                    storedOperand = null,
                    resetOnNextDigit = true
                )
            )
        }
    }

    fun onProgrammerBackspace() {
        _uiState.update { current ->
            val ps = current.programmerState
            val nextText = if (ps.inputText.length <= 1) "0" else ps.inputText.dropLast(1)
            val parsed = ProgrammerEngine.parseInput(nextText, ps.radix, ps.bitWidth)
            current.copy(programmerState = ps.copy(inputText = nextText, rawValue = parsed))
        }
    }

    fun onProgrammerClear() {
        _uiState.update { current ->
            current.copy(
                programmerState = current.programmerState.copy(
                    rawValue = 0L,
                    inputText = "0",
                    pendingOperator = null,
                    storedOperand = null,
                    resetOnNextDigit = false
                )
            )
        }
    }

    // --- Everyday Tools Actions ---

    fun setEverydaySubMode(subMode: EverydaySubMode) {
        _uiState.update { it.copy(everydayState = it.everydayState.copy(subMode = subMode)) }
    }

    fun updateEverydayState(transform: (com.example.calculator.model.EverydayState) -> com.example.calculator.model.EverydayState) {
        _uiState.update { it.copy(everydayState = transform(it.everydayState)) }
    }
}
