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

    @Test
    fun testUnaryMinusPrecedence() {
        val divNeg = CalculatorEngine.evaluate("6÷-3", AngleMode.DEG)
        assertTrue(divNeg is EvalResult.Success)
        assertEquals("-2", (divNeg as EvalResult.Success).formatted)

        val mulNeg = CalculatorEngine.evaluate("5×-3", AngleMode.DEG)
        assertTrue(mulNeg is EvalResult.Success)
        assertEquals("-15", (mulNeg as EvalResult.Success).formatted)

        val powNeg = CalculatorEngine.evaluate("2^-3", AngleMode.DEG)
        assertTrue(powNeg is EvalResult.Success)
        assertEquals("0.125", (powNeg as EvalResult.Success).formatted)

        val negPow = CalculatorEngine.evaluate("-2^2", AngleMode.DEG)
        assertTrue(negPow is EvalResult.Success)
        assertEquals("-4", (negPow as EvalResult.Success).formatted)

        val parenNegPow = CalculatorEngine.evaluate("(-2)^2", AngleMode.DEG)
        assertTrue(parenNegPow is EvalResult.Success)
        assertEquals("4", (parenNegPow as EvalResult.Success).formatted)

        val negTrig = CalculatorEngine.evaluate("-sin(90)", AngleMode.DEG)
        assertTrue(negTrig is EvalResult.Success)
        assertEquals("-1", (negTrig as EvalResult.Success).formatted)
    }

    @Test
    fun testScientificNotationInput() {
        val sciNeg = CalculatorEngine.evaluate("1.5E-2×2", AngleMode.DEG)
        assertTrue(sciNeg is EvalResult.Success)
        assertEquals("0.03", (sciNeg as EvalResult.Success).formatted)

        val sciPos = CalculatorEngine.evaluate("1E3+500", AngleMode.DEG)
        assertTrue(sciPos is EvalResult.Success)
        assertEquals("1,500", (sciPos as EvalResult.Success).formatted)
    }

    @Test
    fun testBigDecimalExactPrecision() {
        val res = CalculatorEngine.evaluate("0.1+0.2", AngleMode.DEG)
        assertTrue(res is EvalResult.Success)
        assertEquals("0.3", (res as EvalResult.Success).formatted)

        val resSub = CalculatorEngine.evaluate("1.0-0.9", AngleMode.DEG)
        assertTrue(resSub is EvalResult.Success)
        assertEquals("0.1", (resSub as EvalResult.Success).formatted)
    }
}
