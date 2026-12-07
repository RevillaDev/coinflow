package com.revilla.labs.coinflow.feature.expense.impl.add

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AddExpenseViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val expenseRepository = FakeExpenseRepository()
    private val viewModel = AddExpenseViewModel(SaveExpenseUseCase(expenseRepository), TestCalendar.clock)

    private val uiState: AddExpenseUiState
        get() = viewModel.uiState.value!!

    @Test
    fun `the form starts empty, paid in cash and dated today`() {
        assertEquals(AddExpenseUiState(date = TestCalendar.today, isDateToday = true), uiState)
    }

    @Test
    fun `typed amounts are cleaned`() {
        viewModel.onAction(AddExpenseAction.AmountChanged("S/ 35,9"))

        assertEquals("35.9", uiState.amount)
    }

    @Test
    fun `save is enabled only with an amount and a category`() {
        viewModel.onAction(AddExpenseAction.AmountChanged("35.90"))
        val withAmountOnly = uiState.isSaveEnabled

        viewModel.onAction(AddExpenseAction.CategorySelected(Category.FOOD))

        assertFalse(withAmountOnly)
        assertTrue(uiState.isSaveEnabled)
    }

    @Test
    fun `the chosen category and payment method are shown as selected`() {
        viewModel.onAction(AddExpenseAction.CategorySelected(Category.TRANSPORT))
        viewModel.onAction(AddExpenseAction.PaymentMethodSelected(PaymentMethod.MOBILE_WALLET))

        assertEquals(Category.TRANSPORT, uiState.category)
        assertEquals(PaymentMethod.MOBILE_WALLET, uiState.paymentMethod)
    }

    @Test
    fun `tapping the date opens the date picker`() {
        viewModel.onAction(AddExpenseAction.DateClicked)

        assertTrue(uiState.isDatePickerVisible)
    }

    @Test
    fun `choosing a past date closes the picker and shows that date`() {
        viewModel.onAction(AddExpenseAction.DateClicked)

        viewModel.onAction(AddExpenseAction.DateSelected(TestCalendar.today.minusDays(3)))

        assertEquals(TestCalendar.today.minusDays(3), uiState.date)
        assertFalse(uiState.isDateToday)
        assertFalse(uiState.isDatePickerVisible)
    }

    @Test
    fun `a future date is ignored`() {
        viewModel.onAction(AddExpenseAction.DateClicked)

        viewModel.onAction(AddExpenseAction.DateSelected(TestCalendar.today.plusDays(1)))

        assertEquals(TestCalendar.today, uiState.date)
        assertTrue(uiState.isDatePickerVisible)
    }

    @Test
    fun `dismissing the date picker closes it`() {
        viewModel.onAction(AddExpenseAction.DateClicked)
        val wasOpen = uiState.isDatePickerVisible

        viewModel.onAction(AddExpenseAction.DatePickerDismissed)

        assertTrue(wasOpen)
        assertFalse(uiState.isDatePickerVisible)
    }

    @Test
    fun `saving a valid expense stores it and navigates back`() = runTest {
        val events = collectEvents()
        viewModel.onAction(AddExpenseAction.AmountChanged("12.50"))
        viewModel.onAction(AddExpenseAction.CategorySelected(Category.TRANSPORT))
        viewModel.onAction(AddExpenseAction.PaymentMethodSelected(PaymentMethod.CARD))
        viewModel.onAction(AddExpenseAction.DateSelected(TestCalendar.today.minusDays(1)))
        viewModel.onAction(AddExpenseAction.NoteChanged("  Taxi al trabajo "))

        viewModel.onAction(AddExpenseAction.SaveClicked)

        assertEquals(
            listOf(
                anExpense(
                    id = 1,
                    amount = 1_250,
                    category = Category.TRANSPORT,
                    paymentMethod = PaymentMethod.CARD,
                    date = TestCalendar.today.minusDays(1),
                    note = "Taxi al trabajo",
                ),
            ),
            expenseRepository.savedExpenses,
        )
        assertEquals(listOf(AddExpenseEvent.NavigateBack), events)
    }

    @Test
    fun `saving a zero amount shows an amount error and stores nothing`() {
        viewModel.onAction(AddExpenseAction.AmountChanged("0.00"))
        viewModel.onAction(AddExpenseAction.CategorySelected(Category.FOOD))

        viewModel.onAction(AddExpenseAction.SaveClicked)

        assertEquals(R.string.expense_form_error_amount_zero, uiState.amountErrorRes)
        assertTrue(expenseRepository.savedExpenses.isEmpty())
    }

    @Test
    fun `typing after an amount error clears it`() {
        viewModel.onAction(AddExpenseAction.AmountChanged("0"))
        viewModel.onAction(AddExpenseAction.CategorySelected(Category.FOOD))
        viewModel.onAction(AddExpenseAction.SaveClicked)
        val errorBeforeTyping = uiState.amountErrorRes

        viewModel.onAction(AddExpenseAction.AmountChanged("5"))

        assertEquals(R.string.expense_form_error_amount_zero, errorBeforeTyping)
        assertNull(uiState.amountErrorRes)
    }

    @Test
    fun `a failed save shows an error and lets the user try again`() = runTest {
        val events = collectEvents()
        expenseRepository.writeFailure = IOException("Disk full")
        viewModel.onAction(AddExpenseAction.AmountChanged("12.50"))
        viewModel.onAction(AddExpenseAction.CategorySelected(Category.FOOD))

        viewModel.onAction(AddExpenseAction.SaveClicked)

        assertEquals(listOf(AddExpenseEvent.ShowError(R.string.expense_form_error_saving)), events)
        assertFalse(uiState.isSaving)
        assertTrue(uiState.isSaveEnabled)
    }

    @Test
    fun `tapping back navigates back`() = runTest {
        val events = collectEvents()

        viewModel.onAction(AddExpenseAction.BackClicked)

        assertEquals(listOf(AddExpenseEvent.NavigateBack), events)
    }

    private fun TestScope.collectEvents(): List<AddExpenseEvent> {
        val events = mutableListOf<AddExpenseEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.events.toList(events) }
        return events
    }
}
