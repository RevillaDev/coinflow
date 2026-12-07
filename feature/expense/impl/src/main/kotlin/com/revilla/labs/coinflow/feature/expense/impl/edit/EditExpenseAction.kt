package com.revilla.labs.coinflow.feature.expense.impl.edit

import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.PaymentMethod
import java.time.LocalDate

sealed interface EditExpenseAction {
    data class AmountChanged(val amount: String) : EditExpenseAction
    data class CategorySelected(val category: Category) : EditExpenseAction
    data class PaymentMethodSelected(val paymentMethod: PaymentMethod) : EditExpenseAction
    data object DateClicked : EditExpenseAction
    data class DateSelected(val date: LocalDate) : EditExpenseAction
    data object DatePickerDismissed : EditExpenseAction
    data class NoteChanged(val note: String) : EditExpenseAction
    data object SaveClicked : EditExpenseAction
    data object DeleteClicked : EditExpenseAction
    data object DeleteConfirmed : EditExpenseAction
    data object DeleteDismissed : EditExpenseAction
    data object BackClicked : EditExpenseAction
}
