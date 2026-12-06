package com.revilla.labs.coinflow.core.domain.usecase

import com.revilla.labs.coinflow.core.testing.data.anExpense
import com.revilla.labs.coinflow.core.testing.repository.FakeExpenseRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SaveExpenseUseCaseTest {

    private val expenseRepository = FakeExpenseRepository()
    private val saveExpense = SaveExpenseUseCase(expenseRepository)

    @Test
    fun `a new expense is added and gets an id`() = runTest {
        val id = saveExpense(anExpense(id = 0, amount = 3_590, note = "Lunch"))

        assertEquals(1L, id)
        assertEquals(listOf(anExpense(id = 1, amount = 3_590, note = "Lunch")), expenseRepository.savedExpenses)
    }

    @Test
    fun `an existing expense is updated and keeps its id`() = runTest {
        val id = expenseRepository.addExpense(anExpense(id = 0, amount = 1_000, note = "Lunch"))

        val savedId = saveExpense(anExpense(id = id, amount = 1_800, note = "Dinner"))

        assertEquals(id, savedId)
        assertEquals(listOf(anExpense(id = id, amount = 1_800, note = "Dinner")), expenseRepository.savedExpenses)
    }
}
