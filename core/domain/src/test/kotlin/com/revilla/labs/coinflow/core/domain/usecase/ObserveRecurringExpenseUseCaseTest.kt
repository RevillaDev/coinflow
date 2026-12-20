package com.revilla.labs.coinflow.core.domain.usecase

import com.revilla.labs.coinflow.core.testing.data.aRecurringExpense
import com.revilla.labs.coinflow.core.testing.repository.FakeRecurringExpenseRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ObserveRecurringExpenseUseCaseTest {

    private val recurringExpenseRepository = FakeRecurringExpenseRepository()
    private val observeRecurringExpense = ObserveRecurringExpenseUseCase(recurringExpenseRepository)

    @Test
    fun `the recurring expense with the id is observed`() = runTest {
        recurringExpenseRepository.addRecurringExpense(aRecurringExpense(id = 0, name = "Streaming"))
        val id = recurringExpenseRepository.addRecurringExpense(aRecurringExpense(id = 0, name = "Internet"))

        assertEquals("Internet", observeRecurringExpense(id).first()?.name)
    }
}
