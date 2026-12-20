package com.revilla.labs.coinflow.navigation

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation3.runtime.NavKey
import com.revilla.labs.coinflow.R
import com.revilla.labs.coinflow.core.designsystem.icon.CoinflowIcons
import com.revilla.labs.coinflow.feature.budgets.api.AddBudgetKey
import com.revilla.labs.coinflow.feature.expense.api.AddExpenseKey
import com.revilla.labs.coinflow.feature.recurring.api.AddRecurringExpenseKey

enum class QuickAction(
    val key: NavKey,
    @param:StringRes val labelRes: Int,
    val icon: ImageVector,
) {
    NEW_EXPENSE(AddExpenseKey, R.string.quick_action_new_expense, CoinflowIcons.NewExpense),
    NEW_RECURRING_EXPENSE(
        AddRecurringExpenseKey,
        R.string.quick_action_new_recurring_expense,
        CoinflowIcons.Recurring,
    ),
    NEW_BUDGET(AddBudgetKey, R.string.quick_action_new_budget, CoinflowIcons.NewBudget),
}
