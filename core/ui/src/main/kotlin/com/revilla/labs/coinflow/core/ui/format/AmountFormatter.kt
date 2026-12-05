package com.revilla.labs.coinflow.core.ui.format

import com.revilla.labs.coinflow.core.model.Money
import kotlin.math.absoluteValue

object AmountFormatter {

    private const val CURRENCY_SYMBOL = "S/"
    private const val MINUS_SIGN = "\u2212"
    private const val THOUSANDS_SEPARATOR = ","
    private const val DECIMAL_SEPARATOR = "."
    private const val MINOR_UNITS_PER_SOL = 100
    private const val DIGITS_PER_GROUP = 3
    private const val CENT_DIGITS = 2

    fun format(amount: Money): String {
        val sign = if (amount < Money.ZERO) MINUS_SIGN else ""
        return sign + formatMagnitude(amount.minorUnits.absoluteValue)
    }

    fun formatAsExpense(amount: Money): String = MINUS_SIGN + formatMagnitude(amount.minorUnits.absoluteValue)

    fun formatDigits(amount: Money): String = ""

    private fun formatMagnitude(minorUnits: Long): String {
        val soles = minorUnits / MINOR_UNITS_PER_SOL
        val cents = minorUnits % MINOR_UNITS_PER_SOL
        return "$CURRENCY_SYMBOL ${groupThousands(soles)}$DECIMAL_SEPARATOR${cents.toString().padStart(CENT_DIGITS, '0')}"
    }

    private fun groupThousands(soles: Long): String =
        soles.toString()
            .reversed()
            .chunked(DIGITS_PER_GROUP)
            .joinToString(THOUSANDS_SEPARATOR)
            .reversed()
}
