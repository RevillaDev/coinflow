package com.revilla.labs.coinflow.feature.budgets.impl.form

import androidx.annotation.StringRes
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.revilla.labs.coinflow.core.domain.usecase.DeleteBudgetUseCase
import com.revilla.labs.coinflow.core.domain.usecase.ObserveBudgetUseCase
import com.revilla.labs.coinflow.core.domain.usecase.SaveBudgetUseCase
import com.revilla.labs.coinflow.core.model.Budget
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.ui.format.AmountInput
import com.revilla.labs.coinflow.feature.budgets.impl.R
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.YearMonth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = BudgetFormViewModel.Factory::class)
class BudgetFormViewModel @AssistedInject constructor(
    @Assisted private val budgetId: Long?,
    private val observeBudget: ObserveBudgetUseCase,
    private val saveBudget: SaveBudgetUseCase,
    private val deleteBudget: DeleteBudgetUseCase,
    clock: Clock,
) : ViewModel() {

    private val month = YearMonth.now(clock)

    private val _uiState = MutableLiveData(
        BudgetFormUiState(isEditing = budgetId != null, month = month, isLoading = budgetId != null),
    )
    val uiState: LiveData<BudgetFormUiState> = _uiState

    private val _events = Channel<BudgetFormEvent>(Channel.BUFFERED)
    val events: Flow<BudgetFormEvent> = _events.receiveAsFlow()

    private val currentState: BudgetFormUiState
        get() = checkNotNull(_uiState.value)

    init {
        if (budgetId != null) {
            viewModelScope.launch { loadBudget(budgetId) }
        }
    }

    fun onAction(action: BudgetFormAction) {
        when (action) {
            is BudgetFormAction.ScopeSelected -> updateState { copy(scope = action.scope) }
            is BudgetFormAction.LimitChanged ->
                updateState { copy(limit = AmountInput.sanitize(action.limit), limitErrorRes = null) }
            BudgetFormAction.SaveClicked -> save()
            BudgetFormAction.DeleteClicked -> updateState { copy(isDeleteConfirmationVisible = true) }
            BudgetFormAction.DeleteConfirmed -> delete()
            BudgetFormAction.DeleteDismissed -> updateState { copy(isDeleteConfirmationVisible = false) }
            BudgetFormAction.BackClicked -> _events.trySend(BudgetFormEvent.NavigateBack)
        }
    }

    private suspend fun loadBudget(id: Long) {
        val budget = observeBudget(month, id).first()
        if (budget == null) {
            _events.send(BudgetFormEvent.NavigateBack)
            return
        }
        updateState { copy(scope = budget.scope, limit = AmountInput.fromMoney(budget.limit), isLoading = false) }
    }

    private fun save() {
        val form = currentState
        if (!form.isSaveEnabled) return
        val limit = AmountInput.toMoney(form.limit)
        if (limit == null || limit <= Money.ZERO) {
            updateState { copy(limitErrorRes = R.string.budget_form_error_limit_zero) }
            return
        }
        updateState { copy(isSaving = true) }
        viewModelScope.launch {
            runReportingFailure(R.string.budget_form_error_saving, onFailure = { updateState { copy(isSaving = false) } }) {
                saveBudget(Budget(id = budgetId ?: NEW_BUDGET_ID, month = month, scope = form.scope, limit = limit))
            }
        }
    }

    private fun delete() {
        val id = budgetId ?: return
        updateState { copy(isDeleteConfirmationVisible = false) }
        viewModelScope.launch {
            runReportingFailure(R.string.budget_form_error_deleting, onFailure = {}) { deleteBudget(id) }
        }
    }

    private suspend fun runReportingFailure(@StringRes errorRes: Int, onFailure: () -> Unit, block: suspend () -> Unit) {
        try {
            block()
            _events.send(BudgetFormEvent.NavigateBack)
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (failure: Exception) {
            onFailure()
            _events.send(BudgetFormEvent.ShowError(errorRes))
        }
    }

    private fun updateState(transform: BudgetFormUiState.() -> BudgetFormUiState) {
        _uiState.value = currentState.transform()
    }

    @AssistedFactory
    interface Factory {
        fun create(budgetId: Long?): BudgetFormViewModel
    }

    private companion object {
        const val NEW_BUDGET_ID = 0L
    }
}
