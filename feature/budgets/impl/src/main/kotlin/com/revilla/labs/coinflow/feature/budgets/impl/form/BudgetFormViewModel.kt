package com.revilla.labs.coinflow.feature.budgets.impl.form

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.revilla.labs.coinflow.core.domain.usecase.DeleteBudgetUseCase
import com.revilla.labs.coinflow.core.domain.usecase.ObserveBudgetUseCase
import com.revilla.labs.coinflow.core.domain.usecase.SaveBudgetUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow

@HiltViewModel(assistedFactory = BudgetFormViewModel.Factory::class)
class BudgetFormViewModel @AssistedInject constructor(
    @Assisted private val budgetId: Long?,
    private val observeBudget: ObserveBudgetUseCase,
    private val saveBudget: SaveBudgetUseCase,
    private val deleteBudget: DeleteBudgetUseCase,
    private val clock: Clock,
) : ViewModel() {

    val uiState: LiveData<BudgetFormUiState> = MutableLiveData(BudgetFormUiState())

    private val _events = Channel<BudgetFormEvent>(Channel.BUFFERED)
    val events: Flow<BudgetFormEvent> = _events.receiveAsFlow()

    fun onAction(action: BudgetFormAction) = Unit

    @AssistedFactory
    interface Factory {
        fun create(budgetId: Long?): BudgetFormViewModel
    }
}
