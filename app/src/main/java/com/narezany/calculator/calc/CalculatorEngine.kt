package com.narezany.calculator.calc

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

/** Thrown for anything the calculator can not (or should not) compute. */
class CalcException(message: String) : Exception(message)

/**
 * A small, dependency free expression engine.
 *
 * Grammar (plus / minus bind weaker than multiply / divide, unary signs,
 * powers, scientific functions and parentheses are supported):
 *
 *   expression := term (('+' | '-') term)*
 *   term       := factor (('×' | '÷' | implicit) factor)*
 *   factor     := ('+' | '-')* power '%'*
 *   power      := postfix ('^' unary)?
 *   postfix    := primary '²'*
 *   primary    := number | 'π' | 'e' | '(' expression ')'
 *               | ('sin' | 'cos' | 'tan' | 'ln' | 'log' | '√') '(' expression ')'
 *               | '√' postfix
 *
 * Percent is context aware, like the stock Android calculator:
 *   "200+10%"  -> 220   (10% of the accumulated 200)
 *   "200×10%"  -> 20    (10% is simply 0.1 here)
 *   "50%"      -> 0.5
 *
 * Trigonometry works in radians (use π where needed).
 * All arithmetic uses BigDecimal so 0.1 + 0.2 is exactly 0.3; irrational
 * results (trig, logs, roots) are rounded to 15 significant digits first.
 */
object CalculatorEngine {

    private val MC = MathContext(24, RoundingMode.HALF_UP)
    private val HUNDRED = BigDecimal(100)
    private val THOUSAND = BigDecimal(1000)
    private val ZERO = BigDecimal.ZERO
    private const val MAX_SIGNIFICANT_DIGITS = 12

    /** Constants with plenty of digits for 24-digit arithmetic. */
    private val PI = BigDecimal("3.14159265358979323846")
    private val E = BigDecimal("2.71828182845904523536")

    /** Function names, each must be followed by an opening parenthesis. */
    private val FUNCTIONS = listOf("sin", "cos", "tan", "ln", "log")

    /** Multi-character tokens the backspace / trimmer removes as one unit. */
    private val FUNCTION_TOKENS = listOf("sin(", "cos(", "tan(", "ln(", "log(", "√(")

    /** Applies the display symbols so both "2*3" and "2×3" are accepted. */
    fun normalize(input: String): String = buildString(input.length) {
        for (ch in input) {
            when (ch) {
                '×', '*', '·' -> append('×')
                '÷', '/' -> append('÷')
                '−', '–' -> append('-')
                ',' -> append('.')
                ' ', '\u00A0', '\u202F' -> Unit
                else -> append(ch)
            }
        }
    }

    /**
     * Removes a dangling operator / empty function call and closes unbalanced
     * parentheses so a half typed expression can be previewed and evaluated.
     */
    fun trimIncomplete(raw: String): String {
        var s = normalize(raw).trim()
        while (s.isNotEmpty()) {
            val token = FUNCTION_TOKENS.firstOrNull { s.endsWith(it) }
            if (token != null) {
                s = s.dropLast(token.length).trimEnd()
                continue
            }
            val last = s.last()
            if (last in "+-×÷^" || last == '(') {
                s = s.dropLast(1).trimEnd()
                continue
            }
            break
        }
        // A leading minus is meaningful ("-5"), keep it.
        if (s == "-") return ""
        if (s.isEmpty()) return ""

        var open = 0
        var close = 0
        for (ch in s) {
            if (ch == '(') open++ else if (ch == ')') close++
        }
        if (open > close) s += ")".repeat(open - close)
        return s
    }

    /** Evaluates [raw] and returns the exact result. */
    fun evaluate(raw: String): BigDecimal {
        val normalized = normalize(raw)
        if (normalized.isBlank()) return ZERO
        val parser = Parser(normalized)
        val value = parser.parseAll()
        if (value.compareTo(ZERO) == 0) return ZERO
        return value.round(MC).stripTrailingZeros()
    }

    /** Human readable result, never longer than ~14 characters. */
    fun format(value: BigDecimal): String {
        if (value.compareTo(ZERO) == 0) return "0"
        val rounded = value
            .round(MathContext(MAX_SIGNIFICANT_DIGITS, RoundingMode.HALF_UP))
            .stripTrailingZeros()

        val abs = rounded.abs()
        if (abs >= BigDecimal("1000000000000") || abs < BigDecimal("0.000000001")) {
            // Scientific notation for extreme values.
            return rounded.round(MathContext(8, RoundingMode.HALF_UP))
                .stripTrailingZeros()
                .toString()
        }

        var plain = rounded.toPlainString()
        // Never show "-0".
        if (plain == "-0" || plain == "-0.0") plain = "0"
        return plain
    }

