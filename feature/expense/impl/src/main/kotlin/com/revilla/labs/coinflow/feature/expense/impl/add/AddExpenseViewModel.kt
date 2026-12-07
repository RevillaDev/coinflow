package com.revilla.labs.coinflow.feature.expense.impl.add

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.revilla.labs.coinflow.core.domain.usecase.SaveExpenseUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow

@HiltViewModel
class AddExpenseViewModel @Inject constructor(
    private val saveExpense: SaveExpenseUseCase,
    private val clock: Clock,
) : ViewModel() {

    private val _uiState = MutableLiveData(AddExpenseUiState())
    val uiState: LiveData<AddExpenseUiState> = _uiState

    private val _events = Channel<AddExpenseEvent>(Channel.BUFFERED)
    val events: Flow<AddExpenseEvent> = _events.receiveAsFlow()

    fun onAction(action: AddExpenseAction) = Unit
}
