package com.revilla.labs.coinflow.core.ui.format

import com.revilla.labs.coinflow.core.model.Money
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AmountInputTest {

    @Test
    fun `digits are kept`() {
        assertEquals("3590", AmountInput.sanitize("3590"))
    }

    @Test
    fun `letters, spaces and symbols are removed`() {
        assertEquals("35", AmountInput.sanitize("S/ 3a5"))
    }

    @Test
    fun `a comma becomes a decimal point`() {
        assertEquals("35.9", AmountInput.sanitize("35,9"))
    }

    @Test
    fun `only the first decimal point is kept`() {
        assertEquals("35.91", AmountInput.sanitize("35.9.1"))
    }

    @Test
    fun `at most two decimals are kept`() {
        assertEquals("35.99", AmountInput.sanitize("35.999"))
    }

    @Test
    fun `leading zeros are dropped`() {
        assertEquals("35", AmountInput.sanitize("0035"))
        assertEquals("0.5", AmountInput.sanitize("00.5"))
        assertEquals("0", AmountInput.sanitize("000"))
    }

    @Test
    fun `a lone decimal point gets a leading zero`() {
        assertEquals("0.", AmountInput.sanitize("."))
    }

    @Test
    fun `at most seven whole digits are kept`() {
        assertEquals("1234567", AmountInput.sanitize("123456789"))
        assertEquals("1234567.89", AmountInput.sanitize("123456789.89"))
    }

    @Test
    fun `whole soles become minor units`() {
        assertEquals(Money(3_500), AmountInput.toMoney("35"))
    }

    @Test
    fun `one decimal is read as tens of cents`() {
        assertEquals(Money(3_590), AmountInput.toMoney("35.9"))
    }

    @Test
    fun `two decimals are read as cents`() {
        assertEquals(Money(3_590), AmountInput.toMoney("35.90"))
        assertEquals(Money(5), AmountInput.toMoney("0.05"))
    }

    @Test
    fun `a trailing decimal point is read as whole soles`() {
        assertEquals(Money(3_500), AmountInput.toMoney("35."))
    }

    @Test
    fun `an empty amount has no value`() {
        assertNull(AmountInput.toMoney(""))
    }

    @Test
    fun `a stored amount becomes editable text without thousands separators`() {
        assertEquals("2184.50", AmountInput.fromMoney(Money(218_450)))
    }

    @Test
    fun `a stored amount always shows two decimals`() {
        assertEquals("35.00", AmountInput.fromMoney(Money(3_500)))
        assertEquals("0.05", AmountInput.fromMoney(Money(5)))
    }
}
