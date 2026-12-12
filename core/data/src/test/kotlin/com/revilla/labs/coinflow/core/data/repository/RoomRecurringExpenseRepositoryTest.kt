package com.revilla.labs.coinflow.core.data.repository

import com.revilla.labs.coinflow.core.data.fake.FakeExpenseDao
import com.revilla.labs.coinflow.core.data.fake.FakeRecurringExpenseDao
import com.revilla.labs.coinflow.core.data.mapper.toEntity
import com.revilla.labs.coinflow.core.testing.data.aRecurringExpense
import com.revilla.labs.coinflow.core.testing.data.anExpense
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RoomRecurringExpenseRepositoryTest {

    private val recurringExpenseDao = FakeRecurringExpenseDao()
    private val expenseDao = FakeExpenseDao()
    private val repository = RoomRecurringExpenseRepository(recurringExpenseDao, expenseDao)

    @Test
    fun `an added recurring expense is stored with its id`() = runTest {
        val id = repository.addRecurringExpense(aRecurringExpense(id = 0, name = "Alquiler", amount = 120_000))

        assertEquals(1L, id)
        assertEquals(
            listOf(aRecurringExpense(id = 1, name = "Alquiler", amount = 120_000).toEntity()),
            recurringExpenseDao.storedRecurringExpenses,
        )
    }

    @Test
    fun `recurring expenses are observed by day of month`() = runTest {
        recurringExpenseDao.insert(aRecurringExpense(name = "Plan de celular", dayOfMonth = 20).toEntity())
        recurringExpenseDao.insert(aRecurringExpense(name = "Alquiler", dayOfMonth = 1).toEntity())

        assertEquals(
            listOf("Alquiler", "Plan de celular"),
            repository.observeRecurringExpenses().first().map { recurring -> recurring.name },
        )
    }

    @Test
    fun `one recurring expense is observed by its id`() = runTest {
        val id = recurringExpenseDao.insert(aRecurringExpense(name = "Gimnasio").toEntity())

        assertEquals("Gimnasio", repository.observeRecurringExpense(id).first()?.name)
    }

    @Test
    fun `an updated recurring expense keeps its new values`() = runTest {
        val id = recurringExpenseDao.insert(aRecurringExpense(isPaused = false).toEntity())

        repository.updateRecurringExpense(aRecurringExpense(id = id, isPaused = true))

        assertEquals(true, recurringExpenseDao.storedRecurringExpenses.single().isPaused)
    }

    @Test
    fun `a deleted recurring expense is removed and its expenses lose the link`() = runTest {
        val id = recurringExpenseDao.insert(aRecurringExpense().toEntity())
        val generated = expenseDao.insert(anExpense(id = 0, recurringExpenseId = id).toEntity())

        repository.deleteRecurringExpense(id)

        assertEquals(emptyList<Any>(), recurringExpenseDao.storedRecurringExpenses)
        assertNull(expenseDao.storedExpenses.single { expense -> expense.id == generated }.recurringExpenseId)
    }
}
