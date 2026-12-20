package com.revilla.labs.coinflow.feature.recurring.impl.form

import androidx.annotation.StringRes
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.revilla.labs.coinflow.core.domain.usecase.DeleteRecurringExpenseUseCase
import com.revilla.labs.coinflow.core.domain.usecase.ObserveRecurringExpenseUseCase
import com.revilla.labs.coinflow.core.domain.usecase.SaveRecurringExpenseUseCase
import com.revilla.labs.coinflow.core.domain.usecase.SetRecurringExpensePausedUseCase
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.model.RecurringExpense
import com.revilla.labs.coinflow.core.ui.format.AmountInput
import com.revilla.labs.coinflow.feature.recurring.impl.R
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.LocalDate
import java.time.YearMonth
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = RecurringExpenseFormViewModel.Factory::class)
class RecurringExpenseFormViewModel @AssistedInject constructor(
    @Assisted private val recurringExpenseId: Long?,
    private val observeRecurringExpense: ObserveRecurringExpenseUseCase,
    private val saveRecurringExpense: SaveRecurringExpenseUseCase,
    private val setRecurringExpensePaused: SetRecurringExpensePausedUseCase,
    private val deleteRecurringExpense: DeleteRecurringExpenseUseCase,
    private val clock: Clock,
) : ViewModel() {

    private val today: LocalDate
        get() = LocalDate.now(clock)

    private var stored: RecurringExpense? = null

    private val _uiState = MutableLiveData(initialState())
    val uiState: LiveData<RecurringExpenseFormUiState> = _uiState

    private val _events = Channel<RecurringExpenseFormEvent>(Channel.BUFFERED)
    val events: Flow<RecurringExpenseFormEvent> = _events.receiveAsFlow()

    private val currentState: RecurringExpenseFormUiState
        get() = checkNotNull(_uiState.value)

    init {
        if (recurringExpenseId != null) {
            viewModelScope.launch { load(recurringExpenseId) }
        }
    }

    fun onAction(action: RecurringExpenseFormAction) {
        when (action) {
            is RecurringExpenseFormAction.AmountChanged ->
                updateState { copy(amount = AmountInput.sanitize(action.amount), amountErrorRes = null) }
            is RecurringExpenseFormAction.CategorySelected -> updateState { copy(category = action.category) }
            is RecurringExpenseFormAction.NameChanged -> updateState { copy(name = action.name) }
            RecurringExpenseFormAction.DayClicked -> updateState { copy(isDayPickerVisible = true) }
            is RecurringExpenseFormAction.DaySelected -> updateState {
                copy(
                    dayOfMonth = action.dayOfMonth,
                    isDayPickerVisible = false,
                    nextChargeDate = previewNextCharge(action.dayOfMonth),
                )
            }
            RecurringExpenseFormAction.DayPickerDismissed -> updateState { copy(isDayPickerVisible = false) }
            is RecurringExpenseFormAction.PaymentMethodSelected ->
                updateState { copy(paymentMethod = action.paymentMethod) }
            RecurringExpenseFormAction.SaveClicked -> save()
            RecurringExpenseFormAction.PauseClicked -> setPaused(isPaused = true)
            RecurringExpenseFormAction.ResumeClicked -> setPaused(isPaused = false)
            RecurringExpenseFormAction.DeleteClicked -> updateState { copy(isDeleteConfirmationVisible = true) }
            RecurringExpenseFormAction.DeleteConfirmed -> delete()
            RecurringExpenseFormAction.DeleteDismissed -> updateState { copy(isDeleteConfirmationVisible = false) }
            RecurringExpenseFormAction.BackClicked -> _events.trySend(RecurringExpenseFormEvent.NavigateBack)
        }
    }

    private fun initialState(): RecurringExpenseFormUiState {
        if (recurringExpenseId != null) return RecurringExpenseFormUiState(isEditing = true)
        val day = today.dayOfMonth
        return RecurringExpenseFormUiState(dayOfMonth = day, nextChargeDate = previewNextCharge(day), isLoading = false)
    }

    private suspend fun load(id: Long) {
        val recurringExpense = observeRecurringExpense(id).first()
        if (recurringExpense == null) {
            _events.send(RecurringExpenseFormEvent.NavigateBack)
            return
        }
        stored = recurringExpense
        updateState {
            copy(
                amount = AmountInput.fromMoney(recurringExpense.amount),
                category = recurringExpense.category,
                name = recurringExpense.name,
                dayOfMonth = recurringExpense.dayOfMonth,
                paymentMethod = recurringExpense.paymentMethod,
                nextChargeDate = recurringExpense.nextChargeDate,
                isPaused = recurringExpense.isPaused,
                isLoading = false,
            )
        }
    }

    private fun previewNextCharge(dayOfMonth: Int): LocalDate {
        val month = startMonthFor(dayOfMonth)
        val chargeMonth = stored?.lastRegisteredMonth?.plusMonths(1) ?: month
        return chargeMonth.atDay(minOf(dayOfMonth, chargeMonth.lengthOfMonth()))
    }

    private fun startMonthFor(dayOfMonth: Int): YearMonth {
        val current = stored
        return if (current == null || current.lastRegisteredMonth == null) {
            RecurringExpense.firstChargeMonth(dayOfMonth, today)
        } else {
            current.startMonth
        }
    }

    private fun save() {
        val form = currentState
        if (!form.isSaveEnabled) return
        val category = form.category ?: return
        val amount = AmountInput.toMoney(form.amount)
        if (amount == null || amount <= Money.ZERO) {
            updateState { copy(amountErrorRes = R.string.recurring_form_error_amount_zero) }
            return
        }
        val recurringExpense = RecurringExpense(
            id = recurringExpenseId ?: NEW_RECURRING_EXPENSE_ID,
            name = form.name.trim(),
            amount = amount,
            category = category,
            paymentMethod = form.paymentMethod,
            dayOfMonth = form.dayOfMonth,
            startMonth = startMonthFor(form.dayOfMonth),
            lastRegisteredMonth = stored?.lastRegisteredMonth,
            isPaused = stored?.isPaused ?: false,
        )
        updateState { copy(isSaving = true) }
        viewModelScope.launch {
            runReportingFailure(
                errorRes = R.string.recurring_form_error_saving,
                onFailure = { updateState { copy(isSaving = false) } },
            ) {
                saveRecurringExpense(recurringExpense)
            }
        }
    }

    private fun setPaused(isPaused: Boolean) {
        val id = recurringExpenseId ?: return
        viewModelScope.launch {
            runReportingFailure(R.string.recurring_form_error_saving, onFailure = {}) {
                setRecurringExpensePaused(id, isPaused)
            }
        }
    }

    private fun delete() {
        val id = recurringExpenseId ?: return
        updateState { copy(isDeleteConfirmationVisible = false) }
        viewModelScope.launch {
            runReportingFailure(R.string.recurring_form_error_deleting, onFailure = {}) { deleteRecurringExpense(id) }
        }
    }

    private suspend fun runReportingFailure(
        @StringRes errorRes: Int,
        onFailure: () -> Unit,
        block: suspend () -> Unit,
    ) {
        try {
            block()
            _events.send(RecurringExpenseFormEvent.NavigateBack)
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (failure: Exception) {
            onFailure()
            _events.send(RecurringExpenseFormEvent.ShowError(errorRes))
        }
    }

    private fun updateState(transform: RecurringExpenseFormUiState.() -> RecurringExpenseFormUiState) {
        _uiState.value = currentState.transform()
    }

    @AssistedFactory
    interface Factory {
        fun create(recurringExpenseId: Long?): RecurringExpenseFormViewModel
    }

    private companion object {
        const val NEW_RECURRING_EXPENSE_ID = 0L
    }
}
