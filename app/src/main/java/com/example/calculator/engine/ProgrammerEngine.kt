package com.example.calculator.engine

enum class NumberBase(val radix: Int, val label: String) {
    HEX(16, "HEX"),
    DEC(10, "DEC"),
    OCT(8, "OCT"),
    BIN(2, "BIN")
}

enum class BitwiseOp(val symbol: String) {
    AND("AND"),
    OR("OR"),
    XOR("XOR"),
    SHL("<<"),
    SHR(">>"),
    ADD("+"),
    SUB("-"),
    MUL("×"),
    DIV("÷")
}

object ProgrammerEngine {

    fun isValidDigitForBase(ch: Char, base: NumberBase): Boolean {
        val upper = ch.uppercaseChar()
        return when (base) {
            NumberBase.BIN -> upper == '0' || upper == '1'
            NumberBase.OCT -> upper in '0'..'7'
            NumberBase.DEC -> upper in '0'..'9'
            NumberBase.HEX -> upper in '0'..'9' || upper in 'A'..'F'
        }
    }

    fun parse(input: String, base: NumberBase): Long? {
        val clean = input.trim().replace(" ", "").replace(",", "")
        if (clean.isEmpty() || clean == "-") return 0L
        return clean.toLongOrNull(base.radix)
    }

    fun format(value: Long, base: NumberBase): String {
        return when (base) {
            NumberBase.DEC -> value.toString()
            NumberBase.HEX -> java.lang.Long.toHexString(value).uppercase()
            NumberBase.OCT -> java.lang.Long.toOctalString(value)
            NumberBase.BIN -> {
                val raw = java.lang.Long.toBinaryString(value)
                val paddedLen = ((raw.length + 3) / 4) * 4
                raw.padStart(paddedLen, '0').chunked(4).joinToString(" ")
            }
        }
    }

    fun formatRaw(value: Long, base: NumberBase): String {
        return when (base) {
            NumberBase.DEC -> value.toString()
            NumberBase.HEX -> java.lang.Long.toHexString(value).uppercase()
            NumberBase.OCT -> java.lang.Long.toOctalString(value)
            NumberBase.BIN -> java.lang.Long.toBinaryString(value)
        }
    }

    fun bitwiseNot(value: Long): Long = value.inv()

    fun applyOp(a: Long, b: Long, op: BitwiseOp): Long? {
        return when (op) {
            BitwiseOp.AND -> a and b
            BitwiseOp.OR -> a or b
            BitwiseOp.XOR -> a xor b
            BitwiseOp.SHL -> a shl (b.toInt() and 63)
            BitwiseOp.SHR -> a shr (b.toInt() and 63)
            BitwiseOp.ADD -> a + b
            BitwiseOp.SUB -> a - b
            BitwiseOp.MUL -> a * b
            BitwiseOp.DIV -> if (b == 0L) null else a / b
        }
    }
}
