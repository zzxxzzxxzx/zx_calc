package com.example.calculator.engine

import com.example.calculator.model.ConversionCategory
import com.example.calculator.model.DefaultCurrencyRates
import com.example.calculator.model.UnitDefinition
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs

object UnitConverterEngine {

    private val decimalSymbols = DecimalFormatSymbols(Locale.US).apply {
        groupingSeparator = ','
        decimalSeparator = '.'
    }
    private val formatter = DecimalFormat("#,##0.######", decimalSymbols)
    private val scientificFormatter = DecimalFormat("0.######E0", decimalSymbols)

    fun convert(
        inputValue: String,
        fromUnit: UnitDefinition,
        toUnit: UnitDefinition,
        category: ConversionCategory? = null,
        currencyRates: Map<String, Double> = DefaultCurrencyRates.rates
    ): String {
        val cleanInput = inputValue.trim().replace(",", "")
        if (cleanInput.isEmpty() || cleanInput == "-" || cleanInput == ".") {
            return "0"
        }

        val num = cleanInput.toDoubleOrNull() ?: return "0"

        try {
            val converted = if (category == ConversionCategory.CURRENCY ||
                (currencyRates.containsKey(fromUnit.id) && currencyRates.containsKey(toUnit.id))
            ) {
                val fromRate = currencyRates[fromUnit.id] ?: DefaultCurrencyRates.rates[fromUnit.id] ?: 1.0
                val toRate = currencyRates[toUnit.id] ?: DefaultCurrencyRates.rates[toUnit.id] ?: 1.0
                if (fromRate == 0.0) return "Error"
                (num / fromRate) * toRate
            } else {
                val baseValue = fromUnit.toBase(num)
                toUnit.fromBase(baseValue)
            }

            if (converted.isNaN() || converted.isInfinite()) {
                return "Error"
            }

            val normalized = if (converted == -0.0) 0.0 else converted
            val absVal = abs(normalized)

            return if (absVal != 0.0 && (absVal >= 1e9 || absVal < 1e-5)) {
                scientificFormatter.format(normalized)
            } else {
                formatter.format(normalized)
            }
        } catch (e: Exception) {
            return "Error"
        }
    }

    fun getConversionFormula(
        fromUnit: UnitDefinition,
        toUnit: UnitDefinition,
        category: ConversionCategory? = null,
        currencyRates: Map<String, Double> = DefaultCurrencyRates.rates
    ): String {
        val oneConverted = convert("1", fromUnit, toUnit, category, currencyRates)
        return "1 ${fromUnit.symbol} = $oneConverted ${toUnit.symbol}"
    }
}
