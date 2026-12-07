package com.revilla.labs.coinflow.feature.budgets.impl.budgets.component

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowExtendedColors
import com.revilla.labs.coinflow.core.model.BudgetStatus

internal fun BudgetStatus.barColor(scheme: ColorScheme, extended: CoinflowExtendedColors): Color = when (this) {
    BudgetStatus.ON_TRACK -> scheme.primary
    BudgetStatus.NEAR_LIMIT -> extended.budgetNearLimit
    BudgetStatus.OVER_BUDGET -> extended.budgetOverLimit
}

internal fun BudgetStatus.textColor(scheme: ColorScheme, extended: CoinflowExtendedColors): Color = when (this) {
    BudgetStatus.ON_TRACK -> scheme.onSurfaceVariant
    BudgetStatus.NEAR_LIMIT -> extended.warning
    BudgetStatus.OVER_BUDGET -> scheme.error
}
