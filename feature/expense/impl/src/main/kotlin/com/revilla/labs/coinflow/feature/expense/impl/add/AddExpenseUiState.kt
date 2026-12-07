package com.revilla.labs.coinflow.feature.expense.impl.add

import androidx.annotation.StringRes
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.PaymentMethod
import java.time.LocalDate

data class AddExpenseUiState(
    val amount: String = "",
    @param:StringRes val amountErrorRes: Int? = null,
    val category: Category? = null,
    val paymentMethod: PaymentMethod = PaymentMethod.CASH,
    val date: LocalDate = LocalDate.EPOCH,
    val isDateToday: Boolean = true,
    val isDatePickerVisible: Boolean = false,
    val note: String = "",
    val isSaving: Boolean = false,
) {
    val isSaveEnabled: Boolean
        get() = amount.isNotEmpty() && category != null && !isSaving
}
