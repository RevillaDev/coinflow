package com.revilla.labs.coinflow.feature.expense.impl.add

import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.PaymentMethod
import java.time.LocalDate

sealed interface AddExpenseAction {
    data class AmountChanged(val amount: String) : AddExpenseAction
    data class CategorySelected(val category: Category) : AddExpenseAction
    data class PaymentMethodSelected(val paymentMethod: PaymentMethod) : AddExpenseAction
    data object DateClicked : AddExpenseAction
    data class DateSelected(val date: LocalDate) : AddExpenseAction
    data object DatePickerDismissed : AddExpenseAction
    data class NoteChanged(val note: String) : AddExpenseAction
    data object SaveClicked : AddExpenseAction
    data object BackClicked : AddExpenseAction
}
