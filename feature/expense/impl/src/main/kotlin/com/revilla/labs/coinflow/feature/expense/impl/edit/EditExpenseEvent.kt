package com.revilla.labs.coinflow.feature.expense.impl.edit

import androidx.annotation.StringRes

sealed interface EditExpenseEvent {
    data object NavigateBack : EditExpenseEvent
    data class ShowError(@param:StringRes val messageRes: Int) : EditExpenseEvent
}
