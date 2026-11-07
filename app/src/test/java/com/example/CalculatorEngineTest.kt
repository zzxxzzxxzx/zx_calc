package com.example

import com.example.calculator.engine.CalculatorEngine
import com.example.calculator.engine.EvalResult
import com.example.calculator.model.AngleMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorEngineTest {

    @Test
    fun testBasicArithmetic() {
        val resAdd = CalculatorEngine.evaluate("2+2", AngleMode.DEG)
        assertTrue(resAdd is EvalResult.Success)
        assertEquals("4", (resAdd as EvalResult.Success).formatted)

        val resSub = CalculatorEngine.evaluate("10-3", AngleMode.DEG)
        assertTrue(resSub is EvalResult.Success)
        assertEquals("7", (resSub as EvalResult.Success).formatted)

        val resMul = CalculatorEngine.evaluate("6×7", AngleMode.DEG)
        assertTrue(resMul is EvalResult.Success)
        assertEquals("42", (resMul as EvalResult.Success).formatted)

        val resDiv = CalculatorEngine.evaluate("15÷3", AngleMode.DEG)
        assertTrue(resDiv is EvalResult.Success)
        assertEquals("5", (resDiv as EvalResult.Success).formatted)
    }

    @Test
    fun testPrecedenceAndParentheses() {
        val res = CalculatorEngine.evaluate("2+3×4", AngleMode.DEG)
        assertTrue(res is EvalResult.Success)
        assertEquals("14", (res as EvalResult.Success).formatted)

        val resParen = CalculatorEngine.evaluate("(2+3)×4", AngleMode.DEG)
        assertTrue(resParen is EvalResult.Success)
        assertEquals("20", (resParen as EvalResult.Success).formatted)
    }

    @Test
    fun testScientificFunctions() {
        val resSin = CalculatorEngine.evaluate("sin(90)", AngleMode.DEG)
        assertTrue(resSin is EvalResult.Success)
        assertEquals("1", (resSin as EvalResult.Success).formatted)

        val resCos = CalculatorEngine.evaluate("cos(0)", AngleMode.DEG)
        assertTrue(resCos is EvalResult.Success)
        assertEquals("1", (resCos as EvalResult.Success).formatted)

        val resSqrt = CalculatorEngine.evaluate("√(16)", AngleMode.DEG)
        assertTrue(resSqrt is EvalResult.Success)
        assertEquals("4", (resSqrt as EvalResult.Success).formatted)

        val resPower = CalculatorEngine.evaluate("2^3", AngleMode.DEG)
        assertTrue(resPower is EvalResult.Success)
        assertEquals("8", (resPower as EvalResult.Success).formatted)

        val resFact = CalculatorEngine.evaluate("5!", AngleMode.DEG)
        assertTrue(resFact is EvalResult.Success)
        assertEquals("120", (resFact as EvalResult.Success).formatted)
    }

    @Test
    fun testDivisionByZero() {
        val res = CalculatorEngine.evaluate("10÷0", AngleMode.DEG)
        assertTrue(res is EvalResult.Error)
        assertEquals("Cannot divide by zero", (res as EvalResult.Error).message)
    }

    @Test
    fun testRealtimePreview() {
        val preview = CalculatorEngine.evaluatePreview("25×4+", AngleMode.DEG)
        assertEquals("100", preview)
    }
}
