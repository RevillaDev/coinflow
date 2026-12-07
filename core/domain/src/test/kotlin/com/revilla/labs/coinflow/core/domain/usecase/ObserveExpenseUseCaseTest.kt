package com.revilla.labs.coinflow.core.domain.usecase

import com.revilla.labs.coinflow.core.testing.data.anExpense
import com.revilla.labs.coinflow.core.testing.repository.FakeExpenseRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ObserveExpenseUseCaseTest {

    private val expenseRepository = FakeExpenseRepository()
    private val observeExpense = ObserveExpenseUseCase(expenseRepository)

    @Test
    fun `a stored expense is observed by its id`() = runTest {
        expenseRepository.addExpense(anExpense(id = 0, note = "Taxi"))
        val id = expenseRepository.addExpense(anExpense(id = 0, note = "Menú"))

        assertEquals(anExpense(id = id, note = "Menú"), observeExpense(id).first())
    }

    @Test
    fun `a missing expense is observed as nothing`() = runTest {
        assertNull(observeExpense(42).first())
    }

    @Test
    fun `an updated expense is observed with its new values`() = runTest {
        val id = expenseRepository.addExpense(anExpense(id = 0, amount = 1_000, note = "Lunch"))

        expenseRepository.updateExpense(anExpense(id = id, amount = 1_800, note = "Dinner"))

        assertEquals(anExpense(id = id, amount = 1_800, note = "Dinner"), observeExpense(id).first())
    }
}
