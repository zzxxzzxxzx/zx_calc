package com.example

import com.example.calculator.engine.PracticalToolsEngine
import org.junit.Assert.assertEquals
import org.junit.Test

class PracticalToolsEngineTest {

    @Test
    fun testDiscountAndVatHappyPath() {
        val excludeVat = PracticalToolsEngine.calculateDiscountAndTax(
            originalPrice = 1000.0,
            discountPercent = 20.0,
            vatPercent = 7.0,
            isVatInclusive = false
        )
        assertEquals(200.0, excludeVat.discountAmount, 0.001)
        assertEquals(800.0, excludeVat.priceAfterDiscount, 0.001)
        assertEquals(800.0, excludeVat.netPriceBeforeVat, 0.001)
        assertEquals(56.0, excludeVat.vatAmount, 0.001)
        assertEquals(856.0, excludeVat.finalTotal, 0.001)

        val includeVat = PracticalToolsEngine.calculateDiscountAndTax(
            originalPrice = 1070.0,
            discountPercent = 0.0,
            vatPercent = 7.0,
            isVatInclusive = true
        )
        assertEquals(0.0, includeVat.discountAmount, 0.001)
        assertEquals(1070.0, includeVat.priceAfterDiscount, 0.001)
        assertEquals(1000.0, includeVat.netPriceBeforeVat, 0.001)
        assertEquals(70.0, includeVat.vatAmount, 0.001)
        assertEquals(1070.0, includeVat.finalTotal, 0.001)
    }

    @Test
    fun testDiscountAndVatEdgeCases() {
        val negativePrice = PracticalToolsEngine.calculateDiscountAndTax(
            originalPrice = -500.0,
            discountPercent = 10.0,
            vatPercent = 7.0,
            isVatInclusive = false
        )
        assertEquals(0.0, negativePrice.originalPrice, 0.001)
        assertEquals(0.0, negativePrice.finalTotal, 0.001)

        val clampedDiscount = PracticalToolsEngine.calculateDiscountAndTax(
            originalPrice = 500.0,
            discountPercent = 150.0,
            vatPercent = -10.0,
            isVatInclusive = false
        )
        assertEquals(500.0, clampedDiscount.discountAmount, 0.001)
        assertEquals(0.0, clampedDiscount.priceAfterDiscount, 0.001)
        assertEquals(0.0, clampedDiscount.vatAmount, 0.001)
        assertEquals(0.0, clampedDiscount.finalTotal, 0.001)

        val zeroVatInclusive = PracticalToolsEngine.calculateDiscountAndTax(
            originalPrice = 250.0,
            discountPercent = 0.0,
            vatPercent = 0.0,
            isVatInclusive = true
        )
        assertEquals(250.0, zeroVatInclusive.netPriceBeforeVat, 0.001)
        assertEquals(0.0, zeroVatInclusive.vatAmount, 0.001)

        val repeatingDecimal = PracticalToolsEngine.calculateDiscountAndTax(
            originalPrice = 99.99,
            discountPercent = 33.33,
            vatPercent = 7.0,
            isVatInclusive = true
        )
        assertEquals(66.663333, repeatingDecimal.priceAfterDiscount, 0.0001)
        assertEquals(62.30218, repeatingDecimal.netPriceBeforeVat, 0.0001)
    }

    @Test
    fun testSplitBillHappyPathAndEdgeCases() {
        val normal = PracticalToolsEngine.calculateSplitBill(
            totalAmount = 1200.0,
            tipPercent = 10.0,
            peopleCount = 3
        )
        assertEquals(120.0, normal.tipAmount, 0.001)
        assertEquals(1320.0, normal.grandTotal, 0.001)
        assertEquals(440.0, normal.perPersonAmount, 0.001)

        val zeroPeople = PracticalToolsEngine.calculateSplitBill(
            totalAmount = 500.0,
            tipPercent = 10.0,
            peopleCount = 0
        )
        assertEquals(1, zeroPeople.peopleCount)
        assertEquals(550.0, zeroPeople.perPersonAmount, 0.001)

        val negativeBillAndTip = PracticalToolsEngine.calculateSplitBill(
            totalAmount = -100.0,
            tipPercent = -5.0,
            peopleCount = -3
        )
        assertEquals(0.0, negativeBillAndTip.subtotal, 0.001)
        assertEquals(0.0, negativeBillAndTip.tipAmount, 0.001)
        assertEquals(0.0, negativeBillAndTip.grandTotal, 0.001)
        assertEquals(1, negativeBillAndTip.peopleCount)
        assertEquals(0.0, negativeBillAndTip.perPersonAmount, 0.001)
    }

