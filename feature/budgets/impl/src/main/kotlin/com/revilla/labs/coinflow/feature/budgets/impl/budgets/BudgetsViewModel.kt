package com.revilla.labs.coinflow.feature.budgets.impl.budgets

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import com.revilla.labs.coinflow.core.domain.usecase.ObserveBudgetProgressUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow

@HiltViewModel
class BudgetsViewModel @Inject constructor(
    observeBudgetProgress: ObserveBudgetProgressUseCase,
    clock: Clock,
) : ViewModel() {

    private val month = YearMonth.now(clock)

    val uiState: LiveData<BudgetsUiState> = observeBudgetProgress(month)
        .map { budgets -> budgets.toBudgetsUiState(month) }
        .asLiveData()

    private val _events = Channel<BudgetsEvent>(Channel.BUFFERED)
    val events: Flow<BudgetsEvent> = _events.receiveAsFlow()

    fun onAction(action: BudgetsAction) {
        when (action) {
            BudgetsAction.AddBudgetClicked -> _events.trySend(BudgetsEvent.NavigateToAddBudget)
            is BudgetsAction.BudgetClicked -> _events.trySend(BudgetsEvent.NavigateToEditBudget(action.budgetId))
        }
    }
}
