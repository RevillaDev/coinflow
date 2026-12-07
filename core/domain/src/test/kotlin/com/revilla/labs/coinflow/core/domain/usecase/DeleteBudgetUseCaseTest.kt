package com.revilla.labs.coinflow.core.domain.usecase

import com.revilla.labs.coinflow.core.model.BudgetScope
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.testing.data.aBudget
import com.revilla.labs.coinflow.core.testing.repository.FakeBudgetRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class DeleteBudgetUseCaseTest {

    private val budgetRepository = FakeBudgetRepository()
    private val deleteBudget = DeleteBudgetUseCase(budgetRepository)

    @Test
    fun `deleting a budget removes only that budget`() = runTest {
        val keptId = budgetRepository.saveBudget(aBudget(id = 0, scope = BudgetScope.Overall))
        val deletedId = budgetRepository.saveBudget(aBudget(id = 0, scope = BudgetScope.ForCategory(Category.LEISURE)))

        deleteBudget(deletedId)

        assertEquals(listOf(keptId), budgetRepository.savedBudgets.map { budget -> budget.id })
    }
}
