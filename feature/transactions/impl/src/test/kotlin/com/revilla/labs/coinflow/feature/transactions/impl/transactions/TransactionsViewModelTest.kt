package com.revilla.labs.coinflow.feature.transactions.impl.transactions

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.Observer
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.testing.MainDispatcherRule
import com.revilla.labs.coinflow.core.testing.data.TestCalendar
import com.revilla.labs.coinflow.core.testing.data.anExpense
import com.revilla.labs.coinflow.core.testing.repository.FakeExpenseRepository
import com.revilla.labs.coinflow.feature.transactions.impl.domain.ObserveTransactionsUseCase
import java.time.LocalDate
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
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TransactionsViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val expenseRepository = FakeExpenseRepository()
    private val stateObserver = Observer<TransactionsUiState> { }
    private lateinit var viewModel: TransactionsViewModel

    private val friday = LocalDate.of(2026, 12, 4)
    private val saturday = LocalDate.of(2026, 12, 5)

    private val uiState: TransactionsUiState
        get() = viewModel.uiState.value!!

    @Before
    fun createViewModelAndObserveState() = runTest {
        expenseRepository.addExpense(anExpense(amount = 1_200, note = "Taxi", category = Category.TRANSPORT, date = saturday))
        expenseRepository.addExpense(anExpense(amount = 1_500, note = "Menú", category = Category.FOOD, date = saturday))
        expenseRepository.addExpense(anExpense(amount = 350, note = "Bus", category = Category.TRANSPORT, date = friday))
        viewModel = TransactionsViewModel(ObserveTransactionsUseCase(expenseRepository), TestCalendar.clock)
        viewModel.uiState.observeForever(stateObserver)
    }

    @After
    fun stopObservingState() {
        viewModel.uiState.removeObserver(stateObserver)
    }

    @Test
    fun `the history starts with every expense, no search and no category`() {
        assertEquals("", uiState.query)
        assertNull(uiState.selectedCategory)
        assertEquals(3, uiState.count)
        assertEquals(TestCalendar.today, uiState.today)
        assertFalse(uiState.isLoading)
    }

    @Test
    fun `days and totals come from the history`() {
        assertEquals(listOf(saturday, friday), uiState.days.map { day -> day.date })
        assertEquals(listOf(Money(2_700), Money(350)), uiState.days.map { day -> day.total })
        assertEquals(Money(3_050), uiState.total)
    }

    @Test
    fun `typing a search keeps the text and shows the matching expenses`() {
        viewModel.onAction(TransactionsAction.QueryChanged("taxi"))

        assertEquals("taxi", uiState.query)
        assertEquals(listOf("Taxi"), uiState.days.flatMap { day -> day.expenses.map { expense -> expense.note } })
    }

    @Test
    fun `choosing a category shows it selected and keeps only its expenses`() {
        viewModel.onAction(TransactionsAction.CategorySelected(Category.TRANSPORT))

        assertEquals(Category.TRANSPORT, uiState.selectedCategory)
        assertEquals(listOf("Taxi", "Bus"), uiState.days.flatMap { day -> day.expenses.map { expense -> expense.note } })
    }

    @Test
    fun `choosing all categories shows every expense again`() {
        viewModel.onAction(TransactionsAction.CategorySelected(Category.FOOD))
        val countWithFood = uiState.count

        viewModel.onAction(TransactionsAction.CategorySelected(null))

        assertEquals(1, countWithFood)
        assertNull(uiState.selectedCategory)
        assertEquals(3, uiState.count)
    }

    @Test
    fun `a new expense appears by itself`() = runTest {
        val countBefore = uiState.count

        expenseRepository.addExpense(anExpense(note = "Cine", category = Category.LEISURE, date = saturday))

        assertEquals(3, countBefore)
        assertEquals(4, uiState.count)
    }

    @Test
    fun `tapping an expense navigates to edit it`() = runTest {
        val events = collectEvents()

        viewModel.onAction(TransactionsAction.TransactionClicked(expenseId = 2))

        assertEquals(listOf(TransactionsEvent.NavigateToEditExpense(expenseId = 2)), events)
    }

    private fun TestScope.collectEvents(): List<TransactionsEvent> {
        val events = mutableListOf<TransactionsEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.events.toList(events) }
        return events
    }
}
