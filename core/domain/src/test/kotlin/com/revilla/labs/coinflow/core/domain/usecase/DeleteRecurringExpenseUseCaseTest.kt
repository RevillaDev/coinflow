package com.revilla.labs.coinflow.core.domain.usecase

import com.revilla.labs.coinflow.core.testing.data.aRecurringExpense
import com.revilla.labs.coinflow.core.testing.repository.FakeRecurringExpenseRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class DeleteRecurringExpenseUseCaseTest {

    private val recurringExpenseRepository = FakeRecurringExpenseRepository()
    private val deleteRecurringExpense = DeleteRecurringExpenseUseCase(recurringExpenseRepository)

    @Test
    fun `the recurring expense is deleted`() = runTest {
        val id = recurringExpenseRepository.addRecurringExpense(aRecurringExpense(id = 0, name = "Streaming"))
        recurringExpenseRepository.addRecurringExpense(aRecurringExpense(id = 0, name = "Internet"))

        deleteRecurringExpense(id)

        assertEquals(listOf("Internet"), recurringExpenseRepository.savedRecurringExpenses.map { it.name })
    }
}