    /** Formatted result or a short error description. */
    fun formatOrError(expression: String): Pair<String?, String?> = try {
        format(evaluate(expression)) to null
    } catch (e: CalcException) {
        null to (e.message ?: "Ошибка")
    } catch (e: ArithmeticException) {
        null to "Деление на ноль невозможно"
    } catch (e: NumberFormatException) {
        null to "Некорректное выражение"
    }

    // ------------------------------------------------------------- functions

    private fun fromDouble(value: Double): BigDecimal {
        if (value.isNaN() || value.isInfinite()) {
            throw CalcException("Результат не определён")
        }
        if (kotlin.math.abs(value) < 1e-12) return ZERO
        // Strip floating point noise (0.9999999999999999 -> 1).
        return BigDecimal.valueOf(value).round(MathContext(15, RoundingMode.HALF_UP))
    }

    private fun applyFunction(name: String, arg: BigDecimal): BigDecimal {
        val x = arg.toDouble()
        return when (name) {
            "sin" -> fromDouble(Math.sin(x))
            "cos" -> fromDouble(Math.cos(x))
            "tan" -> {
                val cos = Math.cos(x)
                if (kotlin.math.abs(cos) < 1e-15) throw CalcException("Тангенс не определён")
                fromDouble(Math.tan(x))
            }
            "ln" -> {
                if (arg.compareTo(ZERO) <= 0) {
                    throw CalcException("Логарифм только от положительного числа")
                }
                fromDouble(Math.log(x))
            }
            "log" -> {
                if (arg.compareTo(ZERO) <= 0) {
                    throw CalcException("Логарифм только от положительного числа")
                }
                fromDouble(Math.log10(x))
            }
            else -> throw CalcException("Неизвестная функция")
        }
    }

    private fun sqrt(arg: BigDecimal): BigDecimal {
        if (arg.compareTo(ZERO) < 0) {
            throw CalcException("Корень из отрицательного числа")
        }
        if (arg.compareTo(ZERO) == 0) return ZERO
        return fromDouble(Math.sqrt(arg.toDouble()))
    }

    private fun power(base: BigDecimal, exponent: BigDecimal): BigDecimal {
        if (base.compareTo(ZERO) == 0 && exponent.compareTo(ZERO) < 0) {
            throw CalcException("Деление на ноль невозможно")
        }
        val stripped = exponent.stripTrailingZeros()
        if (stripped.scale() <= 0 && stripped.abs().compareTo(THOUSAND) <= 0) {
            val n = stripped.toInt()
            if (n == 0) return BigDecimal.ONE
            if (n > 0) return base.pow(n, MC)
            if (base.compareTo(ZERO) == 0) {
                throw CalcException("Деление на ноль невозможно")
            }
            return BigDecimal.ONE.divide(base.pow(-n, MC), MC)
        }
        if (base.compareTo(ZERO) < 0 && stripped.scale() > 0) {
            // Fractional power of a negative number is not real.
            throw CalcException("Степень не определена")
        }
        val result = Math.pow(base.toDouble(), exponent.toDouble())
        if (!result.isFinite()) throw CalcException("Результат не определён")
        return fromDouble(result)
    }

    // ---------------------------------------------------------------- parser

    private class Parser(private val src: String) {
        private var index = 0

        fun parseAll(): BigDecimal {
            val value = expression(null)
            skipSpaces()
            if (index < src.length) fail()
            return value
        }

        private fun expression(percentBase: BigDecimal?): BigDecimal {
            var acc = term(percentBase)
            while (true) {
                when (val op = peek()) {
                    null, ')' -> return acc
                    '+', '-' -> {
                        index++
                        val rhs = term(acc)
                        acc = if (op == '+') acc.add(rhs, MC) else acc.subtract(rhs, MC)
                    }
                    else -> fail()
                }
            }
        }

