package com.revilla.labs.coinflow.feature.recurring.impl.list

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.Observer
import com.revilla.labs.coinflow.core.domain.usecase.ObserveRecurringExpensesOverviewUseCase
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.model.RecurringExpense
import com.revilla.labs.coinflow.core.testing.MainDispatcherRule
import com.revilla.labs.coinflow.core.testing.data.TestCalendar
import com.revilla.labs.coinflow.core.testing.data.aRecurringExpense
import com.revilla.labs.coinflow.core.testing.repository.FakeRecurringExpenseRepository
import java.time.YearMonth
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RecurringExpensesViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val recurringExpenseRepository = FakeRecurringExpenseRepository()
    private val stateObserver = Observer<RecurringExpensesUiState> { }
    private lateinit var viewModel: RecurringExpensesViewModel

    private val november = YearMonth.of(2026, 11)

    private val uiState: RecurringExpensesUiState
        get() = viewModel.uiState.value!!

    @Before
    fun createViewModelAndObserveState() {
        viewModel = RecurringExpensesViewModel(
            ObserveRecurringExpensesOverviewUseCase(recurringExpenseRepository, TestCalendar.clock),
        )
        viewModel.uiState.observeForever(stateObserver)
    }

    @After
    fun stopObservingState() {
        viewModel.uiState.removeObserver(stateObserver)
    }

    @Test
    fun `without recurring expenses the list is empty and loaded`() {
        assertEquals(
            RecurringExpensesUiState(today = TestCalendar.today, isLoading = false),
            uiState,
        )
    }

    @Test
    fun `the list shows the overview of the recurring expenses`() = runTest {
        add(aRecurringExpense(name = "Internet", amount = 8_990, dayOfMonth = 15, lastRegisteredMonth = november))
        add(aRecurringExpense(name = "Pasaje", amount = 8_000, isPaused = true))
        add(aRecurringExpense(name = "Streaming", amount = 4_490, dayOfMonth = 10, lastRegisteredMonth = november))

        assertEquals(Money(13_480), uiState.monthlyTotal)
        assertEquals(2, uiState.activeCount)
        assertEquals(5L, uiState.daysUntilNextCharge)
        assertEquals(listOf("Streaming", "Internet", "Pasaje"), uiState.recurringExpenses.map(RecurringExpense::name))
        assertFalse(uiState.isLoading)
    }

    @Test
    fun `the list follows changes to the recurring expenses`() = runTest {
        add(aRecurringExpense(amount = 3_990))

        assertEquals(1, uiState.activeCount)
        assertEquals(Money(3_990), uiState.monthlyTotal)
    }

    @Test
    fun `tapping back navigates back`() = runTest {
        val events = collectEvents()

        viewModel.onAction(RecurringExpensesAction.BackClicked)

        assertEquals(listOf(RecurringExpensesEvent.NavigateBack), events)
    }

    @Test
    fun `tapping add navigates to a new recurring expense`() = runTest {
        val events = collectEvents()

        viewModel.onAction(RecurringExpensesAction.AddClicked)

        assertEquals(listOf(RecurringExpensesEvent.NavigateToNewRecurringExpense), events)
    }

    @Test
    fun `tapping a recurring expense navigates to edit it`() = runTest {
        val events = collectEvents()

        viewModel.onAction(RecurringExpensesAction.RecurringExpenseClicked(recurringExpenseId = 7))

        assertEquals(listOf(RecurringExpensesEvent.NavigateToEditRecurringExpense(recurringExpenseId = 7)), events)
    }

    private suspend fun add(recurringExpense: RecurringExpense) {
        recurringExpenseRepository.addRecurringExpense(recurringExpense)
    }

    private fun TestScope.collectEvents(): List<RecurringExpensesEvent> {
        val events = mutableListOf<RecurringExpensesEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.events.toList(events) }
        return events
    }
}
