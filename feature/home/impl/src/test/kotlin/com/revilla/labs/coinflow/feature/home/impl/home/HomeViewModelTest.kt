package com.revilla.labs.coinflow.feature.home.impl.home

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.Observer
import com.revilla.labs.coinflow.core.model.BudgetScope
import com.revilla.labs.coinflow.core.model.BudgetStatus
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.CategoryShare
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.testing.MainDispatcherRule
import com.revilla.labs.coinflow.core.testing.data.TestCalendar
import com.revilla.labs.coinflow.core.testing.data.aBudget
import com.revilla.labs.coinflow.core.testing.data.anExpense
import com.revilla.labs.coinflow.core.testing.repository.FakeBudgetRepository
import com.revilla.labs.coinflow.core.testing.repository.FakeExpenseRepository
import com.revilla.labs.coinflow.feature.home.impl.domain.ObserveMonthSummaryUseCase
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
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val expenseRepository = FakeExpenseRepository()
    private val budgetRepository = FakeBudgetRepository()
    private val stateObserver = Observer<HomeUiState> { }
    private lateinit var viewModel: HomeViewModel

    private val december = YearMonth.of(2026, 12)
    private val november = YearMonth.of(2026, 11)

    private val uiState: HomeUiState
        get() = viewModel.uiState.value!!

    @Before
    fun createViewModelAndObserveState() {
        viewModel = HomeViewModel(
            ObserveMonthSummaryUseCase(expenseRepository, budgetRepository, TestCalendar.clock),
            TestCalendar.clock,
        )
        viewModel.uiState.observeForever(stateObserver)
    }

    @After
    fun stopObservingState() {
        viewModel.uiState.removeObserver(stateObserver)
    }

    @Test
    fun `home starts on the current month once its summary is ready`() = runTest {
        expenseRepository.addExpense(anExpense(amount = 4_500, date = LocalDate.of(2026, 12, 2)))

        assertEquals(december, uiState.selectedMonth)
        assertEquals(december, uiState.currentMonth)
        assertEquals(Money(4_500), uiState.spent)
        assertFalse(uiState.isLoading)
    }

    @Test
    fun `the overall budget gives what remains, the progress and the status`() = runTest {
        budgetRepository.saveBudget(aBudget(month = december, scope = BudgetScope.Overall, limit = 300_000))
        expenseRepository.addExpense(anExpense(amount = 75_000, date = LocalDate.of(2026, 12, 3)))

        assertEquals(Money(300_000), uiState.budget)
        assertEquals(Money(225_000), uiState.remaining)
        assertEquals(0.25f, uiState.budgetProgress, 0.0001f)
        assertEquals(BudgetStatus.ON_TRACK, uiState.budgetStatus)
    }

    @Test
    fun `without an overall budget nothing remains to show`() = runTest {
        expenseRepository.addExpense(anExpense(amount = 5_000, date = LocalDate.of(2026, 12, 3)))

        assertEquals(Money(5_000), uiState.spent)
        assertNull(uiState.budget)
        assertNull(uiState.remaining)
        assertNull(uiState.budgetStatus)
        assertEquals(0f, uiState.budgetProgress, 0f)
    }

    @Test
    fun `today, the daily average, the days left, the shares and the latest come from the summary`() = runTest {
        expenseRepository.addExpense(anExpense(amount = 2_000, category = Category.FOOD, date = TestCalendar.today, note = "Menú"))

        assertEquals(Money(2_000), uiState.spentToday)
        assertEquals(Money(400), uiState.dailyAverage)
        assertEquals(26, uiState.daysLeft)
        assertEquals(listOf(CategoryShare(Category.FOOD, Money(2_000), 100)), uiState.categoryShares)
        assertEquals(listOf("Menú"), uiState.latestExpenses.map { expense -> expense.note })
    }

    @Test
    fun `a new expense updates home by itself`() = runTest {
        expenseRepository.addExpense(anExpense(amount = 1_000, date = LocalDate.of(2026, 12, 1)))
        val spentBefore = uiState.spent

        expenseRepository.addExpense(anExpense(amount = 500, date = LocalDate.of(2026, 12, 2)))

        assertEquals(Money(1_000), spentBefore)
        assertEquals(Money(1_500), uiState.spent)
    }

    @Test
    fun `tapping the month selector opens the month picker`() {
        viewModel.onAction(HomeAction.MonthSelectorClicked)

        assertTrue(uiState.isMonthPickerVisible)
    }

    @Test
    fun `choosing a past month closes the picker and shows that month`() = runTest {
        expenseRepository.addExpense(anExpense(amount = 7_000, date = LocalDate.of(2026, 11, 20)))
        viewModel.onAction(HomeAction.MonthSelectorClicked)

        viewModel.onAction(HomeAction.MonthSelected(november))

        assertEquals(november, uiState.selectedMonth)
        assertEquals(Money(7_000), uiState.spent)
        assertFalse(uiState.isMonthPickerVisible)
    }

    @Test
    fun `a future month is ignored`() {
        viewModel.onAction(HomeAction.MonthSelectorClicked)

        viewModel.onAction(HomeAction.MonthSelected(YearMonth.of(2027, 1)))

        assertEquals(december, uiState.selectedMonth)
        assertTrue(uiState.isMonthPickerVisible)
    }

    @Test
    fun `dismissing the month picker closes it`() {
        viewModel.onAction(HomeAction.MonthSelectorClicked)
        val wasOpen = uiState.isMonthPickerVisible

        viewModel.onAction(HomeAction.MonthPickerDismissed)

        assertTrue(wasOpen)
        assertFalse(uiState.isMonthPickerVisible)
    }

    @Test
    fun `seeing the category detail navigates to statistics`() = runTest {
        val events = collectEvents()

        viewModel.onAction(HomeAction.SeeCategoryDetailClicked)

        assertEquals(listOf(HomeEvent.NavigateToStatistics), events)
    }

    @Test
    fun `seeing all transactions navigates to transactions`() = runTest {
        val events = collectEvents()

        viewModel.onAction(HomeAction.SeeAllTransactionsClicked)

        assertEquals(listOf(HomeEvent.NavigateToTransactions), events)
    }

    @Test
    fun `tapping a transaction navigates to edit it`() = runTest {
        val events = collectEvents()

        viewModel.onAction(HomeAction.TransactionClicked(expenseId = 7))

        assertEquals(listOf(HomeEvent.NavigateToEditExpense(expenseId = 7)), events)
    }

    @Test
    fun `tapping settings navigates to settings`() = runTest {
        val events = collectEvents()

        viewModel.onAction(HomeAction.SettingsClicked)

        assertEquals(listOf(HomeEvent.NavigateToSettings), events)
    }

    private fun TestScope.collectEvents(): List<HomeEvent> {
        val events = mutableListOf<HomeEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.events.toList(events) }
        return events
    }
}
