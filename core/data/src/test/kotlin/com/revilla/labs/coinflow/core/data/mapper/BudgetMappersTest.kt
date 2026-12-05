package com.revilla.labs.coinflow.core.data.mapper

import com.revilla.labs.coinflow.core.database.entity.BudgetEntity
import com.revilla.labs.coinflow.core.model.BudgetScope
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.testing.data.aBudget
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Test

class BudgetMappersTest {

    private val entity = BudgetEntity(
        id = 3,
        month = YearMonth.of(2026, 11),
        scope = BudgetScope.ForCategory(Category.LEISURE),
        limitMinorUnits = 20_000,
    )

    private val budget = aBudget(
        id = 3,
        month = YearMonth.of(2026, 11),
        scope = BudgetScope.ForCategory(Category.LEISURE),
        limit = 20_000,
    )

    @Test
    fun `a budget entity becomes a budget with every value`() {
        assertEquals(budget, entity.toBudget())
    }

    @Test
    fun `a budget becomes an entity with every value`() {
        assertEquals(entity, budget.toEntity())
    }
}
