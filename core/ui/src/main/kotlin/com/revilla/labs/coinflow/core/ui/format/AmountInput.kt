package com.revilla.labs.coinflow.core.ui.format

import com.revilla.labs.coinflow.core.model.Money

object AmountInput {

    private const val DECIMAL_POINT = '.'
    private const val COMMA = ','
    private const val ZERO = "0"
    private const val MAX_WHOLE_DIGITS = 7
    private const val MAX_DECIMAL_DIGITS = 2
    private const val MINOR_UNITS_PER_SOL = 100

    fun sanitize(input: String): String {
        val kept = input.replace(COMMA, DECIMAL_POINT).filter { char -> char.isAsciiDigit() || char == DECIMAL_POINT }
        val pointIndex = kept.indexOf(DECIMAL_POINT)
        val wholeDigits = if (pointIndex < 0) kept else kept.substring(0, pointIndex)
        val decimalDigits = if (pointIndex < 0) {
            null
        } else {
            kept.substring(pointIndex + 1).filter { char -> char.isAsciiDigit() }.take(MAX_DECIMAL_DIGITS)
        }
        val whole = wholeDigits.trimStart('0')
            .ifEmpty { if (wholeDigits.isNotEmpty() || decimalDigits != null) ZERO else "" }
            .take(MAX_WHOLE_DIGITS)
        return if (decimalDigits == null) whole else "$whole$DECIMAL_POINT$decimalDigits"
    }

    fun toMoney(text: String): Money? {
        val clean = sanitize(text)
        if (clean.isEmpty()) return null
        val soles = clean.substringBefore(DECIMAL_POINT).toLong()
        val cents = clean.substringAfter(DECIMAL_POINT, missingDelimiterValue = "")
            .padEnd(MAX_DECIMAL_DIGITS, '0')
            .toLong()
        return Money(soles * MINOR_UNITS_PER_SOL + cents)
    }

    fun fromMoney(amount: Money): String {
        require(amount >= Money.ZERO) { "Only non-negative amounts can be edited, was ${amount.minorUnits}" }
        val soles = amount.minorUnits / MINOR_UNITS_PER_SOL
        val cents = (amount.minorUnits % MINOR_UNITS_PER_SOL).toString().padStart(MAX_DECIMAL_DIGITS, '0')
        return "$soles$DECIMAL_POINT$cents"
    }

    private fun Char.isAsciiDigit(): Boolean = this in '0'..'9'
}
