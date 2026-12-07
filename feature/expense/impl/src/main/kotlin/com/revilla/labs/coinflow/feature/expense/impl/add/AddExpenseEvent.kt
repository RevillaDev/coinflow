package com.revilla.labs.coinflow.feature.expense.impl.add

import androidx.annotation.StringRes

sealed interface AddExpenseEvent {
    data object NavigateBack : AddExpenseEvent
    data class ShowError(@param:StringRes val messageRes: Int) : AddExpenseEvent
}
