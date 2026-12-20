package com.revilla.labs.coinflow.feature.settings.impl.settings

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.revilla.labs.coinflow.core.domain.usecase.ObserveRecurringExpensesSummaryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow

@Suppress("UnusedParameter", "UnusedPrivateProperty")
@HiltViewModel
class SettingsViewModel @Inject constructor(
    observeRecurringExpensesSummary: ObserveRecurringExpensesSummaryUseCase,
) : ViewModel() {

    val uiState: LiveData<SettingsUiState> = MutableLiveData(SettingsUiState())

    private val _events = Channel<SettingsEvent>(Channel.BUFFERED)
    val events: Flow<SettingsEvent> = _events.receiveAsFlow()

    fun onAction(action: SettingsAction) = Unit
}
