package com.example.calculator.engine

import com.example.calculator.model.BitWidth
import com.example.calculator.model.NumberRadix

/**
 * Pure Kotlin Programmer / Bitwise calculator engine supporting 8, 16, 32, and 64-bit signed masks.
 */
object ProgrammerEngine {

    fun maskValue(value: Long, bitWidth: BitWidth): Long {
        return when (bitWidth) {
            BitWidth.BYTE -> value.toByte().toLong()
            BitWidth.WORD -> value.toShort().toLong()
            BitWidth.DWORD -> value.toInt().toLong()
            BitWidth.QWORD -> value
        }
    }

    private fun unsignedMask(value: Long, bitWidth: BitWidth): Long {
        return when (bitWidth) {
            BitWidth.BYTE -> value and 0xFFL
            BitWidth.WORD -> value and 0xFFFFL
            BitWidth.DWORD -> value and 0xFFFFFFFFL
            BitWidth.QWORD -> value
        }
    }

    fun formatValue(value: Long, radix: NumberRadix, bitWidth: BitWidth): String {
        val masked = maskValue(value, bitWidth)
        return when (radix) {
            NumberRadix.DEC -> masked.toString(10)
            NumberRadix.HEX -> {
                val u = unsignedMask(masked, bitWidth)
                java.lang.Long.toHexString(u).uppercase().chunkedReversed(4, " ")
            }
            NumberRadix.OCT -> {
                val u = unsignedMask(masked, bitWidth)
                java.lang.Long.toOctalString(u).chunkedReversed(3, " ")
            }
            NumberRadix.BIN -> {
                val u = unsignedMask(masked, bitWidth)
                val bin = java.lang.Long.toBinaryString(u)
                bin.chunkedReversed(4, " ")
            }
        }
    }

    fun formatRaw(value: Long, radix: NumberRadix, bitWidth: BitWidth): String {
        val masked = maskValue(value, bitWidth)
        return when (radix) {
            NumberRadix.DEC -> masked.toString(10)
            NumberRadix.HEX -> java.lang.Long.toHexString(unsignedMask(masked, bitWidth)).uppercase()
            NumberRadix.OCT -> java.lang.Long.toOctalString(unsignedMask(masked, bitWidth))
            NumberRadix.BIN -> java.lang.Long.toBinaryString(unsignedMask(masked, bitWidth))
        }
    }

    fun parseInput(text: String, radix: NumberRadix, bitWidth: BitWidth): Long {
        val clean = text.trim().replace(" ", "")
        if (clean.isEmpty() || clean == "-") return 0L
        return try {
            val parsed = when (radix) {
                NumberRadix.DEC -> clean.toLong(10)
                NumberRadix.HEX -> java.lang.Long.parseUnsignedLong(clean.removePrefix("-"), 16) *
                    if (clean.startsWith("-")) -1L else 1L
                NumberRadix.OCT -> java.lang.Long.parseUnsignedLong(clean.removePrefix("-"), 8) *
                    if (clean.startsWith("-")) -1L else 1L
                NumberRadix.BIN -> java.lang.Long.parseUnsignedLong(clean.removePrefix("-"), 2) *
                    if (clean.startsWith("-")) -1L else 1L
            }
            maskValue(parsed, bitWidth)
        } catch (_: NumberFormatException) {
            0L
        }
    }

    fun applyBinaryOp(a: Long, b: Long, op: String, bitWidth: BitWidth): Long {
        val result = when (op) {
            "+" -> a + b
            "-" -> a - b
            "×", "*" -> a * b
            "÷", "/" -> if (b == 0L) 0L else a / b
            "AND" -> a and b
            "OR" -> a or b
            "XOR" -> a xor b
            "<<" -> a shl (b.toInt().coerceIn(0, bitWidth.bits - 1))
            ">>" -> a shr (b.toInt().coerceIn(0, bitWidth.bits - 1))
            else -> b
        }
        return maskValue(result, bitWidth)
    }

    fun applyNot(value: Long, bitWidth: BitWidth): Long {
        return maskValue(value.inv(), bitWidth)
    }

    private fun String.chunkedReversed(size: Int, separator: String): String {
        if (length <= size) return this
        return reversed().chunked(size).joinToString(separator).reversed()
    }
}
