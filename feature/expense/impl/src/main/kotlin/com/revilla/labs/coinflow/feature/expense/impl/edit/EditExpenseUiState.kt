package com.revilla.labs.coinflow.feature.expense.impl.edit

import androidx.annotation.StringRes
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.PaymentMethod
import java.time.LocalDate

data class EditExpenseUiState(
    val amount: String = "",
    @param:StringRes val amountErrorRes: Int? = null,
    val category: Category? = null,
    val paymentMethod: PaymentMethod = PaymentMethod.CASH,
    val date: LocalDate = LocalDate.EPOCH,
    val isDateToday: Boolean = false,
    val isDatePickerVisible: Boolean = false,
    val note: String = "",
    val isDeleteConfirmationVisible: Boolean = false,
    val isSaving: Boolean = false,
    val isLoading: Boolean = true,
) {
    val isSaveEnabled: Boolean
        get() = amount.isNotEmpty() && category != null && !isSaving && !isLoading
}
