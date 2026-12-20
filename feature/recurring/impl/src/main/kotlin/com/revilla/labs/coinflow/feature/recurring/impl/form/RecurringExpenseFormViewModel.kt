package com.revilla.labs.coinflow.feature.recurring.impl.form

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.revilla.labs.coinflow.core.domain.usecase.DeleteRecurringExpenseUseCase
import com.revilla.labs.coinflow.core.domain.usecase.ObserveRecurringExpenseUseCase
import com.revilla.labs.coinflow.core.domain.usecase.SaveRecurringExpenseUseCase
import com.revilla.labs.coinflow.core.domain.usecase.SetRecurringExpensePausedUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow

@Suppress("UnusedPrivateProperty", "UnusedParameter")
@HiltViewModel(assistedFactory = RecurringExpenseFormViewModel.Factory::class)
class RecurringExpenseFormViewModel @AssistedInject constructor(
    @Assisted private val recurringExpenseId: Long?,
    private val observeRecurringExpense: ObserveRecurringExpenseUseCase,
    private val saveRecurringExpense: SaveRecurringExpenseUseCase,
    private val setRecurringExpensePaused: SetRecurringExpensePausedUseCase,
    private val deleteRecurringExpense: DeleteRecurringExpenseUseCase,
    private val clock: Clock,
) : ViewModel() {

    val uiState: LiveData<RecurringExpenseFormUiState> = MutableLiveData(RecurringExpenseFormUiState())

    private val _events = Channel<RecurringExpenseFormEvent>(Channel.BUFFERED)
    val events: Flow<RecurringExpenseFormEvent> = _events.receiveAsFlow()

    fun onAction(action: RecurringExpenseFormAction) = Unit

    @AssistedFactory
    interface Factory {
        fun create(recurringExpenseId: Long?): RecurringExpenseFormViewModel
    }
}
