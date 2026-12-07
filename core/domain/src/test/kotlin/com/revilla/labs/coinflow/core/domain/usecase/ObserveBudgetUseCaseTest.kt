package com.revilla.labs.coinflow.core.domain.usecase

import com.revilla.labs.coinflow.core.model.BudgetScope
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.testing.data.TestCalendar
import com.revilla.labs.coinflow.core.testing.data.aBudget
import com.revilla.labs.coinflow.core.testing.repository.FakeBudgetRepository
import java.time.YearMonth
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ObserveBudgetUseCaseTest {

    private val budgetRepository = FakeBudgetRepository()
    private val observeBudget = ObserveBudgetUseCase(budgetRepository)

    private val month = TestCalendar.currentMonth

    @Test
    fun `a budget of the month is observed by its id`() = runTest {
        budgetRepository.saveBudget(aBudget(id = 0, month = month, scope = BudgetScope.Overall))
        val id = budgetRepository.saveBudget(aBudget(id = 0, month = month, scope = BudgetScope.ForCategory(Category.FOOD), limit = 40_000))

        assertEquals(
            aBudget(id = id, month = month, scope = BudgetScope.ForCategory(Category.FOOD), limit = 40_000),
            observeBudget(month, id).first(),
        )
    }

    @Test
    fun `a budget of another month is not found`() = runTest {
        val id = budgetRepository.saveBudget(aBudget(id = 0, month = YearMonth.of(2026, 11)))

        assertNull(observeBudget(month, id).first())
    }
}
