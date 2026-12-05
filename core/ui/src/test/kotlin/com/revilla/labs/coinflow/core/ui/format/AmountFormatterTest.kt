package com.revilla.labs.coinflow.core.ui.format

import com.revilla.labs.coinflow.core.model.Money
import org.junit.Assert.assertEquals
import org.junit.Test

class AmountFormatterTest {

    @Test
    fun `an amount shows the currency symbol and two decimals`() {
        assertEquals("S/ 35.90", AmountFormatter.format(Money(3_590)))
    }

    @Test
    fun `thousands are separated with commas`() {
        assertEquals("S/ 2,184.50", AmountFormatter.format(Money(218_450)))
    }

    @Test
    fun `millions keep every thousands separator`() {
        assertEquals("S/ 1,234,567.89", AmountFormatter.format(Money(123_456_789)))
    }

    @Test
    fun `cents below ten keep a leading zero`() {
        assertEquals("S/ 0.05", AmountFormatter.format(Money(5)))
    }

    @Test
    fun `zero is formatted with two decimals`() {
        assertEquals("S/ 0.00", AmountFormatter.format(Money.ZERO))
    }

    @Test
    fun `a negative amount starts with a minus sign`() {
        assertEquals("\u2212S/ 12.00", AmountFormatter.format(Money(-1_200)))
    }

    @Test
    fun `digits show the magnitude without symbol or sign`() {
        assertEquals("2,184.50", AmountFormatter.formatDigits(Money(218_450)))
        assertEquals("12.00", AmountFormatter.formatDigits(Money(-1_200)))
    }

    @Test
    fun `an expense is always shown as an outgoing amount`() {
        assertEquals("\u2212S/ 21.00", AmountFormatter.formatAsExpense(Money(2_100)))
    }
}
