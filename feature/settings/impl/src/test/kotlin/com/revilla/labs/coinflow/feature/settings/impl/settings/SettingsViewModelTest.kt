package com.revilla.labs.coinflow.feature.settings.impl.settings

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.Observer
import com.revilla.labs.coinflow.core.domain.usecase.ObserveRecurringExpensesSummaryUseCase
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.model.RecurringExpensesSummary
import com.revilla.labs.coinflow.core.testing.MainDispatcherRule
import com.revilla.labs.coinflow.core.testing.data.aRecurringExpense
import com.revilla.labs.coinflow.core.testing.repository.FakeRecurringExpenseRepository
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
class SettingsViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val recurringExpenseRepository = FakeRecurringExpenseRepository()
    private val stateObserver = Observer<SettingsUiState> { }
    private lateinit var viewModel: SettingsViewModel

    private val uiState: SettingsUiState
        get() = viewModel.uiState.value!!

    @Before
    fun createViewModelAndObserveState() {
        viewModel = SettingsViewModel(ObserveRecurringExpensesSummaryUseCase(recurringExpenseRepository))
        viewModel.uiState.observeForever(stateObserver)
    }

    @After
    fun stopObservingState() {
        viewModel.uiState.removeObserver(stateObserver)
    }

    @Test
    fun `without recurring expenses the summary is empty and loaded`() {
        assertEquals(RecurringExpensesSummary(activeCount = 0, monthlyTotal = Money.ZERO), uiState.recurringExpenses)
        assertFalse(uiState.isLoading)
    }

    @Test
    fun `the summary shows the active recurring expenses`() = runTest {
        recurringExpenseRepository.addRecurringExpense(aRecurringExpense(id = 0, amount = 120_000))
        recurringExpenseRepository.addRecurringExpense(aRecurringExpense(id = 0, amount = 8_000, isPaused = true))

        assertEquals(RecurringExpensesSummary(activeCount = 1, monthlyTotal = Money(120_000)), uiState.recurringExpenses)
    }

    @Test
    fun `tapping recurring expenses navigates to their list`() = runTest {
        val events = collectEvents()

        viewModel.onAction(SettingsAction.RecurringExpensesClicked)

        assertEquals(listOf(SettingsEvent.NavigateToRecurringExpenses), events)
    }

    @Test
    fun `tapping back navigates back`() = runTest {
        val events = collectEvents()

        viewModel.onAction(SettingsAction.BackClicked)

        assertEquals(listOf(SettingsEvent.NavigateBack), events)
    }

    private fun TestScope.collectEvents(): List<SettingsEvent> {
        val events = mutableListOf<SettingsEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.events.toList(events) }
        return events
    }
}
