package com.revilla.labs.coinflow.core.navigation

import androidx.navigation3.runtime.NavKey
import org.junit.Assert.assertEquals
import org.junit.Test

class NavigatorTest {

    @Test
    fun `navigating pushes the key on top of the back stack`() {
        val backStack = backStackOf(HomeTestKey)

        navigatorFor(backStack).navigate(AddExpenseTestKey)

        assertEquals(listOf(HomeTestKey, AddExpenseTestKey), backStack)
    }

    @Test
    fun `navigating to the key already on top does not duplicate it`() {
        val backStack = backStackOf(HomeTestKey)
        val navigator = navigatorFor(backStack)
        navigator.navigate(AddExpenseTestKey)

        navigator.navigate(AddExpenseTestKey)

        assertEquals(listOf(HomeTestKey, AddExpenseTestKey), backStack)
    }

    @Test
    fun `going back removes the key on top`() {
        val backStack = backStackOf(HomeTestKey, EditExpenseTestKey(expenseId = 7))

        navigatorFor(backStack).goBack()

        assertEquals(listOf(HomeTestKey), backStack)
    }

    @Test
    fun `going back on the start destination keeps it`() {
        val backStack = backStackOf(HomeTestKey)

        navigatorFor(backStack).goBack()

        assertEquals(listOf(HomeTestKey), backStack)
    }

    @Test
    fun `navigating to a top-level destination keeps only the start destination below it`() {
        val backStack = backStackOf(HomeTestKey, TransactionsTestKey, EditExpenseTestKey(expenseId = 7))

        navigatorFor(backStack).navigateToTopLevel(StatisticsTestKey)

        assertEquals(listOf(HomeTestKey, StatisticsTestKey), backStack)
    }

    @Test
    fun `navigating to the start destination as top level leaves only the start destination`() {
        val backStack = backStackOf(HomeTestKey, StatisticsTestKey, EditExpenseTestKey(expenseId = 7))

        navigatorFor(backStack).navigateToTopLevel(HomeTestKey)

        assertEquals(listOf(HomeTestKey), backStack)
    }

    private fun backStackOf(vararg keys: NavKey): MutableList<NavKey> = mutableListOf(*keys)

    private fun navigatorFor(backStack: MutableList<NavKey>) = Navigator(backStack, startKey = HomeTestKey)
}
