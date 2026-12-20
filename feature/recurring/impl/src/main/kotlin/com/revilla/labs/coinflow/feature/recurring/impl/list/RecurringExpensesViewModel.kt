package com.revilla.labs.coinflow.feature.recurring.impl.list

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.revilla.labs.coinflow.core.domain.usecase.ObserveRecurringExpensesOverviewUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow

@Suppress("UnusedPrivateProperty")
@HiltViewModel
class RecurringExpensesViewModel @Inject constructor(
    private val observeRecurringExpensesOverview: ObserveRecurringExpensesOverviewUseCase,
) : ViewModel() {

    val uiState: LiveData<RecurringExpensesUiState> = MutableLiveData(RecurringExpensesUiState())

    private val _events = Channel<RecurringExpensesEvent>(Channel.BUFFERED)
    val events: Flow<RecurringExpensesEvent> = _events.receiveAsFlow()

    @Suppress("UnusedParameter")
    fun onAction(action: RecurringExpensesAction) = Unit
}
