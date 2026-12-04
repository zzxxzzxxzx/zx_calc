package com.example

import com.example.calculator.data.CurrencyRepository
import com.example.calculator.engine.UnitConverterEngine
import com.example.calculator.model.ConversionCategory
import com.example.calculator.model.UnitDefinition
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UnitConverterEngineTest {

    @Test
    fun testHappyPathLengthMassTimeDigitalAreaVolumeSpeed() {
        val m = ConversionCategory.LENGTH.units.first { it.id == "m" }
        val km = ConversionCategory.LENGTH.units.first { it.id == "km" }
        assertEquals("1.5", UnitConverterEngine.convert("1500", m, km))
        assertEquals("1,500", UnitConverterEngine.convert("1.5", km, m))

        val kg = ConversionCategory.MASS.units.first { it.id == "kg" }
        val g = ConversionCategory.MASS.units.first { it.id == "g" }
        assertEquals("2,500", UnitConverterEngine.convert("2.5", kg, g))

        val hr = ConversionCategory.TIME.units.first { it.id == "h" }
        val min = ConversionCategory.TIME.units.first { it.id == "min" }
        assertEquals("150", UnitConverterEngine.convert("2.5", hr, min))

        val gb = ConversionCategory.DIGITAL.units.first { it.id == "gb" }
        val mb = ConversionCategory.DIGITAL.units.first { it.id == "mb" }
        assertEquals("1,024", UnitConverterEngine.convert("1", gb, mb))

        val kmh = ConversionCategory.SPEED.units.first { it.id == "kmh" }
        val mps = ConversionCategory.SPEED.units.first { it.id == "mps" }
        assertEquals("10", UnitConverterEngine.convert("36", kmh, mps))
    }

    @Test
    fun testTemperatureWithNegativeAndZeroValues() {
        val c = ConversionCategory.TEMPERATURE.units.first { it.id == "c" }
        val f = ConversionCategory.TEMPERATURE.units.first { it.id == "f" }
        val k = ConversionCategory.TEMPERATURE.units.first { it.id == "k" }

        assertEquals("32", UnitConverterEngine.convert("0", c, f))
        assertEquals("-40", UnitConverterEngine.convert("-40", c, f))
        assertEquals("-40", UnitConverterEngine.convert("-40", f, c))
        assertEquals("273.15", UnitConverterEngine.convert("0", c, k))
        assertEquals("0", UnitConverterEngine.convert("-273.15", c, k))
    }

    @Test
    fun testIncompleteInvalidAndZeroInputs() {
        val m = ConversionCategory.LENGTH.units.first { it.id == "m" }
        val km = ConversionCategory.LENGTH.units.first { it.id == "km" }

        assertEquals("0", UnitConverterEngine.convert("", m, km))
        assertEquals("0", UnitConverterEngine.convert("   ", m, km))
        assertEquals("0", UnitConverterEngine.convert("-", m, km))
        assertEquals("0", UnitConverterEngine.convert(".", m, km))
        assertEquals("0", UnitConverterEngine.convert("abc", m, km))
        assertEquals("0", UnitConverterEngine.convert("0", m, km))
        assertEquals("1.5", UnitConverterEngine.convert("1,500", m, km))
    }

    @Test
    fun testLongDecimalsScientificNotationAndNegativeZero() {
        val m = ConversionCategory.LENGTH.units.first { it.id == "m" }
        val km = ConversionCategory.LENGTH.units.first { it.id == "km" }
        val cm = ConversionCategory.LENGTH.units.first { it.id == "cm" }
        val mm = ConversionCategory.LENGTH.units.first { it.id == "mm" }

        assertEquals("0", UnitConverterEngine.convert("-0", m, km))
        assertEquals("0.00001", UnitConverterEngine.convert("1", cm, km))
        assertEquals("1E-6", UnitConverterEngine.convert("1", mm, km))

        val huge = UnitConverterEngine.convert("1000000000", m, mm)
        assertTrue(huge.contains("E"))

        val tiny = UnitConverterEngine.convert("0.000001", m, km)
        assertTrue(tiny.contains("E"))

        val f = ConversionCategory.TEMPERATURE.units.first { it.id == "f" }
        val c = ConversionCategory.TEMPERATURE.units.first { it.id == "c" }
        assertEquals("37.777778", UnitConverterEngine.convert("100", f, c))
    }

    @Test
    fun testDivisionByZeroOrNanUnitReturnsError() {
        val badUnit = UnitDefinition("bad", "Bad", "?", { it }, { it / 0.0 })
        val m = ConversionCategory.LENGTH.units.first { it.id == "m" }
        assertEquals("Error", UnitConverterEngine.convert("10", m, badUnit))

        val nanUnit = UnitDefinition("nan", "NaN", "?", { Double.NaN }, { Double.NaN })
        assertEquals("Error", UnitConverterEngine.convert("10", nanUnit, m))
    }

    @Test
    fun testConversionFormula() {
        val km = ConversionCategory.LENGTH.units.first { it.id == "km" }
        val m = ConversionCategory.LENGTH.units.first { it.id == "m" }
        assertEquals("1 km = 1,000 m", UnitConverterEngine.getConversionFormula(km, m))
    }

    @Test
    fun testCurrencyConversionWithCachedRates() {
        CurrencyRepository.loadFromCache("""{"date":"2026-12-03","rates":{"THB":34.5,"EUR":0.92}}""")
        val thb = ConversionCategory.CURRENCY.units.first { it.id == "THB" }
        val eur = ConversionCategory.CURRENCY.units.first { it.id == "EUR" }
        assertEquals("92", UnitConverterEngine.convert("3450", thb, eur))
    }
}