        private fun term(percentBase: BigDecimal?): BigDecimal {
            var acc = factor(percentBase)
            while (true) {
                when (val op = peek()) {
                    null, ')', '+', '-' -> return acc
                    '×', '÷' -> {
                        index++
                        val rhs = factor(null)
                        acc = if (op == '×') {
                            acc.multiply(rhs, MC)
                        } else {
                            if (rhs.compareTo(ZERO) == 0) {
                                throw CalcException("Деление на ноль невозможно")
                            }
                            acc.divide(rhs, MC)
                        }
                    }
                    else -> {
                        // Implicit multiplication: 2π, 2(3), 2sin(…), 3√(9)
                        if (startsImplicitFactor()) {
                            val rhs = factor(null)
                            acc = acc.multiply(rhs, MC)
                        } else {
                            fail()
                        }
                    }
                }
            }
        }

        private fun startsImplicitFactor(): Boolean {
            skipSpaces()
            if (index >= src.length) return false
            val ch = src[index]
            if (ch == '(' || ch == 'π' || ch == 'e' || ch == '√') return true
            if (ch.isDigit() || ch == '.') return true
            return FUNCTIONS.any { name ->
                src.startsWith(name, index) && src.getOrNull(index + name.length) == '('
            }
        }

        private fun factor(percentBase: BigDecimal?): BigDecimal {
            var sign = 1
            while (true) {
                when (peek()) {
                    '-' -> { sign = -sign; index++ }
                    '+' -> index++
                    else -> break
                }
            }

            var value = power(percentBase)

            while (peek() == '%') {
                index++
                value = if (percentBase != null) {
                    percentBase.multiply(value, MC).divide(HUNDRED, MC)
                } else {
                    value.divide(HUNDRED, MC)
                }
            }

            return if (sign < 0) value.negate() else value
        }

        private fun power(percentBase: BigDecimal?): BigDecimal {
            val base = postfix(percentBase)
            if (peek() == '^') {
                index++
                val exponent = unaryPower()
                return CalculatorEngine.power(base, exponent)
            }
            return base
        }

        private fun unaryPower(): BigDecimal {
            var sign = 1
            while (true) {
                when (peek()) {
                    '-' -> { sign = -sign; index++ }
                    '+' -> index++
                    else -> break
                }
            }
            val value = power(null)
            return if (sign < 0) value.negate() else value
        }

        private fun postfix(percentBase: BigDecimal?): BigDecimal {
            var value = primary(percentBase)
            while (peek() == '²') {
                index++
                value = value.multiply(value, MC)
            }
            return value
        }

        private fun primary(percentBase: BigDecimal?): BigDecimal {
            skipSpaces()
            if (index >= src.length) fail()

            // Functions: sin(  cos(  tan(  ln(  log(
            for (name in FUNCTIONS) {
                if (src.startsWith(name, index) && src.getOrNull(index + name.length) == '(') {
                    index += name.length + 1
                    val arg = expression(null)
                    if (peek() != ')') throw CalcException("Не хватает скобки")
                    index++
                    return CalculatorEngine.applyFunction(name, arg)
                }
            }

            val ch = src[index]
            return when (ch) {
                '√' -> {
                    index++
                    val arg: BigDecimal = if (peek() == '(') {
                        index++
                        val inner = expression(null)
                        if (peek() != ')') throw CalcException("Не хватает скобки")
                        index++
                        inner
                    } else {
                        postfix(null)
                    }
                    CalculatorEngine.sqrt(arg)
                }
                'π' -> { index++; PI }
                'e' -> { index++; E }
                '(' -> {
                    index++
                    val inner = expression(percentBase)
                    if (peek() != ')') throw CalcException("Не хватает скобки")
                    index++
                    inner
                }
                else -> readNumber()
            }
        }

        private fun readNumber(): BigDecimal {
            skipSpaces()
            val start = index
            var hasDot = false
            while (index < src.length) {
                val ch = src[index]
                when {
                    ch.isDigit() -> index++
                    ch == '.' && !hasDot -> { hasDot = true; index++ }
                    else -> break
                }
            }
            if (start == index) fail()
            var text = src.substring(start, index)
            if (text == ".") fail()
            if (text.startsWith(".")) text = "0$text"
            if (text.endsWith(".")) text = text.dropLast(1)
            return try {
                BigDecimal(text)
            } catch (e: NumberFormatException) {
                throw CalcException("Некорректное число")
            }
        }

        private fun peek(): Char? {
            skipSpaces()
            return if (index < src.length) src[index] else null
        }

        private fun skipSpaces() {
            while (index < src.length && src[index] == ' ') index++
        }

        private fun fail(): Nothing = throw CalcException("Некорректное выражение")
    }
}
