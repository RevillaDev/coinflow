package com.revilla.labs.coinflow.feature.recurring.impl.form

import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.PaymentMethod

sealed interface RecurringExpenseFormAction {
    data class AmountChanged(val amount: String) : RecurringExpenseFormAction
    data class CategorySelected(val category: Category) : RecurringExpenseFormAction
    data class NameChanged(val name: String) : RecurringExpenseFormAction
    data object DayClicked : RecurringExpenseFormAction
    data class DaySelected(val dayOfMonth: Int) : RecurringExpenseFormAction
    data object DayPickerDismissed : RecurringExpenseFormAction
    data class PaymentMethodSelected(val paymentMethod: PaymentMethod) : RecurringExpenseFormAction
    data object SaveClicked : RecurringExpenseFormAction
    data object PauseClicked : RecurringExpenseFormAction
    data object ResumeClicked : RecurringExpenseFormAction
    data object DeleteClicked : RecurringExpenseFormAction
    data object DeleteConfirmed : RecurringExpenseFormAction
    data object DeleteDismissed : RecurringExpenseFormAction
    data object BackClicked : RecurringExpenseFormAction
}
