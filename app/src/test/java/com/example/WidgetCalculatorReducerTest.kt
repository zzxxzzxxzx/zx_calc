package com.example

import com.example.calculator.widget.WidgetCalcState
import com.example.calculator.widget.WidgetCalculatorReducer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetCalculatorReducerTest {

    @Test
    fun testWidgetBasicArithmeticSequence() {
        var state = WidgetCalcState()
        listOf("1", "2", "+", "3", "×", "4").forEach { key ->
            state = WidgetCalculatorReducer.reduce(state, key)
        }
        assertEquals("12+3×4", state.expression)
        assertEquals("24", state.result)
        assertFalse(state.justEvaluated)

        state = WidgetCalculatorReducer.reduce(state, "=")
        assertEquals("24", state.result)
        assertTrue(state.justEvaluated)
        assertFalse(state.isError)

        // Chaining operator after '=' continues from result
        state = WidgetCalculatorReducer.reduce(state, "÷")
        state = WidgetCalculatorReducer.reduce(state, "2")
        state = WidgetCalculatorReducer.reduce(state, "=")
        assertEquals("12", state.result)
    }

    @Test
    fun testWidgetClearBackspaceDecimalAndDivideByZero() {
        var state = WidgetCalcState()
        listOf("5", "÷", "0", "=").forEach { key ->
            state = WidgetCalculatorReducer.reduce(state, key)
        }
        assertTrue(state.isError)
        assertEquals("Cannot divide by zero", state.result)

        // Pressing digit after error resets expression
        state = WidgetCalculatorReducer.reduce(state, ".")
        assertEquals("0.", state.expression)
        assertFalse(state.isError)

        // Duplicate decimal ignored
        state = WidgetCalculatorReducer.reduce(state, ".")
        assertEquals("0.", state.expression)

        state = WidgetCalculatorReducer.reduce(state, "5")
        assertEquals("0.5", state.expression)

        state = WidgetCalculatorReducer.reduce(state, "⌫")
        assertEquals("0.", state.expression)

        state = WidgetCalculatorReducer.reduce(state, "C")
        assertEquals("", state.expression)
        assertEquals("", state.result)
    }
}
