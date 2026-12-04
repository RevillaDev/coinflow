package com.revilla.labs.coinflow.core.model

import org.junit.Assert.assertEquals
import org.junit.Test

class BudgetStatusTest {

    @Test
    fun `spending below 85 percent of the limit is on track`() {
        val status = BudgetStatus.of(spent = Money(73_830), limit = Money(90_000))

        assertEquals(BudgetStatus.ON_TRACK, status)
    }

    @Test
    fun `spending exactly 85 percent of the limit is near the limit`() {
        val status = BudgetStatus.of(spent = Money(76_500), limit = Money(90_000))

        assertEquals(BudgetStatus.NEAR_LIMIT, status)
    }

    @Test
    fun `spending exactly the limit is near the limit`() {
        val status = BudgetStatus.of(spent = Money(45_000), limit = Money(45_000))

        assertEquals(BudgetStatus.NEAR_LIMIT, status)
    }

    @Test
    fun `spending above the limit is over budget`() {
        val status = BudgetStatus.of(spent = Money(41_200), limit = Money(40_000))

        assertEquals(BudgetStatus.OVER_BUDGET, status)
    }

    @Test
    fun `any spending with a zero limit is over budget`() {
        val status = BudgetStatus.of(spent = Money(100), limit = Money.ZERO)

        assertEquals(BudgetStatus.OVER_BUDGET, status)
    }

    @Test
    fun `no spending with a zero limit is on track`() {
        val status = BudgetStatus.of(spent = Money.ZERO, limit = Money.ZERO)

        assertEquals(BudgetStatus.ON_TRACK, status)
    }
}
