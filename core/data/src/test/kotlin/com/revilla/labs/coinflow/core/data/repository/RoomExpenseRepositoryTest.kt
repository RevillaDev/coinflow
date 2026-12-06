package com.revilla.labs.coinflow.core.data.repository

import com.revilla.labs.coinflow.core.data.fake.FakeExpenseDao
import com.revilla.labs.coinflow.core.database.entity.ExpenseEntity
import com.revilla.labs.coinflow.core.database.query.CategoryTotal
import com.revilla.labs.coinflow.core.database.query.MonthTotal
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.CategorySpending
import com.revilla.labs.coinflow.core.model.MonthSpending
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.model.PaymentMethod
import com.revilla.labs.coinflow.core.testing.data.anExpense
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class RoomExpenseRepositoryTest {

    private val expenseDao = FakeExpenseDao()
    private val repository = RoomExpenseRepository(expenseDao)

    private val december = LocalDate.of(2026, 12, 1)..LocalDate.of(2026, 12, 31)

    @Test
    fun `an added expense is stored with a new id`() = runTest {
        val id = repository.addExpense(anExpense(id = 0, amount = 1_250, note = "Taxi"))

        assertEquals(1L, id)
        assertEquals(listOf(entity(id = 1, amountMinorUnits = 1_250, note = "Taxi")), expenseDao.storedExpenses)
    }

    @Test
    fun `an expense is observed by id`() = runTest {
        val id = expenseDao.insert(entity(amountMinorUnits = 1_250, note = "Taxi"))

        assertEquals(anExpense(id = id, amount = 1_250, note = "Taxi"), repository.observeExpense(id).first())
    }

    @Test
    fun `all expenses are observed`() = runTest {
        expenseDao.insert(entity(note = "Lunch"))
        expenseDao.insert(entity(note = "Dinner"))

        assertEquals(
            listOf(anExpense(id = 1, note = "Lunch"), anExpense(id = 2, note = "Dinner")),
            repository.observeAllExpenses().first(),
        )
    }

    @Test
    fun `expenses are observed only for the given dates`() = runTest {
        expenseDao.insert(entity(date = LocalDate.of(2026, 11, 30), note = "November"))
        expenseDao.insert(entity(date = LocalDate.of(2026, 12, 15), note = "December"))
        expenseDao.insert(entity(date = LocalDate.of(2027, 1, 1), note = "January"))

        val expenses = repository.observeExpenses(december).first()

        assertEquals(listOf("December"), expenses.map { expense -> expense.note })
    }

    @Test
    fun `an updated expense replaces the stored one`() = runTest {
        val id = expenseDao.insert(entity(amountMinorUnits = 1_000, note = "Lunch"))

        repository.updateExpense(anExpense(id = id, amount = 1_800, note = "Dinner"))

        assertEquals(listOf(entity(id = id, amountMinorUnits = 1_800, note = "Dinner")), expenseDao.storedExpenses)
    }

    @Test
    fun `a deleted expense is removed`() = runTest {
        val keptId = expenseDao.insert(entity(note = "Kept"))
        val deletedId = expenseDao.insert(entity(note = "Deleted"))

        repository.deleteExpense(deletedId)

        assertEquals(listOf(keptId), expenseDao.storedExpenses.map { expense -> expense.id })
    }

    @Test
    fun `spending by category is read for the given dates`() = runTest {
        expenseDao.categoryTotals = listOf(CategoryTotal(Category.UTILITIES, 5_000), CategoryTotal(Category.FOOD, 3_500))

        val spending = repository.observeSpendingByCategory(december).first()

        assertEquals(december, expenseDao.requestedDates)
        assertEquals(
            listOf(CategorySpending(Category.UTILITIES, Money(5_000)), CategorySpending(Category.FOOD, Money(3_500))),
            spending,
        )
    }

    @Test
    fun `spending by month is read from the first day of the first month to the last day of the last month`() = runTest {
        expenseDao.monthTotals = listOf(MonthTotal(YearMonth.of(2026, 10), 4_000), MonthTotal(YearMonth.of(2026, 12), 3_500))

        val spending = repository.observeSpendingByMonth(YearMonth.of(2026, 7)..YearMonth.of(2026, 12)).first()

        assertEquals(LocalDate.of(2026, 7, 1)..LocalDate.of(2026, 12, 31), expenseDao.requestedDates)
        assertEquals(
            listOf(MonthSpending(YearMonth.of(2026, 10), Money(4_000)), MonthSpending(YearMonth.of(2026, 12), Money(3_500))),
            spending,
        )
    }

    private fun entity(
        id: Long = 0,
        amountMinorUnits: Long = 3_590,
        date: LocalDate = LocalDate.of(2026, 12, 5),
        note: String = "",
    ) = ExpenseEntity(
        id = id,
        amountMinorUnits = amountMinorUnits,
        category = Category.FOOD,
        paymentMethod = PaymentMethod.CASH,
        date = date,
        note = note,
    )
}