    @Test
    fun testParseSafeAmount() {
        assertEquals(0.0, PracticalToolsEngine.parseSafeAmount(""), 0.001)
        assertEquals(0.0, PracticalToolsEngine.parseSafeAmount("."), 0.001)
        assertEquals(0.0, PracticalToolsEngine.parseSafeAmount("-"), 0.001)
        assertEquals(0.0, PracticalToolsEngine.parseSafeAmount("invalid"), 0.001)
        assertEquals(1234.56, PracticalToolsEngine.parseSafeAmount("1,234.56"), 0.001)
        assertEquals(-42.5, PracticalToolsEngine.parseSafeAmount(" -42.5 "), 0.001)
    }

    @Test
    fun testStackedDiscountsAndTotalSaved() {
        val stacked = PracticalToolsEngine.calculateDiscountAndTax(
            originalPrice = 1000.0,
            discountPercent = 20.0,
            vatPercent = 7.0,
            isVatInclusive = false,
            extraDiscountPercent = 10.0
        )
        assertEquals(200.0, stacked.firstDiscountAmount, 0.001)
        assertEquals(80.0, stacked.extraDiscountAmount, 0.001)
        assertEquals(280.0, stacked.discountAmount, 0.001)
        assertEquals(28.0, stacked.effectiveDiscountPercent, 0.001)
        assertEquals(720.0, stacked.priceAfterDiscount, 0.001)
        assertEquals(50.4, stacked.vatAmount, 0.001)
        assertEquals(770.4, stacked.finalTotal, 0.001)
    }

    @Test
    fun testDateDifferenceAndAddDays() {
        fun utcMillis(year: Int, month: Int, day: Int): Long {
            val cal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
            cal.clear()
            cal.set(year, month - 1, day)
            return cal.timeInMillis
        }

        // Leap year full year = 366 days
        val leapYearDiff = PracticalToolsEngine.calculateDateDifference(
            utcMillis(2024, 1, 1),
            utcMillis(2025, 1, 1)
        )
        assertEquals(366L, leapYearDiff.totalDays)
        assertEquals(366L, leapYearDiff.absoluteDays)
        assertEquals(false, leapYearDiff.isReversed)
        assertEquals(1, leapYearDiff.years)
        assertEquals(0, leapYearDiff.months)
        assertEquals(0, leapYearDiff.days)
        assertEquals(52L, leapYearDiff.totalWeeks)
        assertEquals(2L, leapYearDiff.remainderDays)

        // Same date = 0 days
        val sameDay = PracticalToolsEngine.calculateDateDifference(
            utcMillis(2026, 5, 10),
            utcMillis(2026, 5, 10)
        )
        assertEquals(0L, sameDay.totalDays)
        assertEquals(0, sameDay.days)

        // Reversed dates (end < start)
        val reversed = PracticalToolsEngine.calculateDateDifference(
            utcMillis(2026, 3, 15),
            utcMillis(2026, 3, 5)
        )
        assertEquals(-10L, reversed.totalDays)
        assertEquals(10L, reversed.absoluteDays)
        assertEquals(true, reversed.isReversed)
        assertEquals(10, reversed.days)

        // Add & subtract days across month boundary
        val added = PracticalToolsEngine.addDaysToDate(utcMillis(2024, 2, 28), 2)
        assertEquals("Fri, 01 Mar 2024", PracticalToolsEngine.formatDateUtc(added))

        val subtracted = PracticalToolsEngine.addDaysToDate(utcMillis(2026, 3, 1), -1)
        assertEquals("Sat, 28 Feb 2026", PracticalToolsEngine.formatDateUtc(subtracted))
    }
}
