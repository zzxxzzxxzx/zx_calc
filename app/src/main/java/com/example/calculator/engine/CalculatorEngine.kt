package com.example.calculator.engine

import com.example.calculator.model.AngleMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import java.util.Stack
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

sealed class EvalResult {
    data class Success(val value: Double, val formatted: String) : EvalResult()
    data class Error(val message: String) : EvalResult()
}

object CalculatorEngine {

    private val decimalSymbols = DecimalFormatSymbols(Locale.US).apply {
        groupingSeparator = ','
        decimalSeparator = '.'
    }
    private val formatter = DecimalFormat("#,##0.##########", decimalSymbols)
    private val scientificFormatter = DecimalFormat("0.######E0", decimalSymbols)

    fun formatNumber(value: Double): String {
        if (value.isNaN()) return "Error"
        if (value.isInfinite()) return if (value > 0) "Infinity" else "-Infinity"

        // Handle negative zero
        val normalized = if (value == -0.0) 0.0 else value

        val absVal = kotlin.math.abs(normalized)
        return if (absVal != 0.0 && (absVal >= 1e12 || absVal < 1e-6)) {
            scientificFormatter.format(normalized)
        } else {
            formatter.format(normalized)
        }
    }

    /**
     * Evaluates a mathematical expression string.
     */
    fun evaluate(rawExpression: String, angleMode: AngleMode): EvalResult {
        val trimmed = rawExpression.trim()
        if (trimmed.isEmpty()) {
            return EvalResult.Error("Empty expression")
        }

        try {
            val tokens = tokenize(trimmed)
            if (tokens.isEmpty()) return EvalResult.Error("Invalid expression")

            val rpn = toRpn(tokens)
            val result = evaluateRpn(rpn, angleMode)

            if (result.isNaN()) {
                return EvalResult.Error("Math Error")
            }
            if (result.isInfinite()) {
                return EvalResult.Error("Cannot divide by zero")
            }

            return EvalResult.Success(result, formatNumber(result))
        } catch (e: ArithmeticException) {
            return EvalResult.Error(e.message ?: "Arithmetic error")
        } catch (e: Exception) {
            return EvalResult.Error("Invalid format")
        }
    }

    /**
     * Attempts to evaluate expression in real-time for live preview.
     * Returns null if incomplete or invalid.
     */
    fun evaluatePreview(expression: String, angleMode: AngleMode): String? {
        val clean = expression.trim()
        if (clean.isEmpty()) return null

        // If the expression ends with an operator, try closing parens or evaluating trimmed
        var safeExpr = clean
        while (safeExpr.isNotEmpty() && isTrailingOperator(safeExpr.last())) {
            safeExpr = safeExpr.dropLast(1).trim()
        }
        if (safeExpr.isEmpty()) return null

        // Balance open parentheses for preview
        val openCount = safeExpr.count { it == '(' }
        val closeCount = safeExpr.count { it == ')' }
        if (openCount > closeCount) {
            safeExpr += ")".repeat(openCount - closeCount)
        }

        return when (val res = evaluate(safeExpr, angleMode)) {
            is EvalResult.Success -> res.formatted
            is EvalResult.Error -> null
        }
    }

    private fun isTrailingOperator(c: Char): Boolean {
        return c == '+' || c == '-' || c == '×' || c == '*' || c == '÷' || c == '/' || c == '^' || c == '('
    }

    private sealed class Token {
        data class Number(val value: Double) : Token()
        data class Operator(val op: Char, val precedence: Int, val isRightAssociative: Boolean = false) : Token()
        data class Function(val name: String) : Token()
        data class Percent(val isPercent: Boolean = true) : Token()
        object LeftParen : Token()
        object RightParen : Token()
    }

