package com.example.calculator.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import com.example.calculator.data.CurrencyRepository
import androidx.compose.material.icons.filled.AvTimer
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.CropSquare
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
    TOOLS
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
    ),

    CURRENCY(
        displayName = "Currency",
        icon = Icons.Default.AttachMoney,
        units = listOf(
            UnitDefinition("USD", "US Dollar", "USD", { it }, { it }),
            UnitDefinition("THB", "Thai Baht", "THB", { it / CurrencyRepository.getRate("THB") }, { it * CurrencyRepository.getRate("THB") }),
            UnitDefinition("EUR", "Euro", "EUR", { it / CurrencyRepository.getRate("EUR") }, { it * CurrencyRepository.getRate("EUR") }),
            UnitDefinition("GBP", "British Pound", "GBP", { it / CurrencyRepository.getRate("GBP") }, { it * CurrencyRepository.getRate("GBP") }),
            UnitDefinition("JPY", "Japanese Yen", "JPY", { it / CurrencyRepository.getRate("JPY") }, { it * CurrencyRepository.getRate("JPY") }),
            UnitDefinition("CNY", "Chinese Yuan", "CNY", { it / CurrencyRepository.getRate("CNY") }, { it * CurrencyRepository.getRate("CNY") }),
            UnitDefinition("KRW", "South Korean Won", "KRW", { it / CurrencyRepository.getRate("KRW") }, { it * CurrencyRepository.getRate("KRW") }),
            UnitDefinition("SGD", "Singapore Dollar", "SGD", { it / CurrencyRepository.getRate("SGD") }, { it * CurrencyRepository.getRate("SGD") }),
            UnitDefinition("AUD", "Australian Dollar", "AUD", { it / CurrencyRepository.getRate("AUD") }, { it * CurrencyRepository.getRate("AUD") }),
            UnitDefinition("CAD", "Canadian Dollar", "CAD", { it / CurrencyRepository.getRate("CAD") }, { it * CurrencyRepository.getRate("CAD") }),
            UnitDefinition("CHF", "Swiss Franc", "CHF", { it / CurrencyRepository.getRate("CHF") }, { it * CurrencyRepository.getRate("CHF") }),
            UnitDefinition("INR", "Indian Rupee", "INR", { it / CurrencyRepository.getRate("INR") }, { it * CurrencyRepository.getRate("INR") }),
            UnitDefinition("MYR", "Malaysian Ringgit", "MYR", { it / CurrencyRepository.getRate("MYR") }, { it * CurrencyRepository.getRate("MYR") }),
            UnitDefinition("VND", "Vietnamese Dong", "VND", { it / CurrencyRepository.getRate("VND") }, { it * CurrencyRepository.getRate("VND") }),
            UnitDefinition("HKD", "Hong Kong Dollar", "HKD", { it / CurrencyRepository.getRate("HKD") }, { it * CurrencyRepository.getRate("HKD") }),
            UnitDefinition("TWD", "Taiwan Dollar", "TWD", { it / CurrencyRepository.getRate("TWD") }, { it * CurrencyRepository.getRate("TWD") })
        )
    )
}

data class ConverterState(
    val category: ConversionCategory = ConversionCategory.LENGTH,
    val fromUnit: UnitDefinition = ConversionCategory.LENGTH.units[0], // Meter
    val toUnit: UnitDefinition = ConversionCategory.LENGTH.units[1],   // Kilometer
    val inputValue: String = "1",
    val convertedValue: String = "0.001",
    val currencyStatus: String = "Offline rates",
    val isRefreshingRates: Boolean = false
)
