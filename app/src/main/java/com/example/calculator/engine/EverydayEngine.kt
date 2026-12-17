package com.example.calculator.engine

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.abs
import kotlin.math.pow

data class VatResult(val baseAmount: Double, val vatAmount: Double, val totalAmount: Double)
data class DiscountResult(val savedAmount: Double, val finalPrice: Double)
data class SplitResult(val tipAmount: Double, val grandTotal: Double, val perPerson: Double)
data class LoanResult(val monthlyPayment: Double, val totalPayment: Double, val totalInterest: Double)
data class DateDiffResult(val days: Long, val weeks: Long, val remainingDays: Long, val approxMonths: Double)

object EverydayEngine {

    private val symbols = DecimalFormatSymbols(Locale.US).apply {
        groupingSeparator = ','
        decimalSeparator = '.'
    }
    private val moneyFmt = DecimalFormat("#,##0.00", symbols)

    fun formatMoney(value: Double): String {
        if (value.isNaN() || value.isInfinite()) return "0.00"
        return moneyFmt.format(value)
    }

    fun calculateVat(amountStr: String, rateStr: String, inclusive: Boolean): VatResult {
        val amount = amountStr.toBigDecimalOrNull() ?: BigDecimal.ZERO
        val rate = (rateStr.toBigDecimalOrNull() ?: BigDecimal.ZERO)
            .divide(BigDecimal(100), 10, RoundingMode.HALF_UP)

        return if (inclusive) {
            val divisor = BigDecimal.ONE.add(rate)
            val base = if (divisor.compareTo(BigDecimal.ZERO) == 0) BigDecimal.ZERO
            else amount.divide(divisor, 2, RoundingMode.HALF_UP)
            val vat = amount.subtract(base)
            VatResult(base.toDouble(), vat.toDouble(), amount.toDouble())
        } else {
            val vat = amount.multiply(rate).setScale(2, RoundingMode.HALF_UP)
            val total = amount.add(vat)
            VatResult(amount.toDouble(), vat.toDouble(), total.toDouble())
        }
    }

    fun calculateDiscount(priceStr: String, percentStr: String): DiscountResult {
        val price = priceStr.toBigDecimalOrNull() ?: BigDecimal.ZERO
        val pct = (percentStr.toBigDecimalOrNull() ?: BigDecimal.ZERO)
            .coerceIn(BigDecimal.ZERO, BigDecimal(100))
        val saved = price.multiply(pct).divide(BigDecimal(100), 2, RoundingMode.HALF_UP)
        val finalPrice = price.subtract(saved)
        return DiscountResult(saved.toDouble(), finalPrice.toDouble())
    }

    fun calculateBillSplit(totalStr: String, peopleStr: String, tipPercentStr: String): SplitResult {
        val total = totalStr.toBigDecimalOrNull() ?: BigDecimal.ZERO
        val people = (peopleStr.toIntOrNull() ?: 1).coerceAtLeast(1)
        val tipPct = (tipPercentStr.toBigDecimalOrNull() ?: BigDecimal.ZERO)
            .coerceAtLeast(BigDecimal.ZERO)
        val tip = total.multiply(tipPct).divide(BigDecimal(100), 2, RoundingMode.HALF_UP)
        val grand = total.add(tip)
        val perPerson = grand.divide(BigDecimal(people), 2, RoundingMode.HALF_UP)
        return SplitResult(tip.toDouble(), grand.toDouble(), perPerson.toDouble())
    }

    fun calculateLoan(principalStr: String, annualRateStr: String, monthsStr: String): LoanResult {
        val principal = (principalStr.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
        val annualRate = (annualRateStr.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
        val months = (monthsStr.toIntOrNull() ?: 1).coerceAtLeast(1)

        if (principal == 0.0) return LoanResult(0.0, 0.0, 0.0)
        val monthlyRate = (annualRate / 100.0) / 12.0
        val monthlyPayment = if (monthlyRate == 0.0) {
            principal / months
        } else {
            val factor = (1.0 + monthlyRate).pow(months)
            principal * (monthlyRate * factor) / (factor - 1.0)
        }
        val totalPayment = monthlyPayment * months
        val totalInterest = totalPayment - principal
        return LoanResult(monthlyPayment, totalPayment, totalInterest)
    }

    fun calculateDateDiff(startIso: String, endIso: String): DateDiffResult? {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
        return try {
            val start = sdf.parse(startIso.trim()) ?: return null
            val end = sdf.parse(endIso.trim()) ?: return null
            val diffMillis = abs(end.time - start.time)
            val days = diffMillis / (1000L * 60L * 60L * 24L)
            DateDiffResult(
                days = days,
                weeks = days / 7L,
                remainingDays = days % 7L,
                approxMonths = days / 30.4375
            )
        } catch (_: Exception) {
            null
        }
    }
}
