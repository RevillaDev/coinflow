package com.revilla.labs.coinflow.feature.recurring.impl.list

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import com.revilla.labs.coinflow.core.domain.usecase.ObserveRecurringExpensesOverviewUseCase
import com.revilla.labs.coinflow.core.model.RecurringExpensesOverview
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow

@HiltViewModel
class RecurringExpensesViewModel @Inject constructor(
    observeRecurringExpensesOverview: ObserveRecurringExpensesOverviewUseCase,
) : ViewModel() {

    val uiState: LiveData<RecurringExpensesUiState> = observeRecurringExpensesOverview()
        .map { overview -> overview.toUiState() }
        .asLiveData()

    private val _events = Channel<RecurringExpensesEvent>(Channel.BUFFERED)
    val events: Flow<RecurringExpensesEvent> = _events.receiveAsFlow()

    fun onAction(action: RecurringExpensesAction) {
        val event = when (action) {
            RecurringExpensesAction.BackClicked -> RecurringExpensesEvent.NavigateBack
            RecurringExpensesAction.AddClicked -> RecurringExpensesEvent.NavigateToNewRecurringExpense
            is RecurringExpensesAction.RecurringExpenseClicked ->
                RecurringExpensesEvent.NavigateToEditRecurringExpense(action.recurringExpenseId)
        }
        _events.trySend(event)
    }

    private fun RecurringExpensesOverview.toUiState() = RecurringExpensesUiState(
        today = today,
        monthlyTotal = monthlyTotal,
        activeCount = activeCount,
        daysUntilNextCharge = daysUntilNextCharge,
        recurringExpenses = recurringExpenses,
        isLoading = false,
    )
}
