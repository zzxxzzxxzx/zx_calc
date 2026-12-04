package com.example.calculator.engine

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

data class DiscountTaxResult(
    val originalPrice: Double,
    val discountAmount: Double,
    val firstDiscountAmount: Double = discountAmount,
    val extraDiscountAmount: Double = 0.0,
    val effectiveDiscountPercent: Double = 0.0,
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

data class DateDifferenceResult(
    val totalDays: Long,
    val absoluteDays: Long,
    val isReversed: Boolean,
    val years: Int,
    val months: Int,
    val days: Int,
    val totalWeeks: Long,
    val remainderDays: Long,
    val totalApproxMonths: Double
)

object PracticalToolsEngine {

    private const val MILLIS_PER_DAY = 86_400_000L

    fun parseSafeAmount(input: String): Double {
        val cleaned = input.trim().replace(",", "")
        if (cleaned.isEmpty() || cleaned == "." || cleaned == "-" || cleaned == "-.") return 0.0
        val parsed = cleaned.toDoubleOrNull() ?: return 0.0
        return if (parsed.isNaN() || parsed.isInfinite()) 0.0 else parsed
    }

    fun calculateDiscountAndTax(
        originalPrice: Double,
        discountPercent: Double,
        vatPercent: Double,
        isVatInclusive: Boolean,
        extraDiscountPercent: Double = 0.0
    ): DiscountTaxResult {
        val safePrice = originalPrice.coerceAtLeast(0.0)
        val safeDiscount = discountPercent.coerceIn(0.0, 100.0)
        val safeExtraDiscount = extraDiscountPercent.coerceIn(0.0, 100.0)
        val safeVat = vatPercent.coerceAtLeast(0.0)

        val firstDiscountAmount = safePrice * (safeDiscount / 100.0)
        val afterFirst = safePrice - firstDiscountAmount
        val extraDiscountAmount = afterFirst * (safeExtraDiscount / 100.0)
        val totalDiscountAmount = firstDiscountAmount + extraDiscountAmount
        val afterDiscount = safePrice - totalDiscountAmount
        val effectiveDiscount = if (safePrice > 0.0) {
            (totalDiscountAmount / safePrice) * 100.0
        } else {
            0.0
        }

        return if (isVatInclusive) {
            val divisor = 1.0 + (safeVat / 100.0)
            val net = if (divisor > 0.0) afterDiscount / divisor else afterDiscount
            val vat = afterDiscount - net
            DiscountTaxResult(
                originalPrice = safePrice,
                discountAmount = totalDiscountAmount,
                firstDiscountAmount = firstDiscountAmount,
                extraDiscountAmount = extraDiscountAmount,
                effectiveDiscountPercent = effectiveDiscount,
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
                discountAmount = totalDiscountAmount,
                firstDiscountAmount = firstDiscountAmount,
                extraDiscountAmount = extraDiscountAmount,
                effectiveDiscountPercent = effectiveDiscount,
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

    fun utcCalendar(millisUtc: Long): Calendar {
        val utc = TimeZone.getTimeZone("UTC")
        return Calendar.getInstance(utc).apply {
            timeInMillis = millisUtc
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }

    fun normalizeUtcDateMillis(millisUtc: Long): Long = utcCalendar(millisUtc).timeInMillis

    fun todayUtcMillis(): Long {
        val local = Calendar.getInstance()
        val utc = TimeZone.getTimeZone("UTC")
        return Calendar.getInstance(utc).apply {
            clear()
            set(local.get(Calendar.YEAR), local.get(Calendar.MONTH), local.get(Calendar.DAY_OF_MONTH))
        }.timeInMillis
    }

    fun addDaysToDate(baseMillisUtc: Long, deltaDays: Int): Long {
        val cal = utcCalendar(baseMillisUtc)
        cal.add(Calendar.DAY_OF_MONTH, deltaDays)
        return cal.timeInMillis
    }

    fun formatDateUtc(millisUtc: Long): String {
        val sdf = SimpleDateFormat("EEE, dd MMM yyyy", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return sdf.format(Date(normalizeUtcDateMillis(millisUtc)))
    }

    fun calculateDateDifference(startMillisUtc: Long, endMillisUtc: Long): DateDifferenceResult {
        val startNorm = normalizeUtcDateMillis(startMillisUtc)
        val endNorm = normalizeUtcDateMillis(endMillisUtc)
        val signedDays = (endNorm - startNorm) / MILLIS_PER_DAY
        val isReversed = signedDays < 0L
        val absDays = abs(signedDays)

        val earlyMillis = if (isReversed) endNorm else startNorm
        val lateMillis = if (isReversed) startNorm else endNorm

        val earlyCal = utcCalendar(earlyMillis)
        val lateCal = utcCalendar(lateMillis)

        var years = (lateCal.get(Calendar.YEAR) - earlyCal.get(Calendar.YEAR)).coerceAtLeast(0)
        val afterYears = (earlyCal.clone() as Calendar).apply { add(Calendar.YEAR, years) }
        if (afterYears.after(lateCal) && years > 0) {
            years--
        }

        val baseAfterYears = (earlyCal.clone() as Calendar).apply { add(Calendar.YEAR, years) }
        var months = 0
        while (months < 11) {
            val candidate = (baseAfterYears.clone() as Calendar).apply { add(Calendar.MONTH, months + 1) }
            if (candidate.after(lateCal)) break
            months++
        }

        val baseAfterMonths = (baseAfterYears.clone() as Calendar).apply { add(Calendar.MONTH, months) }
        val days = ((lateCal.timeInMillis - baseAfterMonths.timeInMillis) / MILLIS_PER_DAY)
            .toInt()
            .coerceAtLeast(0)

        return DateDifferenceResult(
            totalDays = signedDays,
            absoluteDays = absDays,
            isReversed = isReversed,
            years = years,
            months = months,
            days = days,
            totalWeeks = absDays / 7L,
            remainderDays = absDays % 7L,
            totalApproxMonths = absDays / 30.436875
        )
    }
}
