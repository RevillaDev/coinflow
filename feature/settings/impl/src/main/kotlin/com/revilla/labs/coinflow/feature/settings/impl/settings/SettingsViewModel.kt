package com.revilla.labs.coinflow.feature.settings.impl.settings

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import com.revilla.labs.coinflow.core.domain.usecase.ObserveRecurringExpensesSummaryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow

@HiltViewModel
class SettingsViewModel @Inject constructor(
    observeRecurringExpensesSummary: ObserveRecurringExpensesSummaryUseCase,
) : ViewModel() {

    val uiState: LiveData<SettingsUiState> = observeRecurringExpensesSummary()
        .map { summary -> SettingsUiState(recurringExpenses = summary, isLoading = false) }
        .asLiveData()

    private val _events = Channel<SettingsEvent>(Channel.BUFFERED)
    val events: Flow<SettingsEvent> = _events.receiveAsFlow()

    fun onAction(action: SettingsAction) {
        when (action) {
            SettingsAction.RecurringExpensesClicked -> _events.trySend(SettingsEvent.NavigateToRecurringExpenses)
            SettingsAction.BackClicked -> _events.trySend(SettingsEvent.NavigateBack)
        }
    }
}
