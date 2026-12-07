package com.revilla.labs.coinflow.core.domain.usecase

import com.revilla.labs.coinflow.core.model.BudgetScope
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.testing.data.aBudget
import com.revilla.labs.coinflow.core.testing.repository.FakeBudgetRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SaveBudgetUseCaseTest {

    private val budgetRepository = FakeBudgetRepository()
    private val saveBudget = SaveBudgetUseCase(budgetRepository)

    @Test
    fun `a new budget is stored and gets an id`() = runTest {
        val id = saveBudget(aBudget(id = 0, scope = BudgetScope.ForCategory(Category.FOOD), limit = 40_000))

        assertEquals(1L, id)
        assertEquals(listOf(aBudget(id = 1, scope = BudgetScope.ForCategory(Category.FOOD), limit = 40_000)), budgetRepository.savedBudgets)
    }

    @Test
    fun `saving a budget for the same month and scope replaces it`() = runTest {
        saveBudget(aBudget(id = 0, scope = BudgetScope.Overall, limit = 200_000))

        saveBudget(aBudget(id = 0, scope = BudgetScope.Overall, limit = 300_000))

        assertEquals(listOf(300_000L), budgetRepository.savedBudgets.map { budget -> budget.limit.minorUnits })
    }
}
