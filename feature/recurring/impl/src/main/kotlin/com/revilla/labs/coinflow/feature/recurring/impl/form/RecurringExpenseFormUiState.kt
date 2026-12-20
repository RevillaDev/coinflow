package com.revilla.labs.coinflow.feature.recurring.impl.form

import androidx.annotation.StringRes
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.PaymentMethod
import java.time.LocalDate

data class RecurringExpenseFormUiState(
    val isEditing: Boolean = false,
    val amount: String = "",
    @param:StringRes val amountErrorRes: Int? = null,
    val category: Category? = null,
    val name: String = "",
    val dayOfMonth: Int = 1,
    val isDayPickerVisible: Boolean = false,
    val paymentMethod: PaymentMethod = PaymentMethod.CASH,
    val nextChargeDate: LocalDate = LocalDate.EPOCH,
    val isPaused: Boolean = false,
    val isDeleteConfirmationVisible: Boolean = false,
    val isSaving: Boolean = false,
    val isLoading: Boolean = true,
) {
    val isSaveEnabled: Boolean
        get() = amount.isNotEmpty() && category != null && name.isNotBlank() && !isSaving && !isLoading
}
