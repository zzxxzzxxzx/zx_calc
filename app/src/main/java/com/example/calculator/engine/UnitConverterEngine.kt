package com.example.calculator.engine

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

    fun convert(inputValue: String, fromUnit: UnitDefinition, toUnit: UnitDefinition): String {
        val cleanInput = inputValue.trim().replace(",", "")
        if (cleanInput.isEmpty() || cleanInput == "-" || cleanInput == ".") {
            return "0"
        }

        val num = cleanInput.toDoubleOrNull() ?: return "0"

        try {
            val baseValue = fromUnit.toBase(num)
            val converted = toUnit.fromBase(baseValue)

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

    fun getConversionFormula(fromUnit: UnitDefinition, toUnit: UnitDefinition): String {
        val oneConverted = convert("1", fromUnit, toUnit)
        return "1 ${fromUnit.symbol} = $oneConverted ${toUnit.symbol}"
    }
}
