package com.revilla.labs.coinflow.feature.expense.impl.edit

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.revilla.labs.coinflow.core.domain.usecase.DeleteExpenseUseCase
import com.revilla.labs.coinflow.core.domain.usecase.ObserveExpenseUseCase
import com.revilla.labs.coinflow.core.domain.usecase.SaveExpenseUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow

@HiltViewModel(assistedFactory = EditExpenseViewModel.Factory::class)
class EditExpenseViewModel @AssistedInject constructor(
    @Assisted private val expenseId: Long,
    private val observeExpense: ObserveExpenseUseCase,
    private val saveExpense: SaveExpenseUseCase,
    private val deleteExpense: DeleteExpenseUseCase,
    private val clock: Clock,
) : ViewModel() {

    val uiState: LiveData<EditExpenseUiState> = MutableLiveData(EditExpenseUiState())

    private val _events = Channel<EditExpenseEvent>(Channel.BUFFERED)
    val events: Flow<EditExpenseEvent> = _events.receiveAsFlow()

    fun onAction(action: EditExpenseAction) = Unit

    @AssistedFactory
    interface Factory {
        fun create(expenseId: Long): EditExpenseViewModel
    }
}
