package com.revilla.labs.coinflow.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MoneyTest {

    @Test
    fun `adding two amounts sums their minor units`() {
        val total = Money(3590) + Money(1210)

        assertEquals(Money(4800), total)
    }

    @Test
    fun `subtracting a larger amount gives a negative amount`() {
        val remaining = Money(40000) - Money(41200)

        assertEquals(Money(-1200), remaining)
    }

    @Test
    fun `amounts are ordered by their minor units`() {
        assertTrue(Money(1500) > Money(1200))
        assertTrue(Money(-100) < Money.ZERO)
    }

    @Test
    fun `sum of amounts adds every amount`() {
        val amounts = listOf(Money(2100), Money(1500), Money(1200))

        assertEquals(Money(4800), amounts.sum())
    }

    @Test
    fun `sum of no amounts is zero`() {
        assertEquals(Money.ZERO, emptyList<Money>().sum())
    }
}
