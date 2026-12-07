package com.revilla.labs.coinflow.feature.expense.impl.edit

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.revilla.labs.coinflow.core.domain.usecase.DeleteExpenseUseCase
import com.revilla.labs.coinflow.core.domain.usecase.ObserveExpenseUseCase
import com.revilla.labs.coinflow.core.domain.usecase.SaveExpenseUseCase
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.Expense
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.ui.format.AmountInput
import com.revilla.labs.coinflow.feature.expense.impl.R
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.LocalDate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = EditExpenseViewModel.Factory::class)
class EditExpenseViewModel @AssistedInject constructor(
    @Assisted private val expenseId: Long,
    private val observeExpense: ObserveExpenseUseCase,
    private val saveExpense: SaveExpenseUseCase,
    private val deleteExpense: DeleteExpenseUseCase,
    private val clock: Clock,
) : ViewModel() {

    private val _uiState = MutableLiveData(EditExpenseUiState())
    val uiState: LiveData<EditExpenseUiState> = _uiState

    private val _events = Channel<EditExpenseEvent>(Channel.BUFFERED)
    val events: Flow<EditExpenseEvent> = _events.receiveAsFlow()

    private val currentState: EditExpenseUiState
        get() = checkNotNull(_uiState.value)

    init {
        viewModelScope.launch { loadExpense() }
    }

    fun onAction(action: EditExpenseAction) {
        when (action) {
            is EditExpenseAction.AmountChanged ->
                updateState { copy(amount = AmountInput.sanitize(action.amount), amountErrorRes = null) }
            is EditExpenseAction.CategorySelected -> updateState { copy(category = action.category) }
            is EditExpenseAction.PaymentMethodSelected -> updateState { copy(paymentMethod = action.paymentMethod) }
            EditExpenseAction.DateClicked -> updateState { copy(isDatePickerVisible = true) }
            is EditExpenseAction.DateSelected -> selectDate(action.date)
            EditExpenseAction.DatePickerDismissed -> updateState { copy(isDatePickerVisible = false) }
            is EditExpenseAction.NoteChanged -> updateState { copy(note = action.note) }
            EditExpenseAction.SaveClicked -> save()
            EditExpenseAction.DeleteClicked -> updateState { copy(isDeleteConfirmationVisible = true) }
            EditExpenseAction.DeleteConfirmed -> delete()
            EditExpenseAction.DeleteDismissed -> updateState { copy(isDeleteConfirmationVisible = false) }
            EditExpenseAction.BackClicked -> _events.trySend(EditExpenseEvent.NavigateBack)
        }
    }

    private suspend fun loadExpense() {
        val expense = observeExpense(expenseId).first()
        if (expense == null) {
            _events.send(EditExpenseEvent.NavigateBack)
            return
        }
        _uiState.value = EditExpenseUiState(
            amount = AmountInput.fromMoney(expense.amount),
            category = expense.category,
            paymentMethod = expense.paymentMethod,
            date = expense.date,
            isDateToday = expense.date == today(),
            note = expense.note,
            isLoading = false,
        )
    }

    private fun selectDate(date: LocalDate) {
        val today = today()
        if (date.isAfter(today)) return
        updateState { copy(date = date, isDateToday = date == today, isDatePickerVisible = false) }
    }

    private fun save() {
        val form = currentState
        val category = form.category ?: return
        if (!form.isSaveEnabled) return
        val amount = AmountInput.toMoney(form.amount)
        if (amount == null || amount <= Money.ZERO) {
            updateState { copy(amountErrorRes = R.string.expense_form_error_amount_zero) }
            return
        }
        updateState { copy(isSaving = true) }
        viewModelScope.launch { store(form, amount, category) }
    }

    private suspend fun store(form: EditExpenseUiState, amount: Money, category: Category) {
        runReportingFailure(R.string.expense_form_error_saving, onFailure = { updateState { copy(isSaving = false) } }) {
            saveExpense(
                Expense(
                    id = expenseId,
                    amount = amount,
                    category = category,
                    paymentMethod = form.paymentMethod,
                    date = form.date,
                    note = form.note.trim(),
                ),
            )
        }
    }

    private fun delete() {
        updateState { copy(isDeleteConfirmationVisible = false) }
        viewModelScope.launch {
            runReportingFailure(R.string.edit_expense_error_deleting, onFailure = {}) { deleteExpense(expenseId) }
        }
    }

    private suspend fun runReportingFailure(errorRes: Int, onFailure: () -> Unit, block: suspend () -> Unit) {
        try {
            block()
            _events.send(EditExpenseEvent.NavigateBack)
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (failure: Exception) {
            onFailure()
            _events.send(EditExpenseEvent.ShowError(errorRes))
        }
    }

    private fun updateState(transform: EditExpenseUiState.() -> EditExpenseUiState) {
        _uiState.value = currentState.transform()
    }

    private fun today(): LocalDate = LocalDate.now(clock)

    @AssistedFactory
    interface Factory {
        fun create(expenseId: Long): EditExpenseViewModel
    }
}
