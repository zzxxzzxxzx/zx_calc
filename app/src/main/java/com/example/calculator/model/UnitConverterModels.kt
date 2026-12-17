package com.example.calculator.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AvTimer
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.CropSquare
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.ui.graphics.vector.ImageVector

enum class AppMode {
    CALCULATOR,
    SCIENTIFIC,
    CONVERTER,
    PROGRAMMER,
    EVERYDAY
}

data class UnitDefinition(
    val id: String,
    val name: String,
    val symbol: String,
    val toBase: (Double) -> Double,
    val fromBase: (Double) -> Double
)

enum class ConversionCategory(
    val displayName: String,
    val icon: ImageVector,
    val units: List<UnitDefinition>
) {
    CURRENCY(
        displayName = "Currency",
        icon = Icons.Default.CurrencyExchange,
        units = listOf(
            UnitDefinition("THB", "Thai Baht", "฿", { it }, { it }),
            UnitDefinition("USD", "US Dollar", "$", { it }, { it }),
            UnitDefinition("EUR", "Euro", "€", { it }, { it }),
            UnitDefinition("JPY", "Japanese Yen", "¥", { it }, { it }),
            UnitDefinition("GBP", "British Pound", "£", { it }, { it }),
            UnitDefinition("CNY", "Chinese Yuan", "CN¥", { it }, { it }),
            UnitDefinition("KRW", "Korean Won", "₩", { it }, { it }),
            UnitDefinition("SGD", "Singapore Dollar", "S$", { it }, { it }),
            UnitDefinition("HKD", "Hong Kong Dollar", "HK$", { it }, { it }),
            UnitDefinition("AUD", "Australian Dollar", "A$", { it }, { it })
        )
    ),

    LENGTH(
        displayName = "Length",
        icon = Icons.Default.Straighten,
        units = listOf(
            UnitDefinition("m", "Meter", "m", { it }, { it }),
            UnitDefinition("km", "Kilometer", "km", { it * 1000.0 }, { it / 1000.0 }),
            UnitDefinition("cm", "Centimeter", "cm", { it / 100.0 }, { it * 100.0 }),
            UnitDefinition("mm", "Millimeter", "mm", { it / 1000.0 }, { it * 1000.0 }),
            UnitDefinition("um", "Micrometer", "µm", { it / 1000000.0 }, { it * 1000000.0 }),
            UnitDefinition("mi", "Mile", "mi", { it * 1609.344 }, { it / 1609.344 }),
            UnitDefinition("yd", "Yard", "yd", { it * 0.9144 }, { it / 0.9144 }),
            UnitDefinition("ft", "Foot", "ft", { it * 0.3048 }, { it / 0.3048 }),
            UnitDefinition("in", "Inch", "in", { it * 0.0254 }, { it / 0.0254 }),
            UnitDefinition("nmi", "Nautical Mile", "NM", { it * 1852.0 }, { it / 1852.0 })
        )
    ),

    MASS(
        displayName = "Mass",
        icon = Icons.Default.Scale,
        units = listOf(
            UnitDefinition("kg", "Kilogram", "kg", { it }, { it }),
            UnitDefinition("g", "Gram", "g", { it / 1000.0 }, { it * 1000.0 }),
            UnitDefinition("mg", "Milligram", "mg", { it / 1000000.0 }, { it * 1000000.0 }),
            UnitDefinition("t", "Metric Ton", "t", { it * 1000.0 }, { it / 1000.0 }),
            UnitDefinition("lb", "Pound", "lb", { it * 0.45359237 }, { it / 0.45359237 }),
            UnitDefinition("oz", "Ounce", "oz", { it * 0.028349523125 }, { it / 0.028349523125 }),
            UnitDefinition("st", "Stone", "st", { it * 6.35029318 }, { it / 6.35029318 })
        )
    ),

    TEMPERATURE(
        displayName = "Temperature",
        icon = Icons.Default.Thermostat,
        units = listOf(
            UnitDefinition("c", "Celsius", "°C", { it }, { it }),
            UnitDefinition("f", "Fahrenheit", "°F", { (it - 32.0) * 5.0 / 9.0 }, { (it * 9.0 / 5.0) + 32.0 }),
            UnitDefinition("k", "Kelvin", "K", { it - 273.15 }, { it + 273.15 }),
            UnitDefinition("r", "Rankine", "°R", { (it - 491.67) * 5.0 / 9.0 }, { (it + 273.15) * 9.0 / 5.0 })
        )
    ),

    AREA(
        displayName = "Area",
        icon = Icons.Default.CropSquare,
        units = listOf(
            UnitDefinition("m2", "Square Meter", "m²", { it }, { it }),
            UnitDefinition("rai", "Rai (ไร่)", "ไร่", { it * 1600.0 }, { it / 1600.0 }),
            UnitDefinition("ngan", "Ngan (งาน)", "งาน", { it * 400.0 }, { it / 400.0 }),
            UnitDefinition("sqwa", "Sq. Wa (ตร.วา)", "ตร.วา", { it * 4.0 }, { it / 4.0 }),
            UnitDefinition("km2", "Square Kilometer", "km²", { it * 1000000.0 }, { it / 1000000.0 }),
            UnitDefinition("ha", "Hectare", "ha", { it * 10000.0 }, { it / 10000.0 }),
            UnitDefinition("ac", "Acre", "ac", { it * 4046.8564224 }, { it / 4046.8564224 }),
            UnitDefinition("ft2", "Square Foot", "ft²", { it * 0.09290304 }, { it / 0.09290304 }),
            UnitDefinition("in2", "Square Inch", "in²", { it * 0.00064516 }, { it / 0.00064516 })
        )
    ),

    VOLUME(
        displayName = "Volume",
        icon = Icons.Default.Compress,
        units = listOf(
            UnitDefinition("l", "Liter", "L", { it }, { it }),
            UnitDefinition("ml", "Milliliter", "mL", { it / 1000.0 }, { it * 1000.0 }),
            UnitDefinition("m3", "Cubic Meter", "m³", { it * 1000.0 }, { it / 1000.0 }),
            UnitDefinition("gal", "Gallon (US)", "gal", { it * 3.785411784 }, { it / 3.785411784 }),
            UnitDefinition("qt", "Quart (US)", "qt", { it * 0.946352946 }, { it / 0.946352946 }),
            UnitDefinition("pt", "Pint (US)", "pt", { it * 0.473176473 }, { it / 0.473176473 }),
            UnitDefinition("cup", "Cup (US)", "cup", { it * 0.2365882365 }, { it / 0.2365882365 }),
            UnitDefinition("floz", "Fluid Ounce (US)", "fl oz", { it * 0.0295735295625 }, { it / 0.0295735295625 })
        )
    ),

    SPEED(
        displayName = "Speed",
        icon = Icons.Default.Speed,
        units = listOf(
            UnitDefinition("mps", "Meter/second", "m/s", { it }, { it }),
            UnitDefinition("kmh", "Kilometer/hour", "km/h", { it / 3.6 }, { it * 3.6 }),
            UnitDefinition("mph", "Mile/hour", "mph", { it * 0.44704 }, { it / 0.44704 }),
            UnitDefinition("knot", "Knot", "kn", { it * 0.514444 }, { it / 0.514444 }),
            UnitDefinition("fps", "Foot/second", "ft/s", { it * 0.3048 }, { it / 0.3048 })
        )
    ),

    DIGITAL(
        displayName = "Data",
        icon = Icons.Default.Memory,
        units = listOf(
            UnitDefinition("mb", "Megabyte", "MB", { it }, { it }),
            UnitDefinition("b", "Byte", "B", { it / 1048576.0 }, { it * 1048576.0 }),
            UnitDefinition("kb", "Kilobyte", "KB", { it / 1024.0 }, { it * 1024.0 }),
            UnitDefinition("gb", "Gigabyte", "GB", { it * 1024.0 }, { it / 1024.0 }),
            UnitDefinition("tb", "Terabyte", "TB", { it * 1048576.0 }, { it / 1048576.0 })
        )
    ),

    TIME(
        displayName = "Time",
        icon = Icons.Default.AvTimer,
        units = listOf(
            UnitDefinition("s", "Second", "s", { it }, { it }),
            UnitDefinition("ms", "Millisecond", "ms", { it / 1000.0 }, { it * 1000.0 }),
            UnitDefinition("min", "Minute", "min", { it * 60.0 }, { it / 60.0 }),
            UnitDefinition("h", "Hour", "h", { it * 3600.0 }, { it / 3600.0 }),
            UnitDefinition("d", "Day", "d", { it * 86400.0 }, { it / 86400.0 }),
            UnitDefinition("wk", "Week", "wk", { it * 604800.0 }, { it / 604800.0 }),
            UnitDefinition("yr", "Year", "yr", { it * 31536000.0 }, { it / 31536000.0 })
        )
    )
}

object DefaultCurrencyRates {
    // Fallback offline rates relative to 1 USD
    val rates: Map<String, Double> = mapOf(
        "USD" to 1.0,
        "THB" to 34.50,
        "EUR" to 0.92,
        "JPY" to 153.0,
        "GBP" to 0.79,
        "CNY" to 7.24,
        "KRW" to 1390.0,
        "SGD" to 1.34,
        "HKD" to 7.78,
        "AUD" to 1.53
    )
}

data class ConverterState(
    val category: ConversionCategory = ConversionCategory.LENGTH,
    val fromUnit: UnitDefinition = ConversionCategory.LENGTH.units[0], // Meter
    val toUnit: UnitDefinition = ConversionCategory.LENGTH.units[1],   // Kilometer
    val inputValue: String = "1",
    val convertedValue: String = "0.001",
    val currencyRates: Map<String, Double> = DefaultCurrencyRates.rates,
    val currencyLastUpdated: String? = null,
    val isLoadingRates: Boolean = false
)
