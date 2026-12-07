package com.revilla.labs.coinflow.feature.expense.impl.edit

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.revilla.labs.coinflow.core.domain.usecase.DeleteExpenseUseCase
import com.revilla.labs.coinflow.core.domain.usecase.ObserveExpenseUseCase
import com.revilla.labs.coinflow.core.domain.usecase.SaveExpenseUseCase
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.PaymentMethod
import com.revilla.labs.coinflow.core.testing.MainDispatcherRule
import com.revilla.labs.coinflow.core.testing.data.TestCalendar
import com.revilla.labs.coinflow.core.testing.data.anExpense
import com.revilla.labs.coinflow.core.testing.repository.FakeExpenseRepository
import com.revilla.labs.coinflow.feature.expense.impl.R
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
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class EditExpenseViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val expenseRepository = FakeExpenseRepository()
    private val storedDate = TestCalendar.today.minusDays(2)
    private var storedId = 0L
    private lateinit var viewModel: EditExpenseViewModel

    private val uiState: EditExpenseUiState
        get() = viewModel.uiState.value!!

    @Before
    fun storeExpenseAndCreateViewModel() = runTest {
        storedId = expenseRepository.addExpense(
            anExpense(
                id = 0,
                amount = 1_250,
                category = Category.TRANSPORT,
                paymentMethod = PaymentMethod.CARD,
                date = storedDate,
                note = "Taxi",
            ),
        )
        viewModel = createViewModel(storedId)
    }

    @Test
    fun `the form starts with the stored expense`() {
        assertEquals(
            EditExpenseUiState(
                amount = "12.50",
                category = Category.TRANSPORT,
                paymentMethod = PaymentMethod.CARD,
                date = storedDate,
                isDateToday = false,
                note = "Taxi",
                isLoading = false,
            ),
            uiState,
        )
    }

    @Test
    fun `a missing expense navigates back`() = runTest {
        val missing = createViewModel(expenseId = 99)
        val events = mutableListOf<EditExpenseEvent>()

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { missing.events.toList(events) }

        assertEquals(listOf(EditExpenseEvent.NavigateBack), events)
    }

    @Test
    fun `typed amounts are cleaned`() {
        viewModel.onAction(EditExpenseAction.AmountChanged("S/ 18,9"))

        assertEquals("18.9", uiState.amount)
    }

    @Test
    fun `a future date is ignored`() {
        viewModel.onAction(EditExpenseAction.DateClicked)

        viewModel.onAction(EditExpenseAction.DateSelected(TestCalendar.today.plusDays(1)))

        assertEquals(storedDate, uiState.date)
        assertTrue(uiState.isDatePickerVisible)
    }

    @Test
    fun `saving the changes updates the expense, keeps its id and navigates back`() = runTest {
        val events = collectEvents()
        viewModel.onAction(EditExpenseAction.AmountChanged("18.00"))
        viewModel.onAction(EditExpenseAction.CategorySelected(Category.LEISURE))
        viewModel.onAction(EditExpenseAction.PaymentMethodSelected(PaymentMethod.MOBILE_WALLET))
        viewModel.onAction(EditExpenseAction.DateSelected(TestCalendar.today))
        viewModel.onAction(EditExpenseAction.NoteChanged(" Cine "))

        viewModel.onAction(EditExpenseAction.SaveClicked)

        assertEquals(
            listOf(
                anExpense(
                    id = storedId,
                    amount = 1_800,
                    category = Category.LEISURE,
                    paymentMethod = PaymentMethod.MOBILE_WALLET,
                    date = TestCalendar.today,
                    note = "Cine",
                ),
            ),
            expenseRepository.savedExpenses,
        )
        assertEquals(listOf(EditExpenseEvent.NavigateBack), events)
    }

    @Test
    fun `saving a zero amount shows an amount error and keeps the stored expense`() {
        viewModel.onAction(EditExpenseAction.AmountChanged("0"))

        viewModel.onAction(EditExpenseAction.SaveClicked)

        assertEquals(R.string.expense_form_error_amount_zero, uiState.amountErrorRes)
        assertEquals(1_250L, expenseRepository.savedExpenses.single().amount.minorUnits)
    }

    @Test
    fun `a failed save shows an error and lets the user try again`() = runTest {
        val events = collectEvents()
        expenseRepository.writeFailure = IOException("Disk full")

        viewModel.onAction(EditExpenseAction.SaveClicked)

        assertEquals(listOf(EditExpenseEvent.ShowError(R.string.expense_form_error_saving)), events)
        assertTrue(uiState.isSaveEnabled)
    }

    @Test
    fun `tapping delete asks for confirmation`() {
        viewModel.onAction(EditExpenseAction.DeleteClicked)

        assertTrue(uiState.isDeleteConfirmationVisible)
    }

    @Test
    fun `confirming the deletion removes the expense and navigates back`() = runTest {
        val events = collectEvents()
        viewModel.onAction(EditExpenseAction.DeleteClicked)

        viewModel.onAction(EditExpenseAction.DeleteConfirmed)

        assertTrue(expenseRepository.savedExpenses.isEmpty())
        assertFalse(uiState.isDeleteConfirmationVisible)
        assertEquals(listOf(EditExpenseEvent.NavigateBack), events)
    }

    @Test
    fun `dismissing the confirmation keeps the expense`() {
        viewModel.onAction(EditExpenseAction.DeleteClicked)
        val wasAsking = uiState.isDeleteConfirmationVisible

        viewModel.onAction(EditExpenseAction.DeleteDismissed)

        assertTrue(wasAsking)
        assertFalse(uiState.isDeleteConfirmationVisible)
        assertEquals(1, expenseRepository.savedExpenses.size)
    }

    @Test
    fun `a failed deletion shows an error and keeps the expense`() = runTest {
        val events = collectEvents()
        expenseRepository.writeFailure = IOException("Disk full")
        viewModel.onAction(EditExpenseAction.DeleteClicked)

        viewModel.onAction(EditExpenseAction.DeleteConfirmed)

        assertEquals(listOf(EditExpenseEvent.ShowError(R.string.edit_expense_error_deleting)), events)
        assertEquals(1, expenseRepository.savedExpenses.size)
    }

    @Test
    fun `tapping back navigates back`() = runTest {
        val events = collectEvents()

        viewModel.onAction(EditExpenseAction.BackClicked)

        assertEquals(listOf(EditExpenseEvent.NavigateBack), events)
    }

    private fun createViewModel(expenseId: Long) = EditExpenseViewModel(
        expenseId = expenseId,
        observeExpense = ObserveExpenseUseCase(expenseRepository),
        saveExpense = SaveExpenseUseCase(expenseRepository),
        deleteExpense = DeleteExpenseUseCase(expenseRepository),
        clock = TestCalendar.clock,
    )

    private fun TestScope.collectEvents(): List<EditExpenseEvent> {
        val events = mutableListOf<EditExpenseEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.events.toList(events) }
        return events
    }
}
