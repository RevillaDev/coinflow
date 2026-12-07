package com.revilla.labs.coinflow.feature.budgets.impl.budgets

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.revilla.labs.coinflow.core.domain.usecase.ObserveBudgetProgressUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow

@HiltViewModel
class BudgetsViewModel @Inject constructor(
    private val observeBudgetProgress: ObserveBudgetProgressUseCase,
    private val clock: Clock,
) : ViewModel() {

    val uiState: LiveData<BudgetsUiState> = MutableLiveData(BudgetsUiState())

    private val _events = Channel<BudgetsEvent>(Channel.BUFFERED)
    val events: Flow<BudgetsEvent> = _events.receiveAsFlow()

    fun onAction(action: BudgetsAction) = Unit
}
