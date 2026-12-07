package com.revilla.labs.coinflow.feature.budgets.impl.budgets

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.Observer
import com.revilla.labs.coinflow.core.domain.usecase.ObserveBudgetProgressUseCase
import com.revilla.labs.coinflow.core.model.BudgetScope
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.testing.MainDispatcherRule
import com.revilla.labs.coinflow.core.testing.data.TestCalendar
import com.revilla.labs.coinflow.core.testing.data.aBudget
import com.revilla.labs.coinflow.core.testing.data.anExpense
import com.revilla.labs.coinflow.core.testing.repository.FakeBudgetRepository
import com.revilla.labs.coinflow.core.testing.repository.FakeExpenseRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BudgetsViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val budgetRepository = FakeBudgetRepository()
    private val expenseRepository = FakeExpenseRepository()
    private val stateObserver = Observer<BudgetsUiState> { }
    private lateinit var viewModel: BudgetsViewModel

    private val uiState: BudgetsUiState
        get() = viewModel.uiState.value!!

    @Before
    fun createViewModelAndObserveState() {
        viewModel = BudgetsViewModel(ObserveBudgetProgressUseCase(budgetRepository, expenseRepository), TestCalendar.clock)
        viewModel.uiState.observeForever(stateObserver)
    }

    @After
    fun stopObservingState() {
        viewModel.uiState.removeObserver(stateObserver)
    }

    @Test
    fun `a month without budgets shows nothing to track`() {
        assertEquals(TestCalendar.currentMonth, uiState.month)
        assertNull(uiState.overall)
        assertTrue(uiState.categoryBudgets.isEmpty())
        assertFalse(uiState.isLoading)
    }

    @Test
    fun `the overall budget is shown apart from the category budgets`() = runTest {
        budgetRepository.saveBudget(aBudget(scope = BudgetScope.Overall, limit = 300_000))
        budgetRepository.saveBudget(aBudget(scope = BudgetScope.ForCategory(Category.FOOD), limit = 90_000))
        expenseRepository.addExpense(anExpense(amount = 74_230, category = Category.FOOD))

        assertEquals(Money(300_000), uiState.overall?.budget?.limit)
        assertEquals(Money(74_230), uiState.overall?.spent)
        assertEquals(listOf(BudgetScope.ForCategory(Category.FOOD)), uiState.categoryBudgets.map { progress -> progress.budget.scope })
    }

    @Test
    fun `category budgets follow the category order with what was spent`() = runTest {
        budgetRepository.saveBudget(aBudget(scope = BudgetScope.ForCategory(Category.LEISURE), limit = 35_000))
        budgetRepository.saveBudget(aBudget(scope = BudgetScope.ForCategory(Category.TRANSPORT), limit = 40_000))
        expenseRepository.addExpense(anExpense(amount = 14_000, category = Category.LEISURE))

        assertEquals(
            listOf(Category.TRANSPORT to Money.ZERO, Category.LEISURE to Money(14_000)),
            uiState.categoryBudgets.map { progress ->
                (progress.budget.scope as BudgetScope.ForCategory).category to progress.spent
            },
        )
    }

    @Test
    fun `category budgets are counted by status`() = runTest {
        budgetRepository.saveBudget(aBudget(scope = BudgetScope.Overall, limit = 10_000))
        budgetRepository.saveBudget(aBudget(scope = BudgetScope.ForCategory(Category.FOOD), limit = 10_000))
        budgetRepository.saveBudget(aBudget(scope = BudgetScope.ForCategory(Category.TRANSPORT), limit = 10_000))
        budgetRepository.saveBudget(aBudget(scope = BudgetScope.ForCategory(Category.HEALTH), limit = 10_000))
        budgetRepository.saveBudget(aBudget(scope = BudgetScope.ForCategory(Category.LEISURE), limit = 10_000))
        expenseRepository.addExpense(anExpense(amount = 12_000, category = Category.FOOD))
        expenseRepository.addExpense(anExpense(amount = 9_000, category = Category.TRANSPORT))
        expenseRepository.addExpense(anExpense(amount = 1_000, category = Category.HEALTH))

        assertEquals(1, uiState.overBudgetCount)
        assertEquals(1, uiState.nearLimitCount)
        assertEquals(2, uiState.onTrackCount)
    }

    @Test
    fun `a new expense updates the budgets by itself`() = runTest {
        budgetRepository.saveBudget(aBudget(scope = BudgetScope.Overall, limit = 300_000))
        val spentBefore = uiState.overall?.spent

        expenseRepository.addExpense(anExpense(amount = 5_000))

        assertEquals(Money.ZERO, spentBefore)
        assertEquals(Money(5_000), uiState.overall?.spent)
    }

    @Test
    fun `tapping add budget navigates to the new budget form`() = runTest {
        val events = collectEvents()

        viewModel.onAction(BudgetsAction.AddBudgetClicked)

        assertEquals(listOf(BudgetsEvent.NavigateToAddBudget), events)
    }

    @Test
    fun `tapping a budget navigates to edit it`() = runTest {
        val events = collectEvents()

        viewModel.onAction(BudgetsAction.BudgetClicked(budgetId = 3))

        assertEquals(listOf(BudgetsEvent.NavigateToEditBudget(budgetId = 3)), events)
    }

    private fun TestScope.collectEvents(): List<BudgetsEvent> {
        val events = mutableListOf<BudgetsEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.events.toList(events) }
        return events
    }
}
