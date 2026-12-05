package com.revilla.labs.coinflow.core.navigation

import androidx.navigation3.runtime.NavKey

internal data object HomeTestKey : NavKey

internal data object TransactionsTestKey : NavKey

internal data object StatisticsTestKey : NavKey

internal data object AddExpenseTestKey : NavKey

internal data class EditExpenseTestKey(val expenseId: Long) : NavKey

internal val topLevelTestKeys: Set<NavKey> = setOf(HomeTestKey, TransactionsTestKey, StatisticsTestKey)
