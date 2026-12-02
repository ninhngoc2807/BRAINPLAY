package com.example.utils

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.round
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

enum class UnitCategory {
    LENGTH,
    MASS,
    SPEED,
    TEMPERATURE,
    ENERGY
}

object ScientificMathUtils {

    fun unitsFor(category: UnitCategory): List<String> = when (category) {
        UnitCategory.LENGTH -> listOf("m", "km", "cm", "mm")
        UnitCategory.MASS -> listOf("kg", "g", "mg")
        UnitCategory.SPEED -> listOf("m/s", "km/h")
        UnitCategory.TEMPERATURE -> listOf("°C", "°F", "K")
        UnitCategory.ENERGY -> listOf("J", "kJ", "cal")
    }

    fun convertUnit(value: Double, from: String, to: String, category: UnitCategory): Double {
        if (from == to) return value
        return when (category) {
            UnitCategory.LENGTH -> {
                val meters = when (from) {
                    "km" -> value * 1000.0
                    "cm" -> value / 100.0
                    "mm" -> value / 1000.0
                    else -> value
                }
                when (to) {
                    "km" -> meters / 1000.0
                    "cm" -> meters * 100.0
                    "mm" -> meters * 1000.0
                    else -> meters
                }
            }
            UnitCategory.MASS -> {
                val grams = when (from) {
                    "kg" -> value * 1000.0
                    "mg" -> value / 1000.0
                    else -> value
                }
                when (to) {
                    "kg" -> grams / 1000.0
                    "mg" -> grams * 1000.0
                    else -> grams
                }
            }
            UnitCategory.SPEED -> {
                val ms = if (from == "km/h") value / 3.6 else value
                if (to == "km/h") ms * 3.6 else ms
            }
            UnitCategory.TEMPERATURE -> {
                val celsius = when (from) {
                    "°F" -> (value - 32.0) * 5.0 / 9.0
                    "K" -> value - 273.15
                    else -> value
                }
                when (to) {
                    "°F" -> celsius * 9.0 / 5.0 + 32.0
                    "K" -> celsius + 273.15
                    else -> celsius
                }
            }
            UnitCategory.ENERGY -> {
                val joules = when (from) {
                    "kJ" -> value * 1000.0
                    "cal" -> value * 4.184
                    else -> value
                }
                when (to) {
                    "kJ" -> joules / 1000.0
                    "cal" -> joules / 4.184
                    else -> joules
                }
            }
        }
    }

    fun formatResult(value: Double): String {
        if (value.isNaN() || value.isInfinite()) return "Error"
        val rounded = round(value * 1_000_000.0) / 1_000_000.0
        val asLong = rounded.toLong()
        return if (rounded == asLong.toDouble()) {
            asLong.toString()
        } else {
            rounded.toString()
        }
    }

    /**
     * Evaluates arithmetic + scientific expressions safely:
     * supports +, -, *, /, ^, parentheses, pi, sqrt(), sin(), cos(), tan(), log() (degrees for trig).
     */
    fun evaluateExpression(raw: String): Result<Double> = runCatching {
        val normalized = raw
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace("π", PI.toString())
            .replace("pi", PI.toString(), ignoreCase = true)
            .replace("√", "sqrt")
            .replace(" ", "")
        require(normalized.isNotEmpty()) { "Empty expression" }
        val parser = Parser(normalized)
        val result = parser.parseExpression()
        require(parser.pos == normalized.length) { "Unexpected char at ${parser.pos}" }
        require(!result.isNaN() && !result.isInfinite()) { "Math error" }
        result
    }

    private class Parser(private val s: String) {
        var pos = 0

        private fun peek(): Char? = s.getOrNull(pos)

        private fun eat(char: Char): Boolean {
            if (peek() == char) {
                pos++
                return true
            }
            return false
        }

        fun parseExpression(): Double {
            var x = parseTerm()
            while (true) {
                x = when {
                    eat('+') -> x + parseTerm()
                    eat('-') -> x - parseTerm()
                    else -> return x
                }
            }
        }

        private fun parseTerm(): Double {
            var x = parsePower()
            while (true) {
                x = when {
                    eat('*') -> x * parsePower()
                    eat('/') -> {
                        val d = parsePower()
                        require(d != 0.0) { "Division by zero" }
                        x / d
                    }
                    else -> return x
                }
            }
        }

        private fun parsePower(): Double {
            val base = parseUnary()
            return if (eat('^')) {
                base.pow(parsePower())
            } else {
                base
            }
        }

        private fun parseUnary(): Double {
            return when {
                eat('+') -> parseUnary()
                eat('-') -> -parseUnary()
                else -> parsePrimary()
            }
        }

        private fun parsePrimary(): Double {
            if (eat('(')) {
                val v = parseExpression()
                require(eat(')')) { "Missing )" }
                return v
            }
            val start = pos
            val ch = peek() ?: error("Unexpected end")
            return if (ch.isDigit() || ch == '.') {
                while (peek()?.let { it.isDigit() || it == '.' } == true) pos++
                s.substring(start, pos).toDouble()
            } else if (ch.isLetter()) {
                while (peek()?.isLetter() == true) pos++
                val fn = s.substring(start, pos).lowercase()
                val arg = if (eat('(')) {
                    val v = parseExpression()
                    require(eat(')')) { "Missing )" }
                    v
                } else {
                    parseUnary()
                }
                when (fn) {
                    "sqrt" -> {
                        require(arg >= 0.0) { "Negative sqrt" }
                        sqrt(arg)
                    }
                    "sin" -> sin(Math.toRadians(arg))
                    "cos" -> cos(Math.toRadians(arg))
                    "tan" -> tan(Math.toRadians(arg))
                    "log" -> {
                        require(arg > 0.0) { "Log domain" }
                        log10(arg)
                    }
                    else -> error("Unknown function: $fn")
                }
            } else {
                error("Unexpected character: $ch")
            }
        }
    }
}
