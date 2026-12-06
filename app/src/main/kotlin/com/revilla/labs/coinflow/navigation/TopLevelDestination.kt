package com.revilla.labs.coinflow.navigation

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation3.runtime.NavKey
import com.revilla.labs.coinflow.R
import com.revilla.labs.coinflow.core.designsystem.icon.CoinflowIcons
import com.revilla.labs.coinflow.feature.budgets.api.BudgetsKey
import com.revilla.labs.coinflow.feature.home.api.HomeKey
import com.revilla.labs.coinflow.feature.statistics.api.StatisticsKey
import com.revilla.labs.coinflow.feature.transactions.api.TransactionsKey

enum class TopLevelDestination(
    val key: NavKey,
    @param:StringRes val labelRes: Int,
    val icon: ImageVector,
) {
    HOME(HomeKey, R.string.destination_home, CoinflowIcons.Home),
    TRANSACTIONS(TransactionsKey, R.string.destination_transactions, CoinflowIcons.Transactions),
    STATISTICS(StatisticsKey, R.string.destination_statistics, CoinflowIcons.Statistics),
    BUDGETS(BudgetsKey, R.string.destination_budgets, CoinflowIcons.Budgets);

    companion object {
        val keys: Set<NavKey> = entries.mapTo(mutableSetOf()) { destination -> destination.key }

        fun from(key: NavKey?): TopLevelDestination? = entries.firstOrNull { destination -> destination.key == key }
    }
}
