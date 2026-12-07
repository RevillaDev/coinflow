package com.revilla.labs.coinflow.feature.budgets.impl.form

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.revilla.labs.coinflow.core.domain.usecase.DeleteBudgetUseCase
import com.revilla.labs.coinflow.core.domain.usecase.ObserveBudgetUseCase
import com.revilla.labs.coinflow.core.domain.usecase.SaveBudgetUseCase
import com.revilla.labs.coinflow.core.model.BudgetScope
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.testing.MainDispatcherRule
import com.revilla.labs.coinflow.core.testing.data.TestCalendar
import com.revilla.labs.coinflow.core.testing.data.aBudget
import com.revilla.labs.coinflow.core.testing.repository.FakeBudgetRepository
import com.revilla.labs.coinflow.feature.budgets.impl.R
import java.io.IOException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BudgetFormViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val budgetRepository = FakeBudgetRepository()
    private lateinit var viewModel: BudgetFormViewModel

    private val uiState: BudgetFormUiState
        get() = viewModel.uiState.value!!

    @Test
    fun `a new budget starts as an overall budget for the current month`() {
        viewModel = createViewModel(budgetId = null)

        assertEquals(BudgetFormUiState(month = TestCalendar.currentMonth, isLoading = false), uiState)
    }

    @Test
    fun `editing starts with the stored budget`() = runTest {
        val id = storeFoodBudget()

        viewModel = createViewModel(budgetId = id)

        assertEquals(
            BudgetFormUiState(
                isEditing = true,
                month = TestCalendar.currentMonth,
                scope = BudgetScope.ForCategory(Category.FOOD),
                limit = "400.00",
                isLoading = false,
            ),
            uiState,
        )
    }

    @Test
    fun `editing a missing budget navigates back`() = runTest {
        viewModel = createViewModel(budgetId = 99)

        val events = collectEvents()

        assertEquals(listOf(BudgetFormEvent.NavigateBack), events)
    }

    @Test
    fun `choosing a category shows it selected`() {
        viewModel = createViewModel(budgetId = null)

        viewModel.onAction(BudgetFormAction.ScopeSelected(BudgetScope.ForCategory(Category.LEISURE)))

        assertEquals(BudgetScope.ForCategory(Category.LEISURE), uiState.scope)
    }

    @Test
    fun `typed limits are cleaned`() {
        viewModel = createViewModel(budgetId = null)

        viewModel.onAction(BudgetFormAction.LimitChanged("S/ 1500"))

        assertEquals("1500", uiState.limit)
    }

    @Test
    fun `saving a new budget stores it for the current month and navigates back`() = runTest {
        viewModel = createViewModel(budgetId = null)
        val events = collectEvents()
        viewModel.onAction(BudgetFormAction.ScopeSelected(BudgetScope.ForCategory(Category.TRANSPORT)))
        viewModel.onAction(BudgetFormAction.LimitChanged("400"))

        viewModel.onAction(BudgetFormAction.SaveClicked)

        assertEquals(
            listOf(aBudget(id = 1, month = TestCalendar.currentMonth, scope = BudgetScope.ForCategory(Category.TRANSPORT), limit = 40_000)),
            budgetRepository.savedBudgets,
        )
        assertEquals(listOf(BudgetFormEvent.NavigateBack), events)
    }

    @Test
    fun `saving an edited budget keeps its scope and month with the new limit`() = runTest {
        val id = storeFoodBudget()
        viewModel = createViewModel(budgetId = id)

        viewModel.onAction(BudgetFormAction.LimitChanged("550"))
        viewModel.onAction(BudgetFormAction.SaveClicked)

        assertEquals(
            listOf(BudgetScope.ForCategory(Category.FOOD) to 55_000L),
            budgetRepository.savedBudgets.map { budget -> budget.scope to budget.limit.minorUnits },
        )
    }

    @Test
    fun `saving a zero limit shows an error and stores nothing`() {
        viewModel = createViewModel(budgetId = null)
        viewModel.onAction(BudgetFormAction.LimitChanged("0"))

        viewModel.onAction(BudgetFormAction.SaveClicked)

        assertEquals(R.string.budget_form_error_limit_zero, uiState.limitErrorRes)
        assertTrue(budgetRepository.savedBudgets.isEmpty())
    }

    @Test
    fun `a failed save shows an error and lets the user try again`() = runTest {
        viewModel = createViewModel(budgetId = null)
        val events = collectEvents()
        budgetRepository.writeFailure = IOException("Disk full")
        viewModel.onAction(BudgetFormAction.LimitChanged("400"))

        viewModel.onAction(BudgetFormAction.SaveClicked)

        assertEquals(listOf(BudgetFormEvent.ShowError(R.string.budget_form_error_saving)), events)
        assertTrue(uiState.isSaveEnabled)
    }

    @Test
    fun `confirming the deletion removes the budget and navigates back`() = runTest {
        val id = storeFoodBudget()
        viewModel = createViewModel(budgetId = id)
        val events = collectEvents()
        viewModel.onAction(BudgetFormAction.DeleteClicked)
        val wasAsking = uiState.isDeleteConfirmationVisible

        viewModel.onAction(BudgetFormAction.DeleteConfirmed)

        assertTrue(wasAsking)
        assertTrue(budgetRepository.savedBudgets.isEmpty())
        assertEquals(listOf(BudgetFormEvent.NavigateBack), events)
    }

    @Test
    fun `dismissing the confirmation keeps the budget`() = runTest {
        val id = storeFoodBudget()
        viewModel = createViewModel(budgetId = id)
        viewModel.onAction(BudgetFormAction.DeleteClicked)
        val wasAsking = uiState.isDeleteConfirmationVisible

        viewModel.onAction(BudgetFormAction.DeleteDismissed)

        assertTrue(wasAsking)
        assertFalse(uiState.isDeleteConfirmationVisible)
        assertEquals(1, budgetRepository.savedBudgets.size)
    }

    @Test
    fun `tapping back navigates back`() = runTest {
        viewModel = createViewModel(budgetId = null)
        val events = collectEvents()

        viewModel.onAction(BudgetFormAction.BackClicked)

        assertEquals(listOf(BudgetFormEvent.NavigateBack), events)
    }

    private suspend fun storeFoodBudget(): Long = budgetRepository.saveBudget(
        aBudget(id = 0, month = TestCalendar.currentMonth, scope = BudgetScope.ForCategory(Category.FOOD), limit = 40_000),
    )

    private fun createViewModel(budgetId: Long?) = BudgetFormViewModel(
        budgetId = budgetId,
        observeBudget = ObserveBudgetUseCase(budgetRepository),
        saveBudget = SaveBudgetUseCase(budgetRepository),
        deleteBudget = DeleteBudgetUseCase(budgetRepository),
        clock = TestCalendar.clock,
    )

    private fun TestScope.collectEvents(): List<BudgetFormEvent> {
        val events = mutableListOf<BudgetFormEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.events.toList(events) }
        return events
    }
}
