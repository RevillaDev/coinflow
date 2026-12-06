package com.revilla.labs.coinflow.core.domain.usecase

import com.revilla.labs.coinflow.core.model.BudgetScope
import com.revilla.labs.coinflow.core.model.BudgetStatus
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.testing.data.aBudget
import com.revilla.labs.coinflow.core.testing.data.anExpense
import com.revilla.labs.coinflow.core.testing.repository.FakeBudgetRepository
import com.revilla.labs.coinflow.core.testing.repository.FakeExpenseRepository
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ObserveBudgetProgressUseCaseTest {

    private val budgetRepository = FakeBudgetRepository()
    private val expenseRepository = FakeExpenseRepository()
    private val observeBudgetProgress = ObserveBudgetProgressUseCase(budgetRepository, expenseRepository)

    private val december = YearMonth.of(2026, 12)

    @Test
    fun `a category budget counts only that category during the month`() = runTest {
        budgetRepository.saveBudget(aBudget(month = december, scope = BudgetScope.ForCategory(Category.FOOD)))
        expenseRepository.addExpense(anExpense(amount = 1_000, category = Category.FOOD, date = LocalDate.of(2026, 12, 1)))
        expenseRepository.addExpense(anExpense(amount = 2_500, category = Category.FOOD, date = LocalDate.of(2026, 12, 31)))
        expenseRepository.addExpense(anExpense(amount = 9_999, category = Category.FOOD, date = LocalDate.of(2026, 11, 30)))
        expenseRepository.addExpense(anExpense(amount = 900, category = Category.TRANSPORT, date = LocalDate.of(2026, 12, 6)))

        val progress = observeBudgetProgress(december).first()

        assertEquals(listOf(Money(3_500)), progress.map { budgetProgress -> budgetProgress.spent })
    }

    @Test
    fun `the overall budget counts every category during the month`() = runTest {
        budgetRepository.saveBudget(aBudget(month = december, scope = BudgetScope.Overall))
        expenseRepository.addExpense(anExpense(amount = 1_000, category = Category.FOOD, date = LocalDate.of(2026, 12, 2)))
        expenseRepository.addExpense(anExpense(amount = 5_000, category = Category.UTILITIES, date = LocalDate.of(2026, 12, 4)))
        expenseRepository.addExpense(anExpense(amount = 7_000, category = Category.LEISURE, date = LocalDate.of(2027, 1, 1)))

        val progress = observeBudgetProgress(december).first()

        assertEquals(listOf(Money(6_000)), progress.map { budgetProgress -> budgetProgress.spent })
    }

    @Test
    fun `a budget without expenses has nothing spent and is on track`() = runTest {
        budgetRepository.saveBudget(aBudget(month = december, scope = BudgetScope.ForCategory(Category.HEALTH)))

        val progress = observeBudgetProgress(december).first()

        assertEquals(
            listOf(Money.ZERO to BudgetStatus.ON_TRACK),
            progress.map { budgetProgress -> budgetProgress.spent to budgetProgress.status },
        )
    }

    @Test
    fun `each budget reports its status from what was spent`() = runTest {
        budgetRepository.saveBudget(aBudget(month = december, scope = BudgetScope.ForCategory(Category.FOOD), limit = 10_000))
        budgetRepository.saveBudget(aBudget(month = december, scope = BudgetScope.ForCategory(Category.SHOPPING), limit = 10_000))
        expenseRepository.addExpense(anExpense(amount = 9_000, category = Category.FOOD, date = LocalDate.of(2026, 12, 3)))
        expenseRepository.addExpense(anExpense(amount = 12_000, category = Category.SHOPPING, date = LocalDate.of(2026, 12, 3)))

        val progress = observeBudgetProgress(december).first()

        assertEquals(listOf(BudgetStatus.NEAR_LIMIT, BudgetStatus.OVER_BUDGET), progress.map { budgetProgress -> budgetProgress.status })
    }

    @Test
    fun `the overall budget comes first and category budgets follow the category order`() = runTest {
        budgetRepository.saveBudget(aBudget(month = december, scope = BudgetScope.ForCategory(Category.LEISURE)))
        budgetRepository.saveBudget(aBudget(month = december, scope = BudgetScope.Overall))
        budgetRepository.saveBudget(aBudget(month = december, scope = BudgetScope.ForCategory(Category.FOOD)))

        val progress = observeBudgetProgress(december).first()

        assertEquals(
            listOf(BudgetScope.Overall, BudgetScope.ForCategory(Category.FOOD), BudgetScope.ForCategory(Category.LEISURE)),
            progress.map { budgetProgress -> budgetProgress.budget.scope },
        )
    }

    @Test
    fun `budgets of other months are left out`() = runTest {
        budgetRepository.saveBudget(aBudget(month = YearMonth.of(2026, 11), limit = 100_000))
        budgetRepository.saveBudget(aBudget(month = december, limit = 150_000))

        val progress = observeBudgetProgress(december).first()

        assertEquals(listOf(Money(150_000)), progress.map { budgetProgress -> budgetProgress.budget.limit })
    }

    @Test
    fun `progress updates when an expense is added`() = runTest {
        budgetRepository.saveBudget(aBudget(month = december, scope = BudgetScope.Overall))
        expenseRepository.addExpense(anExpense(amount = 1_000, date = LocalDate.of(2026, 12, 2)))
        observeBudgetProgress(december).first()

        expenseRepository.addExpense(anExpense(amount = 500, date = LocalDate.of(2026, 12, 3)))

        assertEquals(listOf(Money(1_500)), observeBudgetProgress(december).first().map { budgetProgress -> budgetProgress.spent })
    }
}
