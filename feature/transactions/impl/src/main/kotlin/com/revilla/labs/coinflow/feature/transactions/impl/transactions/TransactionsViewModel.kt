package com.revilla.labs.coinflow.feature.transactions.impl.transactions

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.feature.transactions.impl.domain.ObserveTransactionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class TransactionsViewModel @Inject constructor(
    observeTransactions: ObserveTransactionsUseCase,
    clock: Clock,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val selectedCategory = MutableStateFlow<Category?>(null)

    val uiState: LiveData<TransactionsUiState> = combine(query, selectedCategory) { text, category -> text to category }
        .flatMapLatest { (text, category) ->
            observeTransactions(text, category).map { history ->
                TransactionsUiState(
                    query = text,
                    selectedCategory = category,
                    days = history.days,
                    count = history.count,
                    total = history.total,
                    today = LocalDate.now(clock),
                    isLoading = false,
                )
            }
        }
        .asLiveData()

    private val _events = Channel<TransactionsEvent>(Channel.BUFFERED)
    val events: Flow<TransactionsEvent> = _events.receiveAsFlow()

    fun onAction(action: TransactionsAction) {
        when (action) {
            is TransactionsAction.QueryChanged -> query.value = action.query
            is TransactionsAction.CategorySelected -> selectedCategory.value = action.category
            is TransactionsAction.TransactionClicked ->
                _events.trySend(TransactionsEvent.NavigateToEditExpense(action.expenseId))
        }
    }
}
