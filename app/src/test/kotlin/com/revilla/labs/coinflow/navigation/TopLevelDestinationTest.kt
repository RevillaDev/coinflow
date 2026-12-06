package com.revilla.labs.coinflow.navigation

import com.revilla.labs.coinflow.core.navigation.currentTopLevelKey
import com.revilla.labs.coinflow.feature.budgets.api.BudgetsKey
import com.revilla.labs.coinflow.feature.expense.api.AddExpenseKey
import com.revilla.labs.coinflow.feature.expense.api.EditExpenseKey
import com.revilla.labs.coinflow.feature.home.api.HomeKey
import com.revilla.labs.coinflow.feature.statistics.api.StatisticsKey
import com.revilla.labs.coinflow.feature.transactions.api.TransactionsKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TopLevelDestinationTest {

    @Test
    fun `the tab keys are home, transactions, statistics and budgets`() {
        assertEquals(setOf(HomeKey, TransactionsKey, StatisticsKey, BudgetsKey), TopLevelDestination.keys)
    }

    @Test
    fun `every tab key maps back to its destination`() {
        TopLevelDestination.entries.forEach { destination ->
            assertEquals(destination, TopLevelDestination.from(destination.key))
        }
    }

    @Test
    fun `a key that is not a tab has no destination`() {
        assertNull(TopLevelDestination.from(AddExpenseKey))
    }

    @Test
    fun `no key has no destination`() {
        assertNull(TopLevelDestination.from(null))
    }

    @Test
    fun `the selected tab is the closest tab under the top of the back stack`() {
        val backStack = listOf(HomeKey, TransactionsKey, EditExpenseKey(expenseId = 7))

        val selectedTab = TopLevelDestination.from(backStack.currentTopLevelKey(TopLevelDestination.keys))

        assertEquals(TopLevelDestination.TRANSACTIONS, selectedTab)
    }
}
