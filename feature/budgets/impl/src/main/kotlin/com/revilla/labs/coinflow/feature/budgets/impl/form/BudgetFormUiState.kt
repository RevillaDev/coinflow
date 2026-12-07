package com.revilla.labs.coinflow.feature.budgets.impl.form

import androidx.annotation.StringRes
import com.revilla.labs.coinflow.core.model.BudgetScope
import java.time.YearMonth

data class BudgetFormUiState(
    val isEditing: Boolean = false,
    val month: YearMonth = YearMonth.of(1970, 1),
    val scope: BudgetScope = BudgetScope.Overall,
    val limit: String = "",
    @param:StringRes val limitErrorRes: Int? = null,
    val isDeleteConfirmationVisible: Boolean = false,
    val isSaving: Boolean = false,
    val isLoading: Boolean = true,
) {
    val isSaveEnabled: Boolean
        get() = limit.isNotEmpty() && !isSaving && !isLoading
}
