package com.revilla.labs.coinflow.placeholder

import androidx.compose.ui.res.stringResource
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.revilla.labs.coinflow.R
import com.revilla.labs.coinflow.feature.budgets.api.AddBudgetKey
import com.revilla.labs.coinflow.feature.budgets.api.BudgetsKey
import com.revilla.labs.coinflow.feature.expense.api.AddExpenseKey
import com.revilla.labs.coinflow.feature.expense.api.EditExpenseKey
import com.revilla.labs.coinflow.feature.home.api.HomeKey
import com.revilla.labs.coinflow.feature.statistics.api.StatisticsKey
import com.revilla.labs.coinflow.feature.transactions.api.TransactionsKey

fun EntryProviderScope<NavKey>.placeholderEntries() {
    entry<HomeKey> { PlaceholderScreen(title = stringResource(R.string.destination_home)) }
    entry<TransactionsKey> { PlaceholderScreen(title = stringResource(R.string.destination_transactions)) }
    entry<StatisticsKey> { PlaceholderScreen(title = stringResource(R.string.destination_statistics)) }
    entry<BudgetsKey> { PlaceholderScreen(title = stringResource(R.string.destination_budgets)) }
    entry<AddExpenseKey> { PlaceholderScreen(title = stringResource(R.string.quick_action_new_expense)) }
    entry<EditExpenseKey> { PlaceholderScreen(title = stringResource(R.string.placeholder_edit_expense)) }
    entry<AddBudgetKey> { PlaceholderScreen(title = stringResource(R.string.placeholder_new_budget)) }
}
