package com.revilla.labs.coinflow.core.data.repository

import com.revilla.labs.coinflow.core.data.fake.FakeBudgetDao
import com.revilla.labs.coinflow.core.database.entity.BudgetEntity
import com.revilla.labs.coinflow.core.model.BudgetScope
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.testing.data.aBudget
import java.time.YearMonth
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class RoomBudgetRepositoryTest {

    private val budgetDao = FakeBudgetDao()
    private val repository = RoomBudgetRepository(budgetDao)

    private val november = YearMonth.of(2026, 11)
    private val december = YearMonth.of(2026, 12)

    @Test
    fun `budgets are observed only for the given month`() = runTest {
        budgetDao.save(entity(month = november, limitMinorUnits = 100_000))
        budgetDao.save(entity(month = december, limitMinorUnits = 150_000))

        assertEquals(
            listOf(aBudget(id = 2, month = december, limit = 150_000)),
            repository.observeBudgets(december).first(),
        )
    }

    @Test
    fun `a saved budget is stored with its id`() = runTest {
        val id = repository.saveBudget(aBudget(id = 0, scope = BudgetScope.ForCategory(Category.FOOD), limit = 40_000))

        assertEquals(1L, id)
        assertEquals(
            listOf(entity(id = 1, scope = BudgetScope.ForCategory(Category.FOOD), limitMinorUnits = 40_000)),
            budgetDao.storedBudgets,
        )
    }

    @Test
    fun `a deleted budget is removed`() = runTest {
        val keptId = budgetDao.save(entity(scope = BudgetScope.Overall))
        val deletedId = budgetDao.save(entity(scope = BudgetScope.ForCategory(Category.SHOPPING)))

        repository.deleteBudget(deletedId)

        assertEquals(listOf(keptId), budgetDao.storedBudgets.map { budget -> budget.id })
    }

    private fun entity(
        id: Long = 0,
        month: YearMonth = december,
        scope: BudgetScope = BudgetScope.Overall,
        limitMinorUnits: Long = 150_000,
    ) = BudgetEntity(
        id = id,
        month = month,
        scope = scope,
        limitMinorUnits = limitMinorUnits,
    )
}
