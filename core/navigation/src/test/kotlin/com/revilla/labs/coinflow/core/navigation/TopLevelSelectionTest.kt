package com.revilla.labs.coinflow.core.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TopLevelSelectionTest {

    @Test
    fun `the selected top-level key is the start destination when it is alone`() {
        val selected = listOf(HomeTestKey).currentTopLevelKey(topLevelTestKeys)

        assertEquals(HomeTestKey, selected)
    }

    @Test
    fun `the selected top-level key is the closest top-level key below the current screen`() {
        val backStack = listOf(HomeTestKey, TransactionsTestKey, EditExpenseTestKey(expenseId = 7))

        val selected = backStack.currentTopLevelKey(topLevelTestKeys)

        assertEquals(TransactionsTestKey, selected)
    }

    @Test
    fun `there is no selected top-level key when the back stack has none`() {
        val selected = listOf(AddExpenseTestKey).currentTopLevelKey(topLevelTestKeys)

        assertNull(selected)
    }
}