    private fun tokenize(expr: String): List<Token> {
        val tokens = mutableListOf<Token>()
        var i = 0
        val n = expr.length

        // Normalized operators
        val normalized = expr
            .replace("×", "*")
            .replace("÷", "/")
            .replace("π", "PI")
            .replace("√", "sqrt")

        val chars = normalized.toCharArray()
        var prevToken: Token? = null

        while (i < chars.size) {
            val c = chars[i]

            when {
                c.isWhitespace() -> {
                    i++
                }
                c.isDigit() || c == '.' -> {
                    val sb = StringBuilder()
                    while (i < chars.size && (chars[i].isDigit() || chars[i] == '.')) {
                        sb.append(chars[i])
                        i++
                    }
                    if (i < chars.size && chars[i] == 'E') {
                        var expIdx = i + 1
                        if (expIdx < chars.size && (chars[expIdx] == '+' || chars[expIdx] == '-')) {
                            expIdx++
                        }
                        if (expIdx < chars.size && chars[expIdx].isDigit()) {
                            sb.append(chars[i])
                            i++
                            if (i < chars.size && (chars[i] == '+' || chars[i] == '-')) {
                               sb.append(chars[i])
                               i++
                            }
                            while (i < chars.size && chars[i].isDigit()) { sb.append(chars[i]); i++ }
                            } }
                    val num = sb.toString().toDoubleOrNull() ?: throw IllegalArgumentException("Invalid number")
                    val tok = Token.Number(num)
                    tokens.add(tok)
                    prevToken = tok
                }
                c == '(' -> {
                    // Implicit multiplication if preceded by number or right paren: e.g. 2(3) -> 2*(3)
                    if (prevToken is Token.Number || prevToken is Token.RightParen) {
                        tokens.add(Token.Operator('*', 2))
                    }
                    val tok = Token.LeftParen
                    tokens.add(tok)
                    prevToken = tok
                    i++
                }
                c == ')' -> {
                    val tok = Token.RightParen
                    tokens.add(tok)
                    prevToken = tok
                    i++
                }
                c == '%' -> {
                    val tok = Token.Percent()
                    tokens.add(tok)
                    prevToken = tok
                    i++
                }
                c == '+' || c == '-' || c == '*' || c == '/' || c == '^' -> {
                    // Check for unary minus: at start or after left paren or operator
                    if (c == '-' && (prevToken == null || prevToken is Token.LeftParen || prevToken is Token.Operator)) {
                        // Unary negation: treat as 0 - ... or unary operator with high precedence
                        // tokens.add(Token.Number(0.0))
                        val tok = Token.Operator('~', 3, isRightAssociative = true)
                        // val tok = Token.Operator('-', 1)
                        tokens.add(tok)
                        prevToken = tok
                    } else if (c == '+' && (prevToken == null || prevToken is Token.LeftParen || prevToken is Token.Operator)) { /* Unary plus: no-op */ } else {
                        val precedence = when (c) {
                            '+', '-' -> 1
                            '*', '/' -> 2
                            '^' -> 3
                            else -> 1
                        }
                        val isRightAssoc = (c == '^')
                        val tok = Token.Operator(c, precedence, isRightAssoc)
                        tokens.add(tok)
                        prevToken = tok
                    }
                    i++
                }
                c.isLetter() -> {
                    val sb = StringBuilder()
                    while (i < chars.size && chars[i].isLetter()) {
                        sb.append(chars[i])
                        i++
                    }
                    val word = sb.toString()
                    when (word) {
                        "PI" -> {
                            // Implicit multiplication if preceded by number: e.g. 2PI
                            if (prevToken is Token.Number || prevToken is Token.RightParen) {
                                tokens.add(Token.Operator('*', 2))
                            }
                            val tok = Token.Number(Math.PI)
                            tokens.add(tok)
                            prevToken = tok
                        }
                        "e" -> {
                            if (prevToken is Token.Number || prevToken is Token.RightParen) {
                                tokens.add(Token.Operator('*', 2))
                            }
                            val tok = Token.Number(Math.E)
                            tokens.add(tok)
                            prevToken = tok
                        }
                        else -> {
                            if (prevToken is Token.Number || prevToken is Token.RightParen) {
                                tokens.add(Token.Operator('*', 2))
                            }
                            val tok = Token.Function(word)
                            tokens.add(tok)
                            prevToken = tok
                        }
                    }
                }
                c == '!' -> {
                    // Factorial as function or postfix
                    val tok = Token.Function("fact")
                    tokens.add(tok)
                    prevToken = tok
                    i++
                }
                else -> {
                    i++
                }
            }
        }
        return tokens
    }

    private fun toRpn(tokens: List<Token>): List<Token> {
        val output = mutableListOf<Token>()
        val stack = Stack<Token>()

        for (token in tokens) {
            when (token) {
                is Token.Number -> output.add(token)
                is Token.Function -> stack.push(token)
                is Token.Percent -> {
                    // Treat percent as unary postfix operator
                    output.add(token)
                }
                is Token.Operator -> {
                    while (!stack.isEmpty()) {
                        val top = stack.peek()
                        if (top is Token.Operator) {
                            val cond = if (token.isRightAssociative) {
                                token.precedence < top.precedence
                            } else {
                                token.precedence <= top.precedence
                            }
                            if (cond) {
                                output.add(stack.pop())
                            } else {
                                break
                            }
                        } else if (top is Token.Function) {
                            output.add(stack.pop())
                        } else {
                            break
                        }
                    }
                    stack.push(token)
                }
                is Token.LeftParen -> stack.push(token)
                is Token.RightParen -> {
                    var foundLeft = false
                    while (!stack.isEmpty()) {
                        val top = stack.pop()
                        if (top is Token.LeftParen) {
                            foundLeft = true
                            break
                        } else {
                            output.add(top)
                        }
                    }
                    if (!foundLeft) {
                        throw IllegalArgumentException("Mismatched parentheses")
                    }
                    if (!stack.isEmpty() && stack.peek() is Token.Function) {
                        output.add(stack.pop())
                    }
                }
            }
        }

        while (!stack.isEmpty()) {
            val top = stack.pop()
            if (top is Token.LeftParen || top is Token.RightParen) {
                throw IllegalArgumentException("Mismatched parentheses")
            }
            output.add(top)
        }

        return output
    }

