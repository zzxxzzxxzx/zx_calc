package com.example

import com.example.calculator.data.CurrencyRepository
import com.example.calculator.engine.BitwiseOp
import com.example.calculator.engine.NumberBase
import com.example.calculator.engine.PracticalToolsEngine
import com.example.calculator.engine.ProgrammerEngine
import com.example.calculator.engine.UnitConverterEngine
import com.example.calculator.model.ConversionCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NewEnginesTest {

    @Test
    fun testProgrammerBaseConversions() {
        assertEquals(255L, ProgrammerEngine.parse("FF", NumberBase.HEX))
        assertEquals("FF", ProgrammerEngine.format(255L, NumberBase.HEX))
        assertEquals("377", ProgrammerEngine.format(255L, NumberBase.OCT))
        assertEquals("1111 1111", ProgrammerEngine.format(255L, NumberBase.BIN))
        assertTrue(ProgrammerEngine.isValidDigitForBase('A', NumberBase.HEX))
        assertFalse(ProgrammerEngine.isValidDigitForBase('A', NumberBase.DEC))
        assertFalse(ProgrammerEngine.isValidDigitForBase('2', NumberBase.BIN))
        assertFalse(ProgrammerEngine.isValidDigitForBase('8', NumberBase.OCT))
    }

    @Test
    fun testProgrammerBitwiseOps() {
        assertEquals(0b1000L, ProgrammerEngine.applyOp(0b1100L, 0b1010L, BitwiseOp.AND))
        assertEquals(0b1110L, ProgrammerEngine.applyOp(0b1100L, 0b1010L, BitwiseOp.OR))
        assertEquals(0b0110L, ProgrammerEngine.applyOp(0b1100L, 0b1010L, BitwiseOp.XOR))
        assertEquals(16L, ProgrammerEngine.applyOp(4L, 2L, BitwiseOp.SHL))
        assertEquals(4L, ProgrammerEngine.applyOp(16L, 2L, BitwiseOp.SHR))
        assertEquals(-1L, ProgrammerEngine.bitwiseNot(0L))
        assertNull(ProgrammerEngine.applyOp(10L, 0L, BitwiseOp.DIV))
    }

    @Test
    fun testPracticalToolsDiscountAndVat() {
        val addVat = PracticalToolsEngine.calculateDiscountAndTax(
            originalPrice = 1000.0,
            discountPercent = 10.0,
            vatPercent = 7.0,
            isVatInclusive = false
        )
        assertEquals(100.0, addVat.discountAmount, 0.001)
        assertEquals(900.0, addVat.priceAfterDiscount, 0.001)
        assertEquals(63.0, addVat.vatAmount, 0.001)
        assertEquals(963.0, addVat.finalTotal, 0.001)

        val extractVat = PracticalToolsEngine.calculateDiscountAndTax(
            originalPrice = 1070.0,
            discountPercent = 0.0,
            vatPercent = 7.0,
            isVatInclusive = true
        )
        assertEquals(1000.0, extractVat.netPriceBeforeVat, 0.001)
        assertEquals(70.0, extractVat.vatAmount, 0.001)
        assertEquals(1070.0, extractVat.finalTotal, 0.001)
    }

    @Test
    fun testPracticalToolsSplitBill() {
        val split = PracticalToolsEngine.calculateSplitBill(
            totalAmount = 1000.0,
            tipPercent = 10.0,
            peopleCount = 4
        )
        assertEquals(100.0, split.tipAmount, 0.001)
        assertEquals(1100.0, split.grandTotal, 0.001)
        assertEquals(275.0, split.perPersonAmount, 0.001)
    }

    @Test
    fun testCurrencyCacheAndConversion() {
        val status = CurrencyRepository.loadFromCache("""{"date":"2026-12-03","rates":{"THB":35.0,"JPY":150.0}}""")
        assertEquals("Cached: 2026-12-03", status)
        assertEquals(35.0, CurrencyRepository.getRate("THB"), 0.001)

        val usd = ConversionCategory.CURRENCY.units.first { it.id == "USD" }
        val thb = ConversionCategory.CURRENCY.units.first { it.id == "THB" }
        assertEquals("70", UnitConverterEngine.convert("2", usd, thb))
    }
}
