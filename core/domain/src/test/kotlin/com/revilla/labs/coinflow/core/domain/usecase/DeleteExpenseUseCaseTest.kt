package com.revilla.labs.coinflow.core.domain.usecase

import com.revilla.labs.coinflow.core.testing.data.anExpense
import com.revilla.labs.coinflow.core.testing.repository.FakeExpenseRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class DeleteExpenseUseCaseTest {

    private val expenseRepository = FakeExpenseRepository()
    private val deleteExpense = DeleteExpenseUseCase(expenseRepository)

    @Test
    fun `deleting an expense removes only that expense`() = runTest {
        val keptId = expenseRepository.addExpense(anExpense(id = 0, note = "Kept"))
        val deletedId = expenseRepository.addExpense(anExpense(id = 0, note = "Deleted"))

        deleteExpense(deletedId)

        assertEquals(listOf(keptId), expenseRepository.savedExpenses.map { expense -> expense.id })
    }
}
