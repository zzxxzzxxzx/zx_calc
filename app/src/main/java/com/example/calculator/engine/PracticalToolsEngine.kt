package com.example.calculator.engine

data class DiscountTaxResult(
    val originalPrice: Double,
    val discountAmount: Double,
    val priceAfterDiscount: Double,
    val netPriceBeforeVat: Double,
    val vatAmount: Double,
    val finalTotal: Double
)

data class SplitBillResult(
    val subtotal: Double,
    val tipAmount: Double,
    val grandTotal: Double,
    val peopleCount: Int,
    val perPersonAmount: Double
)

object PracticalToolsEngine {

    fun calculateDiscountAndTax(
        originalPrice: Double,
        discountPercent: Double,
        vatPercent: Double,
        isVatInclusive: Boolean
    ): DiscountTaxResult {
        val safePrice = originalPrice.coerceAtLeast(0.0)
        val safeDiscount = discountPercent.coerceIn(0.0, 100.0)
        val safeVat = vatPercent.coerceAtLeast(0.0)

        val discountAmount = safePrice * (safeDiscount / 100.0)
        val afterDiscount = safePrice - discountAmount

        return if (isVatInclusive) {
            val divisor = 1.0 + (safeVat / 100.0)
            val net = if (divisor > 0.0) afterDiscount / divisor else afterDiscount
            val vat = afterDiscount - net
            DiscountTaxResult(
                originalPrice = safePrice,
                discountAmount = discountAmount,
                priceAfterDiscount = afterDiscount,
                netPriceBeforeVat = net,
                vatAmount = vat,
                finalTotal = afterDiscount
            )
        } else {
            val vat = afterDiscount * (safeVat / 100.0)
            val finalTotal = afterDiscount + vat
            DiscountTaxResult(
                originalPrice = safePrice,
                discountAmount = discountAmount,
                priceAfterDiscount = afterDiscount,
                netPriceBeforeVat = afterDiscount,
                vatAmount = vat,
                finalTotal = finalTotal
            )
        }
    }

    fun calculateSplitBill(
        totalAmount: Double,
        tipPercent: Double,
        peopleCount: Int
    ): SplitBillResult {
        val safeTotal = totalAmount.coerceAtLeast(0.0)
        val safeTip = tipPercent.coerceAtLeast(0.0)
        val safePeople = peopleCount.coerceAtLeast(1)

        val tipAmount = safeTotal * (safeTip / 100.0)
        val grandTotal = safeTotal + tipAmount
        val perPerson = grandTotal / safePeople

        return SplitBillResult(
            subtotal = safeTotal,
            tipAmount = tipAmount,
            grandTotal = grandTotal,
            peopleCount = safePeople,
            perPersonAmount = perPerson
        )
    }
}
