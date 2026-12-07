package com.revilla.labs.coinflow.feature.expense.impl.add

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.revilla.labs.coinflow.core.domain.usecase.SaveExpenseUseCase
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.Expense
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.ui.format.AmountInput
import com.revilla.labs.coinflow.feature.expense.impl.R
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

@HiltViewModel
class AddExpenseViewModel @Inject constructor(
    private val saveExpense: SaveExpenseUseCase,
    private val clock: Clock,
) : ViewModel() {

    private val _uiState = MutableLiveData(AddExpenseUiState(date = today(), isDateToday = true))
    val uiState: LiveData<AddExpenseUiState> = _uiState

    private val _events = Channel<AddExpenseEvent>(Channel.BUFFERED)
    val events: Flow<AddExpenseEvent> = _events.receiveAsFlow()

    private val currentState: AddExpenseUiState
        get() = checkNotNull(_uiState.value)

    fun onAction(action: AddExpenseAction) {
        when (action) {
            is AddExpenseAction.AmountChanged ->
                updateState { copy(amount = AmountInput.sanitize(action.amount), amountErrorRes = null) }
            is AddExpenseAction.CategorySelected -> updateState { copy(category = action.category) }
            is AddExpenseAction.PaymentMethodSelected -> updateState { copy(paymentMethod = action.paymentMethod) }
            AddExpenseAction.DateClicked -> updateState { copy(isDatePickerVisible = true) }
            is AddExpenseAction.DateSelected -> selectDate(action.date)
            AddExpenseAction.DatePickerDismissed -> updateState { copy(isDatePickerVisible = false) }
            is AddExpenseAction.NoteChanged -> updateState { copy(note = action.note) }
            AddExpenseAction.SaveClicked -> save()
            AddExpenseAction.BackClicked -> _events.trySend(AddExpenseEvent.NavigateBack)
        }
    }

    private fun selectDate(date: LocalDate) {
        val today = today()
        if (date.isAfter(today)) return
        updateState { copy(date = date, isDateToday = date == today, isDatePickerVisible = false) }
    }

    private fun save() {
        val form = currentState
        val category = form.category ?: return
        if (form.isSaving) return
        val amount = AmountInput.toMoney(form.amount)
        if (amount == null || amount <= Money.ZERO) {
            updateState { copy(amountErrorRes = R.string.expense_form_error_amount_zero) }
            return
        }
        updateState { copy(isSaving = true) }
        viewModelScope.launch { store(form, amount, category) }
    }

    private suspend fun store(form: AddExpenseUiState, amount: Money, category: Category) {
        try {
            saveExpense(
                Expense(
                    id = NEW_EXPENSE_ID,
                    amount = amount,
                    category = category,
                    paymentMethod = form.paymentMethod,
                    date = form.date,
                    note = form.note.trim(),
                ),
            )
            _events.send(AddExpenseEvent.NavigateBack)
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (failure: Exception) {
            updateState { copy(isSaving = false) }
            _events.send(AddExpenseEvent.ShowError(R.string.expense_form_error_saving))
        }
    }

    private fun updateState(transform: AddExpenseUiState.() -> AddExpenseUiState) {
        _uiState.value = currentState.transform()
    }

    private fun today(): LocalDate = LocalDate.now(clock)

    private companion object {
        const val NEW_EXPENSE_ID = 0L
    }
}
