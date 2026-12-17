package com.example

import com.example.calculator.engine.EverydayEngine
import com.example.calculator.engine.ProgrammerEngine
import com.example.calculator.model.BitWidth
import com.example.calculator.model.NumberRadix
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class NewEnginesTest {

    @Test
    fun testProgrammerRadixAndBitwise() {
        assertEquals("FF", ProgrammerEngine.formatRaw(255L, NumberRadix.HEX, BitWidth.BYTE))
        assertEquals("1111 1111", ProgrammerEngine.formatValue(255L, NumberRadix.BIN, BitWidth.BYTE))
        assertEquals(0x0FL, ProgrammerEngine.applyBinaryOp(0xFFL, 0x0FL, "AND", BitWidth.BYTE))
        assertEquals(0xF0L, ProgrammerEngine.applyBinaryOp(0xFFL, 0x0FL, "XOR", BitWidth.BYTE) and 0xFFL)
        assertEquals(8L, ProgrammerEngine.applyBinaryOp(2L, 2L, "<<", BitWidth.BYTE))
        assertEquals(-1L, ProgrammerEngine.applyNot(0L, BitWidth.BYTE))
    }

    @Test
    fun testEverydayVatAndDiscount() {
        val vatExcl = EverydayEngine.calculateVat("1000", "7", inclusive = false)
        assertEquals(70.0, vatExcl.vatAmount, 0.001)
        assertEquals(1070.0, vatExcl.totalAmount, 0.001)

        val vatIncl = EverydayEngine.calculateVat("1070", "7", inclusive = true)
        assertEquals(1000.0, vatIncl.baseAmount, 0.01)
        assertEquals(70.0, vatIncl.vatAmount, 0.01)

        val discount = EverydayEngine.calculateDiscount("1000", "25")
        assertEquals(250.0, discount.savedAmount, 0.001)
        assertEquals(750.0, discount.finalPrice, 0.001)
    }

    @Test
    fun testEverydaySplitAndDateDiff() {
        val split = EverydayEngine.calculateBillSplit("1000", "4", "10")
        assertEquals(100.0, split.tipAmount, 0.001)
        assertEquals(1100.0, split.grandTotal, 0.001)
        assertEquals(275.0, split.perPerson, 0.001)

        val diff = EverydayEngine.calculateDateDiff("2026-01-01", "2026-01-15")
        assertNotNull(diff)
        assertEquals(14L, diff!!.days)
        assertEquals(2L, diff.weeks)
        assertEquals(0L, diff.remainingDays)
    }
}
