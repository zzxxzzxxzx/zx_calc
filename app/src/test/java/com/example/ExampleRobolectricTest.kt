package com.example

import com.example.calculator.model.AngleMode
import com.example.calculator.model.AppColorTheme
import com.example.calculator.model.AppMode
import com.example.calculator.model.AppScreen
import com.example.calculator.model.CalculatorUiState
import com.example.calculator.model.DarkModeOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleCalculatorStateTest {

    @Test
    fun testDefaultStateValues() {
        val state = CalculatorUiState()
        assertEquals("", state.expression)
        assertEquals(null, state.previewResult)
        assertEquals(null, state.evaluatedResult)
        assertFalse(state.isError)
        assertEquals(AngleMode.DEG, state.angleMode)
        assertEquals(DarkModeOption.SYSTEM, state.darkMode)
        assertEquals(AppColorTheme.ELECTRIC_BLUE, state.colorTheme)
        assertEquals(AppScreen.MAIN, state.activeScreen)
        assertEquals(AppMode.CALCULATOR, state.appMode)
        assertTrue(state.hapticEnabled)
    }

    @Test
    fun testColorThemesCount() {
        assertEquals(9, AppColorTheme.values().size)
    }
}
