package com.revilla.labs.coinflow.feature.home.impl.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import com.revilla.labs.coinflow.feature.home.impl.domain.ObserveMonthSummaryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.receiveAsFlow

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    observeMonthSummary: ObserveMonthSummaryUseCase,
    clock: Clock,
) : ViewModel() {

    private val currentMonth = YearMonth.now(clock)
    private val selectedMonth = MutableStateFlow(currentMonth)
    private val isMonthPickerVisible = MutableStateFlow(false)

    val uiState: LiveData<HomeUiState> = combine(
        selectedMonth.flatMapLatest { month -> observeMonthSummary(month) },
        isMonthPickerVisible,
    ) { summary, isPickerVisible ->
        summary.toHomeUiState(currentMonth, isPickerVisible)
    }.asLiveData()

    private val _events = Channel<HomeEvent>(Channel.BUFFERED)
    val events: Flow<HomeEvent> = _events.receiveAsFlow()

    fun onAction(action: HomeAction) {
        when (action) {
            HomeAction.MonthSelectorClicked -> isMonthPickerVisible.value = true
            HomeAction.SettingsClicked -> _events.trySend(HomeEvent.NavigateToSettings)
            is HomeAction.MonthSelected -> selectMonth(action.month)
            HomeAction.MonthPickerDismissed -> isMonthPickerVisible.value = false
            HomeAction.SeeCategoryDetailClicked -> _events.trySend(HomeEvent.NavigateToStatistics)
            HomeAction.SeeAllTransactionsClicked -> _events.trySend(HomeEvent.NavigateToTransactions)
            is HomeAction.TransactionClicked -> _events.trySend(HomeEvent.NavigateToEditExpense(action.expenseId))
        }
    }

    private fun selectMonth(month: YearMonth) {
        if (month.isAfter(currentMonth)) return
        selectedMonth.value = month
        isMonthPickerVisible.value = false
    }
}
