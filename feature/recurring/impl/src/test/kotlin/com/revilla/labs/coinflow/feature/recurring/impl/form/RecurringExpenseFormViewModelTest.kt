package com.revilla.labs.coinflow.feature.recurring.impl.form

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.Observer
import com.revilla.labs.coinflow.core.domain.usecase.DeleteRecurringExpenseUseCase
import com.revilla.labs.coinflow.core.domain.usecase.ObserveRecurringExpenseUseCase
import com.revilla.labs.coinflow.core.domain.usecase.RegisterDueRecurringExpensesUseCase
import com.revilla.labs.coinflow.core.domain.usecase.SaveRecurringExpenseUseCase
import com.revilla.labs.coinflow.core.domain.usecase.SetRecurringExpensePausedUseCase
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.model.PaymentMethod
import com.revilla.labs.coinflow.core.model.RecurringExpense
import com.revilla.labs.coinflow.core.testing.MainDispatcherRule
import com.revilla.labs.coinflow.core.testing.data.TestCalendar
import com.revilla.labs.coinflow.core.testing.data.aRecurringExpense
import com.revilla.labs.coinflow.core.testing.repository.FakeExpenseRepository
import com.revilla.labs.coinflow.core.testing.repository.FakeRecurringExpenseRepository
import com.revilla.labs.coinflow.feature.recurring.impl.R
import java.io.IOException
import java.time.LocalDate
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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RecurringExpenseFormViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val recurringExpenseRepository = FakeRecurringExpenseRepository()
    private val expenseRepository = FakeExpenseRepository()
    private val stateObserver = Observer<RecurringExpenseFormUiState> { }
    private lateinit var viewModel: RecurringExpenseFormViewModel

    private val november = YearMonth.of(2026, 11)
    private val december = TestCalendar.currentMonth

    private val uiState: RecurringExpenseFormUiState
        get() = viewModel.uiState.value!!

    @After
    fun stopObservingState() {
        if (::viewModel.isInitialized) viewModel.uiState.removeObserver(stateObserver)
    }

    @Test
    fun `a new recurring expense starts empty with today's day`() {
        createViewModel(recurringExpenseId = null)

        assertEquals(
            RecurringExpenseFormUiState(dayOfMonth = 5, nextChargeDate = LocalDate.of(2026, 12, 5), isLoading = false),
            uiState,
        )
        assertFalse(uiState.isSaveEnabled)
    }

    @Test
    fun `filling amount, category and name enables saving`() {
        createViewModel(recurringExpenseId = null)

        fillStreaming()

        assertEquals("44.90", uiState.amount)
        assertEquals(Category.LEISURE, uiState.category)
        assertEquals("Streaming", uiState.name)
        assertTrue(uiState.isSaveEnabled)
    }

    @Test
    fun `a blank name keeps saving disabled`() {
        createViewModel(recurringExpenseId = null)
        fillStreaming()

        viewModel.onAction(RecurringExpenseFormAction.NameChanged("   "))

        assertFalse(uiState.isSaveEnabled)
    }

    @Test
    fun `tapping the day shows the picker and dismissing hides it`() {
        createViewModel(recurringExpenseId = null)

        viewModel.onAction(RecurringExpenseFormAction.DayClicked)
        assertTrue(uiState.isDayPickerVisible)

        viewModel.onAction(RecurringExpenseFormAction.DayPickerDismissed)
        assertFalse(uiState.isDayPickerVisible)
    }

    @Test
    fun `a day still ahead charges first this month`() {
        createViewModel(recurringExpenseId = null)
        viewModel.onAction(RecurringExpenseFormAction.DayClicked)

        viewModel.onAction(RecurringExpenseFormAction.DaySelected(10))

        assertEquals(10, uiState.dayOfMonth)
        assertFalse(uiState.isDayPickerVisible)
        assertEquals(LocalDate.of(2026, 12, 10), uiState.nextChargeDate)
    }

    @Test
    fun `a day that already passed charges first next month`() {
        createViewModel(recurringExpenseId = null)

        viewModel.onAction(RecurringExpenseFormAction.DaySelected(3))

        assertEquals(LocalDate.of(2027, 1, 3), uiState.nextChargeDate)
    }

    @Test
    fun `choosing a payment method shows it selected`() {
        createViewModel(recurringExpenseId = null)

        viewModel.onAction(RecurringExpenseFormAction.PaymentMethodSelected(PaymentMethod.CARD))

        assertEquals(PaymentMethod.CARD, uiState.paymentMethod)
    }

    @Test
    fun `saving a new recurring expense stores it and navigates back`() = runTest {
        createViewModel(recurringExpenseId = null)
        val events = collectEvents()
        fillStreaming()
        viewModel.onAction(RecurringExpenseFormAction.DaySelected(10))
        viewModel.onAction(RecurringExpenseFormAction.PaymentMethodSelected(PaymentMethod.CARD))

        viewModel.onAction(RecurringExpenseFormAction.SaveClicked)

        assertEquals(
            listOf(
                RecurringExpense(
                    id = 1,
                    name = "Streaming",
                    amount = Money(4_490),
                    category = Category.LEISURE,
                    paymentMethod = PaymentMethod.CARD,
                    dayOfMonth = 10,
                    startMonth = december,
                    lastRegisteredMonth = null,
                    isPaused = false,
                ),
            ),
            recurringExpenseRepository.savedRecurringExpenses,
        )
        assertEquals(listOf(RecurringExpenseFormEvent.NavigateBack), events)
    }

    @Test
    fun `the name is saved without surrounding spaces`() = runTest {
        createViewModel(recurringExpenseId = null)
        fillStreaming()
        viewModel.onAction(RecurringExpenseFormAction.NameChanged("  Streaming  "))

        viewModel.onAction(RecurringExpenseFormAction.SaveClicked)

        assertEquals("Streaming", recurringExpenseRepository.savedRecurringExpenses.single().name)
    }

    @Test
    fun `a zero amount shows an error and saves nothing`() = runTest {
        createViewModel(recurringExpenseId = null)
        fillStreaming()
        viewModel.onAction(RecurringExpenseFormAction.AmountChanged("0"))

        viewModel.onAction(RecurringExpenseFormAction.SaveClicked)

        assertEquals(R.string.recurring_form_error_amount_zero, uiState.amountErrorRes)
        assertTrue(recurringExpenseRepository.savedRecurringExpenses.isEmpty())
    }

    @Test
    fun `a failed save shows an error and lets the user try again`() = runTest {
        createViewModel(recurringExpenseId = null)
        val events = collectEvents()
        fillStreaming()
        recurringExpenseRepository.writeFailure = IOException("disk full")

        viewModel.onAction(RecurringExpenseFormAction.SaveClicked)

        assertEquals(listOf(RecurringExpenseFormEvent.ShowError(R.string.recurring_form_error_saving)), events)
        assertFalse(uiState.isSaving)
    }

    @Test
    fun `editing starts with the stored recurring expense`() = runTest {
        val id = storeStreaming(isPaused = true)

        createViewModel(recurringExpenseId = id)

        assertEquals(
            RecurringExpenseFormUiState(
                isEditing = true,
                amount = "44.90",
                category = Category.LEISURE,
                name = "Streaming",
                dayOfMonth = 10,
                paymentMethod = PaymentMethod.CARD,
                nextChargeDate = LocalDate.of(2026, 12, 10),
                isPaused = true,
                isLoading = false,
            ),
            uiState,
        )
    }

    @Test
    fun `editing a missing recurring expense navigates back`() = runTest {
        createViewModel(recurringExpenseId = 99)

        assertEquals(listOf(RecurringExpenseFormEvent.NavigateBack), collectEvents())
    }

    @Test
    fun `saving an edit keeps its id, registered month and pause`() = runTest {
        val id = storeStreaming(isPaused = true)
        createViewModel(recurringExpenseId = id)

        viewModel.onAction(RecurringExpenseFormAction.AmountChanged("54.90"))
        viewModel.onAction(RecurringExpenseFormAction.SaveClicked)

        val saved = recurringExpenseRepository.savedRecurringExpenses.single()
        assertEquals(id, saved.id)
        assertEquals(Money(5_490), saved.amount)
        assertEquals(november, saved.lastRegisteredMonth)
        assertTrue(saved.isPaused)
    }

    @Test
    fun `changing the day of one never charged moves its first charge`() = runTest {
        val id = recurringExpenseRepository.addRecurringExpense(
            aRecurringExpense(id = 0, dayOfMonth = 10, startMonth = december, lastRegisteredMonth = null),
        )
        createViewModel(recurringExpenseId = id)

        viewModel.onAction(RecurringExpenseFormAction.DaySelected(3))
        viewModel.onAction(RecurringExpenseFormAction.SaveClicked)

        assertEquals(YearMonth.of(2027, 1), recurringExpenseRepository.savedRecurringExpenses.single().startMonth)
        assertTrue(expenseRepository.savedExpenses.isEmpty())
    }

    @Test
    fun `pausing stores the pause and navigates back`() = runTest {
        val id = storeStreaming(isPaused = false)
        createViewModel(recurringExpenseId = id)
        val events = collectEvents()

        viewModel.onAction(RecurringExpenseFormAction.PauseClicked)

        assertTrue(recurringExpenseRepository.savedRecurringExpenses.single().isPaused)
        assertEquals(listOf(RecurringExpenseFormEvent.NavigateBack), events)
    }

    @Test
    fun `resuming stores it and navigates back`() = runTest {
        val id = storeStreaming(isPaused = true)
        createViewModel(recurringExpenseId = id)
        val events = collectEvents()

        viewModel.onAction(RecurringExpenseFormAction.ResumeClicked)

        assertFalse(recurringExpenseRepository.savedRecurringExpenses.single().isPaused)
        assertEquals(listOf(RecurringExpenseFormEvent.NavigateBack), events)
    }

    @Test
    fun `deleting asks first and dismissing keeps it`() = runTest {
        val id = storeStreaming(isPaused = false)
        createViewModel(recurringExpenseId = id)

        viewModel.onAction(RecurringExpenseFormAction.DeleteClicked)
        assertTrue(uiState.isDeleteConfirmationVisible)

        viewModel.onAction(RecurringExpenseFormAction.DeleteDismissed)
        assertFalse(uiState.isDeleteConfirmationVisible)
        assertEquals(1, recurringExpenseRepository.savedRecurringExpenses.size)
    }

    @Test
    fun `confirming the delete removes it and navigates back`() = runTest {
        val id = storeStreaming(isPaused = false)
        createViewModel(recurringExpenseId = id)
        val events = collectEvents()

        viewModel.onAction(RecurringExpenseFormAction.DeleteClicked)
        viewModel.onAction(RecurringExpenseFormAction.DeleteConfirmed)

        assertTrue(recurringExpenseRepository.savedRecurringExpenses.isEmpty())
        assertFalse(uiState.isDeleteConfirmationVisible)
        assertEquals(listOf(RecurringExpenseFormEvent.NavigateBack), events)
    }

    @Test
    fun `tapping back navigates back`() = runTest {
        createViewModel(recurringExpenseId = null)
        val events = collectEvents()

        viewModel.onAction(RecurringExpenseFormAction.BackClicked)

        assertEquals(listOf(RecurringExpenseFormEvent.NavigateBack), events)
        assertNull(uiState.amountErrorRes)
    }

    private fun createViewModel(recurringExpenseId: Long?) {
        viewModel = RecurringExpenseFormViewModel(
            recurringExpenseId = recurringExpenseId,
            observeRecurringExpense = ObserveRecurringExpenseUseCase(recurringExpenseRepository),
            saveRecurringExpense = SaveRecurringExpenseUseCase(
                recurringExpenseRepository = recurringExpenseRepository,
                registerDueRecurringExpenses = RegisterDueRecurringExpensesUseCase(
                    recurringExpenseRepository,
                    expenseRepository,
                    TestCalendar.clock,
                ),
            ),
            setRecurringExpensePaused = SetRecurringExpensePausedUseCase(
                recurringExpenseRepository = recurringExpenseRepository,
                clock = TestCalendar.clock,
            ),
            deleteRecurringExpense = DeleteRecurringExpenseUseCase(recurringExpenseRepository),
            clock = TestCalendar.clock,
        )
        viewModel.uiState.observeForever(stateObserver)
    }

    private fun fillStreaming() {
        viewModel.onAction(RecurringExpenseFormAction.AmountChanged("44.90"))
        viewModel.onAction(RecurringExpenseFormAction.CategorySelected(Category.LEISURE))
        viewModel.onAction(RecurringExpenseFormAction.NameChanged("Streaming"))
    }

    private suspend fun storeStreaming(isPaused: Boolean): Long = recurringExpenseRepository.addRecurringExpense(
        aRecurringExpense(
            id = 0,
            name = "Streaming",
            amount = 4_490,
            category = Category.LEISURE,
            paymentMethod = PaymentMethod.CARD,
            dayOfMonth = 10,
            startMonth = november,
            lastRegisteredMonth = november,
            isPaused = isPaused,
        ),
    )

    private fun TestScope.collectEvents(): List<RecurringExpenseFormEvent> {
        val events = mutableListOf<RecurringExpenseFormEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.events.toList(events) }
        return events
    }
}
