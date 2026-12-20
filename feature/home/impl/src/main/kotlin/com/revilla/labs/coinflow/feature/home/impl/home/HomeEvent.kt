package com.revilla.labs.coinflow.feature.home.impl.home

sealed interface HomeEvent {
    data object NavigateToStatistics : HomeEvent
    data object NavigateToSettings : HomeEvent
    data object NavigateToTransactions : HomeEvent
    data class NavigateToEditExpense(val expenseId: Long) : HomeEvent
}
