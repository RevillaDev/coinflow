package com.revilla.labs.coinflow.feature.recurring.impl.form

import androidx.annotation.StringRes

sealed interface RecurringExpenseFormEvent {
    data object NavigateBack : RecurringExpenseFormEvent
    data class ShowError(@param:StringRes val messageRes: Int) : RecurringExpenseFormEvent
}
