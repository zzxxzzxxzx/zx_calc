package com.example

import com.example.calculator.engine.UnitConverterEngine
import com.example.calculator.model.ConversionCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UnitConverterEngineTest {

    @Test
    fun testLengthConversion() {
        val meter = ConversionCategory.LENGTH.units.first { it.id == "m" }
        val km = ConversionCategory.LENGTH.units.first { it.id == "km" }
        val cm = ConversionCategory.LENGTH.units.first { it.id == "cm" }

        val resKm = UnitConverterEngine.convert("1000", meter, km)
        assertEquals("1", resKm)

        val resCm = UnitConverterEngine.convert("2.5", meter, cm)
        assertEquals("250", resCm)
    }

    @Test
    fun testTemperatureConversion() {
        val c = ConversionCategory.TEMPERATURE.units.first { it.id == "c" }
        val f = ConversionCategory.TEMPERATURE.units.first { it.id == "f" }
        val k = ConversionCategory.TEMPERATURE.units.first { it.id == "k" }

        // 0 C = 32 F
        val resF = UnitConverterEngine.convert("0", c, f)
        assertEquals("32", resF)

        // 100 C = 212 F
        val resBoilF = UnitConverterEngine.convert("100", c, f)
        assertEquals("212", resBoilF)

        // -40 C = -40 F
        val resNeg40 = UnitConverterEngine.convert("-40", c, f)
        assertEquals("-40", resNeg40)

        // 0 C = 273.15 K
        val resK = UnitConverterEngine.convert("0", c, k)
        assertEquals("273.15", resK)
    }

    @Test
    fun testMassConversion() {
        val kg = ConversionCategory.MASS.units.first { it.id == "kg" }
        val g = ConversionCategory.MASS.units.first { it.id == "g" }

        val resG = UnitConverterEngine.convert("1.5", kg, g)
        assertEquals("1,500", resG)
    }

    @Test
    fun testFormulaString() {
        val m = ConversionCategory.LENGTH.units.first { it.id == "m" }
        val km = ConversionCategory.LENGTH.units.first { it.id == "km" }
        val formula = UnitConverterEngine.getConversionFormula(m, km)
        assertTrue(formula.contains("1 m = 0.001 km"))
    }

    @Test
    fun testThaiLandAreaConversion() {
        val rai = ConversionCategory.AREA.units.first { it.id == "rai" }
        val ngan = ConversionCategory.AREA.units.first { it.id == "ngan" }
        val sqwa = ConversionCategory.AREA.units.first { it.id == "sqwa" }

        assertEquals("4", UnitConverterEngine.convert("1", rai, ngan))
        assertEquals("400", UnitConverterEngine.convert("1", rai, sqwa))
    }
}