    private fun evaluateRpn(rpn: List<Token>, angleMode: AngleMode): Double {
        val stack = Stack<Double>()

        for (token in rpn) {
            when (token) {
                is Token.Number -> stack.push(token.value)
                is Token.Percent -> {
                    if (stack.isEmpty()) throw IllegalArgumentException("Invalid percent")
                    val a = stack.pop()
                    stack.push(a / 100.0)
                }
                is Token.Operator -> {
                if (token.op == '~') { if (stack.isEmpty()) throw IllegalArgumentException("Missing operand"); stack.push(-stack.pop()) } else {
                    if (stack.size < 2) throw IllegalArgumentException("Missing operands")
                    val b = stack.pop()
                    val a = stack.pop()
                    val res = when (token.op) {
                        '+' -> a + b
                        '-' -> a - b
                        '*' -> a * b
                        '/' -> {
                            if (b == 0.0) throw ArithmeticException("Cannot divide by zero")
                            a / b
                        }
                        '^' -> a.pow(b)
                        else -> throw IllegalArgumentException("Unknown operator: ${token.op}")
                    }
                    stack.push(res) }
                }
                is Token.Function -> {
                    if (stack.isEmpty()) throw IllegalArgumentException("Missing argument for ${token.name}")
                    val a = stack.pop()
                    val res = when (token.name.lowercase()) {
                        "sin" -> {
                            val rad = if (angleMode == AngleMode.DEG) Math.toRadians(a) else a
                            val s = sin(rad)
                            if (kotlin.math.abs(s) < 1e-15) 0.0 else s
                        }
                        "cos" -> {
                            val rad = if (angleMode == AngleMode.DEG) Math.toRadians(a) else a
                            val c = cos(rad)
                            if (kotlin.math.abs(c) < 1e-15) 0.0 else c
                        }
                        "tan" -> {
                            val rad = if (angleMode == AngleMode.DEG) Math.toRadians(a) else a
                            val cosVal = cos(rad)
                            if (kotlin.math.abs(cosVal) < 1e-15) throw ArithmeticException("Math Error")
                            val t = tan(rad)
                            if (kotlin.math.abs(t) < 1e-15) 0.0 else t
                        }
                        "asin" -> {
                            if (a < -1.0 || a > 1.0) throw ArithmeticException("Domain error")
                            val rad = asin(a)
                            if (angleMode == AngleMode.DEG) Math.toDegrees(rad) else rad
                        }
                        "acos" -> {
                            if (a < -1.0 || a > 1.0) throw ArithmeticException("Domain error")
                            val rad = acos(a)
                            if (angleMode == AngleMode.DEG) Math.toDegrees(rad) else rad
                        }
                        "atan" -> {
                            val rad = atan(a)
                            if (angleMode == AngleMode.DEG) Math.toDegrees(rad) else rad
                        }
                        "ln" -> {
                            if (a <= 0.0) throw ArithmeticException("Domain error")
                            ln(a)
                        }
                        "log" -> {
                            if (a <= 0.0) throw ArithmeticException("Domain error")
                            log10(a)
                        }
                        "sqrt" -> {
                            if (a < 0.0) throw ArithmeticException("Domain error")
                            sqrt(a)
                        }
                        "cbrt" -> Math.cbrt(a)
                        "abs" -> kotlin.math.abs(a)
                        "fact" -> factorial(a)
                        else -> throw IllegalArgumentException("Unknown function ${token.name}")
                    }
                    stack.push(res)
                }
                else -> {}
            }
        }

        if (stack.size != 1) {
            throw IllegalArgumentException("Invalid expression syntax")
        }
        return stack.pop()
    }

    private fun factorial(n: Double): Double {
        if (n < 0 || n != kotlin.math.floor(n) || n > 170) {
            throw ArithmeticException("Factorial out of range")
        }
        val intN = n.roundToLong()
        var result = 1.0
        for (i in 2..intN) {
            result *= i
        }
        return result
    }

    /**
     * Toggles the sign of the current active number in the expression.
     */
    fun toggleSign(expr: String): String {
        if (expr.isEmpty()) return "-("

        // If ends with a closed paren or number, find the last number token
        val lastOpIndex = expr.lastIndexOfAny(charArrayOf('+', '-', '×', '÷', '*', '/'))
        if (lastOpIndex == -1) {
            return if (expr.startsWith("-")) expr.drop(1) else "-$expr"
        }

        // If the last operator is '-' preceded by '(' e.g. "(-5"
        if (lastOpIndex > 0 && expr[lastOpIndex] == '-' && expr[lastOpIndex - 1] == '(') {
            return expr.substring(0, lastOpIndex - 1) + expr.substring(lastOpIndex + 1)
        }

        val prefix = expr.substring(0, lastOpIndex + 1)
        val numPart = expr.substring(lastOpIndex + 1)
        return if (numPart.isNotEmpty()) {
            "$prefix(-$numPart"
        } else {
            expr
        }
    }
}
