package com.revilla.labs.coinflow.feature.budgets.impl.form

import androidx.annotation.StringRes

sealed interface BudgetFormEvent {
    data object NavigateBack : BudgetFormEvent
    data class ShowError(@param:StringRes val messageRes: Int) : BudgetFormEvent
}
